package ui.SystemAdminWorkArea;

import Business.EcoSystem;
import Business.InputValidator;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * System Admin screen to add, rename and delete enterprises.
 * Click a row to load it into the form, then Update or Delete it.
 * Only the name can be changed: the type decides which organizations an
 * enterprise has, so it stays the same.
 * Started from the EcoSystemDemo template; rebuilt with Update, Delete
 * and input checks.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ManageEnterpriseJPanel extends javax.swing.JPanel {

    private JPanel userProcessContainer;
    private EcoSystem system;

    /**
     * Creates the screen, saves the screen container and the system,
     * then fills the table and the two drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ManageEnterpriseJPanel(JPanel userProcessContainer, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.system = system;

        populateTable();
        populateComboBoxes();
    }

    /**
     * Fills the table with every enterprise in every network. Column 0
     * holds the enterprise and column 1 its network, so the buttons can
     * get them back.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblEnterprises.getModel();
        model.setRowCount(0);
        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                Object[] row = new Object[4];
                row[0] = enterprise;
                row[1] = network;
                row[2] = enterprise.getEnterpriseType().getValue();
                row[3] = enterprise.getOrganizationDirectory().getOrganizationList().size();
                model.addRow(row);
            }
        }
    }

    /**
     * Fills the network drop-down and the enterprise type drop-down.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateComboBoxes() {
        cmbNetwork.removeAllItems();
        for (Network network : system.getNetworkList()) {
            cmbNetwork.addItem(network);
        }
        cmbType.removeAllItems();
        for (Enterprise.EnterpriseType type : Enterprise.EnterpriseType.values()) {
            cmbType.addItem(type);
        }
    }

    /**
     * Returns the selected row number, or -1 (with a message) when no row
     * is selected.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private int getSelectedRow() {
        int selectedRow = tblEnterprises.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an enterprise in the table first.");
        }
        return selectedRow;
    }

    /**
     * Returns true when another enterprise in any network already has this
     * name (upper or lower case does not matter). The enterprise being
     * renamed is skipped.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private boolean isNameTaken(String name, Enterprise skip) {
        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (enterprise != skip && enterprise.getName().equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks the name typed in the form. Shows a message and returns null
     * when it is empty, breaks the name rule (see InputValidator) or is
     * already used by another enterprise.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private String readName(Enterprise skip) {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the enterprise name.");
            return null;
        }
        if (!InputValidator.isValidOrganizationName(name)) {
            JOptionPane.showMessageDialog(this, "The name must be 2 to 50 characters, start with a letter or digit, include a letter\nand use only letters, digits, spaces and & . ' -, for example Liberty Auto Group.");
            return null;
        }
        if (isNameTaken(name, skip)) {
            JOptionPane.showMessageDialog(this, "An enterprise named " + name + " already exists.");
            return null;
        }
        return name;
    }

    /**
     * Empties the name and unselects the table.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void clearForm() {
        txtName.setText("");
        tblEnterprises.clearSelection();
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
        scrollEnterprises = new javax.swing.JScrollPane();
        tblEnterprises = new javax.swing.JTable();
        lblHint = new javax.swing.JLabel();
        lblNetwork = new javax.swing.JLabel();
        cmbNetwork = new javax.swing.JComboBox();
        lblType = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        btnBack = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Manage Enterprises");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        tblEnterprises.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Enterprise", "Network", "Type", "Organizations"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        tblEnterprises.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEnterprisesMouseClicked(evt);
            }
        });
        scrollEnterprises.setViewportView(tblEnterprises);

        add(scrollEnterprises, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 640, 170));

        lblHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblHint.setText("Click a row to load it into the form, then Update or Delete it.");
        add(lblHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 278, 400, -1));

        lblNetwork.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblNetwork.setText("Network:");
        add(lblNetwork, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 315, 170, -1));

        add(cmbNetwork, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 315, 240, -1));

        lblType.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblType.setText("Enterprise Type:");
        add(lblType, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 350, 170, -1));

        add(cmbType, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 350, 240, -1));

        lblName.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblName.setText("Enterprise Name:");
        add(lblName, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 385, 170, -1));

        add(txtName, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 385, 240, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 445, 100, -1));

        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 445, 100, -1));

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 445, 100, -1));

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 445, 100, -1));

        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 445, 100, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Loads the clicked enterprise into the form.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void tblEnterprisesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEnterprisesMouseClicked
        int selectedRow = tblEnterprises.getSelectedRow();
        if (selectedRow >= 0) {
            Enterprise enterprise = (Enterprise) tblEnterprises.getValueAt(selectedRow, 0);
            Network network = (Network) tblEnterprises.getValueAt(selectedRow, 1);
            txtName.setText(enterprise.getName());
            cmbNetwork.setSelectedItem(network);
            cmbType.setSelectedItem(enterprise.getEnterpriseType());
        }
    }//GEN-LAST:event_tblEnterprisesMouseClicked

    /**
     * Adds a new enterprise of the chosen type to the chosen network.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        Network network = (Network) cmbNetwork.getSelectedItem();
        Enterprise.EnterpriseType type = (Enterprise.EnterpriseType) cmbType.getSelectedItem();
        if (network == null) {
            JOptionPane.showMessageDialog(this, "Please add a network first (Manage Network).");
            return;
        }
        if (type == null) {
            JOptionPane.showMessageDialog(this, "Please pick an enterprise type.");
            return;
        }
        String name = readName(null);
        if (name == null) {
            return;
        }
        network.getEnterpriseDirectory().createAndAddEnterprise(name, type);
        populateTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Enterprise " + name + " (" + type.getValue() + ") was added to " + network.getName() + ".");
    }//GEN-LAST:event_btnAddActionPerformed

    /**
     * Renames the selected enterprise after the System Admin confirms.
     * The network and type cannot be changed.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        int selectedRow = getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        Enterprise enterprise = (Enterprise) tblEnterprises.getValueAt(selectedRow, 0);
        Network network = (Network) tblEnterprises.getValueAt(selectedRow, 1);
        if (cmbNetwork.getSelectedItem() != network || cmbType.getSelectedItem() != enterprise.getEnterpriseType()) {
            JOptionPane.showMessageDialog(this, "Only the name can be changed. To use another network or type,"
                    + "\ndelete this enterprise and add it again.");
            return;
        }
        String name = readName(enterprise);
        if (name == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Rename enterprise " + enterprise.getName() + " to " + name + "?",
                "Update Enterprise", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        enterprise.setName(name);
        populateTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "The enterprise is now called " + name + ".");
    }//GEN-LAST:event_btnUpdateActionPerformed

    /**
     * Deletes the selected enterprise and its admin logins after the
     * System Admin confirms. An enterprise that still has organizations
     * cannot be deleted, so no requests or users are lost.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int selectedRow = getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        Enterprise enterprise = (Enterprise) tblEnterprises.getValueAt(selectedRow, 0);
        Network network = (Network) tblEnterprises.getValueAt(selectedRow, 1);
        int organizationCount = enterprise.getOrganizationDirectory().getOrganizationList().size();
        if (organizationCount > 0) {
            JOptionPane.showMessageDialog(this, enterprise.getName() + " still has " + organizationCount
                    + " organization(s).\nIts Enterprise Admin must delete them first (Manage Organization).");
            return;
        }
        int adminCount = enterprise.getUserAccountDirectory().getUserAccountList().size();
        int answer = JOptionPane.showConfirmDialog(this, "Delete enterprise " + enterprise.getName() + " and its " + adminCount
                + " admin login(s)? This cannot be undone.", "Delete Enterprise", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        network.getEnterpriseDirectory().deleteEnterprise(enterprise);
        populateTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Enterprise " + enterprise.getName() + " was deleted.");
    }//GEN-LAST:event_btnDeleteActionPerformed

    /**
     * Empties the form so a new enterprise can be added.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    /**
     * Goes back to the System Admin work area and refreshes its tree.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        SystemAdminWorkAreaJPanel workArea = (SystemAdminWorkAreaJPanel) component;
        workArea.populateTree();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox cmbNetwork;
    private javax.swing.JComboBox cmbType;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblNetwork;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblType;
    private javax.swing.JScrollPane scrollEnterprises;
    private javax.swing.JTable tblEnterprises;
    private javax.swing.JTextField txtName;
    // End of variables declaration//GEN-END:variables
}
