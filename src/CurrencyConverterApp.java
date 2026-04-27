import java.awt.*;
import java.net.URI;
import java.net.URL;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

public class CurrencyConverterApp extends JFrame {
    private JComboBox<String> fromCombo;
    private JComboBox<String> toCombo;
    private JTextField amountField;
    private JLabel resultLabel;
    private JTextArea trendOutput;
    private JComboBox<String> trendCombo;
    private JTextArea predictionOutput;
    private JComboBox<String> predictCombo;

    // Cached maps
    private Map<String, String> codeToName = CurrencyUtils.getCurrencyFullNames();
    private Map<String, Double> exchangeRates;

    public CurrencyConverterApp() {
        setTitle("Currency Converter");
        setSize(650, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Load exchange rates once at startup
        try {
            exchangeRates = ExchangeRateAPI.fetchLatestRates();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Failed to fetch latest rates: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            exchangeRates = new HashMap<>();
        }

        // ============== 1) Converter Tab ==============
        JPanel converterPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // From JComboBox (show full names) + flag
        fromCombo = new JComboBox<>(buildDisplayArray());
        JLabel fromFlag = new JLabel();
        updateFlagIcon(fromFlag, getSelectedCode(fromCombo));

        gbc.gridx = 0; gbc.gridy = 0;
        converterPanel.add(new JLabel("From:"), gbc);

        gbc.gridx = 1;
        converterPanel.add(fromCombo, gbc);

        gbc.gridx = 2;
        fromFlag.setPreferredSize(new Dimension(40, 24));
        converterPanel.add(fromFlag, gbc);

        // To JComboBox (show full names) + flag
        toCombo = new JComboBox<>(buildDisplayArray());
        JLabel toFlag = new JLabel();
        updateFlagIcon(toFlag, getSelectedCode(toCombo));

        gbc.gridx = 0; gbc.gridy = 1;
        converterPanel.add(new JLabel("To:"), gbc);

        gbc.gridx = 1;
        converterPanel.add(toCombo, gbc);

        gbc.gridx = 2;
        toFlag.setPreferredSize(new Dimension(40, 24));
        converterPanel.add(toFlag, gbc);

        // Amount field
        amountField = new JTextField("1", 10);
        gbc.gridx = 0; gbc.gridy = 2;
        converterPanel.add(new JLabel("Amount:"), gbc);

        gbc.gridx = 1;
        converterPanel.add(amountField, gbc);

        // Convert button and result label
        JButton convertBtn = new JButton("Convert");
        resultLabel = new JLabel("= 0.00");

        gbc.gridx = 0; gbc.gridy = 3;
        converterPanel.add(convertBtn, gbc);

        gbc.gridx = 1;
        converterPanel.add(resultLabel, gbc);

        // Listeners to update flags or recalc
        fromCombo.addActionListener(e -> updateFlagIcon(fromFlag, getSelectedCode(fromCombo)));
        toCombo.addActionListener(e -> updateFlagIcon(toFlag, getSelectedCode(toCombo)));
        convertBtn.addActionListener(e -> doConversion());

        // ============== 2) Trends Tab ==============
        JPanel trendsPanel = new JPanel(new BorderLayout(8, 8));
        JPanel trendsTop = new JPanel();
        trendCombo = new JComboBox<>(codeToName.keySet().toArray(new String[0]));
        JButton showTrendsBtn = new JButton("Show Trends");
        trendOutput = new JTextArea(8, 50);
        trendOutput.setEditable(false);

        trendsTop.add(new JLabel("Currency:"));
        trendsTop.add(trendCombo);
        trendsTop.add(showTrendsBtn);

        trendsPanel.add(trendsTop, BorderLayout.NORTH);
        trendsPanel.add(new JScrollPane(trendOutput), BorderLayout.CENTER);

        showTrendsBtn.addActionListener(e -> showHistoricalTrends());

        // ============== 3) AI Predictions Tab ==============
        JPanel aiPanel = new JPanel(new BorderLayout(8, 8));
        JPanel aiTop = new JPanel();
        predictCombo = new JComboBox<>(codeToName.keySet().toArray(new String[0]));
        JButton predictBtn = new JButton("Predict");
        predictionOutput = new JTextArea(6, 50);
        predictionOutput.setEditable(false);

        aiTop.add(new JLabel("Currency:"));
        aiTop.add(predictCombo);
        aiTop.add(predictBtn);

        aiPanel.add(aiTop, BorderLayout.NORTH);
        aiPanel.add(new JScrollPane(predictionOutput), BorderLayout.CENTER);

        predictBtn.addActionListener(e -> showPredictions());

        // ============== Tabbed Pane Assembly ==============
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Converter", converterPanel);
        tabbedPane.addTab("Historical Trends", trendsPanel);
        tabbedPane.addTab("AI Predictions", aiPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    // Builds an array of display strings: "USD - United States Dollar"
    private String[] buildDisplayArray() {
        List<String> list = new ArrayList<>();
        for (String code : codeToName.keySet()) {
            list.add(code + " – " + codeToName.get(code));
        }
        return list.toArray(new String[0]);
    }

    // Extracts only the 3-letter code from a display item like "USD - United States Dollar"
    private String getSelectedCode(JComboBox<String> combo) {
        String display = (String) combo.getSelectedItem();
        if (display == null) return "";
        return display.split(" – ")[0];  // splitting on the en‐dash + spaces
    }

    // Updates a JLabel’s icon to the 40px flag for that currency
    private void updateFlagIcon(JLabel label, String currencyCode) {
        String urlStr = CurrencyUtils.getFlagPngUrl(currencyCode);
        if (urlStr == null) {
            label.setIcon(null);
            return;
        }
        try {
            URL url = new URI(urlStr).toURL();
            ImageIcon icon = new ImageIcon(url);
            Image img = icon.getImage().getScaledInstance(40, 24, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(img));
        } catch (Exception ex) {
            label.setIcon(null);
        }
    }

    // Performs the conversion and updates resultLabel
    private void doConversion() {
        try {
            String fromCode = getSelectedCode(fromCombo);
            String toCode = getSelectedCode(toCombo);
            double amt = Double.parseDouble(amountField.getText().trim());

            // Fetch latest rates fresh each time (or cache if you prefer)
            exchangeRates = ExchangeRateAPI.fetchLatestRates();

            double rateFrom = exchangeRates.getOrDefault(fromCode, 1.0);
            double rateTo = exchangeRates.getOrDefault(toCode, 1.0);
            double converted = (amt / rateFrom) * rateTo;

            resultLabel.setText("= " + new DecimalFormat("#,##0.00").format(converted) + " " + toCode);
        } catch (Exception e) {
            resultLabel.setText("Error");
        }
    }

    // Shows the last six months’ rates in trendOutput
    private void showHistoricalTrends() {
        String currency = (String) trendCombo.getSelectedItem();
        StringBuilder sb = new StringBuilder();
        List<String> dates = getLastSixMonthlyDates();

        for (String date : dates) {
            try {
                Double rate = ExchangeRateAPI.getHistoricalRate(currency, "USD", date);
                sb.append(date).append(": 1 ").append(currency).append(" = ")
                  .append(rate != null ? rate : 0.0).append(" USD\n");
            } catch (Exception ex) {
                sb.append(date).append(": Error\n");
            }
        }
        trendOutput.setText(sb.toString());
    }

    // Shows simple predicted rates in predictionOutput
    private void showPredictions() {
        String currency = (String) predictCombo.getSelectedItem();
        Map<String, Double> preds = ExchangeRateAPI.getPredictedRates(currency);
        StringBuilder sb = new StringBuilder();
        sb.append("Predictions for ").append(currency).append(":\n\n");
        for (Map.Entry<String, Double> entry : preds.entrySet()) {
            sb.append(entry.getKey()).append(": 1 ").append(currency)
              .append(" = ").append(entry.getValue()).append(" USD\n");
        }
        predictionOutput.setText(sb.toString());
    }

    // Returns a list of ISO dates for the first day of each of the last six months
    private List<String> getLastSixMonthlyDates() {
        List<String> list = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate today = LocalDate.now().withDayOfMonth(1);

        for (int i = 5; i >= 0; i--) {
            LocalDate d = today.minusMonths(i);
            list.add(d.format(fmt));
        }
        return list;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CurrencyConverterApp app = new CurrencyConverterApp();
            app.setVisible(true);
        });
    }
}
