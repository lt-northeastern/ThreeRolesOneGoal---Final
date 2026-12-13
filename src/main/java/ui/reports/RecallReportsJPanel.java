/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.reports;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Report.ReportService;
import Business.WorkQueue.PartsOrderRequest;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.WorkQueue;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Recall Reports screen. Shows recall progress, parts orders by status,
 * open requests by organization and reimbursements paid to each dealer.
 * The numbers come from ReportService.
 *
 * Luke Tomlinson (NUID 003989857)
 */
public class RecallReportsJPanel extends javax.swing.JPanel {

    private JPanel userProcessContainer;
    private EcoSystem system;
    private ReportService reportService;

    /**
     * Creates the Recall Reports screen and fills all four tables.
     *
     * @param userProcessContainer the card layout panel that holds the screens
     * @param system the whole ecosystem the reports are built from
     *
     * Luke Tomlinson (NUID 003989857)
     */
    public RecallReportsJPanel(JPanel userProcessContainer, EcoSystem system) {
        initComponents();
        
        // Make the Organization column wide enough for names like
        // "Liberty Auto Group - Warranty & Claims"
        // * Luke Tomlinson (NUID 003989857)
        
        tblOpen.getColumnModel().getColumn(0).setPreferredWidth(230);
        tblOpen.getColumnModel().getColumn(1).setPreferredWidth(65);
        tblOpen.getColumnModel().getColumn(2).setPreferredWidth(60);
        
        this.userProcessContainer = userProcessContainer;
        this.system = system;
        this.reportService = new ReportService();
        populateTables();
    }

