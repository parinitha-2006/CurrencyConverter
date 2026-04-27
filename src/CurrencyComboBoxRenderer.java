import java.awt.*;
import java.net.URI;
import java.net.URL;  // Add this import at the top
import java.util.HashMap;  // Add this import at the top
import java.util.Map;
import javax.swing.*;


public class CurrencyComboBoxRenderer extends JLabel implements ListCellRenderer<String> {

    private Map<String, ImageIcon> iconCache = new HashMap<>();
    private Map<String, String> currencyToCountry;
    private static final String FLAG_URL_TEMPLATE = "https://flagcdn.com/w40/%s.png";

    public CurrencyComboBoxRenderer(Map<String, String> currencyToCountry) {
        this.currencyToCountry = currencyToCountry;
        setOpaque(true);
    }

    private ImageIcon getFlagIcon(String currencyCode) {
        if (iconCache.containsKey(currencyCode)) {
            return iconCache.get(currencyCode);
        }

        String countryCode = currencyToCountry.get(currencyCode);
        if (countryCode == null) {
            iconCache.put(currencyCode, null);
            return null;
        }

        try {
            URL url = new URI(String.format(FLAG_URL_TEMPLATE, countryCode.toLowerCase())).toURL();
            ImageIcon icon = new ImageIcon(url);
            iconCache.put(currencyCode, icon);
            return icon;
        } catch (Exception e) {
            iconCache.put(currencyCode, null);
            return null;
        }
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends String> list,
                                                  String value,
                                                  int index,
                                                  boolean isSelected,
                                                  boolean cellHasFocus) {
        if (value == null) {
            setText("");
            setIcon(null);
            return this;
        }

        String currencyCode = value.split(" - ")[0];
        setText(value);
        ImageIcon icon = getFlagIcon(currencyCode);
        setIcon(icon);

        if (isSelected) {
            setBackground(list.getSelectionBackground());
            setForeground(list.getSelectionForeground());
        } else {
            setBackground(list.getBackground());
            setForeground(list.getForeground());
        }
        setFont(list.getFont());
        return this;
    }
}
