package ui.AdministrativeRole;

import Business.EcoSystem;
import Business.InputValidator;
import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Role.Role;
import Business.UserAccount.PasswordValidator;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Enterprise Admin screen to add, edit and delete the logins of the
 * enterprise's employees. Click a row to load it into the form, then
 * Update or Delete it.
 * Update changes the password (it must be strong) and the role. The
 * username, organization and employee stay the same. A login that has
 * sent or been given requests keeps its role and cannot be deleted, so
 * no request is left without an owner.
 * Started from the EcoSystemDemo template; rebuilt with Update, Delete
 * and input checks.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ManageUserAccountJPanel extends javax.swing.JPanel {

    private JPanel container;
    private Enterprise enterprise;
    private EcoSystem system;

    /**
     * Creates the screen. The whole system is saved so a new username can
     * be checked against every account in every enterprise.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ManageUserAccountJPanel(JPanel container, Enterprise enterprise, EcoSystem system) {
        initComponents();
        this.container = container;
        this.enterprise = enterprise;
        this.system = system;

        populateOrganizationComboBox();
        populateTable();
    }

    /**
     * Fills the organization drop-down with the enterprise's organizations.
     * Picking one fills the employee and role drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateOrganizationComboBox() {
        cmbOrganization.removeAllItems();
        for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
            cmbOrganization.addItem(organization);
        }
    }

    /**
     * Fills the employee drop-down with one organization's employees.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateEmployeeComboBox(Organization organization) {
        cmbEmployee.removeAllItems();
        for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()) {
            cmbEmployee.addItem(employee);
        }
    }

    /**
     * Fills the role drop-down with the roles one organization supports.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateRoleComboBox(Organization organization) {
        cmbRole.removeAllItems();
        for (Role role : organization.getSupportedRole()) {
            cmbRole.addItem(role);
        }
    }

    /**
     * Fills the table with every login in the enterprise's organizations.
     * Column 0 holds the login and column 2 its organization, so the
     * buttons can get them back.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblUsers.getModel();
        model.setRowCount(0);
        for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
            for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
                Object[] row = new Object[5];
                row[0] = account;
                row[1] = account.getEmployee() == null ? "-" : account.getEmployee().getName();
                row[2] = organization;
                row[3] = account.getRole();
                row[4] = countRequests(organization, account);
                model.addRow(row);
            }
        }
    }

    /**
     * Counts the requests this login has sent (kept in its own queue) plus
     * the ones in its organization's queue that were assigned to it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private int countRequests(Organization organization, UserAccount account) {
        int count = account.getWorkQueue().getWorkRequestList().size();
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request.getReceiver() == account && request.getSender() != account) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns the selected row number, or -1 (with a message) when no row
     * is selected.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private int getSelectedRow() {
        int selectedRow = tblUsers.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a login in the table first.");
        }
        return selectedRow;
    }

    /**
     * Selects the role in the drop-down with the same name as this role.
     * The drop-down holds new role objects, so they are matched by name.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void selectRole(Role role) {
        for (int i = 0; i < cmbRole.getItemCount(); i++) {
            if (cmbRole.getItemAt(i).toString().equals(role.toString())) {
                cmbRole.setSelectedIndex(i);
            }
        }
    }

    /**
     * Empties the username and password and unselects the table.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        tblUsers.clearSelection();
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        scrollUsers = new javax.swing.JScrollPane();
        tblUsers = new javax.swing.JTable();
        lblHint = new javax.swing.JLabel();
        lblDetails = new javax.swing.JLabel();
        lblOrganization = new javax.swing.JLabel();
        cmbOrganization = new javax.swing.JComboBox();
        lblEmployee = new javax.swing.JLabel();
        cmbEmployee = new javax.swing.JComboBox();
        lblRole = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        lblPasswordHint = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Manage User Accounts");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Username", "Employee", "Organization", "Role", "Requests"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        tblUsers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblUsersMouseClicked(evt);
            }
        });
        scrollUsers.setViewportView(tblUsers);

        add(scrollUsers, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 700, 160));

        lblHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblHint.setText("Click a row to load it into the form, then Update or Delete it.");
        add(lblHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 268, 520, -1));

        lblDetails.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblDetails.setText("Login Details");
        add(lblDetails, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 295, -1, -1));

        lblOrganization.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblOrganization.setText("Organization:");
        add(lblOrganization, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 330, 140, -1));

        cmbOrganization.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOrganizationActionPerformed(evt);
            }
        });
        add(cmbOrganization, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 330, 220, -1));

        lblEmployee.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblEmployee.setText("Employee:");
        add(lblEmployee, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 365, 140, -1));

        add(cmbEmployee, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 365, 220, -1));

        lblRole.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRole.setText("Role:");
        add(lblRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 400, 140, -1));

        add(cmbRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 400, 220, -1));

        lblUsername.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblUsername.setText("Username:");
        add(lblUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 435, 140, -1));

        add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 435, 220, -1));

        lblPassword.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblPassword.setText("Password:");
        add(lblPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 470, 140, -1));

        add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 470, 220, -1));

        lblPasswordHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblPasswordHint.setText("On Update, leave blank to keep the password");
        add(lblPasswordHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 470, 300, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 525, 100, -1));

        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 525, 100, -1));

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 525, 100, -1));

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 525, 100, -1));

        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 525, 100, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Shows the employees and roles of the organization that was picked.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void cmbOrganizationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOrganizationActionPerformed
        Organization organization = (Organization) cmbOrganization.getSelectedItem();
        if (organization != null) {
            populateEmployeeComboBox(organization);
            populateRoleComboBox(organization);
        }
    }//GEN-LAST:event_cmbOrganizationActionPerformed

    /**
     * Loads the clicked login into the form. The password box stays empty.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void tblUsersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblUsersMouseClicked
        int selectedRow = tblUsers.getSelectedRow();
        if (selectedRow >= 0) {
            UserAccount account = (UserAccount) tblUsers.getValueAt(selectedRow, 0);
            cmbOrganization.setSelectedItem(tblUsers.getValueAt(selectedRow, 2));
            cmbEmployee.setSelectedItem(account.getEmployee());
            selectRole(account.getRole());
            txtUsername.setText(account.getUsername());
            txtPassword.setText("");
        }
    }//GEN-LAST:event_tblUsersMouseClicked

    /**
     * Creates a login for the selected employee after checking the form:
     * an organization, employee and role are picked, the username follows
     * the username rule (see InputValidator) and is not used anywhere in
     * the system, and the password is strong (see PasswordValidator).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        Organization organization = (Organization) cmbOrganization.getSelectedItem();
        Employee employee = (Employee) cmbEmployee.getSelectedItem();
        Role role = (Role) cmbRole.getSelectedItem();
        String userName = txtUsername.getText().trim();
        String password = String.valueOf(txtPassword.getPassword());

        if (organization == null || role == null) {
            JOptionPane.showMessageDialog(this, "Please pick an organization and a role.");
            return;
        }
        if (employee == null) {
            JOptionPane.showMessageDialog(this, "This organization has no employees yet. Add one in Manage Employees first.");
            return;
        }
        if (userName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a username.");
            return;
        }
        if (!InputValidator.isValidUsername(userName)) {
            JOptionPane.showMessageDialog(this, "The username must be 3 to 30 characters and use only letters, digits,\nperiods (.), underscores (_) and hyphens (-), for example recall.manager.");
            return;
        }
        if (!system.checkIfUserIsUnique(userName)) {
            JOptionPane.showMessageDialog(this, "The username " + userName + " is already taken. Please choose another.");
            return;
        }
        if (!PasswordValidator.isStrong(password)) {
            JOptionPane.showMessageDialog(this, "The password is not strong enough. It needs:\n" + PasswordValidator.problems(password));
            return;
        }

        organization.getUserAccountDirectory().createUserAccount(userName, password, employee, role);
        populateTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Login " + userName + " was created for " + employee.getName() + " (" + role + ").");
    }//GEN-LAST:event_btnAddActionPerformed

    /**
     * Saves a new role and, if one was typed, a new password for the
     * selected login after the Enterprise Admin confirms. The username,
     * organization and employee cannot be changed, and a login with
     * requests keeps its role.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        int selectedRow = getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        UserAccount account = (UserAccount) tblUsers.getValueAt(selectedRow, 0);
        Organization organization = (Organization) tblUsers.getValueAt(selectedRow, 2);
        Role role = (Role) cmbRole.getSelectedItem();
        String password = String.valueOf(txtPassword.getPassword());

        if (!txtUsername.getText().trim().equals(account.getUsername())) {
            JOptionPane.showMessageDialog(this, "The username cannot be changed. Delete this login and add a new one instead.");
            return;
        }
        if (cmbOrganization.getSelectedItem() != organization || cmbEmployee.getSelectedItem() != account.getEmployee()) {
            JOptionPane.showMessageDialog(this, "A login stays with its employee and organization. Add a new login instead.");
            return;
        }
        boolean newRole = role != null && !role.toString().equals(account.getRole().toString());
        boolean newPassword = !password.isEmpty();
        if (!newRole && !newPassword) {
            JOptionPane.showMessageDialog(this, "Nothing to change. Pick a new role or type a new password.");
            return;
        }
        int requests = countRequests(organization, account);
        if (newRole && requests > 0) {
            JOptionPane.showMessageDialog(this, account.getUsername() + " has " + requests
                    + " request(s), so its role cannot change.\nThose requests belong to the " + account.getRole() + " role.");
            return;
        }
        if (newPassword && !PasswordValidator.isStrong(password)) {
            JOptionPane.showMessageDialog(this, "The new password is not strong enough. It needs:\n" + PasswordValidator.problems(password));
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Save the changes to " + account.getUsername() + "?",
                "Update Login", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        String message = account.getUsername() + " was updated.";
        if (newRole) {
            account.setRole(role);
            message = message + " The role is now " + role + ".";
        }
        if (newPassword) {
            account.setPassword(password);
            message = message + " The password was changed.";
        }
        populateTable();
        clearForm();
        JOptionPane.showMessageDialog(this, message);
    }//GEN-LAST:event_btnUpdateActionPerformed

    /**
     * Deletes the selected login after the Enterprise Admin confirms. A
     * login that has sent or been given requests cannot be deleted. The
     * employee stays, and can then be deleted in Manage Employees.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int selectedRow = getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        UserAccount account = (UserAccount) tblUsers.getValueAt(selectedRow, 0);
        Organization organization = (Organization) tblUsers.getValueAt(selectedRow, 2);
        int requests = countRequests(organization, account);
        if (requests > 0) {
            JOptionPane.showMessageDialog(this, account.getUsername() + " has " + requests
                    + " request(s) (sent or assigned).\nDeleting the login would leave them without an owner.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete the login " + account.getUsername() + "? The employee stays."
                + " This cannot be undone.", "Delete Login", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        organization.getUserAccountDirectory().deleteUserAccount(account);
        populateTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "The login " + account.getUsername() + " was deleted.");
    }//GEN-LAST:event_btnDeleteActionPerformed

    /**
     * Empties the form so a new login can be added.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    /**
     * Goes back to the Enterprise Admin work area and refreshes its summary.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        container.remove(this);
        Component[] componentArray = container.getComponents();
        Component component = componentArray[componentArray.length - 1];
        AdminWorkAreaJPanel workArea = (AdminWorkAreaJPanel) component;
        workArea.showSummary();
        CardLayout layout = (CardLayout) container.getLayout();
        layout.previous(container);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox cmbEmployee;
    private javax.swing.JComboBox cmbOrganization;
    private javax.swing.JComboBox cmbRole;
    private javax.swing.JLabel lblDetails;
    private javax.swing.JLabel lblEmployee;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblOrganization;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPasswordHint;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JScrollPane scrollUsers;
    private javax.swing.JTable tblUsers;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
