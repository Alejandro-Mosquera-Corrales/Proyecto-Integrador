// Autor: Jahel Gutiérrez | Estilos visuales Swing de Mobilia Haus
package com.uniajc.vista;

import com.uniajc.modelo.Usuario;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public final class EstiloGUI {
    public static final Color PETROLEO = new Color(9, 80, 80);
    public static final Color VERDE = new Color(10, 112, 110);
    public static final Color TINTA = new Color(34, 41, 39);
    public static final Color MENTA = new Color(224, 237, 229);
    public static final Color FONDO = new Color(245, 235, 225);
    public static final Color BLANCO = new Color(253, 248, 241);
    public static final Color GRIS_BORDE = new Color(217, 205, 192);
    // Alias para los módulos que comparten la paleta existente.
    public static final Color CAFE_OSCURO = PETROLEO;
    public static final Color CAFE_MEDIO = VERDE;

    private static final BufferedImage MARCA = cargarImagen("/marca-encabezado.png");
    private static final BufferedImage MARCA_ACCESO = cargarImagen("/marca-acceso.png");
    private static final BufferedImage SALA = cargarImagen("/sala-mobilia.jpg");
    private static final BufferedImage LOGO = cargarImagen("/logo_mobilia_haus.png");

    private EstiloGUI() {}

    private static BufferedImage cargarImagen(String recurso) {
        try (InputStream in = EstiloGUI.class.getResourceAsStream(recurso)) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException ex) {
            return null;
        }
    }

    public static void aplicarTemaGlobal() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
        }
        UIManager.put("defaultFont", fuente(Font.PLAIN, 13));
        UIManager.put("control", BLANCO);
        UIManager.put("text", TINTA);
        UIManager.put("nimbusLightBackground", BLANCO);
        UIManager.put("nimbusFocus", VERDE);
        UIManager.put("nimbusSelectionBackground", MENTA);
    }

    static Font fuente(int estilo, int tamano) {
        return new Font("Segoe UI", estilo, tamano);
    }

    static JToggleButton visibilidadContrasena(JPasswordField campo) {
        char mascara = campo.echoCharIsSet() ? campo.getEchoChar() : '•';
        JToggleButton ojo = new JToggleButton(icono("ojo", VERDE, 19));
        ojo.setSelectedIcon(icono("ocultar", VERDE, 19));
        ojo.setContentAreaFilled(false);
        ojo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        ojo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ojo.setToolTipText("Mostrar contraseña");
        ojo.getAccessibleContext().setAccessibleName("Mostrar contraseña");
        ojo.addItemListener(e -> {
            boolean visible = ojo.isSelected();
            campo.setEchoChar(visible ? (char) 0 : mascara);
            String etiqueta = visible ? "Ocultar contraseña" : "Mostrar contraseña";
            ojo.setToolTipText(etiqueta);
            ojo.getAccessibleContext().setAccessibleName(etiqueta);
        });
        return ojo;
    }

    public static void ponerLogo(JLabel label, int ancho, int alto) {
        ponerImagen(label, LOGO, ancho, alto, "MH");
    }

    static JLabel marcaAcceso() {
        JLabel marca = new JLabel("", SwingConstants.CENTER);
        ponerImagen(marca, MARCA_ACCESO, 240, 145, "Mobilia Haus");
        return marca;
    }

    private static void ponerImagen(JLabel label, BufferedImage imagen, int ancho, int alto, String texto) {
        if (imagen == null) {
            label.setText(texto);
            return;
        }
        double escala = Math.min((double) ancho / imagen.getWidth(), (double) alto / imagen.getHeight());
        label.setIcon(new ImageIcon(imagen.getScaledInstance((int) (imagen.getWidth() * escala),
                (int) (imagen.getHeight() * escala), Image.SCALE_SMOOTH)));
        label.setText("");
        label.getAccessibleContext().setAccessibleName(texto);
    }

    static JPanel encabezado(Usuario usuario, boolean amplio) {
        JPanel barra = new JPanel(new BorderLayout(20, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D dibujo = (Graphics2D) g.create();
                dibujo.setPaint(new GradientPaint(0, 0, new Color(10, 92, 91), getWidth(), getHeight(), new Color(8, 67, 70)));
                dibujo.fillRect(0, 0, getWidth(), getHeight());
                dibujo.dispose();
            }
        };
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(amplio ? 19 : 11, amplio ? 46 : 28, amplio ? 19 : 11, 28));
        JLabel marca = new JLabel();
        marca.setForeground(Color.WHITE);
        marca.setFont(fuente(Font.PLAIN, 25));
        ponerImagen(marca, MARCA, amplio ? 411 : 310, amplio ? 51 : 41, "Mobilia Haus · Muebles con estilo");
        barra.add(marca, BorderLayout.WEST);
        if (usuario != null) {
            String rol = usuario.getRol() == null ? "Sin rol" : usuario.getRol().getNombreRol();
            JLabel sesion = new JLabel("Usuario: " + usuario.getNombreUsuario() + "   |   Rol: " + rol);
            sesion.setIcon(icono("usuario", Color.WHITE, 21));
            sesion.setIconTextGap(12);
            sesion.setForeground(Color.WHITE);
            sesion.setFont(fuente(Font.BOLD, 13));
            barra.add(sesion, BorderLayout.EAST);
        }
        return barra;
    }

    static JPanel fondo(boolean mostrarSala) {
        return new JPanel(new BorderLayout(0, 10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D dibujo = (Graphics2D) g.create();
                suavizar(dibujo);
                int w = getWidth(), h = getHeight();
                dibujo.setPaint(new GradientPaint(w / 4f, 0, new Color(251, 243, 234), w, h, new Color(231, 218, 205)));
                dibujo.fillRect(0, 0, w, h);
                if (mostrarSala && SALA != null) {
                    Component barra = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.NORTH);
                    int arriba = barra == null ? 0 : barra.getHeight();
                    int alto = h - arriba;
                    int ancho = Math.max(w / 4, alto * SALA.getWidth() / SALA.getHeight());
                    int izquierda = w - ancho;
                    dibujo.drawImage(SALA, izquierda, arriba, ancho, alto, null);
                    int transicion = Math.max(1, ancho / 6);
                    dibujo.setPaint(new GradientPaint(izquierda, arriba, new Color(241, 229, 218),
                            izquierda + transicion, arriba, new Color(241, 229, 218, 0)));
                    dibujo.fillRect(izquierda, arriba, transicion, alto);
                }
                dibujo.dispose();
            }
        };
    }

    static JPanel titulo(String texto, int tamano, String simbolo) {
        JPanel bloque = new JPanel(new BorderLayout(0, 7));
        bloque.setOpaque(false);
        JPanel linea = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D dibujo = (Graphics2D) g.create();
                suavizar(dibujo);
                dibujo.setColor(VERDE);
                dibujo.fillRoundRect(0, 0, tamano >= 36 ? 66 : 49, 5, 5, 5);
                dibujo.dispose();
            }
        };
        linea.setOpaque(false);
        linea.setPreferredSize(new Dimension(70, 6));
        JLabel titulo = new JLabel(texto);
        titulo.setFont(fuente(Font.BOLD, tamano));
        titulo.setForeground(TINTA);
        if (simbolo != null) {
            titulo.setIcon(icono(simbolo, VERDE, 25));
            titulo.setIconTextGap(12);
        }
        bloque.add(linea, BorderLayout.NORTH);
        bloque.add(titulo, BorderLayout.CENTER);
        return bloque;
    }

    static void dimensionar(JFrame ventana, int ancho, int alto, boolean maximizar) {
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        ventana.setSize(Math.min(ancho, pantalla.width), Math.min(alto, pantalla.height));
        ventana.setLocationRelativeTo(null);
        if (maximizar) ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public static void prepararBoton(JButton boton, boolean principal) {
        decorarBoton(boton, principal ? PETROLEO : BLANCO, principal ? Color.WHITE : TINTA);
        boton.setIcon(icono(iconoAccion(boton.getText()), principal ? Color.WHITE : VERDE, 17));
    }

    static void prepararAlternativo(JButton boton, String simbolo, Color fondo, Color frente) {
        decorarBoton(boton, fondo, frente);
        boton.setIcon(icono(simbolo, frente, 18));
    }

    static void prepararModulo(JButton boton, String simbolo) {
        decorarBoton(boton, BLANCO, TINTA);
        boton.setHorizontalAlignment(SwingConstants.LEADING);
        boton.setFont(fuente(Font.BOLD, 17));
        boton.setIcon(new Icon() {
            @Override public int getIconWidth() { return 47; }
            @Override public int getIconHeight() { return 44; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D dibujo = (Graphics2D) g.create();
                suavizar(dibujo);
                dibujo.setColor(boton.isEnabled() ? MENTA : new Color(231, 226, 219));
                dibujo.fillRoundRect(x, y, 43, 43, 17, 17);
                dibujo.setColor(GRIS_BORDE);
                dibujo.drawLine(x + 47, y + 3, x + 47, y + 40);
                icono(simbolo, boton.isEnabled() ? PETROLEO : Color.GRAY, 27).paintIcon(c, dibujo, x + 8, y + 8);
                dibujo.dispose();
            }
        });
        boton.setIconTextGap(12);
        boton.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 27));
        boton.putClientProperty("flecha", true);
    }

    private static void decorarBoton(JButton boton, Color fondo, Color frente) {
        boton.setFont(fuente(Font.BOLD, 13));
        boton.setForeground(frente);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setRolloverEnabled(true);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(7, 10, 9, 10));
        boton.setIconTextGap(7);
        boton.setUI(new BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D dibujo = (Graphics2D) g.create();
                suavizar(dibujo);
                int w = c.getWidth() - 2, h = c.getHeight() - 3;
                Color base = !boton.isEnabled() ? new Color(235, 228, 219)
                        : boton.getModel().isPressed() ? fondo.darker() : fondo;
                Color inicio = base.equals(PETROLEO) ? VERDE : base.brighter();
                if (boton.getModel().isRollover() && boton.isEnabled()) inicio = inicio.brighter();
                dibujo.setColor(new Color(94, 62, 35, 26));
                dibujo.fillRoundRect(1, 3, w, h, 15, 15);
                dibujo.setPaint(new GradientPaint(0, 0, inicio, 0, h, base));
                dibujo.fillRoundRect(0, 0, w, h, 15, 15);
                dibujo.setColor(boton.hasFocus() ? VERDE : new Color(120, 106, 91, 45));
                dibujo.drawRoundRect(0, 0, w, h, 15, 15);
                if (Boolean.TRUE.equals(boton.getClientProperty("flecha"))) {
                    icono("siguiente", boton.isEnabled() ? VERDE : Color.GRAY, 15).paintIcon(c, dibujo, w - 22, (h - 15) / 2);
                }
                super.paint(dibujo, c);
                dibujo.dispose();
            }
        });
    }

    static void tarjeta(JComponent componente, String titulo, String simbolo) {
        componente.setOpaque(false);
        componente.setBorder(new AbstractBorder() {
            @Override public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(titulo == null ? 8 : 47, 12, 13, 12);
                return insets;
            }

            @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D dibujo = (Graphics2D) g.create(x, y, w, h);
                suavizar(dibujo);
                dibujo.setColor(new Color(95, 67, 44, 25));
                dibujo.fillRoundRect(2, 4, w - 4, h - 5, 20, 20);
                dibujo.setPaint(new GradientPaint(0, 0, new Color(255, 251, 245), 0, h, new Color(247, 239, 230)));
                dibujo.fillRoundRect(1, 0, w - 3, h - 4, 20, 20);
                dibujo.setColor(new Color(230, 219, 206));
                dibujo.drawRoundRect(1, 0, w - 3, h - 4, 20, 20);
                if (titulo != null) {
                    dibujo.setColor(MENTA);
                    dibujo.fillRoundRect(14, 11, 30, 30, 10, 10);
                    icono(simbolo, PETROLEO, 21).paintIcon(c, dibujo, 18, 15);
                    dibujo.setFont(fuente(Font.BOLD, 16));
                    dibujo.setColor(TINTA);
                    dibujo.drawString(titulo, 54, 31);
                }
                dibujo.dispose();
            }
        });
    }

    static JScrollPane desplazarFormulario(JPanel formulario) {
        Dimension dimension = formulario.getPreferredSize();
        formulario.setPreferredSize(null);
        class ContenidoFormulario extends JPanel implements Scrollable {
            ContenidoFormulario() {
                super(new BorderLayout());
                setOpaque(false);
                add(formulario, BorderLayout.CENTER);
            }

            @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 18; }
            @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
                return Math.max(18, visible.height - 18);
            }
            @Override public boolean getScrollableTracksViewportWidth() { return true; }
            @Override public boolean getScrollableTracksViewportHeight() {
                return getParent() instanceof JViewport viewport && viewport.getHeight() > getPreferredSize().height;
            }
        }
        GridBagConstraints espacio = new GridBagConstraints();
        espacio.gridx = 0;
        espacio.gridy = GridBagConstraints.RELATIVE;
        espacio.gridwidth = GridBagConstraints.REMAINDER;
        espacio.weighty = 1;
        espacio.fill = GridBagConstraints.VERTICAL;
        formulario.add(Box.createVerticalGlue(), espacio);
        JScrollPane scroll = new JScrollPane(new ContenidoFormulario(), ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        prepararDesplazamiento(scroll);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setPreferredSize(dimension);
        return scroll;
    }

    static JScrollPane tablaEnTarjeta(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setColumnHeaderView(tabla.getTableHeader());
        scroll.getViewport().setBackground(BLANCO);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, new JPanel() {
            @Override public Color getBackground() { return MENTA; }
        });
        scroll.setBorder(BorderFactory.createEmptyBorder());
        prepararDesplazamiento(scroll);
        return scroll;
    }

    static JPanel marcoTabla(JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout());
        tarjeta(panel, null, null);
        panel.add(tablaEnTarjeta(tabla), BorderLayout.CENTER);
        return panel;
    }

    static JPanel seccionTabla(String texto, String simbolo, JTable tabla, JComponent pie) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        tarjeta(panel, null, null);
        JLabel titulo = new JLabel(texto, icono(simbolo, Color.WHITE, 20), SwingConstants.LEADING);
        titulo.setOpaque(true);
        titulo.setBackground(PETROLEO);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(fuente(Font.BOLD, 14));
        titulo.setIconTextGap(9);
        titulo.setBorder(BorderFactory.createEmptyBorder(8, 11, 8, 11));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(tablaEnTarjeta(tabla), BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    static void prepararDesplazamiento(JScrollPane scroll) {
        scroll.setViewportBorder(null);
        for (JScrollBar barra : new JScrollBar[]{scroll.getVerticalScrollBar(), scroll.getHorizontalScrollBar()}) {
            barra.setUI(new BasicScrollBarUI() {
                @Override protected JButton createDecreaseButton(int orientation) { return sinFlecha(); }
                @Override protected JButton createIncreaseButton(int orientation) { return sinFlecha(); }

                private JButton sinFlecha() {
                    JButton boton = new JButton();
                    boton.setPreferredSize(new Dimension(0, 0));
                    return boton;
                }

                @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                    g.setColor(BLANCO);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }

                @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                    if (r.isEmpty() || !c.isEnabled()) return;
                    Graphics2D dibujo = (Graphics2D) g.create();
                    suavizar(dibujo);
                    dibujo.setColor(isDragging ? VERDE : new Color(173, 197, 186));
                    dibujo.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                    dibujo.dispose();
                }
            });
            barra.setPreferredSize(new Dimension(11, 11));
        }
    }

    static void estilizarCampos(Container contenedor) {
        for (Component c : contenedor.getComponents()) {
            if (c instanceof JTextComponent campo && !(campo instanceof JEditorPane)) {
                campo.setForeground(TINTA);
                campo.setBackground(new Color(254, 250, 245));
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GRIS_BORDE, 1, true),
                        BorderFactory.createEmptyBorder(3, 7, 3, 7)));
            } else if (c instanceof JComboBox<?> combo) {
                combo.setBackground(BLANCO);
                combo.setForeground(TINTA);
                combo.setBorder(BorderFactory.createLineBorder(GRIS_BORDE, 1, true));
                combo.setUI(new BasicComboBoxUI() {
                    @Override protected JButton createArrowButton() {
                        JButton flecha = new JButton(icono("abajo", VERDE, 14));
                        flecha.setBackground(BLANCO);
                        flecha.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                        flecha.setContentAreaFilled(false);
                        return flecha;
                    }
                });
                continue;
            }
            if (c instanceof Container hijo) estilizarCampos(hijo);
        }
    }

    static void prepararPestanas(JTabbedPane tabs) {
        tabs.setOpaque(true);
        tabs.setBackground(FONDO);
        tabs.setFont(fuente(Font.BOLD, 13));
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(9, 15, 9, 15);
                contentBorderInsets = new Insets(1, 0, 0, 0);
            }

            @Override protected void paintTabBackground(Graphics g, int placement, int index,
                    int x, int y, int w, int h, boolean selected) {
                Graphics2D dibujo = (Graphics2D) g.create();
                suavizar(dibujo);
                dibujo.setColor(selected ? PETROLEO : BLANCO);
                dibujo.fillRoundRect(x, y + 1, w - 3, h + 2, 13, 13);
                dibujo.dispose();
            }

            @Override protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics,
                    int index, String title, Rectangle bounds, boolean selected) {
                g.setFont(font);
                g.setColor(selected ? Color.WHITE : TINTA);
                g.drawString(title, bounds.x, bounds.y + metrics.getAscent());
            }

            @Override protected void paintIcon(Graphics g, int placement, int index,
                    Icon icon, Rectangle bounds, boolean selected) {
                if (icon != null) {
                    String nombre = tabPane.getTitleAt(index);
                    String simbolo = nombre.contains("Venta") ? "carrito"
                            : nombre.contains("Alertas") ? "lista" : "inventario";
                    icono(simbolo, selected ? Color.WHITE : VERDE, icon.getIconWidth())
                            .paintIcon(tabPane, g, bounds.x, bounds.y);
                }
            }

            @Override protected void paintTabBorder(Graphics g, int p, int i, int x, int y, int w, int h, boolean s) {}
            @Override protected void paintContentBorder(Graphics g, int placement, int selectedIndex) {}
        });
    }

    public static void configurarTabla(JTable tabla) {
        tabla.setRowHeight(28);
        tabla.setFont(fuente(Font.PLAIN, 12));
        tabla.setForeground(TINTA);
        tabla.setBackground(BLANCO);
        tabla.setSelectionBackground(new Color(210, 231, 222));
        tabla.setSelectionForeground(TINTA);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(seleccionada ? t.getSelectionBackground()
                        : fila % 2 == 0 ? BLANCO : new Color(248, 241, 233));
                String texto = valor == null ? "" : valor.toString();
                setToolTipText(texto.isBlank() ? null : texto);
                if (t.getColumnName(columna).equalsIgnoreCase("Precio Unit.") && valor instanceof Number precio) {
                    setText(java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US).format(precio));
                }
                if (t.getColumnName(columna).equalsIgnoreCase("Estado") && !texto.isBlank()) {
                    setForeground(TINTA);
                    return new JLabel(texto, SwingConstants.CENTER) {
                        { setFont(fuente(Font.BOLD, 10)); setToolTipText(texto); }
                        @Override protected void paintComponent(Graphics g) {
                            Graphics2D dibujo = (Graphics2D) g.create();
                            suavizar(dibujo);
                            dibujo.setColor(seleccionada ? t.getSelectionBackground()
                                    : fila % 2 == 0 ? BLANCO : new Color(248, 241, 233));
                            dibujo.fillRect(0, 0, getWidth(), getHeight());
                            switch (texto.toUpperCase(java.util.Locale.ROOT)) {
                                case "DISPONIBLE", "AUTORIZADO", "CONFIRMADA", "ENTREGADO", "ACTIVO" -> {
                                    dibujo.setColor(new Color(213, 235, 222));
                                    setForeground(new Color(15, 86, 66));
                                }
                                case "RECHAZADO", "AGOTADO" -> {
                                    dibujo.setColor(new Color(249, 216, 212));
                                    setForeground(new Color(118, 46, 42));
                                }
                                default -> {
                                    dibujo.setColor(new Color(235, 225, 212));
                                    setForeground(TINTA);
                                }
                            }
                            int ancho = Math.min(getWidth() - 2, getFontMetrics(getFont()).stringWidth(texto) + 15);
                            dibujo.fillRoundRect((getWidth() - ancho) / 2, 4, ancho, getHeight() - 8, 15, 15);
                            dibujo.dispose();
                            super.paintComponent(g);
                        }
                    };
                }
                return this;
            }
        });
        JTableHeader header = tabla.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(0, 31));
            header.setDefaultRenderer((t, valor, s, f, fila, col) -> {
                JLabel l = new JLabel(String.valueOf(valor));
                l.setOpaque(true);
                l.setFont(fuente(Font.BOLD, 11));
                l.setForeground(new Color(29, 56, 51));
                l.setBackground(MENTA);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
                l.setToolTipText(l.getText());
                return l;
            });
        }
    }

    static void anchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    private static String iconoAccion(String texto) {
        if (texto == null) return "siguiente";
        String t = texto.toLowerCase(java.util.Locale.ROOT);
        if (t.contains("buscar")) return "buscar";
        if (t.contains("guardar")) return "guardar";
        if (t.contains("actualizar") || t.contains("refrescar")) return "refrescar";
        if (t.contains("limpiar") || t.contains("vaciar")) return "borrar";
        if (t.contains("salir") || t.contains("cerrar")) return "salir";
        if (t.contains("ingresar")) return "entrar";
        if (t.contains("pago")) return "pago";
        if (t.contains("aprobar") || t.contains("confirmar")) return "aprobar";
        if (t.contains("comprobante") || t.contains("reglas")) return "documento";
        if (t.contains("agregar")) return "mas";
        return "lista";
    }

    private static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    static Icon icono(String tipo, Color color, int tamano) {
        return new Icon() {
            @Override public int getIconWidth() { return tamano; }
            @Override public int getIconHeight() { return tamano; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D d = (Graphics2D) g.create();
                suavizar(d);
                d.translate(x, y);
                d.scale(tamano / 24d, tamano / 24d);
                d.setColor(color);
                d.setStroke(new BasicStroke(1.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (tipo) {
                    case "eliminar" -> {
                        trazo(d, 4, 6, 20, 6);
                        trazo(d, 9, 6, 9, 3, 15, 3, 15, 6);
                        trazo(d, 6, 6, 7, 21, 17, 21, 18, 6);
                        trazo(d, 10, 10, 10, 17);
                        trazo(d, 14, 10, 14, 17);
                    }
                    case "buscar" -> { d.drawOval(3, 3, 12, 12); trazo(d, 13, 13, 21, 21); }
                    case "usuario", "clientes", "ajustes" -> {
                        d.drawOval(8, 3, 8, 8); d.drawArc(4, 13, 16, 13, 0, 180);
                        if (!tipo.equals("usuario")) { d.drawArc(1, 6, 6, 6, 65, 235); d.drawArc(0, 13, 9, 10, 105, 90); }
                    }
                    case "candado" -> { d.drawRoundRect(5, 10, 14, 11, 3, 3); d.drawArc(8, 3, 8, 12, 0, 180); trazo(d, 12, 14, 12, 17); }
                    case "ojo", "ocultar" -> {
                        d.drawOval(3, 6, 18, 12); d.drawOval(9, 9, 6, 6);
                        if (tipo.equals("ocultar")) trazo(d, 3, 22, 22, 3);
                    }
                    case "caja", "inventario" -> {
                        trazo(d, 3, 7, 12, 2, 21, 7, 21, 17, 12, 22, 3, 17, 3, 7, 12, 12, 21, 7);
                        trazo(d, 12, 12, 12, 22); trazo(d, 7, 5, 17, 10, 17, 14);
                    }
                    case "sofa" -> {
                        d.drawRoundRect(5, 3, 14, 12, 5, 5);
                        trazo(d, 4, 9, 2, 11, 4, 19, 20, 19, 22, 11, 20, 9, 17, 10, 17, 15, 7, 15, 7, 10, 4, 9);
                        trazo(d, 6, 19, 6, 22); trazo(d, 18, 19, 18, 22);
                    }
                    case "carrito" -> {
                        trazo(d, 1, 3, 4, 3, 7, 16, 19, 16, 22, 7, 5, 7);
                        d.drawOval(7, 19, 3, 3); d.drawOval(17, 19, 3, 3);
                    }
                    case "camion" -> {
                        trazo(d, 1, 5, 15, 5, 15, 17, 3, 17, 3, 12);
                        trazo(d, 15, 8, 19, 8, 23, 12, 23, 17, 15, 17);
                        trazo(d, 1, 9, 8, 9); d.drawOval(5, 16, 5, 5); d.drawOval(17, 16, 5, 5);
                    }
                    case "grafico" -> { d.drawRect(3, 14, 4, 7); d.drawRect(10, 9, 4, 12); d.drawRect(17, 3, 4, 18); }
                    case "guardar" -> {
                        trazo(d, 3, 3, 18, 3, 21, 6, 21, 21, 3, 21, 3, 3);
                        trazo(d, 7, 3, 7, 9, 17, 9, 17, 3); d.drawRect(7, 13, 10, 8);
                    }
                    case "documento" -> {
                        trazo(d, 5, 3, 14, 3, 19, 8, 19, 21, 5, 21, 5, 3);
                        trazo(d, 14, 3, 14, 8, 19, 8); trazo(d, 8, 12, 16, 12); trazo(d, 8, 16, 16, 16);
                    }
                    case "refrescar" -> { d.drawArc(4, 4, 16, 16, 38, 280); trazo(d, 20, 2, 20, 8, 14, 8); }
                    case "borrar" -> {
                        trazo(d, 4, 6, 20, 6); trazo(d, 8, 6, 8, 3, 16, 3, 16, 6);
                        trazo(d, 6, 6, 7, 21, 17, 21, 18, 6); trazo(d, 10, 10, 10, 17); trazo(d, 14, 10, 14, 17);
                    }
                    case "salir", "entrar" -> {
                        trazo(d, 14, 4, 5, 4, 5, 20, 14, 20);
                        trazo(d, 10, 12, 22, 12); trazo(d, 17, 7, 22, 12, 17, 17);
                    }
                    case "pago" -> { d.drawRoundRect(2, 5, 20, 14, 4, 4); trazo(d, 2, 10, 22, 10); trazo(d, 5, 15, 10, 15); }
                    case "aprobar" -> trazo(d, 3, 12, 9, 18, 21, 5);
                    case "rechazar" -> { trazo(d, 5, 5, 19, 19); trazo(d, 19, 5, 5, 19); }
                    case "mas" -> { trazo(d, 4, 12, 20, 12); trazo(d, 12, 4, 12, 20); }
                    case "anterior" -> trazo(d, 15, 5, 8, 12, 15, 19);
                    case "abajo" -> trazo(d, 5, 9, 12, 16, 19, 9);
                    case "siguiente" -> trazo(d, 9, 5, 16, 12, 9, 19);
                    default -> { trazo(d, 7, 6, 21, 6); trazo(d, 7, 12, 21, 12); trazo(d, 7, 18, 21, 18);
                        d.fillOval(2, 5, 2, 2); d.fillOval(2, 11, 2, 2); d.fillOval(2, 17, 2, 2); }
                }
                d.dispose();
            }
        };
    }

    private static void trazo(Graphics2D g, int... puntos) {
        Path2D path = new Path2D.Double();
        path.moveTo(puntos[0], puntos[1]);
        for (int i = 2; i < puntos.length; i += 2) path.lineTo(puntos[i], puntos[i + 1]);
        g.draw(path);
    }
}
