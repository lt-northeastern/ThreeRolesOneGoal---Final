/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Employee;

import java.util.ArrayList;

/**
 *
 * @author raunak
 */
public class EmployeeDirectory {
    
    private ArrayList<Employee> employeeList;

    public EmployeeDirectory() {
        employeeList = new ArrayList();
    }

    public ArrayList<Employee> getEmployeeList() {
        return employeeList;
    }
    
    public Employee createEmployee(String name){
        Employee employee = new Employee();
        employee.setName(name);
        employeeList.add(employee);
        return employee;
    }

    /**
     * Creates an employee with full details (used by Manage Employees,
     * which checks the values before calling this).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public Employee createEmployee(String name, String email, String phone, int age){
        Employee employee = createEmployee(name);
        employee.setEmail(email);
        employee.setPhone(phone);
        employee.setAge(age);
        return employee;
    }

    /**
     * Removes an employee from this directory.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void deleteEmployee(Employee employee){
        employeeList.remove(employee);
    }
}