import java.awt.event.*;
import java.util.Vector;
import javax.swing.*;

public class SearchableComboBox extends JComboBox<String> {
    private final Vector<String> items;

    public SearchableComboBox(String[] items) {
        super(items);
        this.items = new Vector<>();
        for (String item : items) {
            this.items.add(item);
        }
        setEditable(true);
        final JTextField textField = (JTextField) getEditor().getEditorComponent();
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                SwingUtilities.invokeLater(() -> {
                    String text = textField.getText();
                    if (text.isEmpty()) {
                        setModel(new DefaultComboBoxModel<>(SearchableComboBox.this.items));
                        hidePopup();
                    } else {
                        Vector<String> filtered = new Vector<>();
                        for (String item : SearchableComboBox.this.items) {
                            if (item.toLowerCase().contains(text.toLowerCase())) {
                                filtered.add(item);
                            }
                        }
                        if (filtered.size() > 0) {
                            setModel(new DefaultComboBoxModel<>(filtered));
                            setSelectedItem(text);
                            showPopup();
                        } else {
                            hidePopup();
                        }
                    }
                });
            }
        });
    }
}
