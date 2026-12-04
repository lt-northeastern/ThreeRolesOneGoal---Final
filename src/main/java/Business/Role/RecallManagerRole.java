package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.sharin.RecallManagerWorkAreaJPanel;

/**
 * Role for the Recall Manager at Sharin Motors, who reviews defect reports, launches recalls and pays dealer reimbursements.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class RecallManagerRole extends Role {

    /**
     * Opens the Recall Manager work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new RecallManagerWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Recall Manager" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.RecallManager;
    }
}
