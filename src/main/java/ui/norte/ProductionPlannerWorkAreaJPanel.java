package ui.norte;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.PartsOrderRequest;
import Business.WorkQueue.QualityInspectionRequest;
import Business.WorkQueue.WorkRequest;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.CardLayout;

/**
 * Work area for the Production Planner at Norte Parts.
 * Shows the parts orders and quality inspections in the Production queue and
 * opens the Process Parts Order, Request Inspection and Request Shipment screens.
 *
 * @author Christopher Ogden (NUID 003959375) - starting screen
 * @author Luke Tomlinson (NUID 003989857) - request table and buttons
 */
public class ProductionPlannerWorkAreaJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    Organization organization;
    Enterprise enterprise;
    EcoSystem system;

    /**
     * Creates the work area and saves what the screens will need:
     * the screen container, the logged-in account, their organization,
     * their enterprise and the whole system.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ProductionPlannerWorkAreaJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.system = system;

        displayUserInfo();
        populateTable();
    }

    /**
     * Shows the enterprise, organization and username on the screen.
     * Each value is checked for null first so the screen never shows an error.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void displayUserInfo() {
        if (enterprise != null) {
            lblEnterpriseValue.setText(enterprise.getName());
        }
        if (organization != null) {
            lblOrganizationValue.setText(organization.getName());
        }
        if (account != null) {
            lblUser.setText(account.getUsername());
        }
    }

    /**
     * Fills the table with the parts orders and quality inspections in the
     * Production queue. Column 0 holds the request itself (it shows its ID).
     * Public so the other Production Planner screens can refresh it when going back.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    public void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblQueue.getModel();
        model.setRowCount(0);

        if (organization == null) {
            return;
        }

        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof PartsOrderRequest) {
                PartsOrderRequest order = (PartsOrderRequest) request;
                Object[] row = new Object[6];
                row[0] = order;
                row[1] = "Parts Order";
                row[2] = order.getOrderId();
                row[3] = getAssignedName(order);
                row[4] = order.getStatus();
                row[5] = order.getMessage();
                model.addRow(row);
            }
            else if (request instanceof QualityInspectionRequest) {
                QualityInspectionRequest inspection = (QualityInspectionRequest) request;
                Object[] row = new Object[6];
                row[0] = inspection;
                row[1] = "Inspection";
                if (inspection.getPartsOrder() == null) {
                    row[2] = "-";
                }
                else {
                    row[2] = inspection.getPartsOrder().getOrderId();
                }
                row[3] = getAssignedName(inspection);
                row[4] = inspection.getStatus();
                row[5] = inspection.getMessage();
                model.addRow(row);
            }
        }
    }

    /**
     * Returns the username of the person a request is assigned to,
     * or "Unassigned" when nobody has taken it yet.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private String getAssignedName(WorkRequest request) {
        if (request.getReceiver() == null) {
            return "Unassigned";
        }
        return request.getReceiver().getUsername();
    }

    /**
     * Returns the parts order for the selected row. If an inspection row is
     * selected, returns the parts order that inspection belongs to.
     * Shows a message and returns null when nothing usable is selected.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private PartsOrderRequest getSelectedOrder() {
        int selectedRow = tblQueue.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a parts order first.");
            return null;
        }

        Object selected = tblQueue.getValueAt(selectedRow, 0);
        if (selected instanceof PartsOrderRequest) {
            return (PartsOrderRequest) selected;
        }
        if (selected instanceof QualityInspectionRequest) {
            QualityInspectionRequest inspection = (QualityInspectionRequest) selected;
            if (inspection.getPartsOrder() != null) {
                return inspection.getPartsOrder();
            }
        }

        JOptionPane.showMessageDialog(this, "Please select a parts order first.");
        return null;
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblEnterprise = new javax.swing.JLabel();
        lblEnterpriseValue = new javax.swing.JLabel();
        lblOrganization = new javax.swing.JLabel();
        lblOrganizationValue = new javax.swing.JLabel();
        lblUserValue = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        scrollQueue = new javax.swing.JScrollPane();
        tblQueue = new javax.swing.JTable();
        btnProcessPartsOrder = new javax.swing.JButton();
        btnRequestInspection = new javax.swing.JButton();
        btnRequestShipment = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Production Planner Work Area");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblEnterprise.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblEnterprise.setText("Enterprise:");
        add(lblEnterprise, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 120, -1));

        lblEnterpriseValue.setText("-");
        add(lblEnterpriseValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 100, 250, -1));

        lblOrganization.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblOrganization.setText("Organization:");
        add(lblOrganization, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 130, 120, -1));

        lblOrganizationValue.setText("-");
        add(lblOrganizationValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 130, 250, -1));

        lblUserValue.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblUserValue.setText("Logged in as:");
        add(lblUserValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 160, 120, -1));

        lblUser.setText("-");
        add(lblUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 160, 250, -1));

        tblQueue.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Type", "Parts Order", "Assigned To", "Status", "Message"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollQueue.setViewportView(tblQueue);

        add(scrollQueue, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 200, 640, 150));

        btnProcessPartsOrder.setText("Process Parts Order ");
        btnProcessPartsOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProcessPartsOrderActionPerformed(evt);
            }
        });
        add(btnProcessPartsOrder, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 360, -1, -1));

        btnRequestInspection.setText("Request Inspection");
        btnRequestInspection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestInspectionActionPerformed(evt);
            }
        });
        add(btnRequestInspection, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 360, -1, -1));

        btnRequestShipment.setText("Request Shipment ");
        btnRequestShipment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestShipmentActionPerformed(evt);
            }
        });
        add(btnRequestShipment, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 360, -1, -1));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 360, -1, -1));
    }// </editor-fold>//GEN-END:initComponents
    /**
     * Opens the Process Parts Order screen for the selected parts order.
     * Written by: Luke Tomlinson (NUID 003989857)
     */

    private void btnProcessPartsOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProcessPartsOrderActionPerformed

        PartsOrderRequest order = getSelectedOrder();
        if (order == null) {
            return;
        }

        ProcessPartsOrderJPanel processPartsOrderJPanel = new ProcessPartsOrderJPanel(userProcessContainer, account, order);
        userProcessContainer.add("ProcessPartsOrderJPanel", processPartsOrderJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnProcessPartsOrderActionPerformed

    /**
     * Opens the Request Inspection screen for the selected parts order. Written
     * by: Luke Tomlinson (NUID 003989857)
     */
    private void btnRequestInspectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestInspectionActionPerformed

        PartsOrderRequest order = getSelectedOrder();
        if (order == null) {
            return;
        }
        if (!order.getStatus().equals(PartsOrderRequest.Status.InProduction.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a parts order that is In Production can be sent for inspection.");
            return;
        }

        RequestInspectionJPanel requestInspectionJPanel = new RequestInspectionJPanel(userProcessContainer, account, organization, system, order);
        userProcessContainer.add("RequestInspectionJPanel", requestInspectionJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnRequestInspectionActionPerformed
    /**
     * Opens the Request Shipment screen for the selected parts order. Written
     * by: Luke Tomlinson (NUID 003989857)
     */
    private void btnRequestShipmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestShipmentActionPerformed

         PartsOrderRequest order = getSelectedOrder();
        if (order == null) {
            return;
        }
        if (!order.getStatus().equals(PartsOrderRequest.Status.InProduction.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a parts order that is In Production can be shipped.");
            return;
        }

        RequestShipmentJPanel requestShipmentJPanel = new RequestShipmentJPanel(userProcessContainer, account, organization, system, order);
        userProcessContainer.add("RequestShipmentJPanel", requestShipmentJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnRequestShipmentActionPerformed

     /**
         * Reloads the table to show the latest requests and statuses. Written
         * by: Luke Tomlinson (NUID 003989857)
         */
    
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed

        populateTable();


    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnProcessPartsOrder;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequestInspection;
    private javax.swing.JButton btnRequestShipment;
    private javax.swing.JLabel lblEnterprise;
    private javax.swing.JLabel lblEnterpriseValue;
    private javax.swing.JLabel lblOrganization;
    private javax.swing.JLabel lblOrganizationValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUser;
    private javax.swing.JLabel lblUserValue;
    private javax.swing.JScrollPane scrollQueue;
    private javax.swing.JTable tblQueue;
    // End of variables declaration//GEN-END:variables
}
