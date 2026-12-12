/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Role.Role;
import Business.Role.SystemAdminRole;
import Business.Vehicle.VehicleDirectory;
import java.util.ArrayList;

/**
 *
 * @author MyPC1
 */
public class EcoSystem extends Organization{
    
    private static EcoSystem business;
    private ArrayList<Network> networkList;
    // Last number used for a request ID. It is saved with the system in
    // Databank.db4o, so IDs keep counting up after the app restarts.
    private int lastIdNumber = 1000;
    // Every car Sharin Motors has built, used to fill in a recall's VINs
    private VehicleDirectory vehicleDirectory;
    public static EcoSystem getInstance(){
        if(business==null){
            business=new EcoSystem();
        }
        return business;
    }
    
    public Network createAndAddNetwork(){
        Network network=new Network();
        networkList.add(network);
        return network;
    }
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roleList=new ArrayList<Role>();
        roleList.add(new SystemAdminRole());
        return roleList;
    }
    private EcoSystem(){
        super(null);
        networkList=new ArrayList<Network>();
        vehicleDirectory=new VehicleDirectory();
    }

    /**
     * Returns the list of every car Sharin Motors has built. A Databank.db4o
     * saved before this list existed loads it as null, so an empty list is
     * made instead (delete Databank.db4o to get the sample cars).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public VehicleDirectory getVehicleDirectory() {
        if (vehicleDirectory == null) {
            vehicleDirectory = new VehicleDirectory();
        }
        return vehicleDirectory;
    }

    public ArrayList<Network> getNetworkList() {
        return networkList;
    }

    /**
     * Removes a network from the system (Manage Network checks first that
     * it has no enterprises left).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void deleteNetwork(Network network) {
        networkList.remove(network);
    }

    public void setNetworkList(ArrayList<Network> networkList) {
        this.networkList = networkList;
    }

    /**
     * Employee and organization IDs come from counters that are not saved in
     * Databank.db4o, so they would start again at 1 after a restart and
     * repeat IDs that are already in use. This looks through everything that
     * was loaded and sets each counter to one more than the largest ID found.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public void restoreIdCounters() {
        int largestEmployeeId = largestEmployeeId(this);
        int largestOrganizationId = getOrganizationID();
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                largestEmployeeId = Math.max(largestEmployeeId, largestEmployeeId(enterprise));
                largestOrganizationId = Math.max(largestOrganizationId, enterprise.getOrganizationID());
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    largestEmployeeId = Math.max(largestEmployeeId, largestEmployeeId(organization));
                    largestOrganizationId = Math.max(largestOrganizationId, organization.getOrganizationID());
                }
            }
        }
        Employee.setNextId(largestEmployeeId + 1);
        Organization.setNextId(largestOrganizationId + 1);
    }

    /**
     * Returns the largest employee ID in one organization, or 0 if it has
     * no employees.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private int largestEmployeeId(Organization organization) {
        int largest = 0;
        for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()) {
            if (employee.getId() > largest) {
                largest = employee.getId();
            }
        }
        return largest;
    }
    
    /**
     * Checks that no account anywhere in the system already uses this username:
     * the system admin accounts, every enterprise admin account, and every
     * account in every organization. Returns true if the username is free.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public boolean checkIfUserIsUnique(String userName){
        // 1. System admin accounts
        if(!this.getUserAccountDirectory().checkIfUsernameIsUnique(userName)){
            return false;
        }
        for(Network network:networkList){
            for(Enterprise enterprise:network.getEnterpriseDirectory().getEnterpriseList()){
                // 2. Enterprise admin accounts
                if(!enterprise.getUserAccountDirectory().checkIfUsernameIsUnique(userName)){
                    return false;
                }
                // 3. Accounts in each organization of the enterprise
                for(Organization organization:enterprise.getOrganizationDirectory().getOrganizationList()){
                    if(!organization.getUserAccountDirectory().checkIfUsernameIsUnique(userName)){
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Returns the next unique ID with the given prefix, for example
     * nextId("PO") returns "PO-1001", then nextId("RC") returns "RC-1002".
     * Prefixes: DR defect report, RC recall, PO parts order, BT batch,
     * SH shipment, RO repair order, WC warranty claim, INV reimbursement.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public String nextId(String prefix){
        lastIdNumber = lastIdNumber + 1;
        return prefix + "-" + lastIdNumber;
    }

    /**
     * Finds the first organization of the given type anywhere in the network,
     * for example findOrganization(Organization.Type.Production) returns
     * Norte Parts' Production organization. Use it to send a work request
     * to another enterprise. Returns null if no organization matches.
     * If there could be more than one enterprise of the same kind (two
     * carmakers, say), use findOrganization(enterprise, type) instead.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Organization findOrganization(Organization.Type type){
        for(Network network:networkList){
            for(Enterprise enterprise:network.getEnterpriseDirectory().getEnterpriseList()){
                Organization organization = findOrganization(enterprise, type);
                if(organization!=null){
                    return organization;
                }
            }
        }
        return null;
    }

    /**
     * Finds the organization of the given type inside one enterprise,
     * for example findOrganization(sharinMotors, Organization.Type.RecallOperations).
     * Use it when a request must go back to a specific enterprise, such as
     * the carmaker that issued a recall. Returns null if no organization matches.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Organization findOrganization(Enterprise enterprise, Organization.Type type){
        if(enterprise==null){
            return null;
        }
        for(Organization organization:enterprise.getOrganizationDirectory().getOrganizationList()){
            if(organization.getName().equals(type.getValue())){
                return organization;
            }
        }
        return null;
    }
}
