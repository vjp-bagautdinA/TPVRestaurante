package com.tpv.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;

public class EstilosTPV {

    // Paleta de colores TPV Hostelería
    public static final Color FONDO_OSCURO = new Color(30, 30, 46);
    public static final Color PANEL_TARJETA = new Color(42, 42, 60);
    public static final Color NARANJA_PRIMARIO = new Color(230, 126, 34);
    public static final Color AZUL_SECUNDARIO = new Color(52, 152, 219);
    public static final Color VERDE_EXITO = new Color(46, 204, 113);
    public static final Color ROJO_PELIGRO = new Color(231, 76, 60);
    public static final Color GRIS_NEUTRO = new Color(90, 96, 115);
    public static final Color TEXTO_CLARO = new Color(245, 246, 250);
    public static final Color TEXTO_TENUE = new Color(180, 185, 200);
    public static final Color CAMPO_FONDO = new Color(56, 56, 78);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    public static void aplicarIcono(Window ventana) {
        ventana.setIconImage(obtenerIconoApp());
    }

    public static Image obtenerIconoApp() {
        URL url = EstilosTPV.class.getResource("/images/icono.png");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        // Icono generado por código si aún no existe /images/icono.png
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(NARANJA_PRIMARIO);
        g.fillRoundRect(4, 4, 56, 56, 16, 16);
        g.setColor(TEXTO_CLARO);
        g.setFont(new Font("Segoe UI", Font.BOLD, 22));
        FontMetrics fm = g.getFontMetrics();
        String texto = "TPV";
        g.drawString(texto, (64 - fm.stringWidth(texto)) / 2, 40);
        g.dispose();
        return img;
    }

    public static ImageIcon obtenerImagenBienvenida(int ancho, int alto) {
        URL url = EstilosTPV.class.getResource("/images/bienvenida.png");
        if (url != null) {
            Image img = new ImageIcon(url).getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        // Banner generado por código si aún no existe /images/bienvenida.png
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, NARANJA_PRIMARIO, ancho, alto, new Color(180, 75, 20));
        g.setPaint(gp);
        g.fillRoundRect(0, 0, ancho, alto, 18, 18);
        g.setColor(TEXTO_CLARO);
        g.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g.drawString("TPV HOSTELERÍA PRO", 24, alto / 2 - 4);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g.drawString("Gestión de sala, barra, cocina y personal", 24, alto / 2 + 22);
        g.dispose();
        return new ImageIcon(img);
    }

    public static JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(TEXTO_CLARO);
        btn.setFont(FUENTE_BOTON);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    public static JTextField crearCampoTexto() {
        JTextField field = new JTextField(20);
        estilizarCampo(field);
        return field;
    }

    public static JPasswordField crearCampoContrasena() {
        JPasswordField field = new JPasswordField(20);
        estilizarCampo(field);
        return field;
    }

    private static void estilizarCampo(JTextField field) {
        field.setBackground(CAMPO_FONDO);
        field.setForeground(TEXTO_CLARO);
        field.setCaretColor(TEXTO_CLARO);
        field.setFont(FUENTE_NORMAL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRIS_NEUTRO, 1),
                new EmptyBorder(7, 10, 7, 10)
        ));
    }

    public static JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(TEXTO_CLARO);
        lbl.setFont(FUENTE_NORMAL);
        return lbl;
    }
}
