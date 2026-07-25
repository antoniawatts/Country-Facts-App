package exercise3.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * minimal JSON parser that uses only standard JDK classes.
 * parses JSON text into Java maps and lists using loops/conditionals
 * from unit 3.
 */
public final class MiniJsonParser {
    private final String source; // unit 3 encapsulation, storing input
    private int index; // keeps track of cursor position within text
    // constructor initializes parser with JSON text
    private MiniJsonParser(String source) {
        // if the source is null, use an empty string to avoid errors
        this.source = source == null ? "" : source; // conditional unit 3
        this.index = 0; // index at 0 so start at beginning of text
    }
    // entry point to parse JSON text
    public static Object parse(String json) {
        MiniJsonParser parser = new MiniJsonParser(json); // unit 1 creating parser object
        Object value = parser.parseValue(); // start parsing at first value
        parser.skipWhitespace(); // loop for skipping spaces at the end (unit 3)
        if (!parser.isEnd()) { // if you haven't reached the end, JSON invalid
            throw new IllegalArgumentException("Unexpected trailing characters at index " + parser.index);
        }
        return value; // return parsed Java object
    }
    // determines what type of JSON value is next
    private Object parseValue() {
        skipWhitespace(); // loop to ignore spaces
        if (isEnd()) {
            throw new IllegalArgumentException("Unexpected end of input");
        }
        char current = source.charAt(index);
        if (current == '{') {
            return parseObject(); // Map creation unit 8
        }
        if (current == '[') {
            return parseArray(); // list creation unit 7
        }
        if (current == '"') {
            return parseString();
        }
        if (current == 't' || current == 'f') {
            return parseBoolean();
        }
        if (current == 'n') {
            return parseNull();
        }
        if (current == '-' || Character.isDigit(current)) {
            return parseNumber();
        }

        throw new IllegalArgumentException("Invalid value at index " + index);
    }

    /**
     * parses a JSON object in specific key value format
     */
    private Map<String, Object> parseObject() {
        expect('{');
        Map<String, Object> result = new LinkedHashMap<>();
        skipWhitespace();

        if (peek('}')) {
            expect('}');
            return result;
        }

        while (true) { // loop through the formatted pairs
            skipWhitespace();
            String key = parseString(); // read key as string
            skipWhitespace();
            expect(':'); // expect a colon separating the key and value
            Object value = parseValue(); // parse the value recursively
            result.put(key, value); // add key and value to map
            skipWhitespace();

            if (peek(',')) {
                expect(',');
                continue;
            }
            if (peek('}')) {
                expect('}');
                break;
            }
            throw new IllegalArgumentException("Expected ',' or '}' at index " + index);
        }
        return result; // returns the map that represents the JSON object
    }

    /**
     * Parses a JSON array
     */
    private List<Object> parseArray() {
        expect('[');
        // stores elements in a list (unit 7)
        List<Object> result = new ArrayList<>();
        skipWhitespace();

        if (peek(']')) {
            expect(']');
            return result;
        }

        while (true) {
            Object value = parseValue();
            result.add(value);
            skipWhitespace();

            if (peek(',')) {
                expect(',');
                continue;
            }
            if (peek(']')) {
                expect(']');
                break;
            }
            throw new IllegalArgumentException("Expected ',' or ']' at index " + index);
        }

        return result; // returns the list that represents the array
    }

    /**
     * Parses a JSON string
     */
    private String parseString() {
        expect('"'); // expects a starting quote
        StringBuilder builder = new StringBuilder(); // build the string by character

        while (!isEnd()) { // loop until closing quote
            char current = source.charAt(index++);
            if (current == '"') {
                return builder.toString();
            }
            if (current == '\\') {
                if (isEnd()) {
                    throw new IllegalArgumentException("Invalid escape at end of input");
                }
                char escaped = source.charAt(index++);
                switch (escaped) { // handles escape sequences
                    case '"':
                    case '\\':
                    case '/':
                        builder.append(escaped);
                        break;
                    case 'b':
                        builder.append('\b');
                        break;
                    case 'f':
                        builder.append('\f');
                        break;
                    case 'n':
                        builder.append('\n');
                        break;
                    case 'r':
                        builder.append('\r');
                        break;
                    case 't':
                        builder.append('\t');
                        break;
                    case 'u':
                        builder.append(parseUnicodeEscape());
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid escape sequence \\" + escaped);
                }
                continue; // go to next char
            }
            builder.append(current); // add normal char
        }
        throw new IllegalArgumentException("Unterminated string literal");
    }

