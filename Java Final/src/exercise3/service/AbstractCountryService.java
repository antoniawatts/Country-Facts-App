package exercise3.service;
// import classes
import exercise3.model.CountryInfo;
import exercise3.util.CountryDataParser;
import exercise3.RestCountriesWrapper;


/**
 * abstract class used to provide blueprint for country services
 * and contains shared code so that subclasses don't repeat it. This
 * references unit 2 because it contains inheritance (subclasses inherit shared logic)
 */
public abstract class AbstractCountryService {
    // objects that all country services will use
    protected final RestCountriesWrapper wrapper; // API wrapper to get raw country data
    protected final CountryDataParser parser; // parser converts raw JSON into CountryInfo objects

    /**
     * this constructor is initializing AbstractCountryService in order to
     * set up objects needed for all country services, unit 1 and unit 3
     * encapsulation since it stores objects in fields safely
     */
    protected AbstractCountryService(RestCountriesWrapper wrapper, CountryDataParser parser) {
        this.wrapper = wrapper; // stores the API wrapper to reuse
        this.parser = parser; // stores the parser to reuse
    }

    /**
     * this abstract method fetches a country by its name,
     * and forces subclasses to write their own version. this concept stems
     * from unit 7 of abstraction.
     */
    public abstract CountryInfo fetchByName(String countryName);

    /**
     * normalizes text input by making null values allowed and trimming extra
     * spaces. I did this to help avoid errors from bad inputs. This stems from unit
     * 3 of conditionals.
     */
    protected String normalize(String value) {
        if (value == null) { // if nothing typed
            return ""; // return empty string
        }
        return value.trim(); // remove spaces at start and end
    }
}
