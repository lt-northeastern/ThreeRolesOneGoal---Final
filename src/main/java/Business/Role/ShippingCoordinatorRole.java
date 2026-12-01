package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.norte.ShippingCoordinatorWorkAreaJPanel;

/**
 * Role for the Shipping Coordinator at Norte Parts, who ships replacement parts to the dealer and marks shipments Delivered.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ShippingCoordinatorRole extends Role {

    /**
     * Opens the Shipping Coordinator work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new ShippingCoordinatorWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Shipping Coordinator" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.ShippingCoordinator;
    }
}
