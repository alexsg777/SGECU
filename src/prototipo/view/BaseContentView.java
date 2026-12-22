package prototipo.view;

import java.awt.BorderLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public abstract class BaseContentView extends JPanel implements ContentView {
    private final String title;
    private final String subtitle;
    private final JPanel body;

    protected BaseContentView(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
        setOpaque(false);
        setLayout(new BorderLayout());

        body = UiFactory.page();

        JLabel lblTitulo = UiFactory.title(title);
        body.add(UiFactory.alaIzquierda(lblTitulo));

        if (subtitle != null && !subtitle.isBlank()) {
            UiFactory.addGap(body, 4);
            JLabel lblSubtitulo = UiFactory.subtitle(subtitle);
            body.add(UiFactory.alaIzquierda(lblSubtitulo));
        }

        UiFactory.addGap(body, 22);

        add(body, BorderLayout.CENTER);
    }

    protected JPanel body() {
        return body;
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public String subtitle() {
        return subtitle;
    }

    @Override
    public JComponent component() {
        return this;
    }
}