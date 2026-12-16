package com.tpv.ui;

import com.tpv.model.Usuario;
import com.tpv.service.AuthService;
import com.tpv.util.EstilosTPV;
import com.tpv.util.Validador;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField txtEmail = EstilosTPV.crearCampoTexto();
    private final JPasswordField txtPassword = EstilosTPV.crearCampoContrasena();
    private final JLabel lblEstado = new JLabel(" ", SwingConstants.CENTER);
    private JButton btnLogin;
    private JButton btnGoogle;
    private JButton btnRegistro;

    public LoginFrame() {
        setTitle("TPV Hostelería - Iniciar Sesión");
        setSize(450, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        EstilosTPV.aplicarIcono(this);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                authService.detenerServidorGoogle();
            }
        });

        construirInterfaz();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 15));
        raiz.setBackground(EstilosTPV.FONDO_OSCURO);
        raiz.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Cabecera
        JPanel cabecera = new JPanel(new BorderLayout(0, 6));
        cabecera.setOpaque(false);
        JLabel lblTitulo = new JLabel("TPV HOSTELERÍA", SwingConstants.CENTER);
        lblTitulo.setFont(EstilosTPV.FUENTE_TITULO);
        lblTitulo.setForeground(EstilosTPV.NARANJA_PRIMARIO);

        JLabel lblSub = new JLabel("Acceso de personal y gerencia", SwingConstants.CENTER);
        lblSub.setFont(EstilosTPV.FUENTE_NORMAL);
        lblSub.setForeground(EstilosTPV.TEXTO_TENUE);

        cabecera.add(lblTitulo, BorderLayout.NORTH);
        cabecera.add(lblSub, BorderLayout.SOUTH);

        // Tarjeta de formulario
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(EstilosTPV.PANEL_TARJETA);
        tarjeta.setBorder(new EmptyBorder(22, 22, 22, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        tarjeta.add(EstilosTPV.crearEtiqueta("Correo electrónico"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(txtEmail, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        tarjeta.add(EstilosTPV.crearEtiqueta("Contraseña"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 18, 0);
        tarjeta.add(txtPassword, gbc);

        btnLogin = EstilosTPV.crearBoton("Iniciar sesión", EstilosTPV.NARANJA_PRIMARIO);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        tarjeta.add(btnLogin, gbc);

        btnGoogle = EstilosTPV.crearBoton("Continuar con Google", EstilosTPV.AZUL_SECUNDARIO);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(btnGoogle, gbc);

        btnRegistro = EstilosTPV.crearBoton("Registrar nuevo empleado", EstilosTPV.GRIS_NEUTRO);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 8, 0);
        tarjeta.add(btnRegistro, gbc);

        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEstado.setForeground(EstilosTPV.ROJO_PELIGRO);
        gbc.gridy = 7;
        gbc.insets = new Insets(6, 0, 0, 0);
        tarjeta.add(lblEstado, gbc);

        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(tarjeta, BorderLayout.CENTER);
        setContentPane(raiz);

        // Eventos
        btnLogin.addActionListener(e -> ejecutarLoginEmail());
        txtPassword.addActionListener(e -> ejecutarLoginEmail());
        btnGoogle.addActionListener(e -> ejecutarLoginGoogle());
        btnRegistro.addActionListener(e -> {
            authService.detenerServidorGoogle();
            new RegistroFrame().setVisible(true);
            dispose();
        });
    }

    private void ejecutarLoginEmail() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (Validador.estaVacio(email) || Validador.estaVacio(password)) {
            mostrarMensaje("Introduce correo y contraseña.", true);
            return;
        }
        if (!Validador.esEmailValido(email)) {
            mostrarMensaje("El formato del correo electrónico no es válido.", true);
            return;
        }

        bloquearControles(true, "Verificando credenciales...");

        new Thread(() -> {
            try {
                Usuario usuario = authService.loginConEmail(email, password);
                SwingUtilities.invokeLater(() -> abrirBienvenida(usuario));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    bloquearControles(false, null);
                    mostrarMensaje(ex.getMessage(), true);
                });
            }
        }).start();
    }

    private void ejecutarLoginGoogle() {
        bloquearControles(true, "Completa el acceso en el navegador...");
        authService.iniciarLoginGoogle(
                usuario -> SwingUtilities.invokeLater(() -> abrirBienvenida(usuario)),
                error -> SwingUtilities.invokeLater(() -> {
                    bloquearControles(false, null);
                    mostrarMensaje(error, true);
                })
        );
    }

    private void abrirBienvenida(Usuario usuario) {
        authService.detenerServidorGoogle();
        new BienvenidaFrame(usuario).setVisible(true);
        dispose();
    }

    private void bloquearControles(boolean cargando, String mensaje) {
        btnLogin.setEnabled(!cargando);
        btnGoogle.setEnabled(!cargando);
        btnRegistro.setEnabled(!cargando);
        if (mensaje != null) {
            mostrarMensaje(mensaje, false);
        }
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblEstado.setForeground(esError ? EstilosTPV.ROJO_PELIGRO : EstilosTPV.TEXTO_TENUE);
        lblEstado.setText("<html><div style='text-align:center;'>" + texto + "</div></html>");
    }
}
