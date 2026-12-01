package Business.Enterprise;

import Business.Role.AdminRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Enterprise for a carmaker, such as Sharin Motors (Japan).
 * Its organizations and their users are stored in its organization directory.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class CarmakerEnterprise extends Enterprise {

    /**
     * Creates a Carmaker enterprise with the given name.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public CarmakerEnterprise(String name) {
        super(name, EnterpriseType.Carmaker);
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
}
