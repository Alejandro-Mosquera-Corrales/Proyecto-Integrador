// Autor: Jahel Gutiérrez | Commit 6: Ventana Swing de Catalogo de Productos sin edicion directa de stock (RF-05, RF-06, RN-01)
package com.uniajc.vista;

import com.uniajc.dao.AdministracionDAO.Registro;

import com.uniajc.controlador.ControladorInventario;
import com.uniajc.modelo.EstadoProducto;
import com.uniajc.modelo.Producto;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class VentanaProductosGUI extends JFrame {

    private final Usuario usuario;
    private final ControladorInventario ctrlInventario;

    private JTable tablaDatos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JTextField txtCategoria;
    private JTextField txtMaterial;
    private JTextField txtColor;
    private JTextField txtPrecio;
    private JTextField txtStockMinimo;
    private JComboBox<EstadoProducto> cmbEstado;
    private JLabel lblSeleccion;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnLimpiar;
    private JButton btnRefrescar;

    private int idProductoSeleccionado = 0;
    private final JComboBox<Integer> filasPorPagina = new JComboBox<>(new Integer[]{12, 24, 48});
    private final JLabel rangoProductos = new JLabel();
    private final JLabel numeroPagina = new JLabel("", SwingConstants.CENTER);
    private final JButton anterior = new JButton();
    private final JButton siguiente = new JButton();
    private TableRowSorter<DefaultTableModel> paginador;
    private int pagina;

    public VentanaProductosGUI(Usuario usuario, ControladorInventario ctrlInventario) {
        this.usuario = usuario;
        this.ctrlInventario = ctrlInventario;
        initComponents();
        aplicarPermisos();
        cargarProductos(null);
    }

    private void aplicarPermisos() {
        String r = usuario.getRol() != null && usuario.getRol().getNombreRol() != null
                ? usuario.getRol().getNombreRol().toUpperCase() : "";
        boolean puedeEditar = r.contains("ADMIN") || r.contains("INVENTARIO");
        btnGuardar.setEnabled(puedeEditar);
        btnActualizar.setEnabled(puedeEditar);
    }

    private void cargarProductos(String filtro) {
        try {
            List<Producto> lista = (filtro == null || filtro.trim().isEmpty())
                    ? ctrlInventario.listarProductos()
                    : ctrlInventario.buscarProductos(filtro.trim());
            modeloTabla.setRowCount(0);
            for (Producto p : lista) {
                modeloTabla.addRow(new Object[]{
                    p.getIdProducto(),
                    p.getNombreProducto(),
                    p.getCategoria(),
                    p.getMaterial(),
                    p.getColor(),
                    p.getPrecioUnitario(),
                    p.getStockActual(),
                    p.getStockReservado(),
                    p.getStockDisponible(),
                    p.getStockMinimo(),
                    p.getEstado(),
                    p.getDescripcion()
                });
            }
            pagina = 0;
            mostrarPagina();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar catálogo: " + MensajesUsuario.error(ex), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasarFilaAFormulario() {
        int fila = tablaDatos.getSelectedRow();
        if (fila < 0) return;
        int mFila = tablaDatos.convertRowIndexToModel(fila);
        idProductoSeleccionado = (int) modeloTabla.getValueAt(mFila, 0);
        txtNombre.setText(valorTexto(mFila, 1));
        txtCategoria.setText(valorTexto(mFila, 2));
        txtMaterial.setText(valorTexto(mFila, 3));
        txtColor.setText(valorTexto(mFila, 4));
        txtPrecio.setText(valorTexto(mFila, 5));
        txtStockMinimo.setText(valorTexto(mFila, 9));
        Object est = modeloTabla.getValueAt(mFila, 10);
        if (est instanceof EstadoProducto) {
            cmbEstado.setSelectedItem(est);
        }
        txtDescripcion.setText(valorTexto(mFila, 11));
        lblSeleccion.setText("Producto seleccionado: ID #" + idProductoSeleccionado
                + " | Stock actual: " + valorTexto(mFila, 6) + "");
    }

    private String valorTexto(int fila, int col) {
        Object v = modeloTabla.getValueAt(fila, col);
        return v == null ? "" : String.valueOf(v);
    }

    private void guardarNuevo() {
        try {
            BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
            int stockMin = Integer.parseInt(txtStockMinimo.getText().trim());
            boolean ok = ctrlInventario.crearProductoCatalogo(
                    txtNombre.getText().trim(),
                    txtDescripcion.getText().trim(),
                    txtCategoria.getText().trim(),
                    txtMaterial.getText().trim(),
                    txtColor.getText().trim(),
                    precio,
                    stockMin,
                    usuario
            );
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Producto registrado.\n"
                        + "Para ingresar existencias físicas, registre una solicitud en Inventario / Kardex.");
                limpiar();
                cargarProductos(null);
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Precio unitario y Stock mínimo deben ser valores numéricos válidos.", "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "Error al guardar producto", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarExistente() {
        if (idProductoSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para actualizar su ficha.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
            int stockMin = Integer.parseInt(txtStockMinimo.getText().trim());
            EstadoProducto estado = (EstadoProducto) cmbEstado.getSelectedItem();
            boolean ok = ctrlInventario.actualizarProductoCatalogo(
                    idProductoSeleccionado,
                    txtNombre.getText().trim(),
                    txtDescripcion.getText().trim(),
                    txtCategoria.getText().trim(),
                    txtMaterial.getText().trim(),
                    txtColor.getText().trim(),
                    precio,
                    stockMin,
                    estado,
                    usuario
            );
            if (ok) {
                JOptionPane.showMessageDialog(this, "Ficha técnica del producto actualizada correctamente.");
                cargarProductos(null);
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Precio unitario y Stock mínimo deben ser numéricos.", "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "Error al actualizar producto", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        idProductoSeleccionado = 0;
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtCategoria.setText("Sala");
        txtMaterial.setText("Madera Roble");
        txtColor.setText("Nogal");
        txtPrecio.setText("");
        txtStockMinimo.setText("5");
        cmbEstado.setSelectedItem(EstadoProducto.DISPONIBLE);
        tablaDatos.clearSelection();
        lblSeleccion.setText("");
    }

    private void initComponents() {
        setTitle("Mobilia Haus - Catálogo de Productos");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel panelFondo = EstiloGUI.fondo(false);
        panelFondo.add(EstiloGUI.encabezado(usuario, false), BorderLayout.NORTH);

        // Centro: Tabla + Formulario
        JPanel panelCentro = new JPanel(new BorderLayout(14, 10));
        panelCentro.setOpaque(false);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(6, 18, 14, 18));

        // Barra superior de módulo y búsqueda
        JPanel lblTitulo = EstiloGUI.titulo("Catálogo de Productos", 27, "caja");

        JPanel panelBusqueda = new JPanel(new BorderLayout(10, 0));
        EstiloGUI.tarjeta(panelBusqueda, null, null);
        txtBuscar = new JTextField();
        txtBuscar.setToolTipText("Ingrese nombre o descripción del producto");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnVerTodos = new JButton("Ver Todos");
        EstiloGUI.prepararBoton(btnBuscar, true);
        EstiloGUI.prepararBoton(btnVerTodos, false);
        btnBuscar.addActionListener(e -> cargarProductos(txtBuscar.getText()));
        btnVerTodos.addActionListener(e -> { txtBuscar.setText(""); cargarProductos(null); });
        txtBuscar.addActionListener(e -> cargarProductos(txtBuscar.getText()));
        panelBusqueda.add(new JLabel("Filtrar nombre/descripción:"), BorderLayout.WEST);
        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        JPanel accionesBusqueda = new JPanel(new GridLayout(1, 2, 7, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnVerTodos);
        panelBusqueda.add(accionesBusqueda, BorderLayout.EAST);
        panelCentro.add(lblTitulo, BorderLayout.NORTH);

        // Tabla
        String[] cols = {"ID", "Nombre", "Categoría", "Material", "Color", "Precio Unit.", "Stock Act.", "Reservado", "Disponible", "Stock Mín.", "Estado", "Descripción"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaDatos = new JTable(modeloTabla);
        EstiloGUI.configurarTabla(tablaDatos);
        tablaDatos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pasarFilaAFormulario();
        });
        paginador = new TableRowSorter<>(modeloTabla);
        for (int i = 0; i < modeloTabla.getColumnCount(); i++) paginador.setSortable(i, false);
        tablaDatos.setRowSorter(paginador);
        // La descripción se conserva en el modelo y se muestra completa en la ficha.
        tablaDatos.removeColumn(tablaDatos.getColumnModel().getColumn(11));
        EstiloGUI.anchos(tablaDatos, 30, 140, 80, 93, 62, 76, 65, 73, 79, 65, 91);
        JPanel resultados = EstiloGUI.marcoTabla(tablaDatos);
        resultados.add(crearPaginacion(), BorderLayout.SOUTH);
        JPanel panelCatalogo = new JPanel(new BorderLayout(0, 10));
        panelCatalogo.setOpaque(false);
        panelCatalogo.add(panelBusqueda, BorderLayout.NORTH);
        panelCatalogo.add(AccionesAdministradorGUI.conEliminar(resultados, usuario, tablaDatos,
                Registro.PRODUCTO, () -> cargarProductos(txtBuscar.getText())), BorderLayout.CENTER);

        // Panel Formulario Derecho
        JPanel panelForm = new JPanel();
        EstiloGUI.tarjeta(panelForm, "Ficha de Catálogo", "caja");
        panelForm.setPreferredSize(new Dimension(350, 460));
        panelForm.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 8, 3, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        int y = 0;

        txtNombre = new JTextField();
        txtDescripcion = new JTextArea(3, 15);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtCategoria = new JTextField("Sala");
        txtMaterial = new JTextField("Madera Roble");
        txtColor = new JTextField("Nogal");
        txtPrecio = new JTextField();
        txtStockMinimo = new JTextField("5");
        cmbEstado = new JComboBox<>(EstadoProducto.values());

        JPanel campos = new JPanel(new GridLayout(3, 2, 10, 8));
        campos.setOpaque(false);
        campos.add(campo("Categoría *", txtCategoria));
        campos.add(campo("Material", txtMaterial));
        campos.add(campo("Color", txtColor));
        campos.add(campo("Precio Unitario ($) *", txtPrecio));
        campos.add(campo("Stock Mínimo *", txtStockMinimo));
        txtStockMinimo.setToolTipText("Cantidad mínima para activar la alerta de reposición");
        campos.add(campo("Estado Catálogo", cmbEstado));

        JLabel stockInicial = new JLabel("Stock inicial = 0");
        stockInicial.setForeground(EstiloGUI.PETROLEO);
        panelForm.add(stockInicial, gbc);
        gbc.gridy = ++y;
        panelForm.add(campo("Nombre del Producto *", txtNombre), gbc);
        gbc.gridy = ++y;
        JScrollPane descripcion = new JScrollPane(txtDescripcion);
        EstiloGUI.prepararDesplazamiento(descripcion);
        descripcion.setBorder(BorderFactory.createEmptyBorder());
        descripcion.setPreferredSize(new Dimension(120, 57));
        panelForm.add(campo("Descripción", descripcion), gbc);
        gbc.gridy = ++y;
        panelForm.add(campos, gbc);
        y++;

        JPanel panelBtns = new JPanel(new GridLayout(2, 2, 8, 8));
        panelBtns.setOpaque(false);
        btnGuardar = new JButton("Guardar Nuevo");
        btnActualizar = new JButton("Actualizar");
        btnLimpiar = new JButton("Limpiar");
        btnRefrescar = new JButton("Refrescar");

        EstiloGUI.prepararBoton(btnGuardar, true);
        EstiloGUI.prepararBoton(btnActualizar, false);
        EstiloGUI.prepararBoton(btnLimpiar, false);
        EstiloGUI.prepararBoton(btnRefrescar, false);

        btnGuardar.addActionListener(e -> guardarNuevo());
        btnActualizar.addActionListener(e -> actualizarExistente());
        btnLimpiar.addActionListener(e -> limpiar());
        btnRefrescar.addActionListener(e -> cargarProductos(null));

        panelBtns.add(btnGuardar);
        panelBtns.add(btnActualizar);
        panelBtns.add(btnLimpiar);
        panelBtns.add(btnRefrescar);

        gbc.gridy = y++;
        gbc.insets = new Insets(12, 8, 4, 8);
        panelForm.add(panelBtns, gbc);

        lblSeleccion = new JLabel("");
        lblSeleccion.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        panelCentro.add(panelCatalogo, BorderLayout.CENTER);
        panelCentro.add(EstiloGUI.desplazarFormulario(panelForm), BorderLayout.EAST);
        panelCentro.add(lblSeleccion, BorderLayout.SOUTH);

        panelFondo.add(panelCentro, BorderLayout.CENTER);
        EstiloGUI.estilizarCampos(panelCentro);
        setContentPane(panelFondo);
        EstiloGUI.dimensionar(this, 1500, 850, true);
    }

    private JPanel campo(String etiqueta, JComponent control) {
        JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.setOpaque(false);
        JLabel rotulo = new JLabel(etiqueta);
        rotulo.setFont(EstiloGUI.fuente(Font.BOLD, 12));
        rotulo.setLabelFor(control instanceof JScrollPane ? txtDescripcion : control);
        panel.add(rotulo, BorderLayout.NORTH);
        panel.add(control, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPaginacion() {
        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        EstiloGUI.prepararAlternativo(anterior, "anterior", EstiloGUI.BLANCO, EstiloGUI.VERDE);
        EstiloGUI.prepararAlternativo(siguiente, "siguiente", EstiloGUI.BLANCO, EstiloGUI.VERDE);
        anterior.setToolTipText("Página anterior");
        siguiente.setToolTipText("Página siguiente");
        anterior.getAccessibleContext().setAccessibleName("Página anterior");
        siguiente.getAccessibleContext().setAccessibleName("Página siguiente");
        anterior.addActionListener(e -> { pagina--; mostrarPagina(); });
        siguiente.addActionListener(e -> { pagina++; mostrarPagina(); });
        filasPorPagina.addActionListener(e -> { pagina = 0; mostrarPagina(); });

        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        navegacion.setOpaque(false);
        navegacion.add(anterior);
        navegacion.add(numeroPagina);
        navegacion.add(siguiente);
        JPanel tamano = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        tamano.setOpaque(false);
        JLabel etiqueta = new JLabel("Filas por página:");
        etiqueta.setLabelFor(filasPorPagina);
        tamano.add(etiqueta);
        tamano.add(filasPorPagina);
        pie.add(rangoProductos, BorderLayout.WEST);
        pie.add(navegacion, BorderLayout.CENTER);
        pie.add(tamano, BorderLayout.EAST);
        mostrarPagina();
        return pie;
    }

    private void mostrarPagina() {
        int total = modeloTabla.getRowCount();
        int filas = (Integer) filasPorPagina.getSelectedItem();
        int paginas = Math.max(1, (total + filas - 1) / filas);
        pagina = Math.max(0, Math.min(pagina, paginas - 1));
        int inicio = pagina * filas;
        int fin = Math.min(inicio + filas, total);
        if (idProductoSeleccionado != 0) limpiar();
        paginador.setRowFilter(new RowFilter<>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> fila) {
                int indice = fila.getIdentifier();
                return indice >= inicio && indice < fin;
            }
        });
        rangoProductos.setText(total == 0 ? "0 productos" : "Mostrando " + (inicio + 1) + "–" + fin + " de " + total + " productos");
        numeroPagina.setText((pagina + 1) + " / " + paginas);
        anterior.setEnabled(pagina > 0);
        siguiente.setEnabled(pagina + 1 < paginas);
    }
}
