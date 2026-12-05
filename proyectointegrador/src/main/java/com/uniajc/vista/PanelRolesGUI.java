package com.uniajc.vista;

import com.uniajc.controlador.ControladorAuth;
import com.uniajc.dao.AdministracionDAO;
import com.uniajc.dao.AdministracionDAO.Registro;
import com.uniajc.modelo.Rol;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

final class PanelRolesGUI extends JPanel {
    private final Usuario usuario;
    private final ControladorAuth auth;
    private final Runnable actualizarUsuarios;
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Rol", "Descripción"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField nombre = new JTextField(18);
    private final JTextField descripcion = new JTextField(30);

    PanelRolesGUI(Usuario usuario, ControladorAuth auth, Runnable actualizarUsuarios) {
        super(new BorderLayout(12, 10));
        this.usuario = usuario;
        this.auth = auth;
        this.actualizarUsuarios = actualizarUsuarios;
        setBackground(EstiloGUI.FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 14, 18));
        EstiloGUI.configurarTabla(tabla);
        add(AccionesAdministradorGUI.conEliminar(EstiloGUI.marcoTabla(tabla), usuario, tabla,
                Registro.ROL, this::refrescar), BorderLayout.CENTER);

        JLabel etiquetaNombre = new JLabel("Nombre del rol");
        etiquetaNombre.setLabelFor(nombre);
        JLabel etiquetaDescripcion = new JLabel("Descripción");
        etiquetaDescripcion.setLabelFor(descripcion);
        JButton nuevo = new JButton("Nuevo");
        JButton guardar = new JButton("Guardar rol");
        EstiloGUI.prepararBoton(nuevo, false);
        EstiloGUI.prepararBoton(guardar, true);
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formulario.setOpaque(false);
        formulario.add(etiquetaNombre);
        formulario.add(nombre);
        formulario.add(etiquetaDescripcion);
        formulario.add(descripcion);
        formulario.add(nuevo);
        formulario.add(guardar);
        add(formulario, BorderLayout.NORTH);
        nuevo.addActionListener(e -> {
            tabla.clearSelection();
            nombre.setText("");
            descripcion.setText("");
            nombre.requestFocusInWindow();
        });
        guardar.addActionListener(e -> guardar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                nombre.setText("");
                nombre.setEditable(true);
                descripcion.setText("");
                return;
            }
            int seleccion = tabla.convertRowIndexToModel(fila);
            nombre.setText((String) modelo.getValueAt(seleccion, 1));
            nombre.setEditable(!AdministracionDAO.esRolDelSistema(AccionesAdministradorGUI.idSeleccionado(tabla)));
            descripcion.setText((String) modelo.getValueAt(seleccion, 2));
        });
        cargar();
    }

    private void guardar() {
        String texto = nombre.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un nombre para el rol.");
            return;
        }
        try {
            int id = tabla.getSelectedRow() < 0 ? 0 : AccionesAdministradorGUI.idSeleccionado(tabla);
            boolean guardado = new AdministracionDAO().guardarRol(usuario.getIdUsuario(), id, texto, descripcion.getText().trim());
            refrescar();
            JOptionPane.showMessageDialog(this, guardado ? "Rol guardado." : "El rol seleccionado ya no existe.");
        } catch (SQLException ex) {
            String mensaje = "23505".equals(ex.getSQLState())
                    ? "Ya existe un rol con ese nombre." : MensajesUsuario.error(ex);
            JOptionPane.showMessageDialog(this, mensaje, "No se pudo guardar el rol", JOptionPane.ERROR_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo guardar el rol", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescar() {
        cargar();
        nombre.setText("");
        nombre.setEditable(true);
        descripcion.setText("");
        actualizarUsuarios.run();
    }

    private void cargar() {
        try {
            var roles = auth.listarRoles();
            tabla.clearSelection();
            modelo.setRowCount(0);
            for (Rol rol : roles) {
                modelo.addRow(new Object[]{rol.getIdRol(), rol.getNombreRol(), rol.getDescripcion()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "No se pudieron cargar los roles", JOptionPane.ERROR_MESSAGE);
        }
    }
}
