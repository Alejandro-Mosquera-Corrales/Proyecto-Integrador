// Autor: Jahel Gutiérrez | Commit 6: Ventana Swing de Reportes Ejecutivos y Auditoria usando Controladores MVC
package com.uniajc.vista;

import com.uniajc.dao.AdministracionDAO.Registro;

import com.uniajc.controlador.ControladorCliente;
import com.uniajc.controlador.ControladorEntrega;
import com.uniajc.controlador.ControladorInventario;
import com.uniajc.controlador.ControladorVenta;
import com.uniajc.modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

public class VentanaReportesGUI extends JFrame {

    private final Usuario usuario;
    private final ControladorVenta ctrlVenta;
    private final ControladorInventario ctrlInventario;
    private final ControladorCliente ctrlCliente;
    private final ControladorEntrega ctrlEntrega;

    private JLabel lblTotalVentas;
    private JLabel lblSaldoPorCobrar;
    private JLabel lblClientes;
    private JLabel lblProductos;
    private JLabel lblPendientes;
    private final JLabel resumenStock = new JLabel();
    private final JLabel resumenVentas = new JLabel();
    private final Tendencia tendenciaVentas = new Tendencia("Importe de las ventas registradas por día");
    private final Tendencia tendenciaCartera = new Tendencia("Saldo pendiente por fecha de la venta");

    private JTable tablaStockBajo;
    private DefaultTableModel modeloStockBajo;
    private JTable tablaVentas;
    private DefaultTableModel modeloVentas;

    public VentanaReportesGUI(Usuario usuario, ControladorVenta ctrlVenta,
                              ControladorInventario ctrlInventario, ControladorCliente ctrlCliente,
                              ControladorEntrega ctrlEntrega) {
        this.usuario = usuario;
        this.ctrlVenta = ctrlVenta;
        this.ctrlInventario = ctrlInventario;
        this.ctrlCliente = ctrlCliente;
        this.ctrlEntrega = ctrlEntrega;
        initComponents();
        actualizarReportes();
    }

