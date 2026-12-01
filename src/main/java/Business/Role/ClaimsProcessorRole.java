package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.liberty.ClaimsProcessorWorkAreaJPanel;

/**
 * Role for the Claims Processor at Liberty Auto Group, who reviews warranty claims and sends reimbursement requests to Sharin Motors.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ClaimsProcessorRole extends Role {

    /**
     * Opens the Claims Processor work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new ClaimsProcessorWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Claims Processor" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.ClaimsProcessor;
    }
}
