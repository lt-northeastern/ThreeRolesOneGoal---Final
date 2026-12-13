/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.norte;

import Business.UserAccount.UserAccount;
import Business.WorkQueue.QualityInspectionRequest;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Screen where the Quality Inspector works on one batch: assigns it to
 * themselves, starts inspecting, records the defects found and notes,
 * then marks the batch Passed or Failed.
 *
 * @author Luke Tomlinson (NUID 003989857)
 */
public class InspectBatchJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    QualityInspectionRequest inspection;

    /**
     * Creates the screen for one inspection and saves the screen container,
     * the logged-in account and the inspection, then shows its details.
     * Luke Tomlinson (NUID 003989857)
     */
    public InspectBatchJPanel(JPanel userProcessContainer, UserAccount account, QualityInspectionRequest inspection) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.inspection = inspection;

        displayInspection();
    }

    /**
     * Fills the labels with the inspection's details. For a finished
     * inspection it also shows the defects found and notes that were saved.
     * Then turns on only the buttons that fit the current status.
     * Luke Tomlinson (NUID 003989857)
     */
    private void displayInspection() {
        lblBatchValue.setText(inspection.getBatchNumber());
        if (inspection.getPartsOrder() == null) {
            lblPartsOrderValue.setText("-");
        }
        else {
            lblPartsOrderValue.setText(inspection.getPartsOrder().getOrderId());
        }
        lblSampleSizeValue.setText(String.valueOf(inspection.getSampleSize()));
        lblStatusValue.setText(inspection.getStatus());

        if (inspection.getReceiver() == null) {
            lblAssignedToValue.setText("Unassigned");
        }
        else {
            lblAssignedToValue.setText(inspection.getReceiver().getUsername());
        }

        String status = inspection.getStatus();
        if (status.equals(QualityInspectionRequest.Status.Passed.getValue())
                || status.equals(QualityInspectionRequest.Status.Failed.getValue())) {
            txtDefectsFound.setText(String.valueOf(inspection.getDefectsFound()));
            if (inspection.getInspectorNotes() == null) {
                txtNotes.setText("");
            }
            else {
                txtNotes.setText(inspection.getInspectorNotes());
            }
        }

        updateButtons();
    }

    /**
     * Returns true when the inspection is assigned to the person who is logged in.
     * Luke Tomlinson (NUID 003989857)
     */
    private boolean isAssignedToMe() {
        if (inspection.getReceiver() == null) {
            return false;
        }
        return inspection.getReceiver().getUsername().equals(account.getUsername());
    }

    /**
     * Turns on only the buttons and boxes that fit the inspection's status and
     * who it is assigned to, and shows a hint telling the inspector what to do next.
     * Luke Tomlinson (NUID 003989857)
     */
    private void updateButtons() {
        btnAssign.setEnabled(false);
        btnStartInspecting.setEnabled(false);
        btnMarkPassed.setEnabled(false);
        btnMarkFailed.setEnabled(false);
        txtDefectsFound.setEditable(false);
        txtNotes.setEditable(false);

        String status = inspection.getStatus();

        if (status.equals(QualityInspectionRequest.Status.Requested.getValue())) {
            if (inspection.getReceiver() == null) {
                btnAssign.setEnabled(true);
                lblNextStep.setText("Assign this batch to yourself to inspect it.");
            }
            else if (isAssignedToMe()) {
                btnStartInspecting.setEnabled(true);
                lblNextStep.setText("Start inspecting when you have the sample in hand.");
            }
            else {
                lblNextStep.setText("This batch is assigned to another inspector.");
            }
        }
        else if (status.equals(QualityInspectionRequest.Status.Inspecting.getValue())) {
            if (isAssignedToMe()) {
                btnMarkPassed.setEnabled(true);
                btnMarkFailed.setEnabled(true);
                txtDefectsFound.setEditable(true);
                txtNotes.setEditable(true);
                lblNextStep.setText("Enter the defects found and notes, then mark the batch Passed or Failed.");
            }
            else {
                lblNextStep.setText("This batch is assigned to another inspector.");
            }
        }
        else if (status.equals(QualityInspectionRequest.Status.Passed.getValue())) {
            lblNextStep.setText("This batch passed. The Production Planner can now ship it.");
        }
        else if (status.equals(QualityInspectionRequest.Status.Failed.getValue())) {
            lblNextStep.setText("This batch failed. The Production Planner will send a new batch.");
        }
    }

    /**
     * Checks the Defects Found box. It must be a whole number from 0 up to the
     * sample size. Shows a message and returns -1 if it is not valid.
     * Luke Tomlinson (NUID 003989857)
     */
    private int getDefectsFound() {
        String text = txtDefectsFound.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the number of defects found (0 if none).");
            return -1;
        }

        int defects;
        try {
            defects = Integer.parseInt(text);
        }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Defects found must be a whole number.");
            return -1;
        }

        if (defects < 0 || defects > inspection.getSampleSize()) {
            JOptionPane.showMessageDialog(this, "Defects found must be between 0 and " + inspection.getSampleSize() + ".");
            return -1;
        }
        return defects;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblBatch = new javax.swing.JLabel();
        lblPartValue = new javax.swing.JLabel();
        lblSampleSize = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblAssignedTo = new javax.swing.JLabel();
        lblDefectsFound = new javax.swing.JLabel();
        lblNotes = new javax.swing.JLabel();
        txtDefectsFound = new javax.swing.JTextField();
        lblTitle = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        lblBatchValue = new javax.swing.JLabel();
        lblPartsOrderValue = new javax.swing.JLabel();
        lblSampleSizeValue = new javax.swing.JLabel();
        lblStatusValue = new javax.swing.JLabel();
        lblAssignedToValue = new javax.swing.JLabel();
        scrollNotes = new javax.swing.JScrollPane();
        txtNotes = new javax.swing.JTextArea();
        btnAssign = new javax.swing.JButton();
        btnMarkPassed = new javax.swing.JButton();
        btnMarkFailed = new javax.swing.JButton();
        btnStartInspecting = new javax.swing.JButton();
        lblNextStep = new javax.swing.JLabel();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblBatch.setText("Batch:");
        add(lblBatch, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 141, -1, -1));

        lblPartValue.setText("Parts Order:");
        add(lblPartValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 182, -1, -1));

        lblSampleSize.setText("Sample Size:");
        add(lblSampleSize, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 223, -1, -1));

        lblStatus.setText("Status:");
        add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 264, -1, -1));

        lblAssignedTo.setText("Assigned To:");
        add(lblAssignedTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 130, -1, -1));

        lblDefectsFound.setText("Defects Found:");
        add(lblDefectsFound, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 179, -1, -1));

        lblNotes.setText("Notes:");
        add(lblNotes, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 220, -1, -1));
        add(txtDefectsFound, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 180, 150, -1));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Inspect Batch");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 20, 187, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 21, -1, -1));

        lblBatchValue.setText("-");
        add(lblBatchValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 140, 160, -1));

        lblPartsOrderValue.setText("-");
        add(lblPartsOrderValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 180, 170, -1));

        lblSampleSizeValue.setText("-");
        add(lblSampleSizeValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 220, 130, -1));

        lblStatusValue.setText("-");
        add(lblStatusValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 260, 180, -1));

        lblAssignedToValue.setText("-");
        add(lblAssignedToValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 130, 150, 20));

        txtNotes.setColumns(20);
        txtNotes.setRows(5);
        scrollNotes.setViewportView(txtNotes);

        add(scrollNotes, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 220, -1, 120));

        btnAssign.setText("Assign To Me");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });
        add(btnAssign, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 390, -1, -1));

        btnMarkPassed.setText("Mark Passed");
        btnMarkPassed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMarkPassedActionPerformed(evt);
            }
        });
        add(btnMarkPassed, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 470, -1, -1));

        btnMarkFailed.setText("Mark Failed");
        btnMarkFailed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMarkFailedActionPerformed(evt);
            }
        });
        add(btnMarkFailed, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 430, 110, -1));

        btnStartInspecting.setText("Start Inspecting");
        btnStartInspecting.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartInspectingActionPerformed(evt);
            }
        });
        add(btnStartInspecting, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 420, -1, -1));

        lblNextStep.setText("-");
        add(lblNextStep, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 70, 530, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Goes back to the Quality Inspector work area and refreshes its table.
     * Luke Tomlinson (NUID 003989857)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        QualityInspectorWorkAreaJPanel workArea = (QualityInspectorWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed
    /**
     * Assigns the batch to the logged-in inspector so they can inspect it.
     * Luke Tomlinson (NUID 003989857)
     */
    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed

        if (inspection.getReceiver() != null) {
            JOptionPane.showMessageDialog(this, inspection.getBatchNumber() + " is already assigned to " + inspection.getReceiver().getUsername() + ".");
            return;
        }

        inspection.setReceiver(account);
        displayInspection();
        JOptionPane.showMessageDialog(this, inspection.getBatchNumber() + " is now assigned to you.");
    }//GEN-LAST:event_btnAssignActionPerformed

    /**
     * Saves the defects found and notes, asks the inspector to confirm,
     * then marks the batch Failed. Notes are required to explain why.
     * Luke Tomlinson (NUID 003989857)
     */
    private void btnMarkFailedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkFailedActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this batch to yourself first.");
            return;
        }
        if (!inspection.getStatus().equals(QualityInspectionRequest.Status.Inspecting.getValue())) {
            JOptionPane.showMessageDialog(this, "Start inspecting the batch first.");
            return;
        }
        int defects = getDefectsFound();
        if (defects < 0) {
            return;
        }
        String notes = txtNotes.getText().trim();
        if (notes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter notes explaining why the batch failed.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Mark " + inspection.getBatchNumber() + " as Failed? This can't be undone.", "Fail Batch", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        inspection.setDefectsFound(defects);
        inspection.setInspectorNotes(notes);
        inspection.setStatus(QualityInspectionRequest.Status.Failed);
        displayInspection();
        JOptionPane.showMessageDialog(this, inspection.getBatchNumber() + " failed. The Production Planner will send a new batch.");
    }//GEN-LAST:event_btnMarkFailedActionPerformed
     /**
     * Saves the defects found and notes, then marks the batch Passed so the
     * Production Planner can ship it. A batch can only pass with 0 defects found.
     * Luke Tomlinson (NUID 003989857)
     */
    private void btnMarkPassedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkPassedActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this batch to yourself first.");
            return;
        }
        if (!inspection.getStatus().equals(QualityInspectionRequest.Status.Inspecting.getValue())) {
            JOptionPane.showMessageDialog(this, "Start inspecting the batch first.");
            return;
        }
        int defects = getDefectsFound();
        if (defects < 0) {
            return;
        }
        if (defects > 0) {
            JOptionPane.showMessageDialog(this, "A batch with defects can't pass. Mark it Failed instead.");
            return;
        }

        inspection.setDefectsFound(defects);
        inspection.setInspectorNotes(txtNotes.getText().trim());
        inspection.setStatus(QualityInspectionRequest.Status.Passed);
        displayInspection();
        JOptionPane.showMessageDialog(this, inspection.getBatchNumber() + " passed. The Production Planner can now ship it.");
    }//GEN-LAST:event_btnMarkPassedActionPerformed
    /**
     * Starts the inspection (Requested to Inspecting) and unlocks the Defects
     * Found and Notes boxes. Luke Tomlinson (NUID 003989857)
     */
    private void btnStartInspectingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartInspectingActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this batch to yourself first.");
            return;
        }
        if (!inspection.getStatus().equals(QualityInspectionRequest.Status.Requested.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a batch that is Requested can be started.");
            return;
        }

        inspection.setStatus(QualityInspectionRequest.Status.Inspecting);
        displayInspection();
        JOptionPane.showMessageDialog(this, "Inspection of " + inspection.getBatchNumber() + " started.");
    }//GEN-LAST:event_btnStartInspectingActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnMarkFailed;
    private javax.swing.JButton btnMarkPassed;
    private javax.swing.JButton btnStartInspecting;
    private javax.swing.JLabel lblAssignedTo;
    private javax.swing.JLabel lblAssignedToValue;
    private javax.swing.JLabel lblBatch;
    private javax.swing.JLabel lblBatchValue;
    private javax.swing.JLabel lblDefectsFound;
    private javax.swing.JLabel lblNextStep;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JLabel lblPartValue;
    private javax.swing.JLabel lblPartsOrderValue;
    private javax.swing.JLabel lblSampleSize;
    private javax.swing.JLabel lblSampleSizeValue;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrollNotes;
    private javax.swing.JTextField txtDefectsFound;
    private javax.swing.JTextArea txtNotes;
    // End of variables declaration//GEN-END:variables
}