    private void actualizarReportes() {
        try {
            List<Venta> ventas = ctrlVenta.listarVentas();
            List<Producto> productos = ctrlInventario.listarProductos();
            List<Producto> stockBajo = ctrlInventario.listarProductosAlertaStockBajo();
            List<Cliente> clientes = ctrlCliente.listarClientes();
            List<MovimientoInventario> movPendientes = ctrlInventario.listarPendientesKardex();
            List<Entrega> entregas = ctrlEntrega.listarEntregasPorUsuario(usuario);

            BigDecimal sumaVentas = BigDecimal.ZERO;
            BigDecimal sumaSaldos = BigDecimal.ZERO;
            NavigableMap<LocalDate, BigDecimal> ventasPorDia = new TreeMap<>();
            NavigableMap<LocalDate, BigDecimal> saldosPorDia = new TreeMap<>();
            for (Venta v : ventas) {
                if (v.getTotalVenta() != null) sumaVentas = sumaVentas.add(v.getTotalVenta());
                if (v.getSaldoPendiente() != null) sumaSaldos = sumaSaldos.add(v.getSaldoPendiente());
                if (v.getFechaVenta() != null) {
                    LocalDate dia = v.getFechaVenta().toLocalDate();
                    if (v.getTotalVenta() != null) ventasPorDia.merge(dia, v.getTotalVenta(), BigDecimal::add);
                    if (v.getSaldoPendiente() != null) saldosPorDia.merge(dia, v.getSaldoPendiente(), BigDecimal::add);
                }
            }
            tendenciaVentas.actualizar(List.copyOf(ventasPorDia.values()));
            tendenciaCartera.actualizar(List.copyOf(saldosPorDia.values()));

            int entregasActivas = 0;
            for (Entrega e : entregas) {
                if (e.getEstado().siguiente() != null) entregasActivas++;
            }

            lblTotalVentas.setText("$" + sumaVentas);
            lblSaldoPorCobrar.setText("$" + sumaSaldos);
            lblClientes.setText(String.valueOf(clientes.size()));
            lblProductos.setText(String.valueOf(productos.size()));
            lblPendientes.setText(movPendientes.size() + " / " + entregasActivas);

            int stockActual = stockBajo.stream().mapToInt(Producto::getStockActual).sum();
            int stockMinimo = stockBajo.stream().mapToInt(Producto::getStockMinimo).sum();
            resumenStock.setText(stockBajo.size() + " con alerta   |   Stock actual: " + stockActual + "   |   Stock mínimo: " + stockMinimo);
            resumenVentas.setText(ventas.size() + " ventas   |   Total: $" + sumaVentas + "   |   Pendiente: $" + sumaSaldos);

            modeloStockBajo.setRowCount(0);
            for (Producto p : stockBajo) {
                modeloStockBajo.addRow(new Object[]{
                    p.getIdProducto(),
                    p.getNombreProducto(),
                    p.getStockActual(),
                    p.getStockMinimo(),
                    p.getEstado()
                });
            }

            modeloVentas.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Venta v : ventas) {
                modeloVentas.addRow(new Object[]{
                    v.getIdVenta(),
                    v.getFechaVenta() != null ? v.getFechaVenta().format(fmt) : "",
                    v.getCliente() != null ? v.getCliente().getNombreCompleto() : "",
                    v.getTotalVenta(),
                    v.getSaldoPendiente(),
                    v.getEstado()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar reportes: " + MensajesUsuario.error(ex), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        setTitle("Mobilia Haus - Reportes Generales y Auditoría");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel panelFondo = EstiloGUI.fondo(true);
        panelFondo.add(EstiloGUI.encabezado(usuario, false), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(14, 14));
        panelCentro.setOpaque(false);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(6, 18, 18, 18));

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setOpaque(false);
        JPanel lblTitulo = EstiloGUI.titulo("Tablero Ejecutivo y Auditoría de Indicadores", 27, null);

        JButton btnActualizar = new JButton("Actualizar Reportes");
        EstiloGUI.prepararBoton(btnActualizar, true);
        btnActualizar.addActionListener(e -> actualizarReportes());

        JLabel detalle = new JLabel("Consolidado de ventas, cartera, inventario y cumplimiento de entregas.");
        detalle.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
        lblTitulo.add(detalle, BorderLayout.SOUTH);
        panelTop.add(lblTitulo, BorderLayout.WEST);
        panelTop.add(btnActualizar, BorderLayout.EAST);

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 5, 12, 12));
        panelTarjetas.setOpaque(false);
        panelTarjetas.setPreferredSize(new Dimension(1000, 82));

        lblTotalVentas = new JLabel();
        lblSaldoPorCobrar = new JLabel();
        lblClientes = new JLabel();
        lblProductos = new JLabel();
        lblPendientes = new JLabel();

        JPanel tarjetaVentas = crearTarjeta("Total vendido", "carrito", lblTotalVentas);
        JPanel tarjetaCartera = crearTarjeta("Cartera / Saldo pendiente", "pago", lblSaldoPorCobrar);
        tarjetaVentas.add(tendenciaVentas, BorderLayout.EAST);
        tarjetaCartera.add(tendenciaCartera, BorderLayout.EAST);
        panelTarjetas.add(tarjetaVentas);
        panelTarjetas.add(tarjetaCartera);
        panelTarjetas.add(crearTarjeta("Clientes registrados", "clientes", lblClientes));
        panelTarjetas.add(crearTarjeta("Productos catálogo", "caja", lblProductos));
        panelTarjetas.add(crearTarjeta("Kardex pend. / Entregas", "documento", lblPendientes));

        JPanel panelNorteCentro = new JPanel(new BorderLayout(0, 12));
        panelNorteCentro.setOpaque(false);
        panelNorteCentro.add(panelTop, BorderLayout.NORTH);
        panelNorteCentro.add(panelTarjetas, BorderLayout.CENTER);
        panelCentro.add(panelNorteCentro, BorderLayout.NORTH);

        String[] colsSB = {"ID Prod", "Producto", "Stock Actual", "Stock Mínimo", "Estado"};
        modeloStockBajo = new DefaultTableModel(colsSB, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaStockBajo = new JTable(modeloStockBajo);
        EstiloGUI.configurarTabla(tablaStockBajo);
        EstiloGUI.anchos(tablaStockBajo, 52, 176, 80, 88, 92);
        prepararResumen(resumenStock, "inventario");
        JPanel sp1 = EstiloGUI.seccionTabla("Productos con Alerta de Reposición (Stock ≤ Mínimo)",
                "inventario", tablaStockBajo, resumenStock);

        String[] colsV = {"ID Venta", "Fecha", "Cliente", "Total Venta", "Saldo Pendiente", "Estado"};
        modeloVentas = new DefaultTableModel(colsV, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaVentas = new JTable(modeloVentas);
        EstiloGUI.configurarTabla(tablaVentas);
        EstiloGUI.anchos(tablaVentas, 55, 112, 116, 74, 93, 95);
        prepararResumen(resumenVentas, "grafico");
        JPanel sp2 = EstiloGUI.seccionTabla("Resumen de Ventas y Saldos por Cobrar",
                "grafico", tablaVentas, resumenVentas);

        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 14, 0));
        panelTablas.setOpaque(false);
        panelTablas.add(AccionesAdministradorGUI.conEliminar(sp1, usuario, tablaStockBajo,
                Registro.PRODUCTO, this::actualizarReportes));
        panelTablas.add(AccionesAdministradorGUI.conEliminar(sp2, usuario, tablaVentas,
                Registro.VENTA, this::actualizarReportes));

        panelCentro.add(panelTablas, BorderLayout.CENTER);
        panelFondo.add(panelCentro, BorderLayout.CENTER);
        EstiloGUI.estilizarCampos(panelCentro);
        setContentPane(panelFondo);
        EstiloGUI.dimensionar(this, 1500, 850, true);
    }

