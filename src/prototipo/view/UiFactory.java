package prototipo.view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public final class UiFactory {

    private static final Color VERDE_HOVER = new Color(0, 150, 64);

    private UiFactory() {
    }

    static class RoundedButton extends JButton {

        private final int radius;

        RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedPanel extends JPanel {

        private final int radius;

        RoundedPanel(LayoutManager layout, int radius) {
            super(layout);
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedTextField extends JTextField {

        private final int radius;

        RoundedTextField(int radius) {
            this.radius = radius;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedLabel extends JLabel {

        private final int radius;

        RoundedLabel(String text, int radius) {
            super(text);
            this.radius = radius;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton roundedButton(String text, int radius) {
        JButton button = new RoundedButton(text, radius);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBackground(new Color(0, 0, 0, 0));
        return button;
    }

    private static BufferedImage escaladoAltaCalidad(Image origen, int anchoObjetivo, int altoObjetivo) {
        BufferedImage actual = aBufferedImage(origen);
        int w = actual.getWidth();
        int h = actual.getHeight();

        while (w / 2 >= anchoObjetivo && h / 2 >= altoObjetivo) {
            w = Math.max(anchoObjetivo, w / 2);
            h = Math.max(altoObjetivo, h / 2);
            actual = dibujarEscalado(actual, w, h);
        }
        return dibujarEscalado(actual, anchoObjetivo, altoObjetivo);
    }

    private static BufferedImage dibujarEscalado(BufferedImage origen, int w, int h) {
        BufferedImage salida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = salida.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        g2.drawImage(origen, 0, 0, w, h, null);
        g2.dispose();
        return salida;
    }

    private static BufferedImage aBufferedImage(Image img) {
        if (img instanceof BufferedImage) {
            return (BufferedImage) img;
        }
        BufferedImage buffer = new BufferedImage(
                Math.max(1, img.getWidth(null)), Math.max(1, img.getHeight(null)), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = buffer.createGraphics();
        g2.drawImage(img, 0, 0, null);
        g2.dispose();
        return buffer;
    }

    private static ImageIcon iconoMultiResolucion(Image origen, int size) {
        BufferedImage x1 = escaladoAltaCalidad(origen, size, size);
        BufferedImage x2 = escaladoAltaCalidad(origen, size * 2, size * 2);
        BufferedImage x3 = escaladoAltaCalidad(origen, size * 3, size * 3);
        return new ImageIcon(new BaseMultiResolutionImage(0, x1, x2, x3));
    }

    public static ImageIcon iconoEscalado(String resourcePath, int size) {
        URL url = UiFactory.class.getResource(resourcePath);
        if (url == null) {
            return null;
        }
        try {
            BufferedImage original = ImageIO.read(url);
            return iconoMultiResolucion(original, size);
        } catch (IOException e) {
            return null;
        }
    }

    public static JLabel logo(String path, int width, int height) {
        URL imgUrl = UiFactory.class.getResource(path);
        if (imgUrl != null) {
            try {
                BufferedImage original = ImageIO.read(imgUrl);
                int size = Math.max(width, height);
                return new JLabel(iconoMultiResolucion(original, size));
            } catch (IOException e) {
            }
        }

        JLabel fallback = new JLabel("UT", SwingConstants.CENTER);
        fallback.setPreferredSize(new Dimension(width, height));
        fallback.setOpaque(true);
        fallback.setBackground(new Color(44, 52, 60));
        fallback.setForeground(Color.WHITE);
        return fallback;
    }

    public static ImageIcon icon(String path, int size) {
        URL imgUrl = UiFactory.class.getResource(path);
        if (imgUrl == null) {
            return null;
        }
        try {
            BufferedImage original = ImageIO.read(imgUrl);
            return iconoMultiResolucion(original, size);
        } catch (IOException e) {
            return null;
        }
    }

    public static ImageIcon icon(String path, int size, Color tinte) {
        URL imgUrl = UiFactory.class.getResource(path);
        if (imgUrl == null) {
            return null;
        }
        BufferedImage original;
        try {
            original = ImageIO.read(imgUrl);
        } catch (IOException e) {
            return null;
        }

        BufferedImage buffer = new BufferedImage(
                original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = buffer.createGraphics();
        g2.drawImage(original, 0, 0, null);
        g2.dispose();

        for (int y = 0; y < buffer.getHeight(); y++) {
            for (int x = 0; x < buffer.getWidth(); x++) {
                int argb = buffer.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha > 0) {
                    int nuevoArgb = (alpha << 24) | (tinte.getRed() << 16) | (tinte.getGreen() << 8) | tinte.getBlue();
                    buffer.setRGB(x, y, nuevoArgb);
                }
            }
        }

        return iconoMultiResolucion(buffer, size);
    }

    public static JButton primaryButton(String text) {
        JButton button = new RoundedButton(text, UiTheme.RADIUS);
        button.setFont(UiTheme.MEDIUM_BOLD);
        button.setForeground(Color.WHITE);
        button.setBackground(UiTheme.PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(UiTheme.roundedBorder(null, UiTheme.RADIUS, 10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        addHoverEffect(button, UiTheme.PRIMARY, Color.WHITE);

        if (text != null && text.toLowerCase().contains("guardar")) {
            ImageIcon iconoGuardar = icon("/prototipo/view/icon_guardar.png", 20, Color.WHITE);
            if (iconoGuardar != null) {
                button.setIcon(iconoGuardar);
                button.setIconTextGap(8);
            }
        }

        return button;
    }

    public static void setIconMas(JButton boton) {
        ImageIcon iconoMas = icon("/prototipo/view/icon_mas.png", 20, Color.WHITE);
        if (iconoMas != null) {
            boton.setIcon(iconoMas);
            boton.setIconTextGap(8);
        }
    }

    public static JButton secondaryButton(String text) {
        JButton button = new RoundedButton(text, UiTheme.RADIUS);
        button.setFont(UiTheme.MEDIUM_BOLD);
        button.setForeground(UiTheme.PRIMARY);
        button.setBackground(new Color(247, 248, 250));
        button.setFocusPainted(false);
        button.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 9, 16, 9, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        addHoverEffect(button, new Color(247, 248, 250), UiTheme.PRIMARY);

        if (text != null && (text.toLowerCase().contains("editar") || text.toLowerCase().contains("modificar"))) {
            ImageIcon iconoEditar = icon("/prototipo/view/icon_editar.png", 20, UiTheme.PRIMARY);
            if (iconoEditar != null) {
                button.setIcon(iconoEditar);
                button.setIconTextGap(8);
            }
        }

        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = new RoundedButton(text, UiTheme.RADIUS);
        button.setFont(UiTheme.MEDIUM_BOLD);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBackground(new Color(200, 40, 40));
        button.setFocusPainted(false);
        button.setBorder(UiTheme.roundedBorder(null, UiTheme.RADIUS, 10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (text != null && text.toLowerCase().contains("eliminar")) {
            ImageIcon iconoEliminar = icon("/prototipo/view/icon_eliminar.png", 20, Color.WHITE);
            if (iconoEliminar != null) {
                button.setIcon(iconoEliminar);
                button.setIconTextGap(8);
            }
        }

        return button;
    }

    private static void addHoverEffect(JButton btn, Color bgOriginal, Color fgOriginal) {
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(VERDE_HOVER);
                btn.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(bgOriginal);
                btn.setForeground(fgOriginal);
            }
        });
    }

    public static ImageIcon tintedIcon(String resourcePath, Color color, int size) {
        URL url = UiFactory.class.getResource(resourcePath);
        if (url == null) {
            return null;
        }
        try {
            BufferedImage original = ImageIO.read(url);
            BufferedImage teñida = new BufferedImage(
                    original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = teñida.createGraphics();
            g2.drawImage(original, 0, 0, null);
            g2.setComposite(AlphaComposite.SrcIn);
            g2.setColor(color);
            g2.fillRect(0, 0, original.getWidth(), original.getHeight());
            g2.dispose();
            return iconoMultiResolucion(teñida, size);
        } catch (IOException e) {
            return null;
        }
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.TITLE);
        l.setForeground(UiTheme.TEXT);
        l.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel subtitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.SMALL);
        l.setForeground(UiTheme.MUTED);
        l.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(UiTheme.SECTION);
        l.setForeground(UiTheme.MUTED);
        l.setHorizontalAlignment(SwingConstants.LEFT);
        l.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JPanel page() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(UiTheme.padded(20, 20, 24, 20));
        return panel;
    }

    public static JPanel section(String title) {
        JPanel panel = new RoundedPanel(new BorderLayout(0, 12), UiTheme.RADIUS);
        panel.setBackground(UiTheme.SURFACE);
        panel.setBorder(UiTheme.panelBorder());
        if (title != null && !title.isBlank()) {
            panel.add(sectionTitle(title), BorderLayout.NORTH);
        }
        return panel;
    }

    public static JPanel card() {
        JPanel panel = new RoundedPanel(new BorderLayout(), UiTheme.RADIUS);
        panel.setBackground(UiTheme.SURFACE);
        panel.setBorder(UiTheme.panelBorder());
        return panel;
    }

    public static JTextField textField() {
        JTextField field = new RoundedTextField(UiTheme.RADIUS);
        field.setFont(UiTheme.BASE);
        field.setOpaque(false);
        field.setBackground(Color.WHITE);
        field.setForeground(UiTheme.TEXT);
        field.setBorder(UiTheme.fieldBorder());
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 38));
        return field;
    }

    public static JTextField textField(String text) {
        JTextField field = textField();
        field.setText(text);
        return field;
    }

    public static JComboBox<String> combo(String... values) {
        JComboBox<String> combo = new JComboBox<>(values);
        combo.setFont(UiTheme.BASE);
        combo.setBackground(Color.WHITE);
        combo.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 4, 8, 4, 8));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 38));
        return combo;
    }

    public static JPanel formRow(JComponent... fields) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        for (int i = 0; i < fields.length; i++) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = i;
            gbc.gridy = 0;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(0, i == 0 ? 0 : 10, 0, 0);
            row.add(fields[i], gbc);
        }

        return row;
    }

    public static JPanel fieldBlock(String label, JComponent field) {
        JPanel block = new JPanel(new BorderLayout(0, 5));
        block.setOpaque(false);
        block.add(sectionTitle(label), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    public static JTable table(String[] columns, Object[][] rows) {
        DefaultTableModel model = new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        estilarTabla(table);
        return table;
    }

    public static void estilarTabla(JTable table) {
        table.setFont(UiTheme.BASE);
        table.setForeground(UiTheme.TEXT);
        table.setBackground(Color.WHITE);
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(UiTheme.TABLE_GRID);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(UiTheme.MEDIUM_BOLD);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);

                setBackground(UiTheme.TABLE_HEADER_BG);
                setForeground(UiTheme.TABLE_HEADER_FG);
                setFont(UiTheme.MEDIUM_BOLD);
                setHorizontalAlignment(SwingConstants.LEFT);
                setOpaque(true);

                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, UiTheme.TABLE_HEADER_BORDER),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                return this;
            }
        };

        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(UiTheme.TABLE_SELECTED_BG);
                    c.setForeground(UiTheme.TABLE_SELECTED_FG);
                } else {
                    c.setBackground((row % 2 == 0) ? Color.WHITE : UiTheme.TABLE_ROW_ALT);
                    c.setForeground(UiTheme.TEXT);
                }

                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        };

        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JScrollPane scroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 1, 1, 1, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static void addGap(JPanel panel, int height) {
        panel.add(Box.createVerticalStrut(height));
    }

    public static void fijarAltura(JComponent componente) {
        int alto = componente.getPreferredSize().height;
        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
    }

    public static JPanel alaIzquierda(JComponent componente) {
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setOpaque(false);
        envoltura.add(componente, BorderLayout.WEST);
        fijarAltura(envoltura);
        return envoltura;
    }

    public static JPanel horizontal(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        for (Component c : components) {
            panel.add(c);
        }
        return panel;
    }

    public static JPanel buttonBar(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        for (JButton b : buttons) {
            panel.add(b);
        }
        return panel;
    }

    public static JPanel twoColumns(JComponent left, JComponent right, double leftWeight) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0;
        l.weightx = leftWeight;
        l.weighty = 1;
        l.fill = GridBagConstraints.BOTH;
        l.insets = new Insets(0, 0, 0, 10);

        GridBagConstraints r = new GridBagConstraints();
        r.gridx = 1;
        r.weightx = 1 - leftWeight;
        r.weighty = 1;
        r.fill = GridBagConstraints.BOTH;

        panel.add(left, l);
        panel.add(right, r);

        return panel;
    }

    public static void fijarAnchosColumnas(JTable table, int... anchos) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        for (int i = 0; i < anchos.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public static JLabel badge(String text) {
        JLabel label = new RoundedLabel(text, UiTheme.RADIUS_PILL);
        label.setFont(UiTheme.SMALL_BOLD);
        label.setForeground(UiTheme.PRIMARY);
        label.setOpaque(false);
        label.setBackground(UiTheme.BADGE);
        label.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }
}