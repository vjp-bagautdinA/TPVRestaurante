package com.tpv.ui;

import com.tpv.model.Usuario;
import com.tpv.util.EstilosTPV;
import com.tpv.util.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BienvenidaFrame extends JFrame {

    private final JLabel lblBienvenida = new JLabel();
    private final JLabel lblDetalles = new JLabel();

    public BienvenidaFrame(Usuario usuario) {
        if (!SessionManager.haySesionActiva()) {
            SessionManager.setUsuarioActual(usuario);
        }

        setTitle("TPV Hostelería - Panel Principal");
        setSize(680, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        EstilosTPV.aplicarIcono(this);

        construirInterfaz();
        refrescarDatosUsuario();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 18));
        raiz.setBackground(EstilosTPV.FONDO_OSCURO);
        raiz.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Banner de bienvenida
        JLabel lblBanner = new JLabel(EstilosTPV.obtenerImagenBienvenida(620, 125));
        lblBanner.setHorizontalAlignment(SwingConstants.CENTER);
        raiz.add(lblBanner, BorderLayout.NORTH);

        // Tarjeta central con saludo y datos del usuario
        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.setBackground(EstilosTPV.PANEL_TARJETA);
        centro.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel panelTexto = new JPanel(new GridLayout(2, 1, 0, 6));
        panelTexto.setOpaque(false);

        lblBienvenida.setFont(EstilosTPV.FUENTE_TITULO);
        lblBienvenida.setForeground(EstilosTPV.TEXTO_CLARO);

        lblDetalles.setFont(EstilosTPV.FUENTE_NORMAL);
        lblDetalles.setForeground(EstilosTPV.TEXTO_TENUE);

        panelTexto.add(lblBienvenida);
        panelTexto.add(lblDetalles);
        centro.add(panelTexto, BorderLayout.NORTH);

        // Botones según el rol real en sesión
        JPanel gridBotones = new JPanel(new GridLayout(0, 2, 14, 14));
        gridBotones.setOpaque(false);

        Usuario u = SessionManager.getUsuarioActual();
        String rol = u != null && u.getRol() != null ? u.getRol().toUpperCase() : "CAMARERO";

        // Botón operativo diferenciado por rol
        String textoArea;
        if ("COCINERO".equals(rol)) {
            textoArea = "Comandas de Cocina";
        } else if ("ADMIN".equals(rol)) {
            textoArea = "Resumen de Caja y Local";
        } else {
            textoArea = "Mesas y Comandas (TPV)";
        }

        JButton btnArea = EstilosTPV.crearBoton(textoArea, EstilosTPV.NARANJA_PRIMARIO);
        btnArea.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Módulo operativo '" + textoArea + "' listo para la Fase 2 del proyecto.\n"
                        + "Zona activa: " + SessionManager.getUsuarioActual().getZonaAsignada(),
                "Área de Trabajo (" + rol + ")",
                JOptionPane.INFORMATION_MESSAGE
        ));
        gridBotones.add(btnArea);

        JButton btnPerfil = EstilosTPV.crearBoton("Mi Perfil y Contraseña", EstilosTPV.AZUL_SECUNDARIO);
        btnPerfil.addActionListener(e -> {
            PerfilDialog dialog = new PerfilDialog(this, this::refrescarDatosUsuario);
            dialog.setVisible(true);
        });
        gridBotones.add(btnPerfil);

        // Botón exclusivo para administradores
        if (SessionManager.esAdmin()) {
            JButton btnAdmin = EstilosTPV.crearBoton("Gestión de Empleados (Admin)", EstilosTPV.VERDE_EXITO);
            btnAdmin.addActionListener(e -> new AdminFrame().setVisible(true));
            gridBotones.add(btnAdmin);
        }

        JButton btnCerrarSesion = EstilosTPV.crearBoton("Cerrar Sesión", EstilosTPV.ROJO_PELIGRO);
        btnCerrarSesion.addActionListener(e -> {
            SessionManager.cerrarSesion();
            new LoginFrame().setVisible(true);
            dispose();
        });
        gridBotones.add(btnCerrarSesion);

        centro.add(gridBotones, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    public void refrescarDatosUsuario() {
        Usuario u = SessionManager.getUsuarioActual();
        if (u != null) {
            lblBienvenida.setText("¡Bienvenido, " + u.getNombreCompleto() + "!");
            lblDetalles.setText("Rol: " + u.getRol()
                    + "   |   Turno: " + u.getTurno()
                    + "   |   Zona: " + u.getZonaAsignada()
                    + "   |   Email: " + u.getEmail());
        }
    }
}
