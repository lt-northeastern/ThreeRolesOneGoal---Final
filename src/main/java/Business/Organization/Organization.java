/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Organization;

import Business.Employee.EmployeeDirectory;
import Business.Role.Role;
import Business.UserAccount.UserAccountDirectory;
import Business.WorkQueue.WorkQueue;
import java.util.ArrayList;

/**
 *
 * @author raunak
 */
public abstract class Organization {

    private String name;
    private WorkQueue workQueue;
    private EmployeeDirectory employeeDirectory;
    private UserAccountDirectory userAccountDirectory;
    private int organizationID;
    private static int counter=0;
    
    // The kinds of organization an enterprise can have, two per enterprise:
    // Sharin Motors: QualitySafety, RecallOperations
    // Norte Parts: Production, Logistics
    // Liberty Auto Group: ServiceDepartment, WarrantyClaims
    public enum Type{
        QualitySafety("Quality & Safety"),
        RecallOperations("Recall Operations"),
        Production("Production"),
        Logistics("Logistics"),
        ServiceDepartment("Service Department"),
        WarrantyClaims("Warranty & Claims");

        private String value;
        private Type(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "Quality & Safety", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    public Organization(String name) {
        this.name = name;
        workQueue = new WorkQueue();
        employeeDirectory = new EmployeeDirectory();
        userAccountDirectory = new UserAccountDirectory();
        organizationID = counter;
        ++counter;
    }

    public abstract ArrayList<Role> getSupportedRole();
    
    public UserAccountDirectory getUserAccountDirectory() {
        return userAccountDirectory;
    }

    public int getOrganizationID() {
        return organizationID;
    }

    /**
     * Sets the ID the next new organization gets. The counter is not saved
     * in Databank.db4o, so EcoSystem.restoreIdCounters() calls this after a
     * reload to keep new IDs above the saved ones.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public static void setNextId(int nextId) {
        counter = nextId;
    }

    public EmployeeDirectory getEmployeeDirectory() {
        return employeeDirectory;
    }
    
    public String getName() {
        return name;
    }

    public WorkQueue getWorkQueue() {
        return workQueue;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setWorkQueue(WorkQueue workQueue) {
        this.workQueue = workQueue;
    }

    @Override
    public String toString() {
        return name;
    }
    
    
}
