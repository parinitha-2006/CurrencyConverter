import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.HashMap;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class ExchangeRateAPI {

    private static final String BASE_URL = "https://api.frankfurter.app";

    /**
     * Fetches the latest exchange rates using USD as the base.
     * Returns a map of currencyCode → (units of that currency per 1 USD).
     */
    public static Map<String, Double> fetchLatestRates() throws Exception {
        URL url = new URL(BASE_URL + "/latest?from=USD");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            content.append(line);
        }
        in.close();
        conn.disconnect();

        JSONObject json = (JSONObject) new JSONParser().parse(content.toString());
        JSONObject ratesJson = (JSONObject) json.get("rates");

        Map<String, Double> rates = new HashMap<>();
        for (Object key : ratesJson.keySet()) {
            String currency = (String) key;
            double value = ((Number) ratesJson.get(currency)).doubleValue();
            rates.put(currency, value);
        }
        rates.put("USD", 1.0); // include USD itself
        return rates;
    }

    /**
     * Fetches the historical exchange rate for the given date, base currency, and target currency.
     * Example request: https://api.frankfurter.app/2025-01-01?from=SCR&to=USD
     * Returns the rate as a Double, or null if not found/errored.
     */
    public static Double getHistoricalRate(String baseCurrency, String targetCurrency, String date) throws Exception {
        URL url = new URL(BASE_URL + "/" + date + "?from=" + baseCurrency + "&to=" + targetCurrency);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            content.append(line);
        }
        in.close();
        conn.disconnect();

        JSONObject json = (JSONObject) new JSONParser().parse(content.toString());
        JSONObject ratesJson = (JSONObject) json.get("rates");
        Object rateObj = ratesJson.get(targetCurrency);
        return (rateObj == null) ? null : ((Number) rateObj).doubleValue();
    }

    /**
     * Returns a small set of “predicted” future rates (USD per 1 unit of the given currency),
     * based on a simple linear extrapolation of the inverted latest rate.
     *
     * If the latest exchange rate is “X units of currency per 1 USD,” then
     * USDperCurrency = 1 / X.
     *
     * Predictions:
     *   - Next Month    = USDperCurrency × 1.01  (1% weaker currency → more USD per unit)
     *   - Next 3 Months = USDperCurrency × 1.02  (2% weaker)
     *   - Next 6 Months = USDperCurrency × 1.03  (3% weaker)
     *
     * You can adjust these multipliers for your own logic.
     */
    public static Map<String, Double> getPredictedRates(String currency) {
        Map<String, Double> predictions = new HashMap<>();
        try {
            Map<String, Double> latest = fetchLatestRates();
            // "latest" maps currency → (units of that currency per 1 USD).
            double unitsPerUsd = latest.getOrDefault(currency, 1.0);
            // Invert to get "1 unit of currency = USDperCurrency"
            double usdPerCurrency = 1.0 / unitsPerUsd;

            predictions.put("Next Month",    usdPerCurrency * 1.01);
            predictions.put("Next 3 Months", usdPerCurrency * 1.02);
            predictions.put("Next 6 Months", usdPerCurrency * 1.03);
        } catch (Exception e) {
            // If anything goes wrong, return zeroed predictions
            predictions.put("Next Month",    0.0);
            predictions.put("Next 3 Months", 0.0);
            predictions.put("Next 6 Months", 0.0);
        }
        return predictions;
    }
}
