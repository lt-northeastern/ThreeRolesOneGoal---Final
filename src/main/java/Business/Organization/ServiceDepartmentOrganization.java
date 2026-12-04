package Business.Organization;

import Business.Role.ServiceAdvisorRole;
import Business.Role.ServiceTechnicianRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 * Service Department organization at Liberty Auto Group, where the Service Advisor and Service Technician repair recalled cars.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ServiceDepartmentOrganization extends Organization {

    /**
     * Creates the organization. Its name is the type's name, "Service Department".
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ServiceDepartmentOrganization() {
        super(Organization.Type.ServiceDepartment.getValue());
    }

    /**
     * Returns the roles that can work in this organization (Service Advisor and Service Technician).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<Role>();
        roles.add(new ServiceAdvisorRole());
        roles.add(new ServiceTechnicianRole());
        return roles;
    }
}
