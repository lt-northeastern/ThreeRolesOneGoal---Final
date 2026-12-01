package Business.Enterprise;

import Business.Role.AdminRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Enterprise for a dealer network, such as Liberty Auto Group (USA).
 * Its organizations and their users are stored in its organization directory.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class DealerNetworkEnterprise extends Enterprise {

    /**
     * Creates a Dealer Network enterprise with the given name.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public DealerNetworkEnterprise(String name) {
        super(name, EnterpriseType.DealerNetwork);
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
