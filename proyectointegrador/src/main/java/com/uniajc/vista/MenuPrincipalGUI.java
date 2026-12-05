// Autor: Jahel Gutiérrez | Commit 6: Menu Principal Swing con control de acceso basado en los 6 roles (RF-01, RF-02)
package com.uniajc.vista;

import com.uniajc.controlador.*;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;
import java.util.Set;

public class MenuPrincipalGUI extends JFrame {

    private final Usuario usuario;
    private final ControladorAuth ctrlAuth;
    private final ControladorInventario ctrlInventario;
    private final ControladorCliente ctrlCliente;
    private final ControladorProveedor ctrlProveedor;
    private final ControladorVenta ctrlVenta;
    private final ControladorEntrega ctrlEntrega;
    private final Set<JFrame> ventanas = new HashSet<>();

    private JButton btnProductos;
    private JButton btnInventario;
    private JButton btnClientes;
    private JButton btnProveedores;
    private JButton btnVentas;
    private JButton btnEntregas;
    private JButton btnUsuarios;
    private JButton btnReportes;
    private JButton btnAyuda;
    private JButton btnCerrarSesion;

    public MenuPrincipalGUI(Usuario usuario) {
        this(usuario, new ControladorAuth());
    }

    public MenuPrincipalGUI(Usuario usuario, ControladorAuth ctrlAuth) {
        this.usuario = usuario;
        this.ctrlAuth = ctrlAuth;
        this.ctrlInventario = new ControladorInventario();
        this.ctrlCliente = new ControladorCliente();
        this.ctrlProveedor = new ControladorProveedor();
        this.ctrlVenta = new ControladorVenta();
        this.ctrlEntrega = new ControladorEntrega();
        initComponents();
        configurarSegunUsuario();
    }

    private void configurarSegunUsuario() {
        setTitle("Mobilia Haus - Menú Principal");
        String nombreRol = usuario.getRol() != null ? usuario.getRol().getNombreRol() : "Sin rol";
        String r = nombreRol.toUpperCase(java.util.Locale.ROOT);
        boolean esAdmin = r.contains("ADMIN");
        boolean esGerente = r.contains("GERENTE") || r.contains("AUDITOR");
        boolean esVendedor = r.contains("VENDEDOR");
        boolean esInventario = r.contains("INVENTARIO");
        boolean esAutorizador = r.contains("AUTORIZADOR");
        boolean esTransportador = r.contains("TRANSPORTADOR");

        btnProductos.setEnabled(esAdmin || esGerente || esVendedor || esInventario || esAutorizador);
        btnInventario.setEnabled(esAdmin || esGerente || esInventario || esAutorizador);
        btnClientes.setEnabled(esAdmin || esGerente || esVendedor);
        btnProveedores.setEnabled(esAdmin || esGerente || esInventario);
        btnVentas.setEnabled(esAdmin || esGerente || esVendedor);
        btnEntregas.setEnabled(esAdmin || esGerente || esVendedor || esTransportador);
        btnUsuarios.setEnabled(esAdmin);
        btnReportes.setEnabled(esAdmin || esGerente);
    }

    private String descripcionPermisos(String nombreRol) {
        String r = nombreRol != null ? nombreRol.toUpperCase() : "";
        if (r.contains("ADMIN")) {
            return "Acceso completo a todos los módulos, Kardex, Usuarios y Reportes.";
        }
        if (r.contains("GERENTE") || r.contains("AUDITOR")) {
            return "Perfil de consulta ejecutiva y auditoría de Kardex, Ventas y Reportes.";
        }
        if (r.contains("VENDEDOR")) {
            return "Acceso a Catálogo de Productos, Clientes, Ventas/Pagos y programación de Entregas.";
        }
        if (r.contains("INVENTARIO")) {
            return "Acceso a Catálogo de Productos, Proveedores y solicitud de movimientos en Kardex.";
        }
        if (r.contains("AUTORIZADOR")) {
            return "Acceso a Kardex para aprobar o rechazar solicitudes pendientes de inventario.";
        }
        if (r.contains("TRANSPORTADOR")) {
            return "Acceso al módulo de Entregas asignadas para reportar salida a ruta y entrega final.";
        }
        return "Seleccione un módulo disponible.";
    }

    private void mostrarAyuda() {
        String msg = "• Para registrar compras, devoluciones o ajustes, abre Inventario y Kardex.\n"
                + "• Para registrar un pago o consultar un comprobante, selecciona la venta en Ventas y Pagos.\n"
                + "• Para consultar el estado de un despacho, abre Entregas a Domicilio.";
        JOptionPane.showMessageDialog(this, msg, "Ayuda", JOptionPane.INFORMATION_MESSAGE);
    }

