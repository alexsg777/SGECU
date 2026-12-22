package prototipo.view;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class AutoCompletadorExcel {

    public static void aplicar(JTextField textField, List<String> opciones) {
        AbstractDocument doc = (AbstractDocument) textField.getDocument();

        doc.setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                super.insertString(fb, offset, string, attr);
                buscarYSugerir(fb, textField, opciones);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                super.replace(fb, offset, length, text, attrs);
                // Si el usuario está borrando (text es vacío), no autocompletar
                if (text != null && !text.isEmpty()) {
                    buscarYSugerir(fb, textField, opciones);
                }
            }
        });

        // Al presionar Enter, TAB o Flecha Derecha, confirmar la sugerencia
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || 
                    e.getKeyCode() == KeyEvent.VK_TAB || 
                    e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    
                    textField.setCaretPosition(textField.getText().length());
                }
            }
        });
    }

    private static void buscarYSugerir(DocumentFilter.FilterBypass fb, JTextField textField, List<String> opciones) {
        try {
            String textoActual = fb.getDocument().getText(0, fb.getDocument().getLength());
            if (textoActual.isEmpty()) return;

            for (String opcion : opciones) {
                if (opcion.toLowerCase().startsWith(textoActual.toLowerCase())) {
                    int longitudUsuario = textoActual.length();
                    
                    // Reemplaza el texto con la sugerencia completa
                    fb.replace(0, fb.getDocument().getLength(), opcion, null);
                    
                    // Deja en azul la parte sugerida
                    textField.setSelectionStart(longitudUsuario);
                    textField.setSelectionEnd(opcion.length());
                    break;
                }
            }
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }
}