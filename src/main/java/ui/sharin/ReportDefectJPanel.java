package ui.sharin;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.InputValidator;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.DefectReportRequest;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Screen where the Safety Engineer reports a defective part.
 * It checks the form, then sends a DefectReportRequest to Recall Operations.
 * This is the example for Phase 2 of how to validate a form and send a request.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ReportDefectJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    Enterprise enterprise;
    EcoSystem system;

    /**
     * Creates the screen and saves the screen container, the logged-in
     * account, their enterprise and the whole system, then fills the
     * model drop-down.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ReportDefectJPanel(JPanel userProcessContainer, UserAccount account, Enterprise enterprise, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.enterprise = enterprise;
        this.system = system;

        populateModelComboBox();
    }

    /**
     * Fills the model drop-down with the models in Sharin's list of cars,
     * so every defect is for a model a recall can find cars for.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateModelComboBox() {
        cmbAffectedModel.removeAllItems();
        for (String model : system.getVehicleDirectory().getModels()) {
            cmbAffectedModel.addItem(model);
        }
    }

    /**
     * Checks every field and shows a message for the first problem found.
     * Returns true only when the whole form is valid.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private boolean validateForm() {
        String partNumber = txtPartNumber.getText().trim();
        String partName = txtPartName.getText().trim();
        String description = txtDescription.getText().trim();
        if (partNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the part number.");
            return false;
        }
        if (!InputValidator.isValidPartNumber(partNumber)) {
            JOptionPane.showMessageDialog(this, "The part number must be 3 to 20 letters, digits and hyphens,\nfor example SM-FP-3305.");
            return false;
        }
        if (partName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the part name.");
            return false;
        }
        if (!InputValidator.isValidPartName(partName)) {
            JOptionPane.showMessageDialog(this, "The part name must be 2 to 60 characters, start with a letter and use only\n"
                    + "letters, digits, spaces and - , . ' ( ) / &, for example Fuel pump relay.");
            return false;
        }
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please describe the defect.");
            return false;
        }
        if (!InputValidator.isShortEnough(description)) {
            JOptionPane.showMessageDialog(this, "The description can be at most " + InputValidator.MAX_TEXT_LENGTH
                    + " characters (it has " + description.length() + ").");
            return false;
        }
        String model = (String) cmbAffectedModel.getSelectedItem();
        if (model == null) {
            JOptionPane.showMessageDialog(this, "Sharin's list of cars is empty, so no model can be picked.\n"
                    + "Close the app, delete Databank.db4o and start it again.");
            return false;
        }

        // Model years must be years Sharin built this model
        int firstYear = system.getVehicleDirectory().getFirstYear(model);
        int lastYear = system.getVehicleDirectory().getLastYear(model);
        int yearFrom = readYear(txtModelYearFrom.getText(), "Model Year From", model, firstYear, lastYear);
        if (yearFrom == -1) {
            return false;
        }
        int yearTo = readYear(txtModelYearTo.getText(), "Model Year To", model, firstYear, lastYear);
        if (yearTo == -1) {
            return false;
        }
        if (yearTo < yearFrom) {
            JOptionPane.showMessageDialog(this, "Model Year To cannot be before Model Year From.");
            return false;
        }
        return true;
    }

    /**
     * Turns the text into a model year. Shows a message and returns -1 if
     * it is not a whole number, or not a year Sharin built the model
     * (firstYear to lastYear, from Sharin's list of cars).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private int readYear(String text, String fieldName, String model, int firstYear, int lastYear) {
        try {
            int year = Integer.parseInt(text.trim());
            if (year < firstYear || year > lastYear) {
                JOptionPane.showMessageDialog(this, fieldName + " must be between " + firstYear + " and " + lastYear
                        + ",\nthe years Sharin built the " + model + ".");
                return -1;
            }
            return year;
        }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, fieldName + " must be a year, for example 2024.");
            return -1;
        }
    }

    /**
     * Empties the form so another defect can be reported.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void clearForm() {
        txtPartNumber.setText("");
        txtPartName.setText("");
        txtDescription.setText("");
        cmbSeverity.setSelectedIndex(0);
        cmbAffectedModel.setSelectedIndex(0);
        txtModelYearFrom.setText("");
        txtModelYearTo.setText("");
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
        lblPartNumber = new javax.swing.JLabel();
        txtPartNumber = new javax.swing.JTextField();
        lblPartName = new javax.swing.JLabel();
        txtPartName = new javax.swing.JTextField();
        lblDescription = new javax.swing.JLabel();
        txtDescription = new javax.swing.JTextField();
        lblSeverity = new javax.swing.JLabel();
        cmbSeverity = new javax.swing.JComboBox<>();
        lblAffectedModel = new javax.swing.JLabel();
        cmbAffectedModel = new javax.swing.JComboBox();
        lblModelYearFrom = new javax.swing.JLabel();
        txtModelYearFrom = new javax.swing.JTextField();
        lblModelYearTo = new javax.swing.JLabel();
        txtModelYearTo = new javax.swing.JTextField();
        btnBack = new javax.swing.JButton();
        btnSubmit = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Report a Defective Part");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblPartNumber.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblPartNumber.setText("Part Number:");
        add(lblPartNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 140, -1));
        add(txtPartNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 100, 250, -1));

        lblPartName.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblPartName.setText("Part Name:");
        add(lblPartName, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 140, -1));
        add(txtPartName, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 140, 250, -1));

        lblDescription.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblDescription.setText("Defect Description:");
        add(lblDescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 180, 140, -1));
        add(txtDescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 180, 380, -1));

        lblSeverity.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblSeverity.setText("Severity:");
        add(lblSeverity, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 220, 140, -1));

        cmbSeverity.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Low", "Medium", "High", "Critical" }));
        add(cmbSeverity, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 220, 150, -1));

        lblAffectedModel.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblAffectedModel.setText("Affected Model:");
        add(lblAffectedModel, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 260, 140, -1));
        add(cmbAffectedModel, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 260, 250, -1));

        lblModelYearFrom.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblModelYearFrom.setText("Model Year From:");
        add(lblModelYearFrom, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 300, 140, -1));
        add(txtModelYearFrom, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 300, 100, -1));

        lblModelYearTo.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblModelYearTo.setText("Model Year To:");
        add(lblModelYearTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 340, 140, -1));
        add(txtModelYearTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 340, 100, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 400, 100, -1));

        btnSubmit.setText("Submit Report");
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitActionPerformed(evt);
            }
        });
        add(btnSubmit, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 400, 150, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Checks the form, creates the defect report and sends it to this
     * enterprise's Recall Operations. The engineer keeps the same request
     * in their own queue, so they can follow its status.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        if (!validateForm()) {
            return;
        }

        // Find Recall Operations inside this engineer's own enterprise
        Organization recallOperations = system.findOrganization(enterprise, Organization.Type.RecallOperations);
        if (recallOperations == null) {
            JOptionPane.showMessageDialog(this, "Recall Operations was not found. Please ask the Enterprise Admin to create it.");
            return;
        }

        DefectReportRequest report = new DefectReportRequest();
        report.setReportId(system.nextId("DR"));
        report.setPartNumber(txtPartNumber.getText().trim());
        report.setPartName(txtPartName.getText().trim());
        report.setDefectDescription(txtDescription.getText().trim());
        report.setSeverity((String) cmbSeverity.getSelectedItem());
        report.setAffectedModel((String) cmbAffectedModel.getSelectedItem());
        report.setModelYearFrom(Integer.parseInt(txtModelYearFrom.getText().trim()));
        report.setModelYearTo(Integer.parseInt(txtModelYearTo.getText().trim()));
        report.setMessage(report.getPartName() + ": " + report.getDefectDescription());

        // Send it: the same request goes in both queues
        report.setSender(account);
        account.getWorkQueue().getWorkRequestList().add(report);
        recallOperations.getWorkQueue().getWorkRequestList().add(report);

        JOptionPane.showMessageDialog(this, "Defect report " + report.getReportId() + " was sent to Recall Operations.");
        clearForm();
    }//GEN-LAST:event_btnSubmitActionPerformed

    /**
     * Goes back to the Safety Engineer work area and refreshes its table.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        SafetyEngineerWorkAreaJPanel workArea = (SafetyEngineerWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JComboBox<String> cmbSeverity;
    private javax.swing.JLabel lblAffectedModel;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblModelYearFrom;
    private javax.swing.JLabel lblModelYearTo;
    private javax.swing.JLabel lblPartName;
    private javax.swing.JLabel lblPartNumber;
    private javax.swing.JLabel lblSeverity;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JComboBox cmbAffectedModel;
    private javax.swing.JTextField txtDescription;
    private javax.swing.JTextField txtModelYearFrom;
    private javax.swing.JTextField txtModelYearTo;
    private javax.swing.JTextField txtPartName;
    private javax.swing.JTextField txtPartNumber;
    // End of variables declaration//GEN-END:variables
}
