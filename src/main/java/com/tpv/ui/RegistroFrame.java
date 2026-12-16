package com.tpv.ui;

import com.tpv.model.Usuario;
import com.tpv.service.AuthService;
import com.tpv.util.EstilosTPV;
import com.tpv.util.Validador;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistroFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private final JTextField txtNombre = EstilosTPV.crearCampoTexto();
    private final JTextField txtApellidos = EstilosTPV.crearCampoTexto();
    private final JTextField txtEmail = EstilosTPV.crearCampoTexto();
    private final JTextField txtTelefono = EstilosTPV.crearCampoTexto();
    private final JComboBox<String> cmbRol = new JComboBox<>(new String[]{"CAMARERO", "COCINERO"});
    private final JComboBox<String> cmbTurno = new JComboBox<>(new String[]{"Mañana", "Tarde", "Noche"});
    private final JComboBox<String> cmbZona = new JComboBox<>(new String[]{"Barra", "Sala", "Terraza", "Cocina"});
    private final JPasswordField txtPassword = EstilosTPV.crearCampoContrasena();
    private final JPasswordField txtConfirmar = EstilosTPV.crearCampoContrasena();
    private final JLabel lblEstado = new JLabel(" ", SwingConstants.CENTER);

    private JButton btnRegistrar;
    private JButton btnVolver;

    public RegistroFrame() {
        setTitle("TPV Hostelería - Registro de Empleado");
        setSize(520, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        EstilosTPV.aplicarIcono(this);

        construirInterfaz();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(EstilosTPV.FONDO_OSCURO);
        raiz.setBorder(new EmptyBorder(20, 28, 20, 28));

        JLabel lblTitulo = new JLabel("Alta de Nuevo Empleado", SwingConstants.CENTER);
        lblTitulo.setFont(EstilosTPV.FUENTE_TITULO);
        lblTitulo.setForeground(EstilosTPV.NARANJA_PRIMARIO);
        raiz.add(lblTitulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setBackground(EstilosTPV.PANEL_TARJETA);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        form.add(EstilosTPV.crearEtiqueta("Nombre *"));
        form.add(txtNombre);

        form.add(EstilosTPV.crearEtiqueta("Apellidos *"));
        form.add(txtApellidos);

        form.add(EstilosTPV.crearEtiqueta("Correo electrónico *"));
        form.add(txtEmail);

        form.add(EstilosTPV.crearEtiqueta("Teléfono (9-15 dígitos) *"));
        form.add(txtTelefono);

        form.add(EstilosTPV.crearEtiqueta("Puesto / Rol"));
        form.add(cmbRol);

        form.add(EstilosTPV.crearEtiqueta("Turno habitual"));
        form.add(cmbTurno);

        form.add(EstilosTPV.crearEtiqueta("Zona asignada"));
        form.add(cmbZona);

        form.add(EstilosTPV.crearEtiqueta("Contraseña (mín. 6) *"));
        form.add(txtPassword);

        form.add(EstilosTPV.crearEtiqueta("Repetir contraseña *"));
        form.add(txtConfirmar);

        raiz.add(form, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);

        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEstado.setForeground(EstilosTPV.ROJO_PELIGRO);
        pie.add(lblEstado, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(1, 2, 12, 0));
        botones.setOpaque(false);
        btnVolver = EstilosTPV.crearBoton("Volver al login", EstilosTPV.GRIS_NEUTRO);
        btnRegistrar = EstilosTPV.crearBoton("Crear cuenta", EstilosTPV.VERDE_EXITO);
        botones.add(btnVolver);
        botones.add(btnRegistrar);
        pie.add(botones, BorderLayout.SOUTH);

        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);

        btnVolver.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        btnRegistrar.addActionListener(e -> ejecutarRegistro());
    }

    private void ejecutarRegistro() {
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String email = txtEmail.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());

        String error = Validador.validarRegistro(nombre, apellidos, email, telefono, password, confirmar);
        if (error != null) {
            mostrarMensaje(error, true);
            return;
        }

        Usuario nuevo = new Usuario(
                null,
                nombre,
                apellidos,
                email,
                telefono,
                (String) cmbRol.getSelectedItem(),
                (String) cmbTurno.getSelectedItem(),
                (String) cmbZona.getSelectedItem()
        );

        btnRegistrar.setEnabled(false);
        btnVolver.setEnabled(false);
        mostrarMensaje("Creando cuenta en Firebase...", false);

        new Thread(() -> {
            try {
                Usuario registrado = authService.registrarConEmail(nuevo, password);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "¡Empleado registrado correctamente!",
                            "Registro completado",
                            JOptionPane.INFORMATION_MESSAGE);
                    new BienvenidaFrame(registrado).setVisible(true);
                    dispose();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnRegistrar.setEnabled(true);
                    btnVolver.setEnabled(true);
                    mostrarMensaje(ex.getMessage(), true);
                });
            }
        }).start();
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblEstado.setForeground(esError ? EstilosTPV.ROJO_PELIGRO : EstilosTPV.TEXTO_TENUE);
        lblEstado.setText("<html><div style='text-align:center;'>" + texto + "</div></html>");
    }
}
