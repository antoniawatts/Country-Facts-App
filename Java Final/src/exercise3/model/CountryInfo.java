package exercise3.model;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * This class represents a country with corresponding data.
 * I used these concepts from these units and here is why:
 * unit 1: objects and methods defined by this class
 * unit 2: data types and inheritance used because of strings/long/double used to store
 * country info
 */
public final class CountryInfo implements Comparable<CountryInfo> {
    private final String name; // country name
    private final String capital; // capital
    private final String region; // region
    private final long population; // population data
    private final double area; // size
    private final Set<String> languages; //set of languages spoken
    /**
     * this constructor is initializing a CountryInfo object.
     * I am using this concept from unit 1 along with conditionals from
     * unit 3 in order to validate values to be entered to their respective fields.
     */
    public CountryInfo(
            String name,
            String capital,
            String region,
            long population,
            double area,
            Set<String> languages
    ) { // validating the input values that are getting assigned to specific fields
        this.name = name == null || name.isBlank() ? "Unknown" : name;
        this.capital = capital == null || capital.isBlank() ? "N/A" : capital;
        this.region = region == null || region.isBlank() ? "Unknown" : region;
        this.population = Math.max(0L, population); // negative values not allowed
        this.area = Math.max(0.0, area); // making sure not negative
        this.languages = new LinkedHashSet<>(languages == null ? Set.of() : languages);
    }
    /**
     * getter methods used for providing access to private fields.
     * these reflect unit 3, specifically encapsulation.
     */
    public String getName() {
        return name;
    }
    public String getCapital() {
        return capital;
    }
    public String getRegion() {
        return region;
    }
    public long getPopulation() {
        return population;
    }
    public double getArea() {
        return area;
    }
    /**
     * Returns a defensive copy of the language set. I used
     * this concept from unit 8 (sets and polymorphism) to prevent
     * external code from changing the data being used.
     */
    public Set<String> getLanguages() {
        return new LinkedHashSet<>(languages);
    }

    /**
     * this creates a string summary of each country.
     * I used concepts from unit 3 (loops) and unit 4 (arrays)
     * in order to format the writing and iterate through arrays.
     * I also used conditionals seen in unit 3 in order to determine
     * if languages field is empty.
     */
    public String formatDetails() {
        StringBuilder builder = new StringBuilder();
        builder.append("Name: ").append(name).append('\n');
        builder.append("Capital: ").append(capital).append('\n');
        builder.append("Region: ").append(region).append('\n');
        builder.append("Population: ").append(String.format("%,d", population)).append('\n');
        builder.append("Area: ").append(String.format("%,.2f km^2", area)).append('\n');
        builder.append("Languages: ");
        if (languages.isEmpty()) {
            builder.append("N/A");
        } else {
            int index = 0;
            String[] languageArray = languages.toArray(new String[0]);
            while (index < languageArray.length) {
                if (index > 0) {
                    builder.append(", ");
                }
                builder.append(languageArray[index]);
                index++;
            }
        }
        return builder.toString();
    }
    /**
     * compares countries by population to sort largest to smallest
     * which refers to what we learned in unit 8.
     */
    @Override
    public int compareTo(CountryInfo other) {
        return Long.compare(other.population, this.population); // descending
    }
}
