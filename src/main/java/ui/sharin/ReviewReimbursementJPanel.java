package ui.sharin;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.ReimbursementRequest;
import Business.WorkQueue.RepairOrderRequest;
import Business.WorkQueue.WarrantyClaimRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Screen where the Recall Manager reviews a dealer's reimbursement
 * invoice for recall repairs. Each warranty claim on the invoice is
 * checked against Sharin's own records before it can be approved.
 * The invoice goes Submitted, Under Review, Approved, then Paid, or it
 * is Rejected. Opening the screen starts the review when the invoice is
 * assigned to the logged-in user and still Submitted.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ReviewReimbursementJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    ReimbursementRequest reimbursement;
    EcoSystem system;

    /**
     * Creates the screen, saves the screen container, the logged-in
     * account, the invoice and the whole system, starts the review if it
     * can, then shows the invoice and checks its claims.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ReviewReimbursementJPanel(JPanel userProcessContainer, UserAccount account, ReimbursementRequest reimbursement, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.reimbursement = reimbursement;
        this.system = system;

        startReviewIfReady();
        setColumnWidths();
        showDetails();
        populateTable();
    }

    /**
     * Gives the VIN and Check columns more room than the number columns,
     * so their text is not cut off.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void setColumnWidths() {
        int[] widths = {70, 145, 70, 60, 60, 60, 175};
        for (int i = 0; i < widths.length; i++) {
            tblClaims.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /**
     * Moves the invoice from Submitted to Under Review when it is assigned
     * to the logged-in user, and says so at the top of the screen.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void startReviewIfReady() {
        boolean submitted = ReimbursementRequest.Status.Submitted.getValue().equals(reimbursement.getStatus());
        if (submitted && reimbursement.getReceiver() == account) {
            reimbursement.setStatus(ReimbursementRequest.Status.UnderReview);
            lblReviewNote.setText("Review started: status changed from Submitted to Under Review.");
        }
    }

    /**
     * Fills in every label with the invoice's details.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void showDetails() {
        lblInvoiceNumberValue.setText(reimbursement.getInvoiceNumber());

        RecallNoticeRequest recall = findRecall(reimbursement.getRecallCampaignId());
        if (recall == null || recall.getDefectReport() == null) {
            lblRecallValue.setText(reimbursement.getRecallCampaignId());
        }
        else {
            lblRecallValue.setText(recall.getRecallCampaignId() + ", " + recall.getDefectReport().getPartName() + " ("
                    + recall.getAffectedVins().size() + " cars, " + recall.getVehiclesRepaired() + " repaired)");
        }

        if (reimbursement.getSender() == null) {
            lblDealerValue.setText("-");
            lblSentByValue.setText("-");
        }
        else {
            lblDealerValue.setText(findEnterpriseName(reimbursement.getSender()));
            lblSentByValue.setText(reimbursement.getSender().getUsername());
        }
        lblSubmittedOnValue.setText(formatDate(reimbursement.getRequestDate()));
        lblStatusValue.setText(reimbursement.getStatus());
        if (reimbursement.getReceiver() == null) {
            lblAssignedToValue.setText("Not assigned");
        }
        else {
            lblAssignedToValue.setText(reimbursement.getReceiver().getUsername());
        }
        lblPaidOnValue.setText(formatDate(reimbursement.getPaidDate()));
    }

    /**
     * Fills the table with the invoice's claims and the result of checking
     * each one, then shows the totals and how many problems were found.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblClaims.getModel();
        model.setRowCount(0);

        double claimsTotal = 0;
        for (WarrantyClaimRequest claim : reimbursement.getClaims()) {
            Object[] row = new Object[7];
            row[0] = claim;
            if (claim.getRepairOrder() == null) {
                row[1] = "-";
                row[2] = "-";
            }
            else {
                row[1] = claim.getRepairOrder().getVin();
                row[2] = claim.getRepairOrder().getRepairOrderId();
            }
            row[3] = formatMoney(claim.getLaborCost());
            row[4] = formatMoney(claim.getPartsCost());
            row[5] = formatMoney(claim.getTotal());
            row[6] = checkClaim(claim);
            model.addRow(row);
            claimsTotal = claimsTotal + claim.getTotal();
        }

        lblTotalsValue.setText(reimbursement.getClaims().size() + " claim(s) totaling $" + formatMoney(claimsTotal)
                + ".  Invoice amount: $" + formatMoney(reimbursement.getAmount()) + ".");

        int problems = countProblems();
        if (problems == 0) {
            lblCheckResultValue.setText("All checks passed: every claim matches the recall and the amount adds up.");
            lblCheckResultValue.setForeground(new Color(0, 120, 0));
        }
        else {
            String result = problems + " problem(s) found. See the Check column.";
            if (hasStatus(ReimbursementRequest.Status.UnderReview)) {
                result = result + " Reject this invoice.";
            }
            lblCheckResultValue.setText(result);
            lblCheckResultValue.setForeground(Color.RED);
        }
    }

    /**
     * Checks one claim against Sharin's records and returns "OK" or the
     * first problem found: the claim was not approved by the dealer, the
     * repair is not finished, it is for a different recall, the car is not
     * in the recall, or the same claim is already on another invoice.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private String checkClaim(WarrantyClaimRequest claim) {
        RepairOrderRequest repair = claim.getRepairOrder();
        if (repair == null || repair.getRecallNotice() == null) {
            return "No repair order";
        }
        if (!WarrantyClaimRequest.Status.Approved.getValue().equals(claim.getStatus())) {
            return "Claim is " + claim.getStatus();
        }
        if (!RepairOrderRequest.Status.Completed.getValue().equals(repair.getStatus())) {
            return "Repair not completed";
        }
        RecallNoticeRequest recall = repair.getRecallNotice();
        if (!recall.getRecallCampaignId().equals(reimbursement.getRecallCampaignId())) {
            return "Different recall (" + recall.getRecallCampaignId() + ")";
        }
        if (!recall.getAffectedVins().contains(repair.getVin())) {
            return "VIN not in the recall";
        }
        ReimbursementRequest otherInvoice = findOtherInvoice(claim);
        if (otherInvoice != null) {
            return "Also on " + otherInvoice.getInvoiceNumber();
        }
        return "OK";
    }

    /**
     * Counts the claims that did not pass checkClaim, plus one more if the
     * invoice amount is not the sum of its claims.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private int countProblems() {
        int problems = 0;
        double claimsTotal = 0;
        for (WarrantyClaimRequest claim : reimbursement.getClaims()) {
            if (!checkClaim(claim).equals("OK")) {
                problems++;
            }
            claimsTotal = claimsTotal + claim.getTotal();
        }
        if (Math.abs(claimsTotal - reimbursement.getAmount()) > 0.005) {
            problems++;
        }
        if (reimbursement.getClaims().isEmpty()) {
            problems++;
        }
        return problems;
    }

    /**
     * Returns another invoice (not rejected) that has the same claim, so a
     * repair is never paid for twice. Returns null if there is none.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private ReimbursementRequest findOtherInvoice(WarrantyClaimRequest claim) {
        Organization recallOperations = system.findOrganization(Organization.Type.RecallOperations);
        if (recallOperations == null) {
            return null;
        }
        for (WorkRequest request : recallOperations.getWorkQueue().getWorkRequestList()) {
            if (request instanceof ReimbursementRequest && request != reimbursement) {
                ReimbursementRequest other = (ReimbursementRequest) request;
                boolean rejected = ReimbursementRequest.Status.Rejected.getValue().equals(other.getStatus());
                if (!rejected && other.getClaims().contains(claim)) {
                    return other;
                }
            }
        }
        return null;
    }

    /**
     * Returns the recall with this campaign ID, or null if none. Recall
     * notices go to the dealer's Service Department, so that queue is the
     * one to check.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private RecallNoticeRequest findRecall(String recallCampaignId) {
        Organization serviceDepartment = system.findOrganization(Organization.Type.ServiceDepartment);
        if (serviceDepartment == null || recallCampaignId == null) {
            return null;
        }
        for (WorkRequest request : serviceDepartment.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RecallNoticeRequest) {
                RecallNoticeRequest recall = (RecallNoticeRequest) request;
                if (recallCampaignId.equals(recall.getRecallCampaignId())) {
                    return recall;
                }
            }
        }
        return null;
    }

    /**
     * Returns the name of the enterprise the user account belongs to (the
     * dealer that sent the invoice), or "-" if it is not found.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private String findEnterpriseName(UserAccount user) {
        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    if (organization.getUserAccountDirectory().getUserAccountList().contains(user)) {
                        return enterprise.getName();
                    }
                }
            }
        }
        return "-";
    }

    /**
     * Checks that the invoice is assigned to the logged-in Recall Manager.
     * Shows a message and returns false if not.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private boolean isAssignedToMe() {
        if (reimbursement.getReceiver() != account) {
            JOptionPane.showMessageDialog(this, "Please assign this invoice to yourself first (Assign to Me on the work area).");
            return false;
        }
        return true;
    }

    /**
     * Returns true when the invoice has this status.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private boolean hasStatus(ReimbursementRequest.Status status) {
        return status.getValue().equals(reimbursement.getStatus());
    }

    /**
     * Shows an amount with two decimals, for example 305.50.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private String formatMoney(double amount) {
        return String.format("%.2f", amount);
    }

    /**
     * Shows a date as "Dec 8, 2026", or "-" when there is no date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private String formatDate(Date date) {
        if (date == null) {
            return "-";
        }
        SimpleDateFormat format = new SimpleDateFormat("MMM d, yyyy");
        return format.format(date);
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
        lblReviewNote = new javax.swing.JLabel();
        lblInvoiceNumber = new javax.swing.JLabel();
        lblInvoiceNumberValue = new javax.swing.JLabel();
        lblRecall = new javax.swing.JLabel();
        lblRecallValue = new javax.swing.JLabel();
        lblDealer = new javax.swing.JLabel();
        lblDealerValue = new javax.swing.JLabel();
        lblSentBy = new javax.swing.JLabel();
        lblSentByValue = new javax.swing.JLabel();
        lblSubmittedOn = new javax.swing.JLabel();
        lblSubmittedOnValue = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblStatusValue = new javax.swing.JLabel();
        lblAssignedTo = new javax.swing.JLabel();
        lblAssignedToValue = new javax.swing.JLabel();
        lblPaidOn = new javax.swing.JLabel();
        lblPaidOnValue = new javax.swing.JLabel();
        lblClaims = new javax.swing.JLabel();
        scrollClaims = new javax.swing.JScrollPane();
        tblClaims = new javax.swing.JTable();
        lblTotalsValue = new javax.swing.JLabel();
        lblCheckResultValue = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();
        btnMarkPaid = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Review Reimbursement");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblReviewNote.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblReviewNote.setText(" ");
        add(lblReviewNote, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 50, 360, -1));

        lblInvoiceNumber.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblInvoiceNumber.setText("Invoice:");
        add(lblInvoiceNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 150, -1));

        lblInvoiceNumberValue.setText("-");
        add(lblInvoiceNumberValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 100, 480, -1));

        lblRecall.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRecall.setText("Recall:");
        add(lblRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 128, 150, -1));

        lblRecallValue.setText("-");
        add(lblRecallValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 128, 480, -1));

        lblDealer.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblDealer.setText("Dealer:");
        add(lblDealer, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 156, 150, -1));

        lblDealerValue.setText("-");
        add(lblDealerValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 156, 480, -1));

        lblSentBy.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblSentBy.setText("Sent By:");
        add(lblSentBy, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 184, 150, -1));

        lblSentByValue.setText("-");
        add(lblSentByValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 184, 480, -1));

        lblSubmittedOn.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblSubmittedOn.setText("Submitted On:");
        add(lblSubmittedOn, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 212, 150, -1));

        lblSubmittedOnValue.setText("-");
        add(lblSubmittedOnValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 212, 480, -1));

        lblStatus.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblStatus.setText("Status:");
        add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 240, 150, -1));

        lblStatusValue.setText("-");
        add(lblStatusValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 240, 480, -1));

        lblAssignedTo.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblAssignedTo.setText("Assigned To:");
        add(lblAssignedTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 268, 150, -1));

        lblAssignedToValue.setText("-");
        add(lblAssignedToValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 268, 480, -1));

        lblPaidOn.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblPaidOn.setText("Paid On:");
        add(lblPaidOn, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 296, 150, -1));

        lblPaidOnValue.setText("-");
        add(lblPaidOnValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 296, 480, -1));

        lblClaims.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblClaims.setText("Warranty claims on this invoice");
        add(lblClaims, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 334, 400, -1));

        tblClaims.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Claim ID", "VIN", "Repair Order", "Labor ($)", "Parts ($)", "Total ($)", "Check"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollClaims.setViewportView(tblClaims);

        add(scrollClaims, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 359, 680, 120));

        lblTotalsValue.setText("-");
        add(lblTotalsValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 489, 680, -1));

        lblCheckResultValue.setText("-");
        add(lblCheckResultValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 514, 680, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 554, 100, -1));

        btnApprove.setText("Approve");
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });
        add(btnApprove, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 554, 110, -1));

        btnMarkPaid.setText("Mark Paid");
        btnMarkPaid.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMarkPaidActionPerformed(evt);
            }
        });
        add(btnMarkPaid, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 554, 110, -1));

        btnReject.setText("Reject");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        add(btnReject, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 554, 100, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Approves the invoice after the Recall Manager confirms. Only an
     * invoice that is Under Review and passed every check can be approved.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        if (!isAssignedToMe()) {
            return;
        }
        if (hasStatus(ReimbursementRequest.Status.Approved)) {
            JOptionPane.showMessageDialog(this, "This invoice is already Approved. Click Mark Paid to pay it.");
            return;
        }
        if (!hasStatus(ReimbursementRequest.Status.UnderReview)) {
            JOptionPane.showMessageDialog(this, "This invoice is already " + reimbursement.getStatus() + ".");
            return;
        }
        int problems = countProblems();
        if (problems > 0) {
            JOptionPane.showMessageDialog(this, "This invoice has " + problems + " problem(s), so it cannot be approved.\nSee the Check column, then Reject it.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Approve invoice " + reimbursement.getInvoiceNumber() + " for $"
                + formatMoney(reimbursement.getAmount()) + "?", "Approve", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        reimbursement.setStatus(ReimbursementRequest.Status.Approved);
        showDetails();
        JOptionPane.showMessageDialog(this, reimbursement.getInvoiceNumber() + " is Approved.\nNext, click Mark Paid once the payment is sent.");
    }//GEN-LAST:event_btnApproveActionPerformed

    /**
     * Marks an Approved invoice as Paid after the Recall Manager confirms.
     * The dealer's Claims Processor then sees the paid date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnMarkPaidActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkPaidActionPerformed
        if (!isAssignedToMe()) {
            return;
        }
        if (hasStatus(ReimbursementRequest.Status.UnderReview)) {
            JOptionPane.showMessageDialog(this, "Please approve this invoice first.");
            return;
        }
        if (!hasStatus(ReimbursementRequest.Status.Approved)) {
            JOptionPane.showMessageDialog(this, "This invoice is already " + reimbursement.getStatus() + ".");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Pay $" + formatMoney(reimbursement.getAmount()) + " to "
                + lblDealerValue.getText() + " for invoice " + reimbursement.getInvoiceNumber() + "?", "Mark Paid", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        reimbursement.setStatus(ReimbursementRequest.Status.Paid);
        showDetails();
        JOptionPane.showMessageDialog(this, reimbursement.getInvoiceNumber() + " is Paid. The dealer can now see the paid date.");
    }//GEN-LAST:event_btnMarkPaidActionPerformed

    /**
     * Rejects the invoice after the Recall Manager confirms. The dealer can
     * then send the claims again on a new invoice.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        if (!isAssignedToMe()) {
            return;
        }
        if (!hasStatus(ReimbursementRequest.Status.UnderReview)) {
            JOptionPane.showMessageDialog(this, "Only an invoice that is Under Review can be rejected. This one is " + reimbursement.getStatus() + ".");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Reject invoice " + reimbursement.getInvoiceNumber() + "?",
                "Reject", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        reimbursement.setStatus(ReimbursementRequest.Status.Rejected);
        showDetails();
        JOptionPane.showMessageDialog(this, reimbursement.getInvoiceNumber() + " is Rejected. The dealer can send the claims again on a new invoice.");
    }//GEN-LAST:event_btnRejectActionPerformed

    /**
     * Goes back to the Recall Manager work area and refreshes its table.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        RecallManagerWorkAreaJPanel workArea = (RecallManagerWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnMarkPaid;
    private javax.swing.JButton btnReject;
    private javax.swing.JLabel lblAssignedTo;
    private javax.swing.JLabel lblAssignedToValue;
    private javax.swing.JLabel lblCheckResultValue;
    private javax.swing.JLabel lblClaims;
    private javax.swing.JLabel lblDealer;
    private javax.swing.JLabel lblDealerValue;
    private javax.swing.JLabel lblInvoiceNumber;
    private javax.swing.JLabel lblInvoiceNumberValue;
    private javax.swing.JLabel lblPaidOn;
    private javax.swing.JLabel lblPaidOnValue;
    private javax.swing.JLabel lblRecall;
    private javax.swing.JLabel lblRecallValue;
    private javax.swing.JLabel lblReviewNote;
    private javax.swing.JLabel lblSentBy;
    private javax.swing.JLabel lblSentByValue;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusValue;
    private javax.swing.JLabel lblSubmittedOn;
    private javax.swing.JLabel lblSubmittedOnValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalsValue;
    private javax.swing.JScrollPane scrollClaims;
    private javax.swing.JTable tblClaims;
    // End of variables declaration//GEN-END:variables
}
