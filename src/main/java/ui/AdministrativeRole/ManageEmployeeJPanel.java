/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package ui.AdministrativeRole;

import Business.Employee.Employee;
import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author raunak
 */
public class ManageEmployeeJPanel extends javax.swing.JPanel {

    private OrganizationDirectory organizationDir;
    private JPanel userProcessContainer;

    // A simple email shape: name@domain.ext
    private static final String EMAIL_PATTERN = "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}";
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 70;
    
    /**
     * Creates new form ManageOrganizationJPanel
     */
    public ManageEmployeeJPanel(JPanel userProcessContainer,OrganizationDirectory organizationDir) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.organizationDir = organizationDir;
        
        populateOrganizationComboBox();
        populateOrganizationEmpComboBox();

        // Column widths, so full email addresses fit
        organizationJTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        organizationJTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        organizationJTable.getColumnModel().getColumn(2).setPreferredWidth(270);
        organizationJTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        organizationJTable.getColumnModel().getColumn(4).setPreferredWidth(50);
    }
    
    public void populateOrganizationComboBox(){
        organizationJComboBox.removeAllItems();
        
        for (Organization organization : organizationDir.getOrganizationList()){
            organizationJComboBox.addItem(organization);
        }
    }
    
    public void populateOrganizationEmpComboBox(){
        organizationEmpJComboBox.removeAllItems();
        
        for (Organization organization : organizationDir.getOrganizationList()){
            organizationEmpJComboBox.addItem(organization);
        }
    }

    /**
     * Shows the employees of one organization with their contact details.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void populateTable(Organization organization){
        DefaultTableModel model = (DefaultTableModel) organizationJTable.getModel();
        
        model.setRowCount(0);
        
        for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()){
            Object[] row = new Object[5];
            row[0] = employee.getId();
            row[1] = employee.getName();
            row[2] = employee.getEmail();
            row[3] = employee.getPhone();
            if (employee.getAge() > 0) {
                row[4] = employee.getAge();
            } else {
                row[4] = "";
            }
            model.addRow(row);
        }
    }

    /**
     * Checks the new employee form. Shows a message for the first problem,
     * puts the cursor in that field and returns false.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean validateForm() {
        Organization organization = (Organization) organizationEmpJComboBox.getSelectedItem();
        String name = nameJTextField.getText().trim();
        String email = emailJTextField.getText().trim();
        String phone = phoneJTextField.getText().trim();
        String ageText = ageJTextField.getText().trim();

        if (organization == null) {
            JOptionPane.showMessageDialog(this, "Please pick the organization the employee works in.");
            return false;
        }
        if (name.isEmpty()) {
            return showProblem("Please enter the employee's name.", nameJTextField);
        }
        if (!isValidName(name)) {
            return showProblem("The name must be 2 to 40 characters and use only letters, spaces,\n"
                    + "hyphens (-), apostrophes (') and periods (.).", nameJTextField);
        }
        if (email.isEmpty()) {
            return showProblem("Please enter the employee's email.", emailJTextField);
        }
        if (!email.matches(EMAIL_PATTERN)) {
            return showProblem("Please enter a valid email, for example jane.doe@example.com.", emailJTextField);
        }
        if (isEmailTaken(email)) {
            return showProblem("Another employee in this enterprise already uses " + email + ".", emailJTextField);
        }
        if (phone.isEmpty()) {
            return showProblem("Please enter the employee's phone number.", phoneJTextField);
        }
        if (!isValidPhone(phone)) {
            return showProblem("The phone number must have 10 to 15 digits. Spaces, dashes,\n"
                    + "brackets and a + at the start are allowed.", phoneJTextField);
        }
        if (ageText.isEmpty()) {
            return showProblem("Please enter the employee's age.", ageJTextField);
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            return showProblem("The age must be a whole number, for example 32.", ageJTextField);
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            return showProblem("The age must be between " + MIN_AGE + " and " + MAX_AGE + ".", ageJTextField);
        }
        return true;
    }

    /**
     * Shows a validation message, selects the field with the problem and
     * returns false, so validateForm() can return its result directly.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean showProblem(String message, javax.swing.JTextField field) {
        JOptionPane.showMessageDialog(this, message, "Please check the form", JOptionPane.WARNING_MESSAGE);
        field.requestFocusInWindow();
        field.selectAll();
        return false;
    }

    /**
     * True if the name is 2 to 40 characters, starts with a letter and has
     * only letters, spaces, hyphens, apostrophes and periods.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean isValidName(String name) {
        if (name.length() < 2 || name.length() > 40) {
            return false;
        }
        if (!Character.isLetter(name.charAt(0))) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!Character.isLetter(c) && c != ' ' && c != '-' && c != '\'' && c != '.') {
                return false;
            }
        }
        return true;
    }

    /**
     * True if the phone number has 10 to 15 digits. Spaces, dashes and
     * brackets are allowed between them, and a + only at the start.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean isValidPhone(String phone) {
        int digits = 0;
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (Character.isDigit(c)) {
                digits++;
            } else if (c == '+' && i == 0) {
                // allowed at the start, as in +1 or +52
            } else if (c != ' ' && c != '-' && c != '(' && c != ')') {
                return false;
            }
        }
        return digits >= 10 && digits <= 15;
    }

    /**
     * True if an employee in any organization of this enterprise already
     * has this email (ignoring upper and lower case).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean isEmailTaken(String email) {
        for (Organization organization : organizationDir.getOrganizationList()) {
            for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()) {
                if (employee.getEmail() != null && employee.getEmail().equalsIgnoreCase(email)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Empties the new employee fields after an employee is created.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void clearForm() {
        nameJTextField.setText("");
        emailJTextField.setText("");
        phoneJTextField.setText("");
        ageJTextField.setText("");
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleJLabel = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        organizationJComboBox = new javax.swing.JComboBox();
        jScrollPane1 = new javax.swing.JScrollPane();
        organizationJTable = new javax.swing.JTable();
        newEmployeeJLabel = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        organizationEmpJComboBox = new javax.swing.JComboBox();
        jLabel2 = new javax.swing.JLabel();
        nameJTextField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        emailJTextField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        phoneJTextField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        ageJTextField = new javax.swing.JTextField();
        backJButton = new javax.swing.JButton();
        addJButton = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        titleJLabel.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        titleJLabel.setText("Manage Employees");
        add(titleJLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel1.setText("Organization:");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 140, -1));

        organizationJComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                organizationJComboBoxActionPerformed(evt);
            }
        });
        add(organizationJComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 100, 200, -1));

        organizationJTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Name", "Email", "Phone", "Age"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(organizationJTable);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 700, 130));

        newEmployeeJLabel.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        newEmployeeJLabel.setText("Add an Employee");
        add(newEmployeeJLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 290, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel3.setText("Organization:");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 330, 140, -1));

        add(organizationEmpJComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 330, 200, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel2.setText("Name:");
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 370, 140, -1));

        add(nameJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 370, 200, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel4.setText("Email:");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 410, 140, -1));

        add(emailJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 410, 200, -1));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setText("Phone:");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 450, 140, -1));

        add(phoneJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 450, 200, -1));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel6.setText("Age:");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 490, 140, -1));

        add(ageJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 490, 80, -1));

        backJButton.setText("<< Back");
        backJButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backJButtonActionPerformed(evt);
            }
        });
        add(backJButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 540, 100, -1));

        addJButton.setText("Create Employee");
        addJButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addJButtonActionPerformed(evt);
            }
        });
        add(addJButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 540, 150, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Checks the form, then creates the employee in the chosen organization
     * and shows that organization's table so the new row is visible.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void addJButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addJButtonActionPerformed
        if (!validateForm()) {
            return;
        }
        Organization organization = (Organization) organizationEmpJComboBox.getSelectedItem();
        String name = nameJTextField.getText().trim();
        String email = emailJTextField.getText().trim();
        String phone = phoneJTextField.getText().trim();
        int age = Integer.parseInt(ageJTextField.getText().trim());

        organization.getEmployeeDirectory().createEmployee(name, email, phone, age);
        JOptionPane.showMessageDialog(this, name + " was added to " + organization.getName() + ".");
        clearForm();
        organizationJComboBox.setSelectedItem(organization);
        populateTable(organization);
    }//GEN-LAST:event_addJButtonActionPerformed

    private void backJButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backJButtonActionPerformed

        userProcessContainer.remove(this);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_backJButtonActionPerformed

    private void organizationJComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_organizationJComboBoxActionPerformed
        Organization organization = (Organization) organizationJComboBox.getSelectedItem();
        if (organization != null){
            populateTable(organization);
        }
    }//GEN-LAST:event_organizationJComboBoxActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addJButton;
    private javax.swing.JTextField ageJTextField;
    private javax.swing.JButton backJButton;
    private javax.swing.JTextField emailJTextField;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nameJTextField;
    private javax.swing.JLabel newEmployeeJLabel;
    private javax.swing.JComboBox organizationEmpJComboBox;
    private javax.swing.JComboBox organizationJComboBox;
    private javax.swing.JTable organizationJTable;
    private javax.swing.JTextField phoneJTextField;
    private javax.swing.JLabel titleJLabel;
    // End of variables declaration//GEN-END:variables
}
