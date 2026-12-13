package ui.sharin;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.DefectReportRequest;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.ReimbursementRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import ui.reports.RecallReportsJPanel;

/**
 * Work area for the Recall Manager at Sharin Motors.
 * Shows every request waiting in Recall Operations (defect reports and
 * reimbursements). This is the example for Phase 2 of how to receive a
 * request: assign it to yourself, then move it to its next status.
 * Review Defect opens a defect report so the Recall Manager can approve
 * the recall or reject it. Launch Recall sends an approved recall to the
 * dealer and orders the parts from Norte Parts. Assigning a dealer's
 * reimbursement invoice starts its review; Review Reimbursement checks
 * the invoice, then approves and pays it or rejects it.
 * Reports opens the Recall Reports screen built by Norte Parts.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class RecallManagerWorkAreaJPanel extends javax.swing.JPanel {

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
    public RecallManagerWorkAreaJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem system) {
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
     * Fills the table with every request in Recall Operations' queue.
     * Column 0 holds the request itself (it shows its ID), so the buttons
     * can get the request back from the selected row.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblQueue.getModel();
        model.setRowCount(0);

        if (organization == null) {
            return;
        }

        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            Object[] row = new Object[6];
            row[0] = request;
            row[1] = request.getClass().getSimpleName().replace("Request", "");
            row[2] = request.getMessage();
            row[3] = request.getSender() == null ? "-" : request.getSender().getUsername();
            row[4] = request.getReceiver() == null ? "Not assigned" : request.getReceiver().getUsername();
            row[5] = request.getStatus();
            model.addRow(row);
        }
    }

    /**
     * Returns the request in the selected table row, or null (with a
     * message) when no row is selected.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private WorkRequest getSelectedRequest() {
        int selectedRow = tblQueue.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a request first.");
            return null;
        }
        return (WorkRequest) tblQueue.getValueAt(selectedRow, 0);
    }

    /**
     * Returns true when two defect reports look like the same problem:
     * the same part number or part name, or the same model with model
     * years that overlap.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private boolean isSimilar(DefectReportRequest report, DefectReportRequest other) {
        boolean samePart = report.getPartNumber().equalsIgnoreCase(other.getPartNumber())
                || report.getPartName().equalsIgnoreCase(other.getPartName());
        boolean sameModel = report.getAffectedModel().equalsIgnoreCase(other.getAffectedModel());
        boolean yearsOverlap = report.getModelYearFrom() <= other.getModelYearTo()
                && other.getModelYearFrom() <= report.getModelYearTo();
        return samePart || (sameModel && yearsOverlap);
    }

    /**
     * Returns the recall already launched for this report, or null if none.
     * Recall notices go to the dealer's Service Department, so that queue
     * is the one to check.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private RecallNoticeRequest findRecall(DefectReportRequest report) {
        Organization serviceDepartment = system.findOrganization(Organization.Type.ServiceDepartment);
        if (serviceDepartment == null) {
            return null;
        }
        for (WorkRequest request : serviceDepartment.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RecallNoticeRequest) {
                RecallNoticeRequest recall = (RecallNoticeRequest) request;
                if (recall.getDefectReport() == report) {
                    return recall;
                }
            }
        }
        return null;
    }

    /**
     * Lists the other defect reports in Recall Operations that look like
     * the same problem, one per line, with their status and any recall
     * they already have. Returns an empty string when there are none.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private String listSimilarReports(DefectReportRequest report) {
        String list = "";
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof DefectReportRequest && request != report) {
                DefectReportRequest other = (DefectReportRequest) request;
                if (isSimilar(report, other)) {
                    list = list + "  " + other + "  " + other.getPartName() + ", " + other.getAffectedModel() + " "
                            + other.getModelYearFrom() + "-" + other.getModelYearTo() + "  (" + other.getStatus();
                    RecallNoticeRequest recall = findRecall(other);
                    if (recall != null) {
                        list = list + ", recall " + recall;
                    }
                    list = list + ")\n";
                }
            }
        }
        return list;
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
        scrollQueue = new javax.swing.JScrollPane();
        tblQueue = new javax.swing.JTable();
        btnAssignToMe = new javax.swing.JButton();
        btnStartReview = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnReviewDefect = new javax.swing.JButton();
        btnLaunchRecall = new javax.swing.JButton();
        btnReviewReimbursement = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Recall Manager Work Area");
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

        tblQueue.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Type", "Message", "Sent By", "Assigned To", "Status"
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

        add(scrollQueue, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 200, 720, 200));

        btnAssignToMe.setText("Assign to Me");
        btnAssignToMe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignToMeActionPerformed(evt);
            }
        });
        add(btnAssignToMe, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 420, 140, -1));

        btnStartReview.setText("Start Review");
        btnStartReview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartReviewActionPerformed(evt);
            }
        });
        add(btnStartReview, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 420, 140, -1));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 420, 100, -1));

        btnReviewDefect.setText("Review Defect");
        btnReviewDefect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReviewDefectActionPerformed(evt);
            }
        });
        add(btnReviewDefect, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 460, 140, -1));

        btnLaunchRecall.setText("Launch Recall");
        btnLaunchRecall.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLaunchRecallActionPerformed(evt);
            }
        });
        add(btnLaunchRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 460, 140, -1));

        btnReviewReimbursement.setText("Review Reimbursement");
        btnReviewReimbursement.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReviewReimbursementActionPerformed(evt);
            }
        });
        add(btnReviewReimbursement, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 460, 180, -1));

        btnReports.setText("Reports");
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });
        add(btnReports, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 460, 120, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Makes the logged-in Recall Manager the person working on the selected
     * request, then confirms it with a message. A request that someone
     * already has cannot be taken. A reimbursement invoice also moves
     * straight to Under Review, so its review starts when it is assigned.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnAssignToMeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignToMeActionPerformed
        WorkRequest request = getSelectedRequest();
        if (request == null) {
            return;
        }
        if (request.getReceiver() != null) {
            JOptionPane.showMessageDialog(this, "This request is already assigned to " + request.getReceiver().getUsername() + ".");
            return;
        }

        request.setReceiver(account);

        // A reimbursement's review starts as soon as it is assigned
        boolean reviewStarted = false;
        if (request instanceof ReimbursementRequest) {
            ReimbursementRequest reimbursement = (ReimbursementRequest) request;
            if (ReimbursementRequest.Status.Submitted.getValue().equals(reimbursement.getStatus())) {
                reimbursement.setStatus(ReimbursementRequest.Status.UnderReview);
                reviewStarted = true;
            }
        }
        populateTable();

        // Confirm the assignment and say what to do next
        String message = request + " is now assigned to you (" + account.getUsername() + ")";
        if (reviewStarted) {
            message = message + " and is Under Review";
        }
        message = message + ".";
        if (request instanceof DefectReportRequest) {
            message = message + "\nNext, click Start Review.";
        }
        if (request instanceof ReimbursementRequest) {
            message = message + "\nNext, click Review Reimbursement to check its claims.";
        }
        JOptionPane.showMessageDialog(this, message);
    }//GEN-LAST:event_btnAssignToMeActionPerformed

    /**
     * Moves the selected defect report from Submitted to Under Review.
     * Only works for a defect report that is assigned to the logged-in user.
     * Before asking for confirmation it lists any similar reports already
     * on file, so the same problem does not end up with two recalls.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnStartReviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartReviewActionPerformed
        WorkRequest request = getSelectedRequest();
        if (request == null) {
            return;
        }
        if (!(request instanceof DefectReportRequest)) {
            JOptionPane.showMessageDialog(this, "Start Review is for defect reports only.\nA reimbursement's review starts when you assign it to yourself.");
            return;
        }
        if (request.getReceiver() != account) {
            JOptionPane.showMessageDialog(this, "Please assign this report to yourself first.");
            return;
        }

        DefectReportRequest report = (DefectReportRequest) request;
        if (!report.getStatus().equals(DefectReportRequest.Status.Submitted.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a Submitted report can be started. This one is " + report.getStatus() + ".");
            return;
        }

        // Check for similar reports first, then ask before changing the status
        String similarReports = listSimilarReports(report);
        String question = "Start reviewing " + report + " (" + report.getPartName() + ", " + report.getAffectedModel() + " "
                + report.getModelYearFrom() + "-" + report.getModelYearTo() + ", " + report.getSeverity() + ")?\n\n";
        if (similarReports.isEmpty()) {
            question = question + "No similar reports are on file.";
        } else {
            question = question + "Similar reports already on file:\n" + similarReports
                    + "\nCheck these so the same problem does not get two recalls.";
        }
        int answer = JOptionPane.showConfirmDialog(this, question, "Start Review", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        report.setStatus(DefectReportRequest.Status.UnderReview);
        populateTable();
        JOptionPane.showMessageDialog(this, report + " is now Under Review.\nNext, click Review Defect to approve the recall or reject it.");
    }//GEN-LAST:event_btnStartReviewActionPerformed

    /**
     * Reloads the table to show the latest requests and statuses.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateTable();
    }//GEN-LAST:event_btnRefreshActionPerformed

    /**
     * Opens the Review Defect screen for the selected defect report, where
     * the Recall Manager approves the recall or rejects the report.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnReviewDefectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReviewDefectActionPerformed
        WorkRequest request = getSelectedRequest();
        if (request == null) {
            return;
        }
        if (!(request instanceof DefectReportRequest)) {
            JOptionPane.showMessageDialog(this, "Review Defect is for defect reports only.");
            return;
        }

        ReviewDefectJPanel reviewDefectJPanel = new ReviewDefectJPanel(userProcessContainer, account, (DefectReportRequest) request);
        userProcessContainer.add("ReviewDefectJPanel", reviewDefectJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnReviewDefectActionPerformed

    /**
     * Opens the Launch Recall screen, which lists the approved defects that
     * do not have a recall yet.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnLaunchRecallActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaunchRecallActionPerformed
        LaunchRecallJPanel launchRecallJPanel = new LaunchRecallJPanel(userProcessContainer, account, system);
        userProcessContainer.add("LaunchRecallJPanel", launchRecallJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnLaunchRecallActionPerformed

    /**
     * Opens the Review Reimbursement screen for the selected invoice, where
     * the Recall Manager checks the dealer's claims, then approves and pays
     * the invoice or rejects it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnReviewReimbursementActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReviewReimbursementActionPerformed
        WorkRequest request = getSelectedRequest();
        if (request == null) {
            return;
        }
        if (!(request instanceof ReimbursementRequest)) {
            JOptionPane.showMessageDialog(this, "Review Reimbursement is for reimbursement invoices only.");
            return;
        }

        ReviewReimbursementJPanel reviewReimbursementJPanel = new ReviewReimbursementJPanel(userProcessContainer, account, (ReimbursementRequest) request, system);
        userProcessContainer.add("ReviewReimbursementJPanel", reviewReimbursementJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnReviewReimbursementActionPerformed

    /**
     * Opens the Recall Reports screen, which shows recall progress, parts
     * orders by status, open requests by organization and reimbursements paid.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        RecallReportsJPanel recallReportsJPanel = new RecallReportsJPanel(userProcessContainer, system);
        userProcessContainer.add("RecallReportsJPanel", recallReportsJPanel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnReportsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAssignToMe;
    private javax.swing.JButton btnLaunchRecall;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnReviewDefect;
    private javax.swing.JButton btnReviewReimbursement;
    private javax.swing.JButton btnStartReview;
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
