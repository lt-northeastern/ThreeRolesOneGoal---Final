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
     * The recall organization types are added in a later commit, so for now
     * there is nothing to create and this returns null.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Organization createOrganization(Type type){
        Organization organization = null;
        return organization;
    }
}