package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.norte.QualityInspectorWorkAreaJPanel;

/**
 * Role for the Quality Inspector at Norte Parts, who inspects production batches and marks them Passed or Failed.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class QualityInspectorRole extends Role {

    /**
     * Opens the Quality Inspector work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new QualityInspectorWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Quality Inspector" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.QualityInspector;
    }
}
