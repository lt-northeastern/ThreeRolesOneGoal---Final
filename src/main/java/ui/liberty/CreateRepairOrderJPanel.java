package ui.liberty;

import Business.EcoSystem;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.Vin.VehicleInfo;
import Business.Vin.VinLookupService;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.RepairOrderRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.time.Year;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Screen where the Service Advisor books one recalled car for repair.
 * The advisor picks an acknowledged recall, enters a VIN from that recall,
 * looks the car up with the NHTSA VIN service (or types the make, model and
 * year when the lookup fails), and sends a RepairOrderRequest to the
 * technicians in the same Service Department.
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class CreateRepairOrderJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    Organization organization;
    EcoSystem system;

    // The car found by the last lookup, and the VIN that was looked up
    VehicleInfo vehicle;
    String lookedUpVin;

    /**
     * Creates the screen, saves the screen container, the logged-in account,
     * their organization (the Service Department) and the whole system,
     * then lists the recalls that are ready for repairs.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public CreateRepairOrderJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.system = system;

        populateRecallCombo();
    }

    /**
     * Fills the recall drop-down with the recalls that can get repair
     * orders: the Acknowledged ones and the ones with repairs in progress.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void populateRecallCombo() {
        cmbRecall.removeAllItems();
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RecallNoticeRequest) {
                RecallNoticeRequest recall = (RecallNoticeRequest) request;
                boolean acknowledged = RecallNoticeRequest.Status.Acknowledged.getValue().equals(recall.getStatus());
                boolean inProgress = RecallNoticeRequest.Status.RepairsInProgress.getValue().equals(recall.getStatus());
                if (acknowledged || inProgress) {
                    cmbRecall.addItem(recall);
                }
            }
        }
        showOpenVins();
    }

    /**
     * Lists the VINs of the selected recall that do not have a repair order yet.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void showOpenVins() {
        RecallNoticeRequest recall = (RecallNoticeRequest) cmbRecall.getSelectedItem();
        if (recall == null) {
            txtOpenVins.setText("No acknowledged recalls yet. Acknowledge one on the Recall Notices screen first.");
            return;
        }

        String text = "";
        for (String vin : recall.getAffectedVins()) {
            if (findRepairOrder(recall, vin) == null) {
                text = text + vin + "\n";
            }
        }
        if (text.isEmpty()) {
            text = "Every car in this recall already has a repair order.";
        }
        txtOpenVins.setText(text);
        txtOpenVins.setCaretPosition(0);
    }

    /**
     * Returns the repair order for this VIN in this recall, or null if the
     * car does not have one yet.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private RepairOrderRequest findRepairOrder(RecallNoticeRequest recall, String vin) {
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RepairOrderRequest) {
                RepairOrderRequest repair = (RepairOrderRequest) request;
                if (repair.getRecallNotice() == recall && vin.equals(repair.getVin())) {
                    return repair;
                }
            }
        }
        return null;
    }

    /**
     * Lets the advisor type in the make, model and year (true) or locks
     * the fields after a successful lookup (false).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void setVehicleFieldsEditable(boolean editable) {
        txtMake.setEditable(editable);
        txtModel.setEditable(editable);
        txtModelYear.setEditable(editable);
    }

    /**
     * Checks every field and shows a message for the first problem found.
     * Returns true only when the whole form is valid.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean validateForm() {
        RecallNoticeRequest recall = (RecallNoticeRequest) cmbRecall.getSelectedItem();
        if (recall == null) {
            JOptionPane.showMessageDialog(this, "Please pick a recall. Acknowledge one on the Recall Notices screen first.");
            return false;
        }

        String vin = txtVin.getText().trim().toUpperCase();
        if (vin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the VIN.");
            return false;
        }
        if (!VinLookupService.isValidVin(vin)) {
            JOptionPane.showMessageDialog(this, "A VIN has exactly 17 letters and digits and never uses the letters I, O or Q.");
            return false;
        }
        if (!recall.getAffectedVins().contains(vin)) {
            JOptionPane.showMessageDialog(this, "VIN " + vin + " is not one of the cars in recall " + recall.getRecallCampaignId() + ".");
            return false;
        }
        RepairOrderRequest existing = findRepairOrder(recall, vin);
        if (existing != null) {
            JOptionPane.showMessageDialog(this, "VIN " + vin + " already has repair order " + existing.getRepairOrderId() + ".");
            return false;
        }
        if (vehicle == null || !vin.equals(lookedUpVin)) {
            JOptionPane.showMessageDialog(this, "Please click Look Up VIN first.");
            return false;
        }

        if (txtMake.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the make of the car.");
            return false;
        }
        if (txtModel.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the model of the car.");
            return false;
        }
        int lastYear = Year.now().getValue() + 1;
        try {
            int year = Integer.parseInt(txtModelYear.getText().trim());
            if (year < 1980 || year > lastYear) {
                JOptionPane.showMessageDialog(this, "Model Year must be between 1980 and " + lastYear + ".");
                return false;
            }
        }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Model Year must be a year, for example 2023.");
            return false;
        }

        String name = txtCustomerName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the customer's name.");
            return false;
        }
        if (!name.matches("[A-Za-z][A-Za-z .'-]*") || name.length() > 60) {
            JOptionPane.showMessageDialog(this, "The customer's name can only use letters, spaces, apostrophes and hyphens (up to 60 characters).");
            return false;
        }
        return true;
    }

    /**
     * Empties the VIN, car and customer fields so another car can be booked.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void clearForm() {
        txtVin.setText("");
        txtMake.setText("");
        txtModel.setText("");
        txtModelYear.setText("");
        txtCustomerName.setText("");
        lblLookupResult.setText(" ");
        setVehicleFieldsEditable(false);
        vehicle = null;
        lookedUpVin = null;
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
        lblOpenVins = new javax.swing.JLabel();
        scrollOpenVins = new javax.swing.JScrollPane();
        txtOpenVins = new javax.swing.JTextArea();
        lblVin = new javax.swing.JLabel();
        txtVin = new javax.swing.JTextField();
        btnLookUpVin = new javax.swing.JButton();
        lblMake = new javax.swing.JLabel();
        txtMake = new javax.swing.JTextField();
        lblLookupResult = new javax.swing.JLabel();
        lblModel = new javax.swing.JLabel();
        txtModel = new javax.swing.JTextField();
        lblModelYear = new javax.swing.JLabel();
        txtModelYear = new javax.swing.JTextField();
        lblCustomerName = new javax.swing.JLabel();
        txtCustomerName = new javax.swing.JTextField();
        btnBack = new javax.swing.JButton();
        btnCreate = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Create Repair Order");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblRecall.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRecall.setText("Recall:");
        add(lblRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 140, -1));

        cmbRecall.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbRecallActionPerformed(evt);
            }
        });
        add(cmbRecall, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 100, 250, -1));

        lblOpenVins.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblOpenVins.setText("VINs still to repair:");
        add(lblOpenVins, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 140, -1));

        txtOpenVins.setEditable(false);
        txtOpenVins.setColumns(20);
        txtOpenVins.setLineWrap(true);
        txtOpenVins.setRows(4);
        txtOpenVins.setWrapStyleWord(true);
        scrollOpenVins.setViewportView(txtOpenVins);

        add(scrollOpenVins, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 140, 400, 90));

        lblVin.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblVin.setText("VIN:");
        add(lblVin, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 250, 140, -1));

        add(txtVin, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 250, 250, -1));

        btnLookUpVin.setText("Look Up VIN");
        btnLookUpVin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLookUpVinActionPerformed(evt);
            }
        });
        add(btnLookUpVin, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 250, 130, -1));

        lblMake.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblMake.setText("Make:");
        add(lblMake, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 290, 140, -1));

        txtMake.setEditable(false);
        add(txtMake, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 290, 250, -1));

        lblLookupResult.setText(" ");
        add(lblLookupResult, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 290, 420, -1));

        lblModel.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblModel.setText("Model:");
        add(lblModel, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 330, 140, -1));

        txtModel.setEditable(false);
        add(txtModel, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 330, 250, -1));

        lblModelYear.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblModelYear.setText("Model Year:");
        add(lblModelYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 370, 140, -1));

        txtModelYear.setEditable(false);
        add(txtModelYear, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 370, 100, -1));

        lblCustomerName.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblCustomerName.setText("Customer Name:");
        add(lblCustomerName, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 410, 140, -1));

        add(txtCustomerName, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 410, 250, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 470, 100, -1));

        btnCreate.setText("Create Repair Order");
        btnCreate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateActionPerformed(evt);
            }
        });
        add(btnCreate, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 470, 180, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Updates the list of VINs when a different recall is picked.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void cmbRecallActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRecallActionPerformed
        showOpenVins();
    }//GEN-LAST:event_cmbRecallActionPerformed

    /**
     * Looks the VIN up with NHTSA. If the car is found, its make, model and
     * year are filled in. If not (no internet, timeout or a made-up VIN),
     * the advisor is asked to type them in instead.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnLookUpVinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLookUpVinActionPerformed
        String vin = txtVin.getText().trim().toUpperCase();
        txtVin.setText(vin);
        if (vin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the VIN.");
            return;
        }
        if (!VinLookupService.isValidVin(vin)) {
            JOptionPane.showMessageDialog(this, "A VIN has exactly 17 letters and digits and never uses the letters I, O or Q.");
            return;
        }

        // The lookup can take up to 5 seconds, so show the wait cursor
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        VehicleInfo found = VinLookupService.decodeVin(vin);
        setCursor(Cursor.getDefaultCursor());
        lookedUpVin = vin;

        if (found != null) {
            vehicle = found;
            txtMake.setText(found.getMake());
            txtModel.setText(found.getModel());
            setVehicleFieldsEditable(false);
            if (found.getModelYear() > 0) {
                txtModelYear.setText(String.valueOf(found.getModelYear()));
            }
            else {
                // NHTSA did not give a year, so the advisor types it
                txtModelYear.setText("");
                txtModelYear.setEditable(true);
            }
            lblLookupResult.setText("Found in the NHTSA database.");
        }
        else {
            vehicle = new VehicleInfo();
            vehicle.setVin(vin);
            vehicle.setEnteredManually(true);
            txtMake.setText("");
            txtModel.setText("");
            txtModelYear.setText("");
            setVehicleFieldsEditable(true);
            lblLookupResult.setText("Not found: please type the make, model and year.");
            JOptionPane.showMessageDialog(this, "This VIN could not be looked up (no internet, no answer within 5 seconds, or NHTSA does not know it).\n"
                    + "Please type the make, model and model year yourself.");
        }
    }//GEN-LAST:event_btnLookUpVinActionPerformed

    /**
     * Checks the form, creates the repair order and sends it to the
     * Service Department, where a technician picks it up. The advisor keeps
     * the same request in their own queue, so they can follow its status.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
        if (!validateForm()) {
            return;
        }

        RecallNoticeRequest recall = (RecallNoticeRequest) cmbRecall.getSelectedItem();
        String vin = txtVin.getText().trim().toUpperCase();
        String customerName = txtCustomerName.getText().trim();
        vehicle.setMake(txtMake.getText().trim());
        vehicle.setModel(txtModel.getText().trim());
        vehicle.setModelYear(Integer.parseInt(txtModelYear.getText().trim()));

        RepairOrderRequest repair = new RepairOrderRequest();
        repair.setRepairOrderId(system.nextId("RO"));
        repair.setRecallNotice(recall);
        repair.setVin(vin);
        repair.setCustomerName(customerName);
        if (vehicle.isEnteredManually()) {
            repair.setMessage(vehicle.toString() + " for " + customerName + " (car details typed in)");
        }
        else {
            repair.setMessage(vehicle.toString() + " for " + customerName);
        }

        // Send it: the same request goes in both queues
        repair.setSender(account);
        account.getWorkQueue().getWorkRequestList().add(repair);
        organization.getWorkQueue().getWorkRequestList().add(repair);

        JOptionPane.showMessageDialog(this, "Repair order " + repair.getRepairOrderId() + " was sent to the service technicians.");
        clearForm();
        showOpenVins();
    }//GEN-LAST:event_btnCreateActionPerformed

    /**
     * Goes back to the Service Advisor work area and refreshes its table.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        ServiceAdvisorWorkAreaJPanel workArea = (ServiceAdvisorWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnLookUpVin;
    private javax.swing.JComboBox cmbRecall;
    private javax.swing.JLabel lblCustomerName;
    private javax.swing.JLabel lblLookupResult;
    private javax.swing.JLabel lblMake;
    private javax.swing.JLabel lblModel;
    private javax.swing.JLabel lblModelYear;
    private javax.swing.JLabel lblOpenVins;
    private javax.swing.JLabel lblRecall;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblVin;
    private javax.swing.JScrollPane scrollOpenVins;
    private javax.swing.JTextField txtCustomerName;
    private javax.swing.JTextField txtMake;
    private javax.swing.JTextField txtModel;
    private javax.swing.JTextField txtModelYear;
    private javax.swing.JTextArea txtOpenVins;
    private javax.swing.JTextField txtVin;
    // End of variables declaration//GEN-END:variables
}
