package Business.Organization;

import Business.Role.RecallManagerRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Recall Operations organization at Sharin Motors, where the Recall Manager reviews defects, launches recalls and pays reimbursements.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class RecallOperationsOrganization extends Organization {

    /**
     * Creates the organization. Its name is the type's name, "Recall Operations".
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public RecallOperationsOrganization() {
        super(Organization.Type.RecallOperations.getValue());
    }

    /**
     * Returns the roles that can work in this organization (Recall Manager).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new RecallManagerRole());
        return roles;
    }
}
