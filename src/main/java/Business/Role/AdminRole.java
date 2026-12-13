/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import ui.AdministrativeRole.AdminWorkAreaJPanel;
import javax.swing.JPanel;

/**
 *
 * @author raunak
 */
public class AdminRole extends Role{

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        // The system is passed on so Manage User Accounts can check usernames
        // across every enterprise (changed by Christopher Ogden, NUID 003959375)
        return new AdminWorkAreaJPanel(userProcessContainer, enterprise, business);
    }

    /**
     * Tells which kind of role this is, so it shows as "Enterprise Admin" in lists.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public RoleType getRoleType() {
        return RoleType.Admin;
    }

    
    
}
