/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Organization;

import Business.Organization.Organization.Type;
import java.util.ArrayList;

/**
 *
 * @author raunak
 */
public class OrganizationDirectory {
    
    private ArrayList<Organization> organizationList;

    public OrganizationDirectory() {
        organizationList = new ArrayList();
    }

    public ArrayList<Organization> getOrganizationList() {
        return organizationList;
    }
    
    /**
     * Creates the organization that matches the chosen type and adds it to the list.
     * Returns null if the type is not one we know.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Organization createOrganization(Type type){
        Organization organization = null;
        if (type == Type.QualitySafety){
            organization = new QualitySafetyOrganization();
        }
        else if (type == Type.RecallOperations){
            organization = new RecallOperationsOrganization();
        }
        else if (type == Type.Production){
            organization = new ProductionOrganization();
        }
        else if (type == Type.Logistics){
            organization = new LogisticsOrganization();
        }
        else if (type == Type.ServiceDepartment){
            organization = new ServiceDepartmentOrganization();
        }
        else if (type == Type.WarrantyClaims){
            organization = new WarrantyClaimsOrganization();
        }

        if (organization != null){
            organizationList.add(organization);
        }
        return organization;
    }

    /**
     * Removes an organization from the enterprise (Manage Organization
     * checks first that it has no employees, logins or requests).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void deleteOrganization(Organization organization){
        organizationList.remove(organization);
    }
}