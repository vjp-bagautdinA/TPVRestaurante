package com.tpv.util;

import com.tpv.model.Usuario;

public class SessionManager {

    private static Usuario usuarioActual;
    private static String idToken;

    public static void iniciarSesion(Usuario usuario, String token) {
        usuarioActual = usuario;
        idToken = token;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static String getIdToken() {
        return idToken;
    }

    public static boolean haySesionActiva() {
        return usuarioActual != null;
    }

    public static boolean esAdmin() {
        return usuarioActual != null && "ADMIN".equalsIgnoreCase(usuarioActual.getRol());
    }

    public static void cerrarSesion() {
        usuarioActual = null;
        idToken = null;
    }
}
