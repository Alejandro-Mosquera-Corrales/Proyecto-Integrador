// Autor: Jahel Gutiérrez | Inicio de sesión Swing (RF-01)
package com.uniajc.vista;

import com.uniajc.controlador.ControladorAuth;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import java.awt.*;

public class LoginGUI extends JFrame {
    private final ControladorAuth controladorAuth;
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtContrasena = new JPasswordField();

    public LoginGUI() {
        this(new ControladorAuth());
    }

    public LoginGUI(ControladorAuth controladorAuth) {
        this.controladorAuth = controladorAuth;
        initComponents();
    }

    private void iniciarSesion() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtContrasena.getPassword()).trim();

        try {
            Usuario u = controladorAuth.iniciarSesion(user, pass);
            MenuPrincipalGUI menu = new MenuPrincipalGUI(u, controladorAuth);
            menu.setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, MensajesUsuario.error(ex), "Acceso denegado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirModoConsola() {
        dispose();
        new Thread(() -> {
            VistaConsola consola = new VistaConsola(controladorAuth);
            consola.iniciar();
        }).start();
    }

    private void initComponents() {
        setTitle("Mobilia Haus - Inicio de sesión");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel fondo = EstiloGUI.fondo(true);
        fondo.add(EstiloGUI.encabezado(null, true), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JPanel marca = new JPanel(new BorderLayout());
        marca.setOpaque(false);
        marca.add(EstiloGUI.marcaAcceso(), BorderLayout.CENTER);
        marca.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, EstiloGUI.GRIS_BORDE),
                BorderFactory.createEmptyBorder(10, 0, 10, 22)));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));

        JLabel usuario = etiqueta("Usuario", txtUsuario);
        JLabel contrasena = etiqueta("Contraseña", txtContrasena);

        JToggleButton verContrasena = EstiloGUI.visibilidadContrasena(txtContrasena);

        JButton ingresar = new JButton("Ingresar");
        JButton salir = new JButton("Salir");
        EstiloGUI.prepararBoton(ingresar, true);
        EstiloGUI.prepararBoton(salir, false);
        ingresar.setIcon(EstiloGUI.icono("entrar", Color.WHITE, 30));
        salir.setIcon(EstiloGUI.icono("salir", EstiloGUI.VERDE, 24));
        ingresar.setFont(EstiloGUI.fuente(Font.BOLD, 21));
        salir.setFont(EstiloGUI.fuente(Font.BOLD, 18));
        ingresar.setPreferredSize(new Dimension(223, 72));
        salir.setPreferredSize(new Dimension(146, 72));
        ingresar.addActionListener(e -> iniciarSesion());
        salir.addActionListener(e -> System.exit(0));
        JPanel botones = new JPanel(new BorderLayout());
        botones.setOpaque(false);
        botones.add(ingresar, BorderLayout.WEST);
        botones.add(salir, BorderLayout.EAST);

        JButton consola = new JButton("Modo Consola");
        consola.setOpaque(false);
        consola.setContentAreaFilled(false);
        consola.setBorder(BorderFactory.createEmptyBorder(7, 1, 0, 1));
        consola.setForeground(EstiloGUI.PETROLEO);
        consola.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        consola.addActionListener(e -> abrirModoConsola());
        JPanel barraOpciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barraOpciones.setOpaque(false);
        barraOpciones.add(consola);

        agregar(formulario, EstiloGUI.titulo("MOBILIA HAUS", 48, null));
        formulario.add(Box.createVerticalStrut(43));
        agregar(formulario, usuario);
        formulario.add(Box.createVerticalStrut(6));
        agregar(formulario, campo(txtUsuario, "usuario", null));
        formulario.add(Box.createVerticalStrut(14));
        agregar(formulario, contrasena);
        formulario.add(Box.createVerticalStrut(6));
        agregar(formulario, campo(txtContrasena, "candado", verContrasena));
        formulario.add(Box.createVerticalStrut(28));
        agregar(formulario, botones);
        agregar(formulario, barraOpciones);

        GridBagConstraints lugar = new GridBagConstraints();
        lugar.gridy = 0;
        lugar.gridx = 0;
        lugar.fill = GridBagConstraints.BOTH;
        lugar.weightx = .19;
        lugar.insets = new Insets(16, 28, 16, 36);
        centro.add(marca, lugar);
        lugar.gridx = 1;
        lugar.fill = GridBagConstraints.HORIZONTAL;
        lugar.weightx = .51;
        lugar.insets = new Insets(16, 0, 16, 12);
        centro.add(formulario, lugar);
        lugar.gridx = 2;
        lugar.weightx = .30;
        centro.add(Box.createHorizontalStrut(150), lugar);

        fondo.add(centro, BorderLayout.CENTER);
        setContentPane(fondo);
        getRootPane().setDefaultButton(ingresar);
        EstiloGUI.dimensionar(this, 1460, 830, true);
        addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override public void windowGainedFocus(java.awt.event.WindowEvent e) {
                txtUsuario.requestFocusInWindow();
                removeWindowFocusListener(this);
            }
        });
    }

    private JLabel etiqueta(String texto, JComponent campo) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setLabelFor(campo);
        etiqueta.setForeground(EstiloGUI.TINTA);
        etiqueta.setFont(EstiloGUI.fuente(Font.BOLD, 18));
        return etiqueta;
    }

    private JPanel campo(JTextField entrada, String simbolo, AbstractButton accion) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        EstiloGUI.tarjeta(panel, null, null);
        panel.setPreferredSize(new Dimension(340, 61));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 61));
        panel.add(new JLabel(EstiloGUI.icono(simbolo, EstiloGUI.VERDE, 24)), BorderLayout.WEST);
        if (entrada instanceof JPasswordField clave) {
            clave.setUI(new javax.swing.plaf.basic.BasicPasswordFieldUI());
            clave.setEchoChar('•');
        } else {
            entrada.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());
        }
        entrada.setOpaque(false);
        entrada.setBorder(BorderFactory.createEmptyBorder());
        entrada.setForeground(EstiloGUI.TINTA);
        entrada.setCaretColor(EstiloGUI.TINTA);
        entrada.setFont(EstiloGUI.fuente(Font.PLAIN, 18));
        panel.add(entrada, BorderLayout.CENTER);
        if (accion != null) panel.add(accion, BorderLayout.EAST);
        return panel;
    }

    private void agregar(JPanel panel, JComponent componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(componente);
    }
}