    /**
     * Parses a Unicode escape sequence in JSON.
     */
    private char parseUnicodeEscape() {
        // make sure there's at least 4 characters left for the hex digits
        if (index + 4 > source.length()) {
            throw new IllegalArgumentException("Invalid unicode escape at index " + index);
        }
        // takes the next 4 chars as the hexadecimal number
        String hex = source.substring(index, index + 4);
        index += 4; // moves the cursor past the 4 characters
        try {
            // convert hex string to an int then cast to a char
            return (char) Integer.parseInt(hex, 16);
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("Invalid unicode hex value: " + hex);
        }
    }

    /**
     * parses a JSON boolean literal. Unit 3 conditional check for valid keywords.
     */
    private Boolean parseBoolean() {
        if (matchKeyword("true")) { // checks if next chars are true
            return Boolean.TRUE; // return TRUE
        }
        if (matchKeyword("false")) {
            return Boolean.FALSE;
        }
        // if neither, error with cursor position
        throw new IllegalArgumentException("Invalid boolean at index " + index);
    }

    /**
     * parses the JSON null literal.
     */
    private Object parseNull() {
        if (matchKeyword("null")) {
            return null;
        }
        throw new IllegalArgumentException("Invalid null token at index " + index);
    }

    /**
     * parses a JSON number (int or floating-point) using a loop to
     * read digits.
     */
    private Number parseNumber() {
        int start = index; // remember the starting position of the int
        // if - sign for negative number
        if (peek('-')) {
            index++;
        }
        // leading zero or normal
        if (peek('0')) {
            index++;
        } else {
            readDigits(); // read multiple digits consecutively
        }

        boolean isFloatingPoint = false; // if number has decimal or exponent
        // decimal means floating-point number
        if (peek('.')) {
            isFloatingPoint = true;
            index++;
            readDigits(); // continue reading after decimal
        }
        // check for exponent part
        if (peek('e') || peek('E')) {
            isFloatingPoint = true;
            index++;
            if (peek('+') || peek('-')) {
                index++;
            }
            readDigits(); // read digits for exponent
        }
        String token = source.substring(start, index);
        try { // convert to Double if floating-point, otherwise convert to Long
            if (isFloatingPoint) {
                return Double.parseDouble(token);
            }
            return Long.parseLong(token);
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("Invalid number token: " + token);
        }
    }

    /**
     * reads digits starting from the current cursor
     */
    private void readDigits() {
        int start = index; // save the starting position
        while (!isEnd() && Character.isDigit(source.charAt(index))) {
            // while current char is a digit, loop
            index++;
        }
        // if not digit found, error
        if (start == index) {
            throw new IllegalArgumentException("Expected digit at index " + index);
        }
    }

    /**
     * skips over whitespace in the input
     */
    private void skipWhitespace() {
        while (!isEnd() && Character.isWhitespace(source.charAt(index))) {
            index++;
        }
    }
    /**
     * Checks if parser has reached the end of input string.
     */
    private boolean isEnd() {
        return index >= source.length();
    }

    /**
     * checks if current char matches expected one.
     */
    private boolean peek(char expected) {
        return !isEnd() && source.charAt(index) == expected;
    }
    private void expect(char expected) {
        if (isEnd() || source.charAt(index) != expected) {
            throw new IllegalArgumentException("Expected '" + expected + "' at index " + index);
        }
        index++; // go past the expected char
    }

    /**
     * matches keywords at current cursor and advances the cursor if matched.
     */
    private boolean matchKeyword(String keyword) {
        if (source.startsWith(keyword, index)) { // check if keyword matches
            // move cursor past the keyword
            index += keyword.length();
            return true; // return true if match
        }
        return false; // return false if no match
    }
}
