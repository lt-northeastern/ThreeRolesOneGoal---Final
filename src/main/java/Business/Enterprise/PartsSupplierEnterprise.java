package Business.Enterprise;

import Business.Organization.Organization;
import Business.Role.AdminRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Enterprise for a parts supplier, such as Norte Parts (Mexico).
 * Its organizations and their users are stored in its organization directory.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class PartsSupplierEnterprise extends Enterprise {

    /**
     * Creates a Parts Supplier enterprise with the given name.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public PartsSupplierEnterprise(String name) {
        super(name, EnterpriseType.PartsSupplier);
    }

    /**
     * The only account stored directly in an enterprise is its Enterprise Admin.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new AdminRole());
        return roles;
    }

    /**
     * A parts supplier has two organizations: Production and Logistics.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Organization.Type> getSupportedOrganizationTypes() {
        ArrayList<Organization.Type> types = new ArrayList<Organization.Type>();
        types.add(Organization.Type.Production);
        types.add(Organization.Type.Logistics);
        return types;
    }
}
