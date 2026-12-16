package com.tpv.ui;

import com.tpv.model.Usuario;
import com.tpv.service.UsuarioService;
import com.tpv.util.EstilosTPV;
import com.tpv.util.SessionManager;
import com.tpv.util.Validador;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PerfilDialog extends JDialog {

    private final UsuarioService usuarioService = new UsuarioService();
    private final Runnable onPerfilActualizado;

    private final JTextField txtNombre = EstilosTPV.crearCampoTexto();
    private final JTextField txtApellidos = EstilosTPV.crearCampoTexto();
    private final JTextField txtTelefono = EstilosTPV.crearCampoTexto();
    private final JComboBox<String> cmbTurno = new JComboBox<>(new String[]{"Mañana", "Tarde", "Noche"});
    private final JComboBox<String> cmbZona = new JComboBox<>(new String[]{"Barra", "Sala", "Terraza", "Cocina", "Dirección"});
    private final JPasswordField txtNuevaPass = EstilosTPV.crearCampoContrasena();
    private final JPasswordField txtConfirmarPass = EstilosTPV.crearCampoContrasena();

    private JButton btnGuardarDatos;
    private JButton btnCambiarPass;

    public PerfilDialog(JFrame padre, Runnable onPerfilActualizado) {
        super(padre, "Mi Perfil", true);
        this.onPerfilActualizado = onPerfilActualizado;

        setSize(480, 560);
        setLocationRelativeTo(padre);
        setResizable(false);
        EstilosTPV.aplicarIcono(this);

        construirInterfaz();
        cargarDatosActuales();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 15));
        raiz.setBackground(EstilosTPV.FONDO_OSCURO);
        raiz.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Sección 1: Datos de perfil
        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 10, 10));
        panelDatos.setBackground(EstilosTPV.PANEL_TARJETA);
        panelDatos.setBorder(new EmptyBorder(16, 16, 16, 16));

        panelDatos.add(EstilosTPV.crearEtiqueta("Nombre"));
        panelDatos.add(txtNombre);

        panelDatos.add(EstilosTPV.crearEtiqueta("Apellidos"));
        panelDatos.add(txtApellidos);

        panelDatos.add(EstilosTPV.crearEtiqueta("Teléfono"));
        panelDatos.add(txtTelefono);

        panelDatos.add(EstilosTPV.crearEtiqueta("Turno"));
        panelDatos.add(cmbTurno);

        panelDatos.add(EstilosTPV.crearEtiqueta("Zona asignada"));
        panelDatos.add(cmbZona);

        btnGuardarDatos = EstilosTPV.crearBoton("Guardar datos", EstilosTPV.VERDE_EXITO);
        JPanel contenedorDatos = new JPanel(new BorderLayout(0, 10));
        contenedorDatos.setOpaque(false);
        contenedorDatos.add(panelDatos, BorderLayout.CENTER);
        contenedorDatos.add(btnGuardarDatos, BorderLayout.SOUTH);

        // Sección 2: Cambio de contraseña
        JPanel panelPass = new JPanel(new GridLayout(0, 2, 10, 10));
        panelPass.setBackground(EstilosTPV.PANEL_TARJETA);
        panelPass.setBorder(new EmptyBorder(16, 16, 16, 16));

        panelPass.add(EstilosTPV.crearEtiqueta("Nueva contraseña"));
        panelPass.add(txtNuevaPass);

        panelPass.add(EstilosTPV.crearEtiqueta("Repetir contraseña"));
        panelPass.add(txtConfirmarPass);

        btnCambiarPass = EstilosTPV.crearBoton("Actualizar contraseña", EstilosTPV.NARANJA_PRIMARIO);
        JPanel contenedorPass = new JPanel(new BorderLayout(0, 10));
        contenedorPass.setOpaque(false);
        contenedorPass.add(panelPass, BorderLayout.CENTER);
        contenedorPass.add(btnCambiarPass, BorderLayout.SOUTH);

        raiz.add(contenedorDatos, BorderLayout.NORTH);
        raiz.add(contenedorPass, BorderLayout.CENTER);

        JButton btnCerrar = EstilosTPV.crearBoton("Cerrar", EstilosTPV.GRIS_NEUTRO);
        btnCerrar.addActionListener(e -> dispose());
        raiz.add(btnCerrar, BorderLayout.SOUTH);

        setContentPane(raiz);

        btnGuardarDatos.addActionListener(e -> guardarDatosPerfil());
        btnCambiarPass.addActionListener(e -> actualizarContrasena());
    }

    private void cargarDatosActuales() {
        Usuario u = SessionManager.getUsuarioActual();
        if (u != null) {
            txtNombre.setText(u.getNombre());
            txtApellidos.setText(u.getApellidos());
            txtTelefono.setText(u.getTelefono());
            cmbTurno.setSelectedItem(u.getTurno());
            cmbZona.setSelectedItem(u.getZonaAsignada());
        }
    }

    private void guardarDatosPerfil() {
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();

        String error = Validador.validarEdicionPerfil(nombre, apellidos, telefono);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario actual = SessionManager.getUsuarioActual();
        Usuario actualizado = new Usuario(
                actual.getUid(),
                nombre,
                apellidos,
                actual.getEmail(),
                telefono,
                actual.getRol(), // El rol nunca puede cambiarse desde Mi Perfil
                (String) cmbTurno.getSelectedItem(),
                (String) cmbZona.getSelectedItem()
        );

        btnGuardarDatos.setEnabled(false);

        new Thread(() -> {
            try {
                usuarioService.actualizarPerfil(actualizado);
                SessionManager.setUsuarioActual(actualizado);
                SwingUtilities.invokeLater(() -> {
                    btnGuardarDatos.setEnabled(true);
                    if (onPerfilActualizado != null) {
                        onPerfilActualizado.run();
                    }
                    JOptionPane.showMessageDialog(this,
                            "Perfil actualizado correctamente.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnGuardarDatos.setEnabled(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void actualizarContrasena() {
        String pass = new String(txtNuevaPass.getPassword());
        String confirmar = new String(txtConfirmarPass.getPassword());

        if (!Validador.esContrasenaValida(pass)) {
            JOptionPane.showMessageDialog(this,
                    "La nueva contraseña debe tener al menos 6 caracteres.",
                    "Contraseña débil",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirmar)) {
            JOptionPane.showMessageDialog(this,
                    "Las contraseñas no coinciden.",
                    "Error de validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnCambiarPass.setEnabled(false);
        String uid = SessionManager.getUsuarioActual().getUid();

        new Thread(() -> {
            try {
                usuarioService.cambiarContrasena(uid, pass);
                SwingUtilities.invokeLater(() -> {
                    btnCambiarPass.setEnabled(true);
                    txtNuevaPass.setText("");
                    txtConfirmarPass.setText("");
                    JOptionPane.showMessageDialog(this,
                            "Contraseña actualizada correctamente.",
                            "Seguridad",
                            JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnCambiarPass.setEnabled(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
}
