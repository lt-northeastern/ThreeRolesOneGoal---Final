package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Role.AdminRole;
import Business.Role.ClaimsProcessorRole;
import Business.Role.ProductionPlannerRole;
import Business.Role.QualityInspectorRole;
import Business.Role.RecallManagerRole;
import Business.Role.Role;
import Business.Role.SafetyEngineerRole;
import Business.Role.ServiceAdvisorRole;
import Business.Role.ServiceTechnicianRole;
import Business.Role.ShippingCoordinatorRole;
import Business.Role.SystemAdminRole;

/**
 *
 * @author rrheg
 */
public class ConfigureASystem {

    // Every demo account uses this password. It already meets the strong
    // password rule (8+ characters, upper case, lower case, digit, symbol).
    private static final String DEMO_PASSWORD = "Demo@2025";

    /**
     * Builds the starting data the first time the app runs (when there is
     * no Databank.db4o file yet): the network, the three enterprises, their
     * six organizations and one login for every role.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static EcoSystem configure(){

        EcoSystem system = EcoSystem.getInstance();

        // System admin, stored in the EcoSystem itself
        Employee employee = system.getEmployeeDirectory().createEmployee("sysadmin");
        system.getUserAccountDirectory().createUserAccount("sysadmin", DEMO_PASSWORD, employee, new SystemAdminRole());

        // The network
        Network network = system.createAndAddNetwork();
        network.setName("Global Vehicle Safety Network");

        // Sharin Motors (carmaker, Japan)
        Enterprise sharin = network.getEnterpriseDirectory().createAndAddEnterprise("Sharin Motors", Enterprise.EnterpriseType.Carmaker);
        createEnterpriseAdmin(sharin, "Kenji Watanabe", "sharin.admin");
        Organization qualitySafety = sharin.getOrganizationDirectory().createOrganization(Organization.Type.QualitySafety);
        Organization recallOperations = sharin.getOrganizationDirectory().createOrganization(Organization.Type.RecallOperations);
        createUser(qualitySafety, "Haruto Sato", "safety.engineer", new SafetyEngineerRole());
        createUser(recallOperations, "Yui Tanaka", "recall.manager", new RecallManagerRole());

        // Norte Parts (parts supplier, Mexico)
        Enterprise norte = network.getEnterpriseDirectory().createAndAddEnterprise("Norte Parts", Enterprise.EnterpriseType.PartsSupplier);
        createEnterpriseAdmin(norte, "Sofia Ramirez", "norte.admin");
        Organization production = norte.getOrganizationDirectory().createOrganization(Organization.Type.Production);
        Organization logistics = norte.getOrganizationDirectory().createOrganization(Organization.Type.Logistics);
        createUser(production, "Diego Hernandez", "production.planner", new ProductionPlannerRole());
        createUser(production, "Lucia Morales", "quality.inspector", new QualityInspectorRole());
        createUser(logistics, "Mateo Garcia", "shipping.coord", new ShippingCoordinatorRole());

        // Liberty Auto Group (dealer network, USA)
        Enterprise liberty = network.getEnterpriseDirectory().createAndAddEnterprise("Liberty Auto Group", Enterprise.EnterpriseType.DealerNetwork);
        createEnterpriseAdmin(liberty, "Ryan Mitchell", "liberty.admin");
        Organization serviceDepartment = liberty.getOrganizationDirectory().createOrganization(Organization.Type.ServiceDepartment);
        Organization warrantyClaims = liberty.getOrganizationDirectory().createOrganization(Organization.Type.WarrantyClaims);
        createUser(serviceDepartment, "Emily Carter", "service.advisor", new ServiceAdvisorRole());
        createUser(serviceDepartment, "Jake Miller", "service.tech", new ServiceTechnicianRole());
        createUser(warrantyClaims, "Olivia Brooks", "claims.processor", new ClaimsProcessorRole());

        return system;
    }

    /**
     * Creates an Enterprise Admin. The employee and the account are stored in
     * the enterprise itself, the same way ManageEnterpriseAdminJPanel does it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void createEnterpriseAdmin(Enterprise enterprise, String name, String username){
        Employee employee = enterprise.getEmployeeDirectory().createEmployee(name);
        enterprise.getUserAccountDirectory().createUserAccount(username, DEMO_PASSWORD, employee, new AdminRole());
    }

    /**
     * Creates an employee in the organization and gives them a login with
     * the given role, the same way ManageUserAccountJPanel does it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void createUser(Organization organization, String name, String username, Role role){
        Employee employee = organization.getEmployeeDirectory().createEmployee(name);
        organization.getUserAccountDirectory().createUserAccount(username, DEMO_PASSWORD, employee, role);
    }

}
