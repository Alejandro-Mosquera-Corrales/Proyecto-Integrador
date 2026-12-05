package com.uniajc.vista;

import com.uniajc.dao.AdministracionDAO;
import com.uniajc.dao.AdministracionDAO.Registro;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

final class AccionesAdministradorGUI {
    private AccionesAdministradorGUI() {}

    static boolean disponible(Usuario usuario) {
        return usuario != null && usuario.getRol() != null && usuario.getRol().puedeEliminar("");
    }

    static int idSeleccionado(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Selecciona una fila de la tabla.");
        return ((Number) tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), 0)).intValue();
    }

    static JComponent conEliminar(JComponent contenido, Usuario usuario, JTable tabla, Registro registro,
                                  Runnable refrescar, JButton... accionesAdicionales) {
        if (!disponible(usuario)) return contenido;
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        acciones.setOpaque(false);
        for (JButton accion : accionesAdicionales) acciones.add(accion);
        JButton eliminar = new JButton("Eliminar " + registro.nombre);
        EstiloGUI.prepararAlternativo(eliminar, "eliminar", new Color(255, 235, 231), new Color(135, 39, 35));
        eliminar.setEnabled(tabla.getSelectedRowCount() > 0);
        tabla.getSelectionModel().addListSelectionListener(e -> eliminar.setEnabled(tabla.getSelectedRowCount() > 0));
        eliminar.addActionListener(e -> eliminar(tabla, usuario, registro, refrescar));
        acciones.add(eliminar);

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(contenido, BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private static void eliminar(JTable tabla, Usuario usuario, Registro registro, Runnable refrescar) {
        try {
            int id = idSeleccionado(tabla);
            String efecto = switch (registro) {
                case VENTA -> "\nTambién se eliminarán su detalle y sus movimientos de Kardex. Se ajustará el stock.";
                case PAGO -> "\nEl importe volverá al saldo pendiente. Esta acción no devuelve dinero.";
                case MOVIMIENTO -> "\nSi el movimiento fue autorizado, se revertirá su efecto sobre el inventario.";
                default -> "";
            };
            Object[] opciones = {"Cancelar", "Eliminar"};
            int opcion = JOptionPane.showOptionDialog(tabla,
                    "¿Eliminar de forma permanente el registro de " + registro.nombre + " #" + id + "?" + efecto,
                    "Confirmar eliminación", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, opciones, opciones[0]);
            if (opcion != 1) return;
            boolean eliminado = new AdministracionDAO().eliminar(usuario.getIdUsuario(), registro, id);
            refrescar.run();
            JOptionPane.showMessageDialog(tabla, eliminado ? "Registro eliminado." : "El registro seleccionado ya no existe.");
        } catch (SQLException ex) {
            String mensaje = switch (String.valueOf(ex.getSQLState())) {
                case "23503" -> registro == Registro.VENTA
                        ? "La venta tiene pagos o entregas vinculados. Revisa esos registros antes de eliminarla."
                        : "Hay registros vinculados. Revisa esas relaciones antes de eliminar este registro.";
                case "23514" -> "La eliminación dejaría un saldo inválido en la base de datos.";
                case "40001", "40P01" -> "Otro usuario modificó datos relacionados. Vuelve a intentarlo.";
                default -> MensajesUsuario.error(ex);
            };
            JOptionPane.showMessageDialog(tabla, mensaje, "No se pudo eliminar", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            JOptionPane.showMessageDialog(tabla, ex.getMessage(), "No se pudo eliminar", JOptionPane.WARNING_MESSAGE);
        }
    }
}
