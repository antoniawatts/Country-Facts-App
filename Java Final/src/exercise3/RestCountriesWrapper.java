package exercise3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Wrapper class for the rest countries API that provides methods to fetch
 * country data from website. Uses concepts from unit 5 (file I/O) and unit 3
 * conditionals and loops.
 */
public class RestCountriesWrapper {
    private static final String BASE_URL = "https://restcountries.com/v3.1"; // base URL

    /**
     * fetches country data by name. checks the input and build URL
     */
    public String getCountryByName(String countryName, String fields) throws Exception {
        // encode country name so spaces and chars are safe for URLs.
        String encodedName = URLEncoder.encode(countryName, StandardCharsets.UTF_8.toString());
        String endpoint = BASE_URL + "/name/" + encodedName; // API endpoint URL
        if (fields != null && !fields.isEmpty()) { // add optional fields if given
            endpoint += "?fields=" + fields;
        }
        // calling the helper method that makes the HTTP request
        return makeRequest(endpoint);
    }

    /**
     * helper method that makes an HTTP get request to given endpoint
     */
    private String makeRequest(String endpoint) {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(endpoint);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000); // set timeout
            connection.setReadTimeout(10000); // set timeout
            // check HTTP response code
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                return null;
            }
            reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
            );

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        } catch (Exception e) { // return null if any exception happens
            return null;
        } finally {
            // close resources to avoid any memory leaks
            try {
                if (reader != null) {
                    reader.close();
                }
                if (connection != null) {
                    connection.disconnect();
                }
            } catch (Exception e) {
            }
        }
    }
}
