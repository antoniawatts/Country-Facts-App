package exercise3.service;

import exercise3.model.CountryInfo;
import exercise3.util.CountryDataParser;
import exercise3.RestCountriesWrapper;

/**
 * concrete class that fetches country data from API, using the concept of inheritance
 * from unit 2 because it extends AbstractCountryService;
 * unit 7 abstractions and lists since it works with list collections. I used inheritance
 * because it allows the reuse of logic while providing a means for fetching countries.
 */
public class RestCountryService extends AbstractCountryService {
    /**
     *  list of fields requested from the API to keep requests efficient
     *  because it only requests necessary data.
     */
    private static final String REQUIRED_FIELDS = "name,capital,region,population,area,languages";

    /**
     * constructor that sets up the service with API wrapper and parser.
     * this is needed so that the objects can be initialized with dependencies
     * required to work.
     */
    public RestCountryService(RestCountriesWrapper wrapper, CountryDataParser parser) {
        super(wrapper, parser);
    }


    /**
     * this method fetches a country by name.
     * this uses unit 3 since it uses conditional to check inputs and handle errors.
     */
    @Override
    public CountryInfo fetchByName(String countryName) { // method overriding abstract method
        String cleanCountryName = normalize(countryName); // calls helper method to remove extra spaces
        if (cleanCountryName.isEmpty()) { // make sure input is not blank
            return null; // return null if empty or invalid
        }

        try { // try block to check for possible errors from API
            // request country
            String json = wrapper.getCountryByName(cleanCountryName, REQUIRED_FIELDS);
            if (json == null) { // if API return nothing
                return null;
            }

            CountryInfo country = parser.parseSingleCountry(json); // parse JSON into object
            return country; // return country object
        } catch (Exception ex) { // catch any exceptions such as network/parsing errors
            return null;
        }
    }


}
