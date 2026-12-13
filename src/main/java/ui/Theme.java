package ui;

import java.awt.Color;
import javax.swing.UIManager;

/**
 * One simple color theme for the whole app. MainJFrame calls apply() once at
 * startup, before the Nimbus look and feel is turned on, so every screen,
 * table, button and message box uses the same colors.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class Theme {

    /**
     * Sets the shared Nimbus colors: a light grey background, navy buttons and
     * borders, a blue highlight for the selected table row and an amber
     * outline on the field being typed in.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static void apply() {
        UIManager.put("control", new Color(244, 246, 249));                  // screen background
        UIManager.put("nimbusBase", new Color(28, 52, 92));                  // buttons and scroll bars
        UIManager.put("nimbusBlueGrey", new Color(178, 190, 208));           // borders and table headers
        UIManager.put("nimbusFocus", new Color(245, 180, 40));               // outline of the focused field
        UIManager.put("nimbusSelectionBackground", new Color(40, 90, 160));  // selected table row
        UIManager.put("text", new Color(20, 24, 31));                        // normal text
    }
}