    private void abrirModulo(JFrame ventana) {
        ventanas.add(ventana);
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ventanas.remove(ventana);
            }
        });
        ventana.setVisible(true);
    }

    private void initComponents() {
        btnProductos = new JButton("<html>Productos<br>(Catálogo)</html>");
        btnInventario = new JButton("<html>Inventario y<br>Kardex</html>");
        btnClientes = new JButton("Clientes");
        btnProveedores = new JButton("Proveedores");
        btnVentas = new JButton("<html>Ventas y<br>Pagos</html>");
        btnEntregas = new JButton("<html>Entregas a<br>Domicilio</html>");
        btnUsuarios = new JButton("<html>Usuarios y<br>Roles</html>");
        btnReportes = new JButton("<html>Reportes<br>Ejecutivos</html>");
        btnAyuda = new JButton("Ayuda");
        btnCerrarSesion = new JButton("Cerrar sesión");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        btnProductos.addActionListener(e -> abrirModulo(new VentanaProductosGUI(usuario, ctrlInventario)));
        btnInventario.addActionListener(e -> abrirModulo(new VentanaInventarioGUI(usuario, ctrlInventario, ctrlProveedor)));
        btnClientes.addActionListener(e -> abrirModulo(new VentanaClientesGUI(usuario, ctrlCliente)));
        btnProveedores.addActionListener(e -> abrirModulo(new VentanaProveedoresGUI(usuario, ctrlProveedor)));
        btnVentas.addActionListener(e -> abrirModulo(new VentanaVentasGUI(usuario, ctrlVenta, ctrlCliente, ctrlInventario)));
        btnEntregas.addActionListener(e -> abrirModulo(new VentanaEntregasGUI(usuario, ctrlEntrega, ctrlAuth)));
        btnUsuarios.addActionListener(e -> abrirModulo(new VentanaUsuariosGUI(usuario, ctrlAuth)));
        btnReportes.addActionListener(e -> abrirModulo(new VentanaReportesGUI(usuario, ctrlVenta, ctrlInventario, ctrlCliente, ctrlEntrega)));
        btnAyuda.addActionListener(e -> mostrarAyuda());
        btnCerrarSesion.addActionListener(e -> {
            for (JFrame ventana : Set.copyOf(ventanas)) ventana.dispose();
            ctrlAuth.cerrarSesion();
            new LoginGUI(ctrlAuth).setVisible(true);
            dispose();
        });

        JPanel fondo = EstiloGUI.fondo(true);
        fondo.add(EstiloGUI.encabezado(usuario, true), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints lugar = new GridBagConstraints();
        lugar.gridx = 0;
        lugar.fill = GridBagConstraints.HORIZONTAL;
        lugar.anchor = GridBagConstraints.NORTHWEST;
        lugar.insets = new Insets(25, 40, 10, 0);
        lugar.weightx = .67;

        JPanel titulo = EstiloGUI.titulo("Bienvenido(a), " + usuario.getNombreUsuario(), 43, null);
        String rol = usuario.getRol() == null ? "" : usuario.getRol().getNombreRol();
        titulo.setToolTipText(descripcionPermisos(rol));
        lugar.gridy = 0;
        centro.add(titulo, lugar);

        lugar.gridy = 1;
        lugar.weighty = .30;
        lugar.insets = new Insets(0, 0, 0, 0);
        centro.add(Box.createVerticalStrut(30), lugar);

        JPanel modulos = new JPanel(new GridLayout(2, 4, 13, 15));
        modulos.setOpaque(false);
        modulos.setPreferredSize(new Dimension(785, 228));
        JButton[] botones = {btnProductos, btnInventario, btnClientes, btnProveedores,
            btnVentas, btnEntregas, btnUsuarios, btnReportes};
        String[] iconos = {"sofa", "inventario", "clientes", "caja", "carrito", "camion", "ajustes", "grafico"};
        for (int i = 0; i < botones.length; i++) {
            EstiloGUI.prepararModulo(botones[i], iconos[i]);
            modulos.add(botones[i]);
        }
        lugar.gridy = 2;
        lugar.weighty = 0;
        lugar.insets = new Insets(10, 40, 12, 0);
        centro.add(modulos, lugar);

        JPanel sesion = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sesion.setOpaque(false);
        EstiloGUI.prepararBoton(btnCerrarSesion, true);
        btnCerrarSesion.setIcon(EstiloGUI.icono("salir", Color.WHITE, 28));
        btnCerrarSesion.setFont(EstiloGUI.fuente(Font.BOLD, 17));
        btnCerrarSesion.setPreferredSize(new Dimension(240, 65));
        EstiloGUI.prepararBoton(btnAyuda, false);
        sesion.add(btnCerrarSesion);
        sesion.add(Box.createHorizontalStrut(14));
        sesion.add(btnAyuda);
        lugar.gridy = 3;
        lugar.weighty = .70;
        lugar.insets = new Insets(15, 40, 12, 0);
        centro.add(sesion, lugar);

        lugar.gridx = 1;
        lugar.gridy = 0;
        lugar.weighty = 0;
        lugar.weightx = .33;
        lugar.insets = new Insets(0, 0, 0, 18);
        centro.add(Box.createHorizontalStrut(86), lugar);

        fondo.add(centro, BorderLayout.CENTER);
        setContentPane(fondo);
        EstiloGUI.dimensionar(this, 1460, 830, true);
    }
}
