package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.sharin.SafetyEngineerWorkAreaJPanel;

/**
 * Role for the Safety Engineer at Sharin Motors, who finds defective parts and sends DefectReport requests to Recall Operations.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class SafetyEngineerRole extends Role {

    /**
     * Opens the Safety Engineer work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new SafetyEngineerWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Safety Engineer" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.SafetyEngineer;
    }
}
