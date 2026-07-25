package exercise3.util;

import exercise3.model.CountryInfo;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * converts raw JSON data from the API to CountryInfo objects.
 * parsing JSON is required to turn unstructured data into structured objects
 * that my program can use.
 */
public class CountryDataParser {

    /**
     * main method to parse a country from JSON string.
     * Units 1 & 3
     */
    public CountryInfo parseSingleCountry(String json) {
        if (json == null || json.isBlank()) { // conditional
            return null;
        }

        try {
            Object parsed = MiniJsonParser.parse(json);
            if (parsed instanceof List<?> list) {
                if (list.isEmpty()) {
                    return null;
                }
                return parseCountryObject(list.get(0));
            }
            return parseCountryObject(parsed);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * constructor for CountryInfo is called, conditional checks for object type
     * are used (unit 3), and a map to hold parsed JSON key/value data (unit 8) is
     * also utilized.
     */
    private CountryInfo parseCountryObject(Object rawCountry) {
        if (!(rawCountry instanceof Map<?, ?> rawMap)) {
            return null;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) rawMap;

        String name = extractName(map);
        String capital = extractCapital(map);
        String region = asString(map.get("region"), "Unknown");
        long population = asLong(map.get("population"), 0L);
        double area = asDouble(map.get("area"), 0.0);
        Set<String> languages = extractLanguages(map);

        return new CountryInfo(name, capital, region, population, area, languages);
    }

    /**
     * extracts country name with options to fallback on, important
     * to handle missing or nested fields.
     */
    private String extractName(Map<String, Object> map) {
        Object nameObj = map.get("name");
        if (nameObj instanceof Map<?, ?> rawNameMap) { // map handling unit 8
            @SuppressWarnings("unchecked")
            Map<String, Object> nameMap = (Map<String, Object>) rawNameMap;
            String common = asString(nameMap.get("common"), "");
            if (!common.isBlank()) {
                return common; // prefer the common name
            }
            String official = asString(nameMap.get("official"), "");
            if (!official.isBlank()) {
                return official; // use the official name as fallback
            }
        }
        return asString(map.get("name"), "Unknown"); // final option
    }

    /**
     * extracts the first capital city.
     */
    private String extractCapital(Map<String, Object> map) {
        Object capitalObj = map.get("capital");
        if (capitalObj instanceof List<?> capitalList && !capitalList.isEmpty()) {
            return asString(capitalList.get(0), "N/A"); // take first capital city
        }
        return "N/A"; // the default return if missing information
    }

    /**
     * extracts language names into a set that removes duplicates.
     */
    private Set<String> extractLanguages(Map<String, Object> map) {
        Set<String> languages = new LinkedHashSet<>();
        Object languageObj = map.get("languages");
        if (languageObj instanceof Map<?, ?> languageMap) {
            for (Object value : languageMap.values()) {
                String language = asString(value, "");
                if (!language.isBlank()) {
                    languages.add(language);
                }
            }
        }
        return languages;
    }

    /**
     * helper method that safely converts value to string that has fallback.
     */
    private String asString(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        return String.valueOf(value);
    }

    /**
     * helper method that converts value to long that has fallback
     */
    private long asLong(Object value, long fallback) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null) {
            return fallback;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException nfe) {
            return fallback;
        }
    }

    /**
     * helper method that converts value to a double with fallback.
     */
    private double asDouble(Object value, double fallback) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException nfe) {
            return fallback;
        }
    }
}
