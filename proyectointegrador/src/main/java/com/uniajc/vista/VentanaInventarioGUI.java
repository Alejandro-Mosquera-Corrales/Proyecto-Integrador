// Autor: Jahel Gutiérrez | Commit 6: Ventana Swing de Kardex, Solicitudes de Movimiento y Autorizacion (RF-07 a RF-17, RN-01 a RN-05)
package com.uniajc.vista;

import com.uniajc.dao.AdministracionDAO.Registro;

import com.uniajc.controlador.ControladorInventario;
import com.uniajc.controlador.ControladorProveedor;
import com.uniajc.modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VentanaInventarioGUI extends JFrame {

    private final Usuario usuario;
    private final ControladorInventario ctrlInventario;
    private final ControladorProveedor ctrlProveedor;

    private JTable tablaKardex;
    private DefaultTableModel modeloKardex;
    private JTable tablaAlertas;
    private DefaultTableModel modeloAlertas;

    private JComboBox<Producto> cmbProducto;
    private JComboBox<TipoMovimiento> cmbTipoMovimiento;
    private JComboBox<Proveedor> cmbProveedor;
    private JTextField txtCantidad;
    private JTextField txtMotivo;

    private JTextField txtObsAutorizacion;
    private JButton btnSolicitar;
    private JButton btnAprobar;
    private JButton btnRechazar;
    private JCheckBox chkSoloPendientes;
    private JLabel lblSeleccion;

    private int idMovimientoSeleccionado = 0;

    public VentanaInventarioGUI(Usuario usuario, ControladorInventario ctrlInventario, ControladorProveedor ctrlProveedor) {
        this.usuario = usuario;
        this.ctrlInventario = ctrlInventario;
        this.ctrlProveedor = ctrlProveedor;
        initComponents();
        aplicarPermisos();
        recargarTodo();
    }

    private void aplicarPermisos() {
        String r = usuario.getRol() != null && usuario.getRol().getNombreRol() != null
                ? usuario.getRol().getNombreRol().toUpperCase() : "";
        boolean puedeSolicitar = r.contains("ADMIN") || r.contains("INVENTARIO");
        boolean puedeAutorizar = r.contains("ADMIN") || r.contains("AUTORIZADOR");

        btnSolicitar.setEnabled(puedeSolicitar);
        btnAprobar.setEnabled(puedeAutorizar);
        btnRechazar.setEnabled(puedeAutorizar);
    }

    private void recargarTodo() {
        cargarCombos();
        cargarMovimientos();
        cargarAlertasStockBajo();
    }

    private void cargarCombos() {
        try {
            cmbProducto.removeAllItems();
            for (Producto p : ctrlInventario.listarProductos()) {
                cmbProducto.addItem(p);
            }
            cmbProveedor.removeAllItems();
            cmbProveedor.addItem(null); // Opcional para movimientos internos
            for (Proveedor prov : ctrlProveedor.listarProveedores()) {
                cmbProveedor.addItem(prov);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar listas: " + MensajesUsuario.error(ex), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarMovimientos() {
        try {
            List<MovimientoInventario> lista = chkSoloPendientes.isSelected()
                    ? ctrlInventario.listarPendientesKardex()
                    : ctrlInventario.listarHistorialKardex(0);
            modeloKardex.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (MovimientoInventario m : lista) {
                modeloKardex.addRow(new Object[]{
                    m.getIdMovimiento(),
                    m.getFechaMovimiento() != null ? m.getFechaMovimiento().format(fmt) : "",
                    m.getProductoAfectado() != null ? m.getProductoAfectado().getNombreProducto() : "",
                    m.getTipo() != null ? m.getTipo().getDescripcion() : "",
                    m.getTipo() != null && m.getTipo().esEntrada() ? "ENTRADA (+)" : "SALIDA (-)",
                    m.getCantidad(),
                    m.getStockAnterior() != null ? m.getStockAnterior() : "-",
                    m.getStockNuevo() != null ? m.getStockNuevo() : "-",
                    m.getEstadoMovimiento(),
                    m.getMotivo(),
                    MensajesUsuario.observacionKardex(m.getObservacionAutorizacion())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar Kardex: " + MensajesUsuario.error(ex), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarAlertasStockBajo() {
        try {
            List<Producto> alertas = ctrlInventario.listarProductosAlertaStockBajo();
            modeloAlertas.setRowCount(0);
            for (Producto p : alertas) {
                modeloAlertas.addRow(new Object[]{
                    p.getIdProducto(),
                    p.getNombreProducto(),
                    p.getCategoria(),
                    p.getStockActual(),
                    p.getStockMinimo(),
                    p.getEstado()
                });
            }
        } catch (Exception ignored) {
        }
    }

    private void registrarSolicitud() {
        try {
            Producto prod = (Producto) cmbProducto.getSelectedItem();
            TipoMovimiento tipo = (TipoMovimiento) cmbTipoMovimiento.getSelectedItem();
            Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            String motivo = txtMotivo.getText().trim();

            boolean ok = ctrlInventario.solicitarMovimientoKardex(prod, tipo, cantidad, motivo, prov, usuario);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Solicitud de movimiento registrada en estado PENDIENTE.\n"
                        + "El stock se actualizará cuando el Autorizador de Kardex o Administrador la apruebe.");
                txtCantidad.setText("");
                txtMotivo.setText("");
                recargarTodo();
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero positivo.", "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "No se pudo solicitar el movimiento", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void decidirSeleccionado(boolean aprobar) {
        if (idMovimientoSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un movimiento PENDIENTE en la tabla del Kardex.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String obs = txtObsAutorizacion.getText().trim();
            boolean ok = ctrlInventario.decidirMovimientoKardex(idMovimientoSeleccionado, usuario, aprobar, obs);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        aprobar
                        ? "Movimiento #" + idMovimientoSeleccionado + " AUTORIZADO. Existencias actualizadas."
                        : "Movimiento #" + idMovimientoSeleccionado + " RECHAZADO. El stock no sufrió cambios.");
                txtObsAutorizacion.setText("");
                idMovimientoSeleccionado = 0;
                recargarTodo();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "Error al decidir movimiento", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        setTitle("Mobilia Haus - Gestión de Inventario y Kardex");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel panelFondo = EstiloGUI.fondo(false);
        panelFondo.add(EstiloGUI.encabezado(usuario, false), BorderLayout.NORTH);

        // Centro
        JPanel panelCentro = new JPanel(new BorderLayout(14, 10));
        panelCentro.setOpaque(false);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(6, 18, 14, 18));

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setOpaque(false);
        JPanel lblTitulo = EstiloGUI.titulo("Inventario y Kardex", 27, null);

        chkSoloPendientes = new JCheckBox("Mostrar solo movimientos PENDIENTES por autorizar");
        chkSoloPendientes.setOpaque(false);
        chkSoloPendientes.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chkSoloPendientes.setForeground(EstiloGUI.CAFE_OSCURO);
        chkSoloPendientes.addActionListener(e -> cargarMovimientos());

        panelTop.add(lblTitulo, BorderLayout.WEST);
        JPanel filtro = new JPanel(new BorderLayout());
        EstiloGUI.tarjeta(filtro, null, null);
        filtro.add(chkSoloPendientes);
        panelTop.add(filtro, BorderLayout.EAST);
        panelCentro.add(panelTop, BorderLayout.NORTH);

        // Pestañas a la izquierda: Historial Kardex y Alertas de Stock Bajo
        JTabbedPane tabs = new JTabbedPane();
        EstiloGUI.prepararPestanas(tabs);

        String[] colsKardex = {"ID Mov", "Fecha", "Producto", "Evento Kardex", "Flujo", "Cantidad", "Stock Ant.", "Stock Nuevo", "Estado", "Motivo / Soporte", "Obs. Autorización"};
        modeloKardex = new DefaultTableModel(colsKardex, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaKardex = new JTable(modeloKardex);
        EstiloGUI.configurarTabla(tablaKardex);
        tablaKardex.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaKardex.getSelectedRow() >= 0) {
                int mf = tablaKardex.convertRowIndexToModel(tablaKardex.getSelectedRow());
                idMovimientoSeleccionado = (int) modeloKardex.getValueAt(mf, 0);
                Object est = modeloKardex.getValueAt(mf, 8);
                lblSeleccion.setText("Movimiento seleccionado: #" + idMovimientoSeleccionado + " | Estado: " + est);
            }
        });
        EstiloGUI.anchos(tablaKardex, 32, 124, 116, 95, 64, 44, 50, 52, 94, 112, 120);
        tabs.addTab("Movimientos de Kardex", EstiloGUI.icono("inventario", EstiloGUI.VERDE, 17), AccionesAdministradorGUI.conEliminar(EstiloGUI.marcoTabla(tablaKardex),
                usuario, tablaKardex, Registro.MOVIMIENTO, this::recargarTodo));

        String[] colsAlertas = {"ID Prod", "Producto", "Categoría", "Stock Actual", "Stock Mínimo", "Estado"};
        modeloAlertas = new DefaultTableModel(colsAlertas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaAlertas = new JTable(modeloAlertas);
        EstiloGUI.configurarTabla(tablaAlertas);
        tabs.addTab("Alertas de Stock Bajo", EstiloGUI.icono("lista", EstiloGUI.VERDE, 17), AccionesAdministradorGUI.conEliminar(EstiloGUI.marcoTabla(tablaAlertas),
                usuario, tablaAlertas, Registro.PRODUCTO, this::recargarTodo));

        // Panel Derecho con Solicitud + Autorización
        JPanel panelDerecho = new JPanel();
        EstiloGUI.tarjeta(panelDerecho, "Operaciones de Kardex", "caja");
        panelDerecho.setPreferredSize(new Dimension(345, 575));
        panelDerecho.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        int y = 0;

        cmbProducto = new JComboBox<>();
        cmbTipoMovimiento = new JComboBox<>(new TipoMovimiento[]{
            TipoMovimiento.COMPRA_RECIBIDA,
            TipoMovimiento.DEVOLUCION_CLIENTE,
            TipoMovimiento.AJUSTE_POSITIVO_FISICO,
            TipoMovimiento.MERCANCIA_DANADA,
            TipoMovimiento.AJUSTE_NEGATIVO_FISICO,
            TipoMovimiento.DEVOLUCION_PROVEEDOR
        });
        cmbProveedor = new JComboBox<>();
        txtCantidad = new JTextField();
        txtMotivo = new JTextField();

        y = agregarCampo(panelDerecho, gbc, y, "1. Producto Afectado *", cmbProducto);
        y = agregarCampo(panelDerecho, gbc, y, "2. Tipo de Movimiento *", cmbTipoMovimiento);
        y = agregarCampo(panelDerecho, gbc, y, "3. Proveedor (Compras/Dev. Prov)", cmbProveedor);
        y = agregarCampo(panelDerecho, gbc, y, "4. Cantidad (Unidades > 0) *", txtCantidad);
        y = agregarCampo(panelDerecho, gbc, y, "5. Motivo / Factura / Acta *", txtMotivo);

        btnSolicitar = new JButton("Solicitar Movimiento (PENDIENTE)");
        EstiloGUI.prepararBoton(btnSolicitar, true);
        btnSolicitar.addActionListener(e -> registrarSolicitud());
        gbc.gridy = y++;
        gbc.insets = new Insets(10, 8, 12, 8);
        panelDerecho.add(btnSolicitar, gbc);

        JSeparator sep = new JSeparator();
        gbc.gridy = y++;
        gbc.insets = new Insets(4, 8, 8, 8);
        panelDerecho.add(sep, gbc);

        JLabel lblAut = new JLabel("Autorización de Kardex", EstiloGUI.icono("aprobar", EstiloGUI.VERDE, 19), SwingConstants.LEADING);
        lblAut.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAut.setForeground(EstiloGUI.CAFE_OSCURO);
        gbc.gridy = y++;
        panelDerecho.add(lblAut, gbc);

        txtObsAutorizacion = new JTextField();
        y = agregarCampo(panelDerecho, gbc, y, "Observación / Motivo de Rechazo:", txtObsAutorizacion);

        JPanel panelBtnsAut = new JPanel(new GridLayout(1, 2, 8, 0));
        panelBtnsAut.setOpaque(false);
        btnAprobar = new JButton("Aprobar");
        btnRechazar = new JButton("Rechazar");
        EstiloGUI.prepararBoton(btnAprobar, true);
        EstiloGUI.prepararAlternativo(btnRechazar, "rechazar", new Color(249, 211, 207), new Color(118, 46, 42));
        btnAprobar.addActionListener(e -> decidirSeleccionado(true));
        btnRechazar.addActionListener(e -> decidirSeleccionado(false));
        panelBtnsAut.add(btnAprobar);
        panelBtnsAut.add(btnRechazar);

        gbc.gridy = y++;
        panelDerecho.add(panelBtnsAut, gbc);

        JButton btnRefrescar = new JButton("Refrescar Kardex y Alertas");
        EstiloGUI.prepararAlternativo(btnRefrescar, "refrescar", EstiloGUI.MENTA, EstiloGUI.PETROLEO);
        btnRefrescar.addActionListener(e -> recargarTodo());
        gbc.gridy = y++;
        gbc.insets = new Insets(10, 8, 4, 8);
        panelDerecho.add(btnRefrescar, gbc);

        lblSeleccion = new JLabel("Seleccione una fila del Kardex para autorizar o rechazar solicitudes pendientes.");
        lblSeleccion.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        panelCentro.add(tabs, BorderLayout.CENTER);
        panelCentro.add(EstiloGUI.desplazarFormulario(panelDerecho), BorderLayout.EAST);
        panelCentro.add(lblSeleccion, BorderLayout.SOUTH);

        panelFondo.add(panelCentro, BorderLayout.CENTER);
        EstiloGUI.estilizarCampos(panelCentro);
        setContentPane(panelFondo);
        EstiloGUI.dimensionar(this, 1500, 850, true);
    }

    private int agregarCampo(JPanel panel, GridBagConstraints gbc, int y, String etiqueta, JComponent comp) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setLabelFor(comp);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.insets = new Insets(3, 8, 2, 8);
        gbc.gridy = y++;
        panel.add(lbl, gbc);
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridy = y++;
        panel.add(comp, gbc);
        return y;
    }
}
