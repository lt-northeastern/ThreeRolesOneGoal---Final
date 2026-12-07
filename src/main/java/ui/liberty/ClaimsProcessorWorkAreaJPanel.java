package ui.liberty;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.ReimbursementRequest;
import Business.WorkQueue.WarrantyClaimRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Work area for the Claims Processor at Liberty Auto Group.
 * The top table shows the warranty claims in the Warranty & Claims queue;
 * the bottom table shows the reimbursement requests this person sent to
 * Sharin Motors, so they can see when one is paid.
 *
 * @author Christopher Ogden (NUID 003959375) - starting screen
 * @author Hemanth Bezawada (NUID 002059527) - claim and reimbursement tables, buttons
 */
public class ClaimsProcessorWorkAreaJPanel extends javax.swing.JPanel {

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
    public ClaimsProcessorWorkAreaJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem system) {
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
            lblUserValue.setText(account.getUsername());
        }
    }

    /**
     * Fills both tables: the claims waiting in Warranty & Claims, and the
     * reimbursements this person has sent. Column 0 of each table holds the
     * request itself (it shows its ID).
     * Public so the screens opened from here can refresh it when going back.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public void populateTable() {
        DefaultTableModel claimModel = (DefaultTableModel) tblClaims.getModel();
        claimModel.setRowCount(0);
        DefaultTableModel reimbursementModel = (DefaultTableModel) tblReimbursements.getModel();
        reimbursementModel.setRowCount(0);

        if (organization == null || account == null) {
            return;
        }

        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof WarrantyClaimRequest) {
                WarrantyClaimRequest claim = (WarrantyClaimRequest) request;
                Object[] row = new Object[6];
                row[0] = claim;
                if (claim.getRepairOrder() == null) {
                    row[1] = "-";
                    row[2] = "-";
                }
                else {
                    row[1] = claim.getRepairOrder().getRepairOrderId();
                    if (claim.getRepairOrder().getRecallNotice() == null) {
                        row[2] = "-";
                    }
                    else {
                        row[2] = claim.getRepairOrder().getRecallNotice().getRecallCampaignId();
                    }
                }
                row[3] = String.format("%.2f", claim.getTotal());
                row[4] = claim.getStatus();
                if (claim.getReceiver() == null) {
                    row[5] = "Not assigned";
                }
                else {
                    row[5] = claim.getReceiver().getUsername();
                }
                claimModel.addRow(row);
            }
        }

        SimpleDateFormat format = new SimpleDateFormat("MMM d, yyyy");
        for (WorkRequest request : account.getWorkQueue().getWorkRequestList()) {
            if (request instanceof ReimbursementRequest) {
                ReimbursementRequest reimbursement = (ReimbursementRequest) request;
                Object[] row = new Object[6];
                row[0] = reimbursement;
                row[1] = reimbursement.getRecallCampaignId();
                row[2] = reimbursement.getClaims().size();
                row[3] = String.format("%.2f", reimbursement.getAmount());
                row[4] = reimbursement.getStatus();
                if (reimbursement.getPaidDate() == null) {
                    row[5] = "-";
                }
                else {
                    row[5] = format.format(reimbursement.getPaidDate());
                }
                reimbursementModel.addRow(row);
            }
        }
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
        lblEnterprise = new javax.swing.JLabel();
        lblEnterpriseValue = new javax.swing.JLabel();
        lblOrganization = new javax.swing.JLabel();
        lblOrganizationValue = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        lblUserValue = new javax.swing.JLabel();
        scrollClaims = new javax.swing.JScrollPane();
        tblClaims = new javax.swing.JTable();
        btnReviewClaim = new javax.swing.JButton();
        btnRequestReimbursement = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblReimbursements = new javax.swing.JLabel();
        scrollReimbursements = new javax.swing.JScrollPane();
        tblReimbursements = new javax.swing.JTable();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Claims Processor Work Area");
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

        lblUser.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblUser.setText("Logged in as:");
        add(lblUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 160, 120, -1));

        lblUserValue.setText("-");
        add(lblUserValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 160, 250, -1));

        tblClaims.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Claim ID", "Repair Order", "Recall", "Total ($)", "Status", "Assigned To"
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
        scrollClaims.setViewportView(tblClaims);

        add(scrollClaims, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 200, 820, 170));

        btnReviewClaim.setText("Review Claim");
        btnReviewClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReviewClaimActionPerformed(evt);
            }
        });
        add(btnReviewClaim, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 390, 150, -1));

        btnRequestReimbursement.setText("Request Reimbursement");
        btnRequestReimbursement.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestReimbursementActionPerformed(evt);
            }
        });
        add(btnRequestReimbursement, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 390, 200, -1));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 390, 100, -1));

        lblReimbursements.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblReimbursements.setText("Reimbursements I sent:");
        add(lblReimbursements, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 440, 300, -1));

        tblReimbursements.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Invoice", "Recall", "Claims", "Amount ($)", "Status", "Paid On"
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
        scrollReimbursements.setViewportView(tblReimbursements);

        add(scrollReimbursements, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 470, 820, 120));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Opens the Review Claim screen for the selected claim.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnReviewClaimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReviewClaimActionPerformed
        int selectedRow = tblClaims.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a claim first.");
            return;
        }

        WarrantyClaimRequest claim = (WarrantyClaimRequest) tblClaims.getValueAt(selectedRow, 0);
        ReviewClaimJPanel reviewClaimJPanel = new ReviewClaimJPanel(userProcessContainer, account, claim);
        userProcessContainer.add("ReviewClaimJPanel", reviewClaimJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnReviewClaimActionPerformed

    /**
     * Opens the Request Reimbursement screen.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnRequestReimbursementActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestReimbursementActionPerformed
        RequestReimbursementJPanel requestReimbursementJPanel = new RequestReimbursementJPanel(userProcessContainer, account, organization, system);
        userProcessContainer.add("RequestReimbursementJPanel", requestReimbursementJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnRequestReimbursementActionPerformed

    /**
     * Reloads both tables to show the latest statuses.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateTable();
    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequestReimbursement;
    private javax.swing.JButton btnReviewClaim;
    private javax.swing.JLabel lblEnterprise;
    private javax.swing.JLabel lblEnterpriseValue;
    private javax.swing.JLabel lblOrganization;
    private javax.swing.JLabel lblOrganizationValue;
    private javax.swing.JLabel lblReimbursements;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUser;
    private javax.swing.JLabel lblUserValue;
    private javax.swing.JScrollPane scrollClaims;
    private javax.swing.JScrollPane scrollReimbursements;
    private javax.swing.JTable tblClaims;
    private javax.swing.JTable tblReimbursements;
    // End of variables declaration//GEN-END:variables
}
