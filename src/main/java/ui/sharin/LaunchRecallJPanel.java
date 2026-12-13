package ui.sharin;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.InputValidator;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.Vehicle.Vehicle;
import Business.Vin.VinLookupService;
import Business.WorkQueue.DefectReportRequest;
import Business.WorkQueue.PartsOrderRequest;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Screen where the Recall Manager launches a recall for an approved defect.
 * In one step it sends a RecallNoticeRequest to the dealer's Service
 * Department (Liberty Auto Group) listing the affected cars (filled in
 * from Sharin's list of cars built), and a
 * PartsOrderRequest to Norte Parts' Production for the replacement parts.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class LaunchRecallJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    EcoSystem system;

    /**
     * Creates the screen, saves the screen container, the logged-in account
     * and the whole system, then fills the two drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public LaunchRecallJPanel(JPanel userProcessContainer, UserAccount account, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.system = system;

        populateDealerCombo();
        populateDefectCombo();
    }

    /**
     * Fills the defect drop-down with the reports in Recall Operations that
     * are Recall Approved and do not have a recall yet.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateDefectCombo() {
        cmbDefectReport.removeAllItems();
        Organization recallOperations = system.findOrganization(Organization.Type.RecallOperations);
        if (recallOperations != null) {
            for (WorkRequest request : recallOperations.getWorkQueue().getWorkRequestList()) {
                if (request instanceof DefectReportRequest) {
                    DefectReportRequest report = (DefectReportRequest) request;
                    boolean approved = DefectReportRequest.Status.RecallApproved.getValue().equals(report.getStatus());
                    if (approved && findRecall(report) == null) {
                        cmbDefectReport.addItem(report);
                    }
                }
            }
        }
        showDefectSummary();
    }

    /**
     * Fills the dealer drop-down with every dealer network in the network.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void populateDealerCombo() {
        cmbDealer.removeAllItems();
        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                if (enterprise.getEnterpriseType() == Enterprise.EnterpriseType.DealerNetwork) {
                    cmbDealer.addItem(enterprise);
                }
            }
        }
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
     * Shows a one-line summary of the selected defect and its description,
     * and suggests the replacement part number (the defective part's
     * number plus "-R").
     * Also fills the VIN box with every Sharin car of the defect's model
     * and model years, and sets the quantity to one part per car.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void showDefectSummary() {
        DefectReportRequest report = (DefectReportRequest) cmbDefectReport.getSelectedItem();
        if (report == null) {
            lblDefectSummaryValue.setText("No approved defects waiting. Approve one with Review Defect first.");
            txtPartNumber.setText("");
            txtDescription.setText("");
            txtVins.setText("");
            txtQuantity.setText("");
            return;
        }
        ArrayList<Vehicle> cars = system.getVehicleDirectory().findVehicles(report.getAffectedModel(),
                report.getModelYearFrom(), report.getModelYearTo());
        lblDefectSummaryValue.setText(report.getPartName() + " (" + report.getSeverity() + "), "
                + report.getAffectedModel() + " " + report.getModelYearFrom() + " to " + report.getModelYearTo()
                + ": " + cars.size() + " cars built");
        txtPartNumber.setText(report.getPartNumber() + "-R");
        txtDescription.setText(report.getDefectDescription());
        txtDescription.setCaretPosition(0);

        String vins = "";
        for (Vehicle car : cars) {
            vins = vins + car.getVin() + "\n";
        }
        txtVins.setText(vins);
        txtVins.setCaretPosition(0);
        txtQuantity.setText(String.valueOf(cars.size()));
    }

    /**
     * Reads the VIN box: one VIN per line, blank lines skipped, made upper
     * case. Shows a message and returns null if any VIN is not valid,
     * appears twice, is not a car Sharin built, or is a car this defect
     * does not cover (another model, or a model year outside the range).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private ArrayList<String> readVins(DefectReportRequest report) {
        ArrayList<String> vins = new ArrayList<String>();
        String[] lines = txtVins.getText().split("\n");
        for (String line : lines) {
            String vin = line.trim().toUpperCase();
            if (vin.isEmpty()) {
                continue;
            }
            if (!VinLookupService.isValidVin(vin)) {
                JOptionPane.showMessageDialog(this, vin + " is not a valid VIN.\nA VIN has exactly 17 letters and digits and never uses I, O or Q.");
                return null;
            }
            if (vins.contains(vin)) {
                JOptionPane.showMessageDialog(this, vin + " is listed twice.");
                return null;
            }
            Vehicle car = system.getVehicleDirectory().findVehicle(vin);
            if (car == null) {
                JOptionPane.showMessageDialog(this, vin + " is not a car built by Sharin Motors.");
                return null;
            }
            if (!car.matches(report.getAffectedModel(), report.getModelYearFrom(), report.getModelYearTo())) {
                JOptionPane.showMessageDialog(this, vin + " is a " + car.getModelYear() + " " + car.getModel() + ".\nThis recall only covers the "
                        + report.getAffectedModel() + " " + report.getModelYearFrom() + " to " + report.getModelYearTo() + ".");
                return null;
            }
            vins.add(vin);
        }
        if (vins.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the VINs of the affected cars, one per line.");
            return null;
        }
        return vins;
    }

    /**
     * Turns the text into a whole number from min to max. Shows a message
     * and returns -1 if it is not.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private int readWholeNumber(String text, String fieldName, int min, int max) {
        try {
            int number = Integer.parseInt(text.trim());
            if (number < min || number > max) {
                JOptionPane.showMessageDialog(this, fieldName + " must be from " + min + " to " + max + ".");
                return -1;
            }
            return number;
        }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, fieldName + " must be a whole number.");
            return -1;
        }
    }

    /**
     * Checks the recall and parts order fields (the drop-downs and VINs are
     * checked first, in the Launch Recall button) and shows a message for
     * the first problem found: instructions at most 500 characters, a
     * valid part number, whole numbers in range, and a price with up to 2
     * decimals. Returns true only when the form is valid.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private boolean validateForm(int carCount) {
        String remedy = txtRemedy.getText().trim();
        if (remedy.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the repair instructions for the dealer.");
            return false;
        }
        if (!InputValidator.isShortEnough(remedy)) {
            JOptionPane.showMessageDialog(this, "The repair instructions can be at most " + InputValidator.MAX_TEXT_LENGTH
                    + " characters (they have " + remedy.length() + ").");
            return false;
        }
        int repairDays = readWholeNumber(txtRepairDays.getText(), "Repair Deadline", 1, 365);
        if (repairDays == -1) {
            return false;
        }
        String partNumber = txtPartNumber.getText().trim();
        if (partNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the replacement part number.");
            return false;
        }
        if (!InputValidator.isValidPartNumber(partNumber)) {
            JOptionPane.showMessageDialog(this, "The replacement part number must be 3 to 20 letters, digits and hyphens,\nfor example SM-FP-3305-R.");
            return false;
        }
        int quantity = readWholeNumber(txtQuantity.getText(), "Quantity", 1, 10000);
        if (quantity == -1) {
            return false;
        }
        if (quantity < carCount) {
            JOptionPane.showMessageDialog(this, "Quantity must be at least " + carCount + ", one part for each car in the recall.");
            return false;
        }
        // Only plain numbers with up to 2 decimals, so text like NaN or 1e3 is refused
        String unitPriceText = txtUnitPrice.getText().trim();
        if (!InputValidator.isValidMoney(unitPriceText)) {
            JOptionPane.showMessageDialog(this, "Unit Price must be a number with up to 2 decimals, for example 42.75.");
            return false;
        }
        double unitPrice = Double.parseDouble(unitPriceText);
        if (unitPrice <= 0 || unitPrice > 10000) {
            JOptionPane.showMessageDialog(this, "Unit Price must be more than 0 and at most 10,000.");
            return false;
        }
        int neededDays = readWholeNumber(txtNeededDays.getText(), "Parts Needed By", 1, 365);
        if (neededDays == -1) {
            return false;
        }
        if (neededDays > repairDays) {
            JOptionPane.showMessageDialog(this, "The parts must be needed before the repair deadline (" + repairDays + " days).");
            return false;
        }
        return true;
    }

    /**
     * Returns the date that is the given number of days from today.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private Date daysFromToday(int days) {
        long oneDay = 24L * 60 * 60 * 1000;
        return new Date(System.currentTimeMillis() + days * oneDay);
    }

    /**
     * Empties the form after a recall is launched.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void clearForm() {
        txtVins.setText("");
        txtRemedy.setText("");
        txtRepairDays.setText("");
        txtQuantity.setText("");
        txtUnitPrice.setText("");
        txtNeededDays.setText("");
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
        lblDefectReport = new javax.swing.JLabel();
        cmbDefectReport = new javax.swing.JComboBox();
        lblDefectSummaryValue = new javax.swing.JLabel();
        lblDescription = new javax.swing.JLabel();
        scrollDescription = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        lblDealer = new javax.swing.JLabel();
        cmbDealer = new javax.swing.JComboBox();
        lblVins = new javax.swing.JLabel();
        scrollVins = new javax.swing.JScrollPane();
        txtVins = new javax.swing.JTextArea();
        lblVinsHint = new javax.swing.JLabel();
        lblRemedy = new javax.swing.JLabel();
        txtRemedy = new javax.swing.JTextField();
        lblRepairDays = new javax.swing.JLabel();
        txtRepairDays = new javax.swing.JTextField();
        lblRepairDaysHint = new javax.swing.JLabel();
        lblPartsOrder = new javax.swing.JLabel();
        lblPartNumber = new javax.swing.JLabel();
        txtPartNumber = new javax.swing.JTextField();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblQuantityHint = new javax.swing.JLabel();
        lblUnitPrice = new javax.swing.JLabel();
        txtUnitPrice = new javax.swing.JTextField();
        lblNeededDays = new javax.swing.JLabel();
        txtNeededDays = new javax.swing.JTextField();
        lblNeededDaysHint = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnLaunchRecall = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Launch a Recall");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblDefectReport.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblDefectReport.setText("Approved Defect:");
        add(lblDefectReport, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 170, -1));

        cmbDefectReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDefectReportActionPerformed(evt);
            }
        });
        add(cmbDefectReport, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 100, 200, -1));

        lblDefectSummaryValue.setText("-");
        add(lblDefectSummaryValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 130, 540, -1));

        lblDescription.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblDescription.setText("Description:");
        add(lblDescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 160, 170, -1));

        txtDescription.setEditable(false);
        txtDescription.setColumns(20);
        txtDescription.setLineWrap(true);
        txtDescription.setRows(2);
        txtDescription.setWrapStyleWord(true);
        scrollDescription.setViewportView(txtDescription);

        add(scrollDescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 160, 480, 45));

        lblDealer.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblDealer.setText("Dealer:");
        add(lblDealer, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 220, 170, -1));
        add(cmbDealer, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 220, 200, -1));

        lblVins.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblVins.setText("Affected VINs:");
        add(lblVins, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 255, 170, -1));

        txtVins.setColumns(20);
        txtVins.setLineWrap(true);
        txtVins.setRows(5);
        txtVins.setWrapStyleWord(true);
        scrollVins.setViewportView(txtVins);

        add(scrollVins, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 255, 300, 100));

        lblVinsHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblVinsHint.setText("<html>One VIN per line. Filled in<br>with every Sharin car the<br>defect covers. Remove any car<br>that should not be recalled.</html>");
        add(lblVinsHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 255, 200, -1));

        lblRemedy.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRemedy.setText("Repair Instructions:");
        add(lblRemedy, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 370, 170, -1));
        add(txtRemedy, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 370, 480, -1));

        lblRepairDays.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRepairDays.setText("Repair Deadline:");
        add(lblRepairDays, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 405, 170, -1));
        add(txtRepairDays, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 405, 80, -1));

        lblRepairDaysHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblRepairDaysHint.setText("days from today");
        add(lblRepairDaysHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 405, 200, -1));

        lblPartsOrder.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblPartsOrder.setText("Parts Order for Norte Parts");
        add(lblPartsOrder, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 450, -1, -1));

        lblPartNumber.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblPartNumber.setText("Replacement Part:");
        add(lblPartNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 485, 170, -1));
        add(txtPartNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 485, 200, -1));

        lblQuantity.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblQuantity.setText("Quantity:");
        add(lblQuantity, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 520, 170, -1));
        add(txtQuantity, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 520, 80, -1));

        lblQuantityHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblQuantityHint.setText("at least one per car");
        add(lblQuantityHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 520, 200, -1));

        lblUnitPrice.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblUnitPrice.setText("Unit Price ($):");
        add(lblUnitPrice, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 555, 170, -1));
        add(txtUnitPrice, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 555, 100, -1));

        lblNeededDays.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblNeededDays.setText("Parts Needed By:");
        add(lblNeededDays, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 590, 170, -1));
        add(txtNeededDays, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 590, 80, -1));

        lblNeededDaysHint.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblNeededDaysHint.setText("days from today");
        add(lblNeededDaysHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 590, 200, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 640, 100, -1));

        btnLaunchRecall.setText("Launch Recall");
        btnLaunchRecall.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLaunchRecallActionPerformed(evt);
            }
        });
        add(btnLaunchRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 640, 150, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Shows the summary of the defect that was picked.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void cmbDefectReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDefectReportActionPerformed
        showDefectSummary();
    }//GEN-LAST:event_cmbDefectReportActionPerformed

    /**
     * Checks the form, asks for confirmation, then sends the recall notice
     * to the dealer's Service Department and the parts order to Norte Parts'
     * Production. The Recall Manager keeps both in their own queue.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private void btnLaunchRecallActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaunchRecallActionPerformed
        if (cmbDefectReport.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "There is no approved defect to launch. Approve one with Review Defect first.");
            return;
        }
        if (cmbDealer.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "There is no dealer network to send the recall to.");
            return;
        }
        DefectReportRequest report = (DefectReportRequest) cmbDefectReport.getSelectedItem();
        ArrayList<String> vins = readVins(report);
        if (vins == null) {
            return;
        }
        if (!validateForm(vins.size())) {
            return;
        }

        Enterprise dealer = (Enterprise) cmbDealer.getSelectedItem();
        Organization serviceDepartment = system.findOrganization(dealer, Organization.Type.ServiceDepartment);
        Organization production = system.findOrganization(Organization.Type.Production);
        if (serviceDepartment == null || production == null) {
            JOptionPane.showMessageDialog(this, "The dealer's Service Department or Norte Parts' Production was not found.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Launch a recall for " + report.getPartName() + " on " + vins.size()
                + " cars and order " + txtQuantity.getText().trim() + " replacement parts?", "Launch Recall", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        // 1. The recall notice for the dealer
        RecallNoticeRequest recall = new RecallNoticeRequest();
        recall.setRecallCampaignId(system.nextId("RC"));
        recall.setDefectReport(report);
        for (String vin : vins) {
            recall.getAffectedVins().add(vin);
        }
        recall.setRemedyInstructions(txtRemedy.getText().trim());
        recall.setRepairDeadline(daysFromToday(Integer.parseInt(txtRepairDays.getText().trim())));
        recall.setMessage("Recall: " + report.getPartName() + ", " + report.getAffectedModel() + " "
                + report.getModelYearFrom() + "-" + report.getModelYearTo());
        recall.setSender(account);
        account.getWorkQueue().getWorkRequestList().add(recall);
        serviceDepartment.getWorkQueue().getWorkRequestList().add(recall);

        // 2. The parts order for Norte Parts
        PartsOrderRequest order = new PartsOrderRequest();
        order.setOrderId(system.nextId("PO"));
        order.setRecallNotice(recall);
        order.setPartNumber(txtPartNumber.getText().trim());
        order.setQuantity(Integer.parseInt(txtQuantity.getText().trim()));
        order.setUnitPrice(Double.parseDouble(txtUnitPrice.getText().trim()));
        order.setShipToDealer(dealer.getName());
        order.setNeededBy(daysFromToday(Integer.parseInt(txtNeededDays.getText().trim())));
        order.setMessage("Replacement " + report.getPartName().toLowerCase() + " for recall " + recall.getRecallCampaignId());
        order.setSender(account);
        account.getWorkQueue().getWorkRequestList().add(order);
        production.getWorkQueue().getWorkRequestList().add(order);

        JOptionPane.showMessageDialog(this, "Recall " + recall.getRecallCampaignId() + " for " + vins.size() + " cars was sent to "
                + dealer.getName() + ".\nParts order " + order.getOrderId() + " for " + order.getQuantity() + " parts was sent to Norte Parts.");
        clearForm();
        populateDefectCombo();
    }//GEN-LAST:event_btnLaunchRecallActionPerformed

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
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnLaunchRecall;
    private javax.swing.JComboBox cmbDealer;
    private javax.swing.JComboBox cmbDefectReport;
    private javax.swing.JLabel lblDealer;
    private javax.swing.JLabel lblDefectReport;
    private javax.swing.JLabel lblDefectSummaryValue;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblNeededDays;
    private javax.swing.JLabel lblNeededDaysHint;
    private javax.swing.JLabel lblPartNumber;
    private javax.swing.JLabel lblPartsOrder;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblQuantityHint;
    private javax.swing.JLabel lblRemedy;
    private javax.swing.JLabel lblRepairDays;
    private javax.swing.JLabel lblRepairDaysHint;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnitPrice;
    private javax.swing.JLabel lblVins;
    private javax.swing.JLabel lblVinsHint;
    private javax.swing.JScrollPane scrollDescription;
    private javax.swing.JScrollPane scrollVins;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextField txtNeededDays;
    private javax.swing.JTextField txtPartNumber;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtRemedy;
    private javax.swing.JTextField txtRepairDays;
    private javax.swing.JTextField txtUnitPrice;
    private javax.swing.JTextArea txtVins;
    // End of variables declaration//GEN-END:variables
}
