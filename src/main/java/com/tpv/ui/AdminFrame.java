package com.tpv.ui;

import com.tpv.model.Usuario;
import com.tpv.service.UsuarioService;
import com.tpv.util.EstilosTPV;
import com.tpv.util.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminFrame extends JFrame {

    private final UsuarioService usuarioService = new UsuarioService();
    private final DefaultTableModel modeloTabla;
    private final JTable tablaUsuarios;
    private final JLabel lblInfo = new JLabel("Cargando empleados...");
    private List<Usuario> listaUsuarios = new ArrayList<>();

    public AdminFrame() {
        // Control de permisos real (no solo visual)
        if (!SessionManager.esAdmin()) {
            JOptionPane.showMessageDialog(null,
                    "Acceso denegado: esta vista es exclusiva para administradores.",
                    "Permisos insuficientes",
                    JOptionPane.ERROR_MESSAGE);
            dispose();
            modeloTabla = null;
            tablaUsuarios = null;
            return;
        }

        setTitle("TPV Hostelería - Administración de Empleados");
        setSize(820, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        EstilosTPV.aplicarIcono(this);

        String[] columnas = {"Nombre", "Apellidos", "Email", "Teléfono", "Rol", "Turno", "Zona"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setRowHeight(28);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.setFont(EstilosTPV.FUENTE_NORMAL);
        tablaUsuarios.getTableHeader().setFont(EstilosTPV.FUENTE_SUBTITULO);

        construirInterfaz();
        cargarUsuarios();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(EstilosTPV.FONDO_OSCURO);
        raiz.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Usuarios y Roles (ADMIN)");
        lblTitulo.setFont(EstilosTPV.FUENTE_TITULO);
        lblTitulo.setForeground(EstilosTPV.NARANJA_PRIMARIO);

        lblInfo.setForeground(EstilosTPV.TEXTO_TENUE);
        lblInfo.setFont(EstilosTPV.FUENTE_NORMAL);

        cabecera.add(lblTitulo, BorderLayout.NORTH);
        cabecera.add(lblInfo, BorderLayout.SOUTH);
        raiz.add(cabecera, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        raiz.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        acciones.setOpaque(false);

        JButton btnRefrescar = EstilosTPV.crearBoton("Actualizar lista", EstilosTPV.AZUL_SECUNDARIO);
        JButton btnEliminar = EstilosTPV.crearBoton("Eliminar usuario seleccionado", EstilosTPV.ROJO_PELIGRO);
        JButton btnCerrar = EstilosTPV.crearBoton("Cerrar", EstilosTPV.GRIS_NEUTRO);

        btnRefrescar.addActionListener(e -> cargarUsuarios());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnCerrar.addActionListener(e -> dispose());

        acciones.add(btnRefrescar);
        acciones.add(btnEliminar);
        acciones.add(btnCerrar);
        raiz.add(acciones, BorderLayout.SOUTH);

        setContentPane(raiz);
    }

    private void cargarUsuarios() {
        lblInfo.setText("Consultando base de datos Firestore...");
        new Thread(() -> {
            try {
                List<Usuario> resultado = usuarioService.listarTodosLosUsuarios();
                SwingUtilities.invokeLater(() -> {
                    listaUsuarios = resultado;
                    modeloTabla.setRowCount(0);
                    for (Usuario u : listaUsuarios) {
                        modeloTabla.addRow(new Object[]{
                                u.getNombre(),
                                u.getApellidos(),
                                u.getEmail(),
                                u.getTelefono(),
                                u.getRol(),
                                u.getTurno(),
                                u.getZonaAsignada()
                        });
                    }
                    lblInfo.setText("Total de empleados registrados: " + listaUsuarios.size());
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblInfo.setText("Error al cargar los datos.");
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void eliminarSeleccionado() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona primero un empleado de la tabla.",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario objetivo = listaUsuarios.get(fila);
        String uidAdminActual = SessionManager.getUsuarioActual().getUid();

        // Bloqueo de autoborrado del administrador
        if (objetivo.getUid().equals(uidAdminActual)) {
            JOptionPane.showMessageDialog(this,
                    "No puedes eliminar tu propia cuenta de administrador mientras tienes la sesión activa.",
                    "Autoborrado bloqueado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirmación previa obligatoria
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas eliminar permanentemente a:\n"
                        + objetivo.getNombreCompleto() + " (" + objetivo.getEmail() + ")?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        lblInfo.setText("Eliminando usuario...");
        new Thread(() -> {
            try {
                usuarioService.eliminarUsuario(objetivo.getUid(), uidAdminActual);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Usuario eliminado correctamente de Firestore y Authentication.",
                            "Eliminado",
                            JOptionPane.INFORMATION_MESSAGE);
                    cargarUsuarios();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    cargarUsuarios();
                });
            }
        }).start();
    }
}
