package ui.AdministrativeRole;

import Business.Employee.Employee;
import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import Business.UserAccount.UserAccount;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Enterprise Admin screen to add, edit and delete employees.
 * Pick an organization to see its employees, click a row to load it into
 * the form, then Update or Delete it. Every field is checked the same
 * way for Add and Update (name, email, phone and age).
 * Started from the EcoSystemDemo template. Email, phone, age and their
 * checks by Hemanth Bezawada (NUID 002059527); Update and Delete by
 * Christopher Ogden (NUID 003959375).
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ManageEmployeeJPanel extends javax.swing.JPanel {

    private OrganizationDirectory organizationDir;
    private JPanel userProcessContainer;

    // A simple email shape: name@domain.ext
    private static final String EMAIL_PATTERN = "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}";
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 70;

    /**
     * Creates the screen for one enterprise's organizations, fills both
     * organization drop-downs and sets the column widths so full email
     * addresses fit.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ManageEmployeeJPanel(JPanel userProcessContainer, OrganizationDirectory organizationDir) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.organizationDir = organizationDir;

        populateOrganizationComboBox();
        populateOrganizationEmpComboBox();

        int[] widths = {40, 150, 230, 120, 40, 120};
        for (int i = 0; i < widths.length; i++) {
            tblEmployees.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /**
     * Fills the drop-down that picks which organization's employees the
     * table shows.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void populateOrganizationComboBox() {
        organizationJComboBox.removeAllItems();
        for (Organization organization : organizationDir.getOrganizationList()) {
            organizationJComboBox.addItem(organization);
        }
    }

    /**
     * Fills the drop-down that picks the organization a new employee
     * works in.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void populateOrganizationEmpComboBox() {
        organizationEmpJComboBox.removeAllItems();
        for (Organization organization : organizationDir.getOrganizationList()) {
            organizationEmpJComboBox.addItem(organization);
        }
    }

    /**
     * Shows the employees of one organization with their contact details
     * and their login, if they have one. Column 1 holds the employee
     * itself, so the buttons can get it back.
     * Written by: Hemanth Bezawada (NUID 002059527)
     * Login column added by: Christopher Ogden (NUID 003959375)
     */
    private void populateTable(Organization organization) {
        DefaultTableModel model = (DefaultTableModel) tblEmployees.getModel();
        model.setRowCount(0);
        for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()) {
            Object[] row = new Object[6];
            row[0] = employee.getId();
            row[1] = employee;
            row[2] = employee.getEmail();
            row[3] = employee.getPhone();
            if (employee.getAge() > 0) {
                row[4] = employee.getAge();
            } else {
                row[4] = "";
            }
            UserAccount login = findLogin(organization, employee);
            row[5] = login == null ? "-" : login.getUsername();
            model.addRow(row);
        }
    }

    /**
     * Returns the login of this employee in the organization, or null if
     * they do not have one.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private UserAccount findLogin(Organization organization, Employee employee) {
        for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
            if (account.getEmployee() == employee) {
                return account;
            }
        }
        return null;
    }

    /**
     * Returns the employee in the selected row, or null (with a message)
     * when no row is selected.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private Employee getSelectedEmployee() {
        int selectedRow = tblEmployees.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee in the table first.");
            return null;
        }
        return (Employee) tblEmployees.getValueAt(selectedRow, 1);
    }

    /**
     * Checks the employee form (used by Add and Update). Shows a message for
     * the first problem, puts the cursor in that field and returns false.
     * skip is the employee being edited (null when adding), so their own
     * email does not count as taken.
     * Written by: Hemanth Bezawada (NUID 002059527)
     * Changed for Update by: Christopher Ogden (NUID 003959375)
     */
    private boolean validateForm(Employee skip) {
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
        if (isEmailTaken(email, skip)) {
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
     * has this email (ignoring upper and lower case). The employee being
     * edited (skip) is not counted.
     * Written by: Hemanth Bezawada (NUID 002059527)
     * Changed for Update by: Christopher Ogden (NUID 003959375)
     */
    private boolean isEmailTaken(String email, Employee skip) {
        for (Organization organization : organizationDir.getOrganizationList()) {
            for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()) {
                if (employee != skip && employee.getEmail() != null && employee.getEmail().equalsIgnoreCase(email)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Empties the employee fields and unselects the table.
     * Written by: Hemanth Bezawada (NUID 002059527)
     * Unselecting the table added by: Christopher Ogden (NUID 003959375)
     */
    private void clearForm() {
        nameJTextField.setText("");
        emailJTextField.setText("");
        phoneJTextField.setText("");
        ageJTextField.setText("");
        tblEmployees.clearSelection();
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleJLabel = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        organizationJComboBox = new javax.swing.JComboBox();
        scrollEmployees = new javax.swing.JScrollPane();
        tblEmployees = new javax.swing.JTable();
        lblHint = new javax.swing.JLabel();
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
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();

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
        add(organizationJComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 100, 220, -1));

        tblEmployees.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Name", "Email", "Phone", "Age", "Login"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        tblEmployees.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEmployeesMouseClicked(evt);
            }
        });
        scrollEmployees.setViewportView(tblEmployees);

        add(scrollEmployees, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 700, 130));

        lblHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblHint.setText("Click a row to load it into the form, then Update or Delete it.");
        add(lblHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 278, 520, -1));

        newEmployeeJLabel.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        newEmployeeJLabel.setText("Employee Details");
        add(newEmployeeJLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 305, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel3.setText("Organization:");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 340, 140, -1));

        add(organizationEmpJComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 340, 220, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel2.setText("Name:");
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 375, 140, -1));

        add(nameJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 375, 220, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel4.setText("Email:");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 410, 140, -1));

        add(emailJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 410, 220, -1));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setText("Phone:");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 445, 140, -1));

        add(phoneJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 445, 220, -1));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel6.setText("Age:");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 480, 140, -1));

        add(ageJTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 480, 80, -1));

        backJButton.setText("<< Back");
        backJButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backJButtonActionPerformed(evt);
            }
        });
        add(backJButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 535, 100, -1));

        addJButton.setText("Add");
        addJButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addJButtonActionPerformed(evt);
            }
        });
        add(addJButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 535, 100, -1));

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 535, 100, -1));

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 535, 100, -1));

        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 535, 100, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Shows the employees of the organization that was picked.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void organizationJComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_organizationJComboBoxActionPerformed
        Organization organization = (Organization) organizationJComboBox.getSelectedItem();
        if (organization != null) {
            populateTable(organization);
        }
    }//GEN-LAST:event_organizationJComboBoxActionPerformed

    /**
     * Loads the clicked employee into the form.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void tblEmployeesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEmployeesMouseClicked
        int selectedRow = tblEmployees.getSelectedRow();
        if (selectedRow >= 0) {
            Employee employee = (Employee) tblEmployees.getValueAt(selectedRow, 1);
            organizationEmpJComboBox.setSelectedItem(organizationJComboBox.getSelectedItem());
            nameJTextField.setText(employee.getName());
            emailJTextField.setText(employee.getEmail() == null ? "" : employee.getEmail());
            phoneJTextField.setText(employee.getPhone() == null ? "" : employee.getPhone());
            ageJTextField.setText(employee.getAge() > 0 ? String.valueOf(employee.getAge()) : "");
        }
    }//GEN-LAST:event_tblEmployeesMouseClicked

    /**
     * Adds a new employee to the chosen organization after checking the form.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void addJButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addJButtonActionPerformed
        if (!validateForm(null)) {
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

    /**
     * Saves the form's name, email, phone and age to the selected employee
     * after the same checks as Add and a confirmation. An employee stays in
     * their organization.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        Employee employee = getSelectedEmployee();
        if (employee == null) {
            return;
        }
        Organization organization = (Organization) organizationJComboBox.getSelectedItem();
        if (organizationEmpJComboBox.getSelectedItem() != organization) {
            JOptionPane.showMessageDialog(this, "An employee cannot move to another organization. Add them there instead.");
            return;
        }
        if (!validateForm(employee)) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Save the changes to " + employee.getName() + "?",
                "Update Employee", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        employee.setName(nameJTextField.getText().trim());
        employee.setEmail(emailJTextField.getText().trim());
        employee.setPhone(phoneJTextField.getText().trim());
        employee.setAge(Integer.parseInt(ageJTextField.getText().trim()));
        populateTable(organization);
        clearForm();
        JOptionPane.showMessageDialog(this, employee.getName() + " was updated.");
    }//GEN-LAST:event_btnUpdateActionPerformed

    /**
     * Deletes the selected employee after the Enterprise Admin confirms.
     * An employee with a login cannot be deleted: delete the login first in
     * Manage User Accounts.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        Employee employee = getSelectedEmployee();
        if (employee == null) {
            return;
        }
        Organization organization = (Organization) organizationJComboBox.getSelectedItem();
        UserAccount login = findLogin(organization, employee);
        if (login != null) {
            JOptionPane.showMessageDialog(this, employee.getName() + " has the login " + login.getUsername()
                    + ".\nDelete the login first in Manage User Accounts.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + employee.getName() + " from " + organization.getName()
                + "? This cannot be undone.", "Delete Employee", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        organization.getEmployeeDirectory().deleteEmployee(employee);
        populateTable(organization);
        clearForm();
        JOptionPane.showMessageDialog(this, employee.getName() + " was deleted.");
    }//GEN-LAST:event_btnDeleteActionPerformed

    /**
     * Empties the form so a new employee can be added.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    /**
     * Goes back to the Enterprise Admin work area and refreshes its summary.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void backJButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backJButtonActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        AdminWorkAreaJPanel workArea = (AdminWorkAreaJPanel) component;
        workArea.showSummary();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_backJButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addJButton;
    private javax.swing.JTextField ageJTextField;
    private javax.swing.JButton backJButton;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JTextField emailJTextField;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel lblHint;
    private javax.swing.JTextField nameJTextField;
    private javax.swing.JLabel newEmployeeJLabel;
    private javax.swing.JComboBox organizationEmpJComboBox;
    private javax.swing.JComboBox organizationJComboBox;
    private javax.swing.JTextField phoneJTextField;
    private javax.swing.JScrollPane scrollEmployees;
    private javax.swing.JTable tblEmployees;
    private javax.swing.JLabel titleJLabel;
    // End of variables declaration//GEN-END:variables
}
