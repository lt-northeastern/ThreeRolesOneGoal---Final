package Business.Organization;

import Business.Role.SafetyEngineerRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Quality & Safety organization at Sharin Motors, where the Safety Engineer finds defective parts.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class QualitySafetyOrganization extends Organization {

    /**
     * Creates the organization. Its name is the type's name, "Quality & Safety".
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public QualitySafetyOrganization() {
        super(Organization.Type.QualitySafety.getValue());
    }

    /**
     * Returns the roles that can work in this organization (Safety Engineer).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new SafetyEngineerRole());
        return roles;
    }
}
