package Business.UserAccount;

/**
 * Checks that a password is strong before a new login is created: at
 * least 8 characters, with an upper case letter, a lower case letter, a
 * digit and a symbol (for example Demo@2025). The admin screens use it
 * when they create user accounts and enterprise admins.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class PasswordValidator {

    // The shortest password allowed
    public static final int MIN_LENGTH = 8;

    /**
     * Returns true when the password meets every rule.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static boolean isStrong(String password) {
        return problems(password).isEmpty();
    }

    /**
     * Returns what the password is missing, one rule per line, for
     * example "- at least one digit". Returns an empty string when the
     * password is strong. A symbol is anything that is not a letter, a
     * digit or a space.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static String problems(String password) {
        if (password == null) {
            password = "";
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            }
            else if (Character.isLowerCase(c)) {
                hasLower = true;
            }
            else if (Character.isDigit(c)) {
                hasDigit = true;
            }
            else if (!Character.isWhitespace(c)) {
                hasSymbol = true;
            }
        }

        String problems = "";
        if (password.length() < MIN_LENGTH) {
            problems = problems + "- at least " + MIN_LENGTH + " characters\n";
        }
        if (!hasUpper) {
            problems = problems + "- at least one upper case letter\n";
        }
        if (!hasLower) {
            problems = problems + "- at least one lower case letter\n";
        }
        if (!hasDigit) {
            problems = problems + "- at least one digit\n";
        }
        if (!hasSymbol) {
            problems = problems + "- at least one symbol, such as @ # $ !\n";
        }
        return problems;
    }
}
