package Business.Organization;

import Business.Role.ProductionPlannerRole;
import Business.Role.QualityInspectorRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Production organization at Norte Parts, where the Production Planner and Quality Inspector make and check replacement parts.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ProductionOrganization extends Organization {

    /**
     * Creates the organization. Its name is the type's name, "Production".
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ProductionOrganization() {
        super(Organization.Type.Production.getValue());
    }

    /**
     * Returns the roles that can work in this organization (Production Planner and Quality Inspector).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new ProductionPlannerRole());
        roles.add(new QualityInspectorRole());
        return roles;
    }
}