    /**
     * Refreshes all four report tables.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void populateTables() {
        populateRecalls();
        populateOrders();
        populateOpenRequests();
        populateReimbursements();
    }

    /**
     * Fills the Recall Progress table: each recall with vehicles repaired,
     * affected vehicles and percent done.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void populateRecalls() {
        DefaultTableModel model = (DefaultTableModel) tblRecalls.getModel();
        model.setRowCount(0);

        // A recall sits in more than one queue, so keep a list to show each one once
        ArrayList<RecallNoticeRequest> recalls = new ArrayList<RecallNoticeRequest>();

        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
                        if (request instanceof RecallNoticeRequest && !recalls.contains(request)) {
                            recalls.add((RecallNoticeRequest) request);
                        }
                    }
                }
            }
        }

        for (RecallNoticeRequest recall : recalls) {
            Object[] row = new Object[4];
            row[0] = recall.getRecallCampaignId();
            row[1] = recall.getVehiclesRepaired();
            row[2] = recall.getAffectedVins().size();
            row[3] = String.format("%.0f%%", reportService.recallCompletion(recall) * 100);
            model.addRow(row);
        }
    }

    /**
     * Fills the Parts Orders By Status table using Norte's Production queue.
     * Only parts orders are counted, not quality inspections.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void populateOrders() {
        DefaultTableModel model = (DefaultTableModel) tblOrders.getModel();
        model.setRowCount(0);

        Organization production = system.findOrganization(Organization.Type.Production);
        if (production == null) {
            return;
        }

        // Copy just the parts orders into their own queue, then count them
        WorkQueue partsOrders = new WorkQueue();
        for (WorkRequest request : production.getWorkQueue().getWorkRequestList()) {
            if (request instanceof PartsOrderRequest) {
                partsOrders.getWorkRequestList().add(request);
            }
        }

        Map<String, Integer> counts = reportService.countByStatus(partsOrders);
        for (String status : counts.keySet()) {
            Object[] row = new Object[2];
            row[0] = status;
            row[1] = counts.get(status);
            model.addRow(row);
        }
    }

    /**
     * Fills the Open Requests By Organization table with the open
     * and unassigned counts for every organization.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void populateOpenRequests() {
        DefaultTableModel model = (DefaultTableModel) tblOpen.getModel();
        model.setRowCount(0);

        for (Network network : system.getNetworkList()) {
            Map<String, Integer> open = reportService.openRequestsByOrganization(network);
            Map<String, Integer> unassigned = reportService.unassignedRequestsByOrganization(network);

            for (String organizationName : open.keySet()) {
                Object[] row = new Object[3];
                row[0] = organizationName;
                row[1] = open.get(organizationName);
                row[2] = unassigned.get(organizationName);
                model.addRow(row);
            }
        }
    }

    /**
     * Fills the Reimbursements Paid table with the total paid
     * to each dealer enterprise.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void populateReimbursements() {
        DefaultTableModel model = (DefaultTableModel) tblReimbursements.getModel();
        model.setRowCount(0);

        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (enterprise.getEnterpriseType() == Enterprise.EnterpriseType.DealerNetwork) {
                    Object[] row = new Object[2];
                    row[0] = enterprise.getName();
                    row[1] = String.format("$%.2f", reportService.reimbursementTotal(enterprise));
                    model.addRow(row);
                }
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollRecalls = new javax.swing.JScrollPane();
        tblRecalls = new javax.swing.JTable();
        scrollOpen = new javax.swing.JScrollPane();
        tblOpen = new javax.swing.JTable();
        scrollReimbursements = new javax.swing.JScrollPane();
        tblReimbursements = new javax.swing.JTable();
        scrollOrders = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        lblReimbursementsPaid = new javax.swing.JLabel();
        lblRecallProgress = new javax.swing.JLabel();
        lblPartsOrdered = new javax.swing.JLabel();
        lblOpenRequestByOrganization = new javax.swing.JLabel();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblRecalls.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Recall", "Repaired", "Affected", "% Done"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollRecalls.setViewportView(tblRecalls);

        add(scrollRecalls, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 80, 353, 168));

        tblOpen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Organization", "Open Requests", "Unassigned"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollOpen.setViewportView(tblOpen);

        add(scrollOpen, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, 390, 205));

        tblReimbursements.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Enterprise", "Paid Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollReimbursements.setViewportView(tblReimbursements);

        add(scrollReimbursements, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 300, 353, 150));

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Status", "Count"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollOrders.setViewportView(tblOrders);

        add(scrollOrders, new org.netbeans.lib.awtextra.AbsoluteConstraints(426, 80, 353, 100));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 543, -1, 30));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 543, -1, 30));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Recall Reports");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 20, 187, -1));

        lblReimbursementsPaid.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblReimbursementsPaid.setText("Reimbursements Paid");
        add(lblReimbursementsPaid, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 280, 160, -1));

        lblRecallProgress.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblRecallProgress.setText("Recall Progress");
        add(lblRecallProgress, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 60, 110, -1));

        lblPartsOrdered.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblPartsOrdered.setText("Parts Ordered By Status");
        add(lblPartsOrdered, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 60, 180, -1));

        lblOpenRequestByOrganization.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblOpenRequestByOrganization.setText("Open Requests By Organization");
        add(lblOpenRequestByOrganization, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 280, 240, -1));
    }// </editor-fold>//GEN-END:initComponents

    
    /**
     * Reloads all four report tables with the latest numbers.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
                       
        populateTables();
    }//GEN-LAST:event_btnRefreshActionPerformed
    /**
     * Closes the reports screen and goes back to the screen that opened it.
     *
     * Luke Tomlinson (NUID 003989857)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
                userProcessContainer.remove(this);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel lblOpenRequestByOrganization;
    private javax.swing.JLabel lblPartsOrdered;
    private javax.swing.JLabel lblRecallProgress;
    private javax.swing.JLabel lblReimbursementsPaid;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrollOpen;
    private javax.swing.JScrollPane scrollOrders;
    private javax.swing.JScrollPane scrollRecalls;
    private javax.swing.JScrollPane scrollReimbursements;
    private javax.swing.JTable tblOpen;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTable tblRecalls;
    private javax.swing.JTable tblReimbursements;
    // End of variables declaration//GEN-END:variables
}


