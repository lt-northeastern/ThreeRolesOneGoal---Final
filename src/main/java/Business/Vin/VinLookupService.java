package Business.Vin;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Looks up a car by its VIN using the free NHTSA vPIC web service
 * (no key needed). If the lookup fails for any reason it returns null,
 * so the screen can let the Service Advisor type the details instead.
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class VinLookupService {

    private static final String LOOKUP_URL = "https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/";
    private static final int TIMEOUT_SECONDS = 5;

    /**
     * Checks the VIN format: exactly 17 letters and digits, and never the
     * letters I, O or Q (real VINs leave them out so they are not mixed up
     * with 1 and 0). Lower case letters are accepted.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public static boolean isValidVin(String vin) {
        if (vin == null) {
            return false;
        }
        String text = vin.trim().toUpperCase();
        if (text.length() != 17) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean isLetter = c >= 'A' && c <= 'Z';
            boolean isDigit = c >= '0' && c <= '9';
            if (!isLetter && !isDigit) {
                return false;
            }
            if (c == 'I' || c == 'O' || c == 'Q') {
                return false;
            }
        }
        return true;
    }

    /**
     * Asks NHTSA for the make, model and model year of this VIN.
     * Waits at most 5 seconds. Returns null on any error, on a timeout,
     * or when NHTSA does not know the make (for example a made-up VIN).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public static VehicleInfo decodeVin(String vin) {
        if (!isValidVin(vin)) {
            return null;
        }
        String cleanVin = vin.trim().toUpperCase();

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(LOOKUP_URL + cleanVin + "?format=json"))
                    .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return null;
            }

            String body = response.body();
            String make = readValue(body, "Make");
            String model = readValue(body, "Model");
            String year = readValue(body, "ModelYear");
            if (make.isEmpty()) {
                return null;
            }

            VehicleInfo vehicle = new VehicleInfo();
            vehicle.setVin(cleanVin);
            vehicle.setMake(make);
            vehicle.setModel(model);
            vehicle.setModelYear(readYear(year));
            vehicle.setEnteredManually(false);
            return vehicle;
        }
        catch (IOException e) {
            // No internet, the server did not answer in time, and so on
            return null;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Finds "key":"value" in the NHTSA answer and returns the value.
     * The answer has one result, so the first match is the right one.
     * Returns an empty string when the key is missing or has no value.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static String readValue(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start < 0) {
            return "";
        }
        int position = start + search.length();
        // Skip any spaces after the colon
        while (position < json.length() && json.charAt(position) == ' ') {
            position = position + 1;
        }
        // The value must be a text in quotes, otherwise it is empty (null)
        if (position >= json.length() || json.charAt(position) != '"') {
            return "";
        }
        int end = json.indexOf('"', position + 1);
        if (end < 0) {
            return "";
        }
        return json.substring(position + 1, end).trim();
    }

    /**
     * Turns the model year text into a number. Returns 0 when it is blank
     * or not a number.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static int readYear(String text) {
        try {
            return Integer.parseInt(text.trim());
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }
}