    private JPanel crearTarjeta(String titulo, String simbolo, JLabel valor) {
        JPanel tarjeta = new JPanel(new BorderLayout(9, 0)) {
            @Override public void doLayout() {
                Component grafico = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.EAST);
                if (grafico != null) grafico.setVisible(getWidth() >= 255);
                super.doLayout();
            }
        };
        EstiloGUI.tarjeta(tarjeta, null, null);
        JLabel icono = new JLabel(EstiloGUI.icono(simbolo, EstiloGUI.VERDE, 29), SwingConstants.CENTER);
        icono.setOpaque(true);
        icono.setBackground(EstiloGUI.MENTA);
        icono.setPreferredSize(new Dimension(43, 43));
        JLabel nombre = new JLabel(titulo);
        nombre.setFont(EstiloGUI.fuente(Font.BOLD, 12));
        valor.setFont(EstiloGUI.fuente(Font.BOLD, 21));
        valor.setForeground(EstiloGUI.TINTA);
        JPanel datos = new JPanel(new GridLayout(2, 1));
        datos.setOpaque(false);
        datos.add(nombre);
        datos.add(valor);
        tarjeta.add(icono, BorderLayout.WEST);
        tarjeta.add(datos, BorderLayout.CENTER);
        return tarjeta;
    }

    private void prepararResumen(JLabel resumen, String simbolo) {
        resumen.setOpaque(true);
        resumen.setBackground(EstiloGUI.MENTA);
        resumen.setForeground(EstiloGUI.TINTA);
        resumen.setIcon(EstiloGUI.icono(simbolo, EstiloGUI.VERDE, 21));
        resumen.setIconTextGap(9);
        resumen.setFont(EstiloGUI.fuente(Font.BOLD, 12));
        resumen.setBorder(BorderFactory.createEmptyBorder(9, 8, 9, 8));
    }

    private static final class Tendencia extends JPanel {
        private List<BigDecimal> valores = List.of();

        Tendencia(String descripcion) {
            setOpaque(false);
            setToolTipText(descripcion);
            getAccessibleContext().setAccessibleName(descripcion);
            setPreferredSize(new Dimension(55, 40));
        }

        void actualizar(List<BigDecimal> valores) {
            this.valores = valores;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (valores.size() < 2) return;
            double inferior = valores.stream().mapToDouble(BigDecimal::doubleValue).min().orElse(0);
            double superior = valores.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
            double rango = Math.max(1, superior - inferior);
            Graphics2D dibujo = (Graphics2D) g.create();
            dibujo.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            dibujo.setColor(EstiloGUI.VERDE);
            dibujo.setStroke(new BasicStroke(1.6f));
            java.awt.geom.Path2D linea = new java.awt.geom.Path2D.Double();
            for (int i = 0; i < valores.size(); i++) {
                double x = 3 + i * (getWidth() - 7d) / (valores.size() - 1);
                double y = 10 + (1 - (valores.get(i).doubleValue() - inferior) / rango) * (getHeight() - 20);
                if (i == 0) linea.moveTo(x, y);
                else linea.lineTo(x, y);
            }
            dibujo.draw(linea);
            dibujo.dispose();
        }
    }
}
