package com.tpv.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import com.tpv.config.ConfigLoader;
import com.tpv.model.Usuario;
import com.tpv.util.SessionManager;
import java.awt.Desktop;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class AuthService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final UsuarioService usuarioService = new UsuarioService();
    private HttpServer googleServer;

    public Usuario registrarConEmail(Usuario datosUsuario, String password) throws Exception {
        String apiKey = ConfigLoader.get("FIREBASE_API_KEY");

        JsonObject payload = new JsonObject();
        payload.addProperty("email", datosUsuario.getEmail().trim());
        payload.addProperty("password", password);
        payload.addProperty("returnSecureToken", true);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + apiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();

        if (response.statusCode() != 200) {
            System.err.println("ERROR FIREBASE (" + response.statusCode() + "): " + response.body()); // <-- AÑADIR AQUÍ
            throw new Exception(traducirErrorFirebase(extraerCodigoError(json)));
        }

        String uid = json.get("localId").getAsString();
        String idToken = json.get("idToken").getAsString();

        // Impedir que alguien se auto-registre como ADMIN
        String rolSeguro = "COCINERO".equalsIgnoreCase(datosUsuario.getRol()) ? "COCINERO" : "CAMARERO";
        datosUsuario.setUid(uid);
        datosUsuario.setRol(rolSeguro);

        usuarioService.actualizarPerfil(datosUsuario);
        SessionManager.iniciarSesion(datosUsuario, idToken);
        return datosUsuario;
    }

    public Usuario loginConEmail(String email, String password) throws Exception {
        String apiKey = ConfigLoader.get("FIREBASE_API_KEY");

        JsonObject payload = new JsonObject();
        payload.addProperty("email", email.trim());
        payload.addProperty("password", password);
        payload.addProperty("returnSecureToken", true);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + apiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();

        if (response.statusCode() != 200) {
            throw new Exception(traducirErrorFirebase(extraerCodigoError(json)));
        }

        String uid = json.get("localId").getAsString();
        String idToken = json.get("idToken").getAsString();

        Usuario usuario = usuarioService.obtenerUsuarioPorUid(uid);
        if (usuario == null) {
            throw new Exception("Tu usuario no tiene un perfil activo en el TPV. Contacta con el encargado.");
        }

        SessionManager.iniciarSesion(usuario, idToken);
        return usuario;
    }

    public void iniciarLoginGoogle(Consumer<Usuario> onSuccess, Consumer<String> onError) {
        try {
            detenerServidorGoogle();

            googleServer = HttpServer.create(new InetSocketAddress(8080), 0);
            googleServer.createContext("/", exchange -> {
                String query = exchange.getRequestURI().getQuery();

                String html = "<html><body style='font-family:sans-serif;text-align:center;margin-top:40px;'>"
                        + "<h2>Autenticacion completada</h2>"
                        + "<p>Ya puedes cerrar esta pestana y volver al TPV.</p></body></html>";
                byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();

                if (query != null && query.contains("code=")) {
                    detenerServidorGoogle();
                    String authCode = query.split("code=")[1].split("&")[0];
                    new Thread(() -> procesarCodigoGoogle(authCode, onSuccess, onError)).start();
                } else if (query != null && query.contains("error=")) {
                    detenerServidorGoogle();
                    onError.accept("Inicio de sesión con Google cancelado.");
                }
            });
            googleServer.start();

            String clientId = ConfigLoader.get("GOOGLE_CLIENT_ID");
            String urlAutorizacion = "https://accounts.google.com/o/oauth2/v2/auth?"
                    + "client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
                    + "&response_type=code"
                    + "&scope=openid%20email%20profile"
                    + "&redirect_uri=http://localhost:8080";

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(urlAutorizacion));
            } else {
                detenerServidorGoogle();
                onError.accept("No se pudo abrir el navegador automáticamente.");
            }
        } catch (Exception ex) {
            detenerServidorGoogle();
            onError.accept("No se pudo iniciar el acceso con Google (verifica que el puerto 8080 esté libre).");
        }
    }

    private void procesarCodigoGoogle(String authCode, Consumer<Usuario> onSuccess, Consumer<String> onError) {
        try {
            String clientId = ConfigLoader.get("GOOGLE_CLIENT_ID");
            String clientSecret = ConfigLoader.get("GOOGLE_CLIENT_SECRET");
            String apiKey = ConfigLoader.get("FIREBASE_API_KEY");

            String bodyGoogle = "code=" + URLEncoder.encode(authCode, StandardCharsets.UTF_8)
                    + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
                    + "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8)
                    + "&redirect_uri=http://localhost:8080"
                    + "&grant_type=authorization_code";

            HttpRequest reqGoogle = HttpRequest.newBuilder()
                    .uri(URI.create("https://oauth2.googleapis.com/token"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyGoogle))
                    .build();

            HttpResponse<String> resGoogle = httpClient.send(reqGoogle, HttpResponse.BodyHandlers.ofString());
            JsonObject googleJson = JsonParser.parseString(resGoogle.body()).getAsJsonObject();

            if (resGoogle.statusCode() != 200 || !googleJson.has("id_token")) {
                onError.accept("Google no pudo validar el inicio de sesión.");
                return;
            }

            String googleIdToken = googleJson.get("id_token").getAsString();

            JsonObject fbPayload = new JsonObject();
            fbPayload.addProperty("postBody", "id_token=" + googleIdToken + "&providerId=google.com");
            fbPayload.addProperty("requestUri", "http://localhost");
            fbPayload.addProperty("returnIdpCredential", true);
            fbPayload.addProperty("returnSecureToken", true);

            HttpRequest reqFb = HttpRequest.newBuilder()
                    .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(fbPayload.toString()))
                    .build();

            HttpResponse<String> resFb = httpClient.send(reqFb, HttpResponse.BodyHandlers.ofString());
            JsonObject fbJson = JsonParser.parseString(resFb.body()).getAsJsonObject();

            if (resFb.statusCode() != 200) {
                onError.accept(traducirErrorFirebase(extraerCodigoError(fbJson)));
                return;
            }
            

            String uid = fbJson.get("localId").getAsString();
            String idToken = fbJson.get("idToken").getAsString();
            String email = fbJson.has("email") ? fbJson.get("email").getAsString() : "";
            String displayName = fbJson.has("displayName") ? fbJson.get("displayName").getAsString() : "Empleado";

            Usuario usuario = usuarioService.obtenerUsuarioPorUid(uid);
            if (usuario == null) {
                // Primer acceso con Google: creamos su perfil estándar en Firestore
                usuario = new Usuario(uid, displayName, "", email, "000000000", "CAMARERO", "Mañana", "Barra");
                usuarioService.guardarUsuario(usuario);
            }

            SessionManager.iniciarSesion(usuario, idToken);
            onSuccess.accept(usuario);

        } catch (Exception e) {
            onError.accept("Error al completar la autenticación con Google.");
        }
    }

    public void detenerServidorGoogle() {
        if (googleServer != null) {
            googleServer.stop(0);
            googleServer = null;
        }
    }

    private String extraerCodigoError(JsonObject json) {
        try {
            if (json.has("error") && json.getAsJsonObject("error").has("message")) {
                return json.getAsJsonObject("error").get("message").getAsString();
            }
        } catch (Exception ignored) {
        }
        return "UNKNOWN_ERROR";
    }

    private String traducirErrorFirebase(String codigo) {
        if (codigo == null) return "Error inesperado de conexión.";
        if (codigo.contains("EMAIL_EXISTS")) return "Ese correo electrónico ya está registrado.";
        if (codigo.contains("INVALID_EMAIL")) return "El formato del correo electrónico no es válido.";
        if (codigo.contains("WEAK_PASSWORD")) return "La contraseña es demasiado débil (mínimo 6 caracteres).";
        if (codigo.contains("INVALID_LOGIN_CREDENTIALS")
                || codigo.contains("EMAIL_NOT_FOUND")
                || codigo.contains("INVALID_PASSWORD")) {
            return "Correo electrónico o contraseña incorrectos.";
        }
        if (codigo.contains("USER_DISABLED")) return "Esta cuenta ha sido deshabilitada por un administrador.";
        if (codigo.contains("TOO_MANY_ATTEMPTS_TRY_LATER")) return "Demasiados intentos fallidos. Espera unos minutos.";

        // <-- PEGAR AQUÍ LOS NUEVOS CASOS:
        if (codigo.contains("PASSWORD_DOES_NOT_MEET_REQUIREMENTS")) {
            return "La contraseña debe incluir mayúsculas, minúsculas, números y/o símbolos.";
        }
        if (codigo.contains("OPERATION_NOT_ALLOWED")) {
            return "El registro por correo no está habilitado en este proyecto de Firebase.";
        }
        if (codigo.contains("ADMIN_RESTRICTED_OPERATION")) {
            return "El registro de nuevos usuarios está desactivado en la configuración de Firebase.";
        }
        if (codigo.contains("API_KEY_INVALID")) {
            return "La FIREBASE_API_KEY de config.properties no es válida.";
        }

        return "No se pudo completar la operación. Revisa tu conexión e inténtalo de nuevo.";
    }
}
