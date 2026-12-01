package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.norte.ProductionPlannerWorkAreaJPanel;

/**
 * Role for the Production Planner at Norte Parts, who accepts parts orders, requests inspections and sends batches to shipping.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ProductionPlannerRole extends Role {

    /**
     * Opens the Production Planner work area after login.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new ProductionPlannerWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Production Planner" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.ProductionPlanner;
    }
}
