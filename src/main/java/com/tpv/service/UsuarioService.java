package com.tpv.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import com.tpv.config.FirebaseInitializer;
import com.tpv.model.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class UsuarioService {

    private static final String COLECCION_USUARIOS = "usuarios";

    private Firestore getDb() {
        return FirebaseInitializer.getFirestore();
    }

    private FirebaseAuth getAuth() {
        return FirebaseInitializer.getAuth();
    }

    public void guardarUsuario(Usuario usuario) throws Exception {
        try {
            getDb().collection(COLECCION_USUARIOS)
                    .document(usuario.getUid())
                    .set(usuario)
                    .get();
        } catch (InterruptedException | ExecutionException e) {
            throw new Exception("No se pudieron guardar los datos del empleado en la base de datos.");
        }
    }

    public Usuario obtenerUsuarioPorUid(String uid) throws Exception {
        try {
            DocumentSnapshot doc = getDb().collection(COLECCION_USUARIOS)
                    .document(uid)
                    .get()
                    .get();
            if (doc.exists()) {
                Usuario u = doc.toObject(Usuario.class);
                if (u != null && (u.getUid() == null || u.getUid().isBlank())) {
                    u.setUid(doc.getId());
                }
                return u;
            }
            return null;
        } catch (InterruptedException | ExecutionException e) {
            throw new Exception("Error al consultar los datos del usuario.");
        }
    }

    public void actualizarPerfil(Usuario usuario) throws Exception {
        guardarUsuario(usuario);
        try {
            UserRecord.UpdateRequest request = new UserRecord.UpdateRequest(usuario.getUid())
                    .setDisplayName(usuario.getNombreCompleto());
            getAuth().updateUser(request);
        } catch (FirebaseAuthException e) {
            // Si falla la sincronización del nombre en Auth, los datos ya quedaron guardados en Firestore
        }
    }

    public void cambiarContrasena(String uid, String nuevaContrasena) throws Exception {
        try {
            UserRecord.UpdateRequest request = new UserRecord.UpdateRequest(uid)
                    .setPassword(nuevaContrasena);
            getAuth().updateUser(request);
        } catch (FirebaseAuthException e) {
            throw new Exception("No se pudo actualizar la contraseña. Asegúrate de que tenga al menos 6 caracteres.");
        }
    }

    public List<Usuario> listarTodosLosUsuarios() throws Exception {
        try {
            ApiFuture<QuerySnapshot> future = getDb().collection(COLECCION_USUARIOS).get();
            List<QueryDocumentSnapshot> documentos = future.get().getDocuments();
            List<Usuario> lista = new ArrayList<>();
            for (QueryDocumentSnapshot doc : documentos) {
                Usuario u = doc.toObject(Usuario.class);
                if (u.getUid() == null || u.getUid().isBlank()) {
                    u.setUid(doc.getId());
                }
                lista.add(u);
            }
            return lista;
        } catch (InterruptedException | ExecutionException e) {
            throw new Exception("No se pudo obtener el listado de empleados.");
        }
    }

    public void eliminarUsuario(String uidAEliminar, String uidAdminActual) throws Exception {
        if (uidAEliminar == null || uidAEliminar.equals(uidAdminActual)) {
            throw new Exception("Acción bloqueada: no puedes eliminar tu propia cuenta de administrador.");
        }
        try {
            // 1. Eliminar documento de Firestore
            getDb().collection(COLECCION_USUARIOS).document(uidAEliminar).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            throw new Exception("Error al eliminar el perfil del usuario en Firestore.");
        }
        try {
            // 2. Eliminar cuenta de Firebase Authentication
            getAuth().deleteUser(uidAEliminar);
        } catch (FirebaseAuthException e) {
            if (!"USER_NOT_FOUND".equals(e.getAuthErrorCode().name())) {
                throw new Exception("Se eliminó de la base de datos, pero hubo un error en Authentication.");
            }
        }
    }
}
