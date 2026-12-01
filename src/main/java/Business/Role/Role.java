/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;

/**
 *
 * @author raunak
 */
public abstract class Role {
    
    // The kinds of role a user account can have.
    // System Admin and Enterprise Admin manage the network; the other eight
    // roles do the recall work in Sharin Motors, Norte Parts and Liberty Auto Group.
    public enum RoleType{
        SystemAdmin("System Admin"),
        Admin("Enterprise Admin"),
        SafetyEngineer("Safety Engineer"),
        RecallManager("Recall Manager"),
        ProductionPlanner("Production Planner"),
        QualityInspector("Quality Inspector"),
        ShippingCoordinator("Shipping Coordinator"),
        ServiceAdvisor("Service Advisor"),
        ServiceTechnician("Service Technician"),
        ClaimsProcessor("Claims Processor");
        
        private String value;
        private RoleType(String value){
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return value;
        }
    }
    
    public abstract JPanel createWorkArea(JPanel userProcessContainer, 
            UserAccount account, 
            Organization organization, 
            Enterprise enterprise, 
            EcoSystem business);

    /**
     * Each role says which RoleType it is, for example RoleType.SafetyEngineer.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public abstract RoleType getRoleType();

    /**
     * Shows the role's readable name, like "Safety Engineer", in drop-downs
     * and tables instead of the Java class name.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return getRoleType().getValue();
    }
    
    
}