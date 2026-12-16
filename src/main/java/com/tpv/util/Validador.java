package com.tpv.util;

import java.util.regex.Pattern;

public class Validador {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO_PATTERN =
            Pattern.compile("^[0-9]{9,15}$");

    public static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean esEmailValido(String email) {
        return !estaVacio(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean esTelefonoValido(String telefono) {
        return !estaVacio(telefono) && TELEFONO_PATTERN.matcher(telefono.trim()).matches();
    }

    public static boolean esContrasenaValida(String password) {
        return password != null && password.length() >= 6;
    }

    public static String validarRegistro(String nombre, String apellidos, String email,
                                         String telefono, String password, String confirmarPassword) {
        if (estaVacio(nombre) || estaVacio(apellidos) || estaVacio(email) || estaVacio(telefono)) {
            return "Todos los campos obligatorios deben estar rellenos.";
        }
        if (!esEmailValido(email)) {
            return "El formato del correo electrónico no es válido.";
        }
        if (!esTelefonoValido(telefono)) {
            return "El teléfono debe contener entre 9 y 15 dígitos numéricos.";
        }
        if (!esContrasenaValida(password)) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        if (!password.equals(confirmarPassword)) {
            return "Las contraseñas no coinciden.";
        }
        return null; // Sin errores
    }

    public static String validarEdicionPerfil(String nombre, String apellidos, String telefono) {
        if (estaVacio(nombre) || estaVacio(apellidos) || estaVacio(telefono)) {
            return "Nombre, apellidos y teléfono no pueden quedar vacíos.";
        }
        if (!esTelefonoValido(telefono)) {
            return "El teléfono debe contener entre 9 y 15 dígitos numéricos.";
        }
        return null;
    }
}
