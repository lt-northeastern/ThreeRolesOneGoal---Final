package Business.Organization;

import Business.Role.ClaimsProcessorRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Warranty & Claims organization at Liberty Auto Group, where the Claims Processor reviews claims and requests reimbursement.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class WarrantyClaimsOrganization extends Organization {

    /**
     * Creates the organization. Its name is the type's name, "Warranty & Claims".
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public WarrantyClaimsOrganization() {
        super(Organization.Type.WarrantyClaims.getValue());
    }

    /**
     * Returns the roles that can work in this organization (Claims Processor).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new ClaimsProcessorRole());
        return roles;
    }
}
