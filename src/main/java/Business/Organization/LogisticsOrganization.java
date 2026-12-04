package Business.Organization;

import Business.Role.ShippingCoordinatorRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Logistics organization at Norte Parts, where the Shipping Coordinator ships parts to the dealer.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class LogisticsOrganization extends Organization {

    /**
     * Creates the organization. Its name is the type's name, "Logistics".
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public LogisticsOrganization() {
        super(Organization.Type.Logistics.getValue());
    }

    /**
     * Returns the roles that can work in this organization (Shipping Coordinator).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new ShippingCoordinatorRole());
        return roles;
    }
}
