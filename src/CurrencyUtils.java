import java.util.HashMap;
import java.util.Map;

public class CurrencyUtils {

    /** Returns a map of ISO currency code → full currency name. */
    public static Map<String, String> getCurrencyFullNames() {
        Map<String, String> names = new HashMap<>();
        names.put("USD", "United States Dollar");
        names.put("INR", "Indian Rupee");
        names.put("EUR", "Euro");
        names.put("GBP", "British Pound Sterling");
        names.put("JPY", "Japanese Yen");
        names.put("CNY", "Chinese Yuan");
        names.put("SCR", "Seychellois Rupee");
        // Add any additional currencies you want to support below:
        // names.put("AUD", "Australian Dollar");
        // names.put("CAD", "Canadian Dollar");
        // names.put("CHF", "Swiss Franc");
        // names.put("SGD", "Singapore Dollar");
        return names;
    }

    /**
     * Returns a map of ISO currency code → two‐letter country code (ISO 3166) 
     * which we will use to build a flag‐PNG URL from flagcdn.com.
     */
    public static Map<String, String> getCurrencyToCountryCode() {
        Map<String, String> map = new HashMap<>();
        map.put("USD", "us");
        map.put("INR", "in");
        map.put("EUR", "eu");  // European Union flag
        map.put("GBP", "gb");
        map.put("JPY", "jp");
        map.put("CNY", "cn");
        map.put("SCR", "sc");  // Seychelles → SC
        // Add more mappings if you add more currencies above
        return map;
    }

    /**
     * Given an ISO currency code (like "USD"), returns the flag PNG URL 
     * (40px wide) from flagcdn.com, or null if not found.
     */
    public static String getFlagPngUrl(String currencyCode) {
        Map<String, String> currencyToCountry = getCurrencyToCountryCode();
        String countryCode = currencyToCountry.get(currencyCode);
        if (countryCode == null) {
            return null;
        }
        return "https://flagcdn.com/w40/" + countryCode.toLowerCase() + ".png";
    }
}
