package Business;

/**
 * The format rules for typed-in text, in one place so every screen checks
 * the same way. Each method only says yes or no; the screen shows the
 * message. Passwords have their own class, PasswordValidator.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class InputValidator {

    // The longest description or set of instructions allowed
    public static final int MAX_TEXT_LENGTH = 500;

    /**
     * A username: 3 to 30 characters, only letters, digits, periods (.),
     * underscores (_) and hyphens (-), for example recall.manager.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isValidUsername(String username) {
        return username != null && username.matches("[A-Za-z0-9._-]{3,30}");
    }

    /**
     * A person's name: 2 to 40 characters, starting with a letter, using
     * only letters, spaces, hyphens, apostrophes and periods. This is the
     * same rule Manage Employees uses (by Hemanth Bezawada).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isValidPersonName(String name) {
        return name != null && name.matches("[\\p{L}][\\p{L} .'-]{1,39}");
    }

    /**
     * A network or enterprise name: 2 to 50 characters, starting with a
     * letter or digit, using only letters, digits, spaces and & . ' -, and
     * with at least one letter, for example Liberty Auto Group.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isValidOrganizationName(String name) {
        return name != null && name.matches("[A-Za-z0-9][A-Za-z0-9 &.'-]{1,49}") && name.matches(".*[A-Za-z].*");
    }

    /**
     * A part number: 3 to 20 letters, digits and hyphens, starting with a
     * letter or digit, for example SM-FP-3305.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isValidPartNumber(String partNumber) {
        return partNumber != null && partNumber.matches("[A-Za-z0-9][A-Za-z0-9-]{2,19}");
    }

    /**
     * A part name: 2 to 60 characters, starting with a letter, using only
     * letters, digits, spaces and - , . ' ( ) / &, for example Fuel pump relay.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isValidPartName(String partName) {
        return partName != null && partName.matches("[A-Za-z][A-Za-z0-9 ,.'()/&-]{1,59}");
    }

    /**
     * An amount of money: digits with up to 2 decimals and no symbols, for
     * example 18.40 or 250. Words such as NaN and forms such as 1e3 are not
     * accepted. The screen checks the range.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isValidMoney(String text) {
        return text != null && text.matches("[0-9]{1,6}(\\.[0-9]{1,2})?");
    }

    /**
     * Returns true when the text is no longer than MAX_TEXT_LENGTH.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isShortEnough(String text) {
        return text != null && text.length() <= MAX_TEXT_LENGTH;
    }
}
