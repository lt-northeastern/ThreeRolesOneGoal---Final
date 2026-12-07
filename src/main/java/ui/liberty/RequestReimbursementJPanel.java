package ui.liberty;

import Business.EcoSystem;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.ReimbursementRequest;
import Business.WorkQueue.WarrantyClaimRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Screen where the Claims Processor asks Sharin Motors to pay Liberty back.
 * The processor picks a recall campaign; the screen collects that recall's
 * Approved claims that are not in a reimbursement yet, and sends them as
 * one ReimbursementRequest to Sharin Motors' Recall Operations.
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class RequestReimbursementJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    Organization organization;
    EcoSystem system;

    /**
     * Creates the screen, saves the screen container, the logged-in account,
     * their organization (Warranty & Claims) and the whole system, then
     * lists the recalls that have claims ready to be paid back.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public RequestReimbursementJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.system = system;

        populateRecallCombo();
    }

    /**
     * Returns the recall campaign ID of a claim, or null if the claim is not
     * linked to a recall.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private String getRecallId(WarrantyClaimRequest claim) {
        if (claim.getRepairOrder() == null || claim.getRepairOrder().getRecallNotice() == null) {
            return null;
        }
        return claim.getRepairOrder().getRecallNotice().getRecallCampaignId();
    }

    /**
     * Returns true if the claim is already in a reimbursement request that
     * was not rejected. Every reimbursement goes to Recall Operations, so
     * that queue is the one to check.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean isAlreadyRequested(WarrantyClaimRequest claim) {
        Organization recallOperations = system.findOrganization(Organization.Type.RecallOperations);
        if (recallOperations == null) {
            return false;
        }
        for (WorkRequest request : recallOperations.getWorkQueue().getWorkRequestList()) {
            if (request instanceof ReimbursementRequest) {
                ReimbursementRequest reimbursement = (ReimbursementRequest) request;
                boolean rejected = ReimbursementRequest.Status.Rejected.getValue().equals(reimbursement.getStatus());
                if (!rejected && reimbursement.getClaims().contains(claim)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns the Approved claims of one recall that are not in a
     * reimbursement request yet.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private ArrayList<WarrantyClaimRequest> getClaimsToRequest(String recallId) {
        ArrayList<WarrantyClaimRequest> claims = new ArrayList<WarrantyClaimRequest>();
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof WarrantyClaimRequest) {
                WarrantyClaimRequest claim = (WarrantyClaimRequest) request;
                boolean approved = WarrantyClaimRequest.Status.Approved.getValue().equals(claim.getStatus());
                if (approved && recallId != null && recallId.equals(getRecallId(claim)) && !isAlreadyRequested(claim)) {
                    claims.add(claim);
                }
            }
        }
        return claims;
    }

    /**
     * Fills the drop-down with every recall campaign that has at least one
     * Approved claim waiting to be paid back.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void populateRecallCombo() {
        cmbRecall.removeAllItems();
        ArrayList<String> recallIds = new ArrayList<String>();
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof WarrantyClaimRequest) {
                WarrantyClaimRequest claim = (WarrantyClaimRequest) request;
                boolean approved = WarrantyClaimRequest.Status.Approved.getValue().equals(claim.getStatus());
                String recallId = getRecallId(claim);
                if (approved && recallId != null && !recallIds.contains(recallId) && !isAlreadyRequested(claim)) {
                    recallIds.add(recallId);
                    cmbRecall.addItem(recallId);
                }
            }
        }
        populateTable();
    }

    /**
     * Fills the table with the claims that will go into the request for the
     * selected recall, and shows their total.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblClaims.getModel();
        model.setRowCount(0);

        String recallId = (String) cmbRecall.getSelectedItem();
        double total = 0;
        for (WarrantyClaimRequest claim : getClaimsToRequest(recallId)) {
            Object[] row = new Object[6];
            row[0] = claim;
            row[1] = claim.getRepairOrder().getRepairOrderId();
            row[2] = claim.getRepairOrder().getVin();
            row[3] = String.format("%.2f", claim.getLaborCost());
            row[4] = String.format("%.2f", claim.getPartsCost());
            row[5] = String.format("%.2f", claim.getTotal());
            model.addRow(row);
            total = total + claim.getTotal();
        }
        lblTotalValue.setText("$" + String.format("%.2f", total));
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
        lblRecall = new javax.swing.JLabel();
        cmbRecall = new javax.swing.JComboBox();
        lblClaims = new javax.swing.JLabel();
        scrollClaims = new javax.swing.JScrollPane();
        tblClaims = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnSubmit = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Request Reimbursement");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblRecall.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRecall.setText("Recall Campaign:");
        add(lblRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 140, -1));

        cmbRecall.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbRecallActionPerformed(evt);
            }
        });
        add(cmbRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 100, 200, -1));

        lblClaims.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblClaims.setText("Approved claims that are not in a reimbursement yet:");
        add(lblClaims, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 450, -1));

        tblClaims.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Claim ID", "Repair Order", "VIN", "Labor ($)", "Parts ($)", "Total ($)"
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

        add(scrollClaims, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 170, 820, 170));

        lblTotal.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblTotal.setText("Total to request:");
        add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 360, 140, -1));

        lblTotalValue.setText("$0.00");
        add(lblTotalValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 360, 200, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 410, 100, -1));

        btnSubmit.setText("Send Reimbursement Request");
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitActionPerformed(evt);
            }
        });
        add(btnSubmit, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 410, 230, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Shows the claims of the recall that was picked.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void cmbRecallActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRecallActionPerformed
        populateTable();
    }//GEN-LAST:event_cmbRecallActionPerformed

    /**
     * Puts the recall's approved claims into one reimbursement request and
     * sends it to Sharin Motors' Recall Operations. The processor keeps the
     * same request in their own queue, so they can see when it is paid.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        String recallId = (String) cmbRecall.getSelectedItem();
        if (recallId == null) {
            JOptionPane.showMessageDialog(this, "There are no approved claims waiting to be paid back.");
            return;
        }
        ArrayList<WarrantyClaimRequest> claims = getClaimsToRequest(recallId);
        if (claims.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Recall " + recallId + " has no approved claims waiting to be paid back.");
            return;
        }
        Organization recallOperations = system.findOrganization(Organization.Type.RecallOperations);
        if (recallOperations == null) {
            JOptionPane.showMessageDialog(this, "Recall Operations was not found, so the request cannot be sent.");
            return;
        }

        ReimbursementRequest reimbursement = new ReimbursementRequest();
        reimbursement.setInvoiceNumber(system.nextId("INV"));
        reimbursement.setRecallCampaignId(recallId);
        for (WarrantyClaimRequest claim : claims) {
            reimbursement.addClaim(claim);
        }
        reimbursement.setMessage("Reimbursement for recall " + recallId + " (" + claims.size() + " claims)");

        // Send it: the same request goes in both queues
        reimbursement.setSender(account);
        account.getWorkQueue().getWorkRequestList().add(reimbursement);
        recallOperations.getWorkQueue().getWorkRequestList().add(reimbursement);

        JOptionPane.showMessageDialog(this, "Reimbursement " + reimbursement.getInvoiceNumber() + " for $"
                + String.format("%.2f", reimbursement.getAmount()) + " was sent to Sharin Motors' Recall Operations.");
        populateRecallCombo();
    }//GEN-LAST:event_btnSubmitActionPerformed

    /**
     * Goes back to the Claims Processor work area and refreshes its tables.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        ClaimsProcessorWorkAreaJPanel workArea = (ClaimsProcessorWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JComboBox cmbRecall;
    private javax.swing.JLabel lblClaims;
    private javax.swing.JLabel lblRecall;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JScrollPane scrollClaims;
    private javax.swing.JTable tblClaims;
    // End of variables declaration//GEN-END:variables
}
