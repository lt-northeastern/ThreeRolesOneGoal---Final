 /*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Enterprise;

import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import java.util.ArrayList;

/**
 *
 * @author MyPC1
 */
public abstract class Enterprise extends Organization{
    
    private EnterpriseType enterpriseType;
    private OrganizationDirectory organizationDirectory;

    public OrganizationDirectory getOrganizationDirectory() {
        return organizationDirectory;
    }
    
    // The kinds of enterprise in the network: one carmaker, one parts
    // supplier and one dealer network.
    public enum EnterpriseType{
        Carmaker("Carmaker"),
        PartsSupplier("Parts Supplier"),
        DealerNetwork("Dealer Network");
        
        private String value;
        
        private EnterpriseType(String value){
            this.value=value;
        }
        public String getValue() {
            return value;
        }
        @Override
        public String toString(){
        return value;
    }
    }

    public EnterpriseType getEnterpriseType() {
        return enterpriseType;
    }

    public void setEnterpriseType(EnterpriseType enterpriseType) {
        this.enterpriseType = enterpriseType;
    }
    
    public Enterprise(String name,EnterpriseType type){
        super(name);
        this.enterpriseType=type;
        organizationDirectory=new OrganizationDirectory();
    }

    /**
     * Returns the organization types this kind of enterprise can have, the
     * same way getSupportedRole() lists the roles an organization can have.
     * Manage Organization only offers these types.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public abstract ArrayList<Organization.Type> getSupportedOrganizationTypes();
}
