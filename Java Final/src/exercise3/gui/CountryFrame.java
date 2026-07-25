package exercise3.gui;
// importing classes
import exercise3.model.CountryInfo; // country data
import exercise3.service.RestCountryService; // fetches data from API
// importing GUI uses
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;

/**
 * class (subclass of JFframe) that makes the window for users
 * to search a country name and see that country's info. Uses
 * Unit 1: objects and methods
 * Unit 9: GUI events
 * Unit 6: 2D graphics
 */
public class CountryFrame extends JFrame {
    // objects used by this class
    private final RestCountryService countryService; // gets country data from API
    private final JTextField countryField; // text field for user inputs
    private final JButton searchButton; // button to search after entering text
    private final JTextArea infoArea; // area that shows country info
    /**
     * Unit 6: 2D graphics for the search button
     * Unit 9: GUI events
     * I used a constructor because it is initializing
     * the objects for use in my GUI program
     */
    public CountryFrame(RestCountryService countryService) { // constructor
        this.countryService = countryService; // store service object for later use
        this.countryField = new JTextField(22); // creates text field
        this.searchButton = new JButton("Search"); // created search button
        this.infoArea = new JTextArea(); // area to show text (country info)
        buildFrame(); // for layout of window
        wireEvents(); // for connecting events to actions
    }
    /**
     * this method builds the window layout.
     * Uses JFrame to set up the physical 2D box.
     */
    private void buildFrame() {
        setTitle("Country Facts");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closes program when X pressed
        setSize(760, 430);
        setLocationRelativeTo(null); // center window
        setLayout(new BorderLayout(10, 10)); //divides window into sections
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10)); // panel at top of program
        // that holds search bar section
        topPanel.add(new JLabel("Country Name:")); // adds to
        topPanel.add(countryField); // the top
        topPanel.add(searchButton); // panel details
        add(topPanel, BorderLayout.NORTH); // place top panel at top of window
        // customize text area
        infoArea.setEditable(false);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        // makes text area scrollable by putting in a panel
        JScrollPane scrollPane = new JScrollPane(infoArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Country Information"));
        add(scrollPane, BorderLayout.CENTER);
    }
    /**
     * this method connects UI events to actions.
     * I used this concept from unit 9 because it makes the program react to interactions.
     */
    private void wireEvents() {
        // when the user clicks search button, call country search method
        searchButton.addActionListener(event -> searchCountry());
        // when user presses enter, call country search method.
        countryField.addActionListener(event -> searchCountry());
    }

    /**
     * this method fetches country info to display in text area.
     * I used this concept from unit 1 because
     * it lets me keep the logic organized and reusable
     * and I used a conditional from unit 3 because it allowed me to
     * specify outputs for different actions from users.
     */
    private void searchCountry() {
        // get country name from text field and remove any spaces
        String countryName = countryField.getText().trim();
        if (countryName.isEmpty()) { // if empty, return nothing
            return;
        }
        setBusyState(true); // disable input and show loading cursor
        // fetch country info from the country service object
        CountryInfo country = countryService.fetchByName(countryName);
        if (country != null) {  // if info is collected, display it in the text area
            infoArea.setText(country.formatDetails());
        }
        // allow input and cursor back to arrow
        setBusyState(false);
    }

    /**
     * this method sets busy state. I used this concept from unit 9 because
     * it lets the user know the program is working.
     */
    private void setBusyState(boolean busy) {
        countryField.setEnabled(!busy); // disable/enable text field
        searchButton.setEnabled(!busy); // disable/enable button
        // change cursor to loading one
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }
}
