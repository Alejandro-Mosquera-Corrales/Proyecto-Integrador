// Autor: Jahel Gutiérrez | Commit 6: Ventana Swing para gestion de Clientes con validacion de documento unico (RF-03)
package com.uniajc.vista;

import com.uniajc.dao.AdministracionDAO.Registro;
import com.uniajc.dao.AdministracionDAO;

import com.uniajc.controlador.ControladorCliente;
import com.uniajc.modelo.Cliente;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaClientesGUI extends JFrame {

    private final Usuario usuario;
    private final ControladorCliente ctrlCliente;

    private JTable tablaDatos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscarDoc;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtDocumento;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JTextField txtDireccion;
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnRefrescar;
    private JLabel lblSeleccion;

    public VentanaClientesGUI(Usuario usuario, ControladorCliente ctrlCliente) {
        this.usuario = usuario;
        this.ctrlCliente = ctrlCliente;
        initComponents();
        aplicarPermisos();
        cargarDatos();
    }

    private void aplicarPermisos() {
        String r = usuario.getRol() != null && usuario.getRol().getNombreRol() != null
                ? usuario.getRol().getNombreRol().toUpperCase() : "";
        btnGuardar.setEnabled(r.contains("ADMIN") || r.contains("VENDEDOR"));
    }

    private void cargarDatos() {
        try {
            List<Cliente> clientes = ctrlCliente.listarClientes();
            modeloTabla.setRowCount(0);
            for (Cliente c : clientes) {
                modeloTabla.addRow(new Object[]{
                    c.getIdCliente(),
                    c.getDocumento(),
                    c.getNombre(),
                    c.getApellido(),
                    c.getTelefono(),
                    c.getCorreo(),
                    c.getDireccion()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al listar clientes: " + MensajesUsuario.error(ex), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorDocumento() {
        String doc = txtBuscarDoc.getText().trim();
        if (doc.isEmpty()) {
            cargarDatos();
            return;
        }
        try {
            Cliente c = ctrlCliente.buscarPorDocumento(doc);
            modeloTabla.setRowCount(0);
            if (c != null) {
                modeloTabla.addRow(new Object[]{
                    c.getIdCliente(), c.getDocumento(), c.getNombre(),
                    c.getApellido(), c.getTelefono(), c.getCorreo(), c.getDireccion()
                });
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró cliente con documento: " + doc);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "Búsqueda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void guardar() {
        try {
            boolean ok = ctrlCliente.registrarCliente(
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtDocumento.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim(),
                    txtDireccion.getText().trim()
            );
            if (ok) {
                JOptionPane.showMessageDialog(this, "Cliente registrado.");
                limpiar();
                cargarDatos();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "No se pudo guardar el cliente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasarFilaAFormulario() {
        int fila = tablaDatos.getSelectedRow();
        if (fila < 0) return;
        int mf = tablaDatos.convertRowIndexToModel(fila);
        lblSeleccion.setText("Cliente seleccionado: ID #" + modeloTabla.getValueAt(mf, 0));
        txtDocumento.setText(String.valueOf(modeloTabla.getValueAt(mf, 1)));
        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(mf, 2)));
        txtApellido.setText(String.valueOf(modeloTabla.getValueAt(mf, 3)));
        txtTelefono.setText(modeloTabla.getValueAt(mf, 4) != null ? String.valueOf(modeloTabla.getValueAt(mf, 4)) : "");
        txtCorreo.setText(modeloTabla.getValueAt(mf, 5) != null ? String.valueOf(modeloTabla.getValueAt(mf, 5)) : "");
        txtDireccion.setText(modeloTabla.getValueAt(mf, 6) != null ? String.valueOf(modeloTabla.getValueAt(mf, 6)) : "");
    }

    private void actualizarCliente() {
        try {
            int id = AccionesAdministradorGUI.idSeleccionado(tablaDatos);
            String documento = txtDocumento.getText().trim();
            String nombre = txtNombre.getText().trim();
            String apellido = txtApellido.getText().trim();
            if (documento.isEmpty() || nombre.isEmpty() || apellido.isEmpty()) {
                throw new IllegalArgumentException("El documento, el nombre y el apellido son obligatorios.");
            }
            boolean actualizado = new AdministracionDAO().actualizarCliente(usuario.getIdUsuario(), id,
                    documento, nombre, apellido, txtTelefono.getText().trim(),
                    txtCorreo.getText().trim(), txtDireccion.getText().trim());
            limpiar();
            cargarDatos();
            JOptionPane.showMessageDialog(this, actualizado ? "Cliente actualizado." : "El cliente seleccionado ya no existe.");
        } catch (java.sql.SQLException ex) {
            String mensaje = "23505".equals(ex.getSQLState())
                    ? "Ya existe un cliente con ese documento." : MensajesUsuario.error(ex);
            JOptionPane.showMessageDialog(this, mensaje, "No se pudo actualizar el cliente", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo actualizar el cliente", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtApellido.setText("");
        txtDocumento.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        tablaDatos.clearSelection();
        lblSeleccion.setText("Complete el formulario para registrar un nuevo cliente.");
    }

    private void initComponents() {
        setTitle("Mobilia Haus - Clientes");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel panelFondo = EstiloGUI.fondo(false);
        panelFondo.add(EstiloGUI.encabezado(usuario, false), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(14, 10));
        panelCentro.setOpaque(false);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(6, 18, 14, 18));

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setOpaque(false);
        JPanel lblTitulo = EstiloGUI.titulo("Gestión de Clientes", 27, "clientes");

        JPanel panelBusq = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        EstiloGUI.tarjeta(panelBusq, null, null);
        txtBuscarDoc = new JTextField(14);
        JButton btnBuscar = new JButton("Buscar Documento");
        JButton btnTodos = new JButton("Ver Todos");
        EstiloGUI.prepararBoton(btnBuscar, true);
        EstiloGUI.prepararBoton(btnTodos, false);
        btnBuscar.addActionListener(e -> buscarPorDocumento());
        btnTodos.addActionListener(e -> { txtBuscarDoc.setText(""); cargarDatos(); });
        panelBusq.add(new JLabel("Documento:"));
        panelBusq.add(txtBuscarDoc);
        panelBusq.add(btnBuscar);
        panelBusq.add(btnTodos);

        panelTop.add(lblTitulo, BorderLayout.WEST);
        panelTop.add(panelBusq, BorderLayout.EAST);
        panelCentro.add(panelTop, BorderLayout.NORTH);

        String[] cols = {"ID", "Documento", "Nombre", "Apellido", "Teléfono", "Correo", "Dirección"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaDatos = new JTable(modeloTabla);
        EstiloGUI.configurarTabla(tablaDatos);
        tablaDatos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pasarFilaAFormulario();
        });

        JPanel panelForm = new JPanel(new GridBagLayout());
        EstiloGUI.tarjeta(panelForm, "Formulario de Cliente", "clientes");
        panelForm.setPreferredSize(new Dimension(320, 540));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        int y = 0;

        txtDocumento = new JTextField();
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtDireccion = new JTextField();

        y = agregarCampo(panelForm, gbc, y, "Documento / Cédula *", txtDocumento);
        y = agregarCampo(panelForm, gbc, y, "Nombre *", txtNombre);
        y = agregarCampo(panelForm, gbc, y, "Apellido *", txtApellido);
        y = agregarCampo(panelForm, gbc, y, "Teléfono", txtTelefono);
        y = agregarCampo(panelForm, gbc, y, "Correo Electrónico", txtCorreo);
        y = agregarCampo(panelForm, gbc, y, "Dirección Residencia", txtDireccion);

        btnGuardar = new JButton("Guardar Cliente");
        btnLimpiar = new JButton("Limpiar");
        btnRefrescar = new JButton("Refrescar");
        EstiloGUI.prepararBoton(btnGuardar, true);
        EstiloGUI.prepararBoton(btnLimpiar, false);
        EstiloGUI.prepararBoton(btnRefrescar, false);

        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnRefrescar.addActionListener(e -> cargarDatos());

        JPanel panelBtns = new JPanel(new GridLayout(0, 1, 6, 6));
        panelBtns.setOpaque(false);
        panelBtns.add(btnGuardar);
        if (AccionesAdministradorGUI.disponible(usuario)) {
            JButton actualizar = new JButton("Actualizar cliente");
            EstiloGUI.prepararBoton(actualizar, false);
            actualizar.setEnabled(false);
            tablaDatos.getSelectionModel().addListSelectionListener(e -> actualizar.setEnabled(tablaDatos.getSelectedRow() >= 0));
            actualizar.addActionListener(e -> actualizarCliente());
            panelBtns.add(actualizar);
        }
        panelBtns.add(btnLimpiar);
        panelBtns.add(btnRefrescar);

        gbc.gridy = y++;
        gbc.insets = new Insets(12, 8, 4, 8);
        panelForm.add(panelBtns, gbc);

        lblSeleccion = new JLabel("Complete el formulario para registrar un nuevo cliente.");
        lblSeleccion.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        EstiloGUI.anchos(tablaDatos, 34, 96, 80, 102, 93, 160, 220);
        panelCentro.add(AccionesAdministradorGUI.conEliminar(EstiloGUI.marcoTabla(tablaDatos),
                usuario, tablaDatos, Registro.CLIENTE, () -> { limpiar(); cargarDatos(); }), BorderLayout.CENTER);
        panelCentro.add(EstiloGUI.desplazarFormulario(panelForm), BorderLayout.EAST);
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
        gbc.gridy = y++;
        panel.add(lbl, gbc);
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridy = y++;
        panel.add(comp, gbc);
        return y;
    }
}
