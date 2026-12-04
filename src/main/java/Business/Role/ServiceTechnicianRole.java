package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.liberty.ServiceTechnicianWorkAreaJPanel;

/**
 * Role for the Service Technician at Liberty Auto Group, who repairs the recalled cars and marks repair orders Completed.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ServiceTechnicianRole extends Role {

    /**
     * Opens the Service Technician work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new ServiceTechnicianWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Service Technician" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.ServiceTechnician;
    }
}
