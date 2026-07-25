package exercise3;

import exercise3.gui.CountryFrame;
import exercise3.service.RestCountryService;
import exercise3.util.CountryDataParser;
import exercise3.RestCountriesWrapper;

import javax.swing.SwingUtilities;

/**
 * Main app entry point for the Country Facts program.
 * This class sets up the GUI and service layer to fetch + display country info.
 */
public final class CountryFactsApp {
    /**
     * private constructor to prevent instantiation.
     * common practice for classes that only have static methods.
     */
    private CountryFactsApp() {
    }
    /** Main method is the starting point of the program */
    public static void main(String[] args) {
        // schedule GUI creation on the event dispatch thread (unit 9)
        SwingUtilities.invokeLater(() -> {
            RestCountriesWrapper wrapper = new RestCountriesWrapper();
            CountryDataParser parser = new CountryDataParser();
            // create country service that combines wrapper and parser (unit 7)
            RestCountryService service = new RestCountryService(wrapper, parser);
            // create GUI frame and pass the service (unit 9 + 7)
            CountryFrame frame = new CountryFrame(service);
            // make the GUI visible
            frame.setVisible(true);
        });
    }
}
