/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Employee;

/**
 *
 * @author raunak
 */
public class Employee {
    
    private String name;
    private int id;
    private String email;
    private String phone;
    private int age;
    private static int count = 1;

    public Employee() {
        id = count;
        count++;
    }

    public int getId() {
        return id;
    }

    /**
     * Sets the ID the next new employee gets. The counter is not saved in
     * Databank.db4o, so EcoSystem.restoreIdCounters() calls this after a
     * reload to keep new IDs above the saved ones.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public static void setNextId(int nextId) {
        count = nextId;
    }

    public void setName(String name) {
        this.name = name;
    }

    
    public String getName() {
        return name;
    }

    /**
     * Returns the employee's work email.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the employee's work email.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the employee's phone number.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the employee's phone number.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Returns the employee's age, or 0 if it was never entered.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public int getAge() {
        return age;
    }

    /**
     * Sets the employee's age.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return name;
    }
    
    
}
