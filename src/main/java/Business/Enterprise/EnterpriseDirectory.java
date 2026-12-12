/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Enterprise;

import Business.Organization.OrganizationDirectory;
import java.util.ArrayList;

/**
 *
 * @author MyPC1
 */
public class EnterpriseDirectory {
    private ArrayList<Enterprise> enterpriseList;
   

    public ArrayList<Enterprise> getEnterpriseList() {
        return enterpriseList;
    }

    public void setEnterpriseList(ArrayList<Enterprise> enterpriseList) {
        this.enterpriseList = enterpriseList;
    }
    
    public EnterpriseDirectory(){
        enterpriseList=new ArrayList<Enterprise>();
    }
    
    /**
     * Creates the enterprise that matches the chosen type and adds it to the list.
     * Returns null if the type is not one we know.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Enterprise createAndAddEnterprise(String name,Enterprise.EnterpriseType type){
        Enterprise enterprise=null;
        if(type==Enterprise.EnterpriseType.Carmaker){
            enterprise=new CarmakerEnterprise(name);
        }
        else if(type==Enterprise.EnterpriseType.PartsSupplier){
            enterprise=new PartsSupplierEnterprise(name);
        }
        else if(type==Enterprise.EnterpriseType.DealerNetwork){
            enterprise=new DealerNetworkEnterprise(name);
        }

        if(enterprise!=null){
            enterpriseList.add(enterprise);
        }
        return enterprise;
    }

    /**
     * Removes an enterprise from the network (Manage Enterprise checks
     * first that it has no organizations left).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void deleteEnterprise(Enterprise enterprise){
        enterpriseList.remove(enterprise);
    }
}
