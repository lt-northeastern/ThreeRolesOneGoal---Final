package ui.liberty;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.RepairOrderRequest;
import Business.WorkQueue.ShipmentRequest;
import Business.WorkQueue.WarrantyClaimRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Component;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Screen where the Service Advisor asks to be paid for a finished recall
 * repair. It lists the Completed repair orders that do not have a claim
 * yet, and sends a WarrantyClaimRequest to Warranty & Claims.
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class FileWarrantyClaimJPanel extends javax.swing.JPanel {

    // What Liberty Auto Group charges per hour of recall repair work
    private static final double LABOR_RATE = 120.0;

    JPanel userProcessContainer;
    UserAccount account;
    Organization organization;
    Enterprise enterprise;
    EcoSystem system;

    // The repair the claim is being filled in for
    RepairOrderRequest selectedRepair;

    /**
     * Creates the screen, saves the screen container, the logged-in account,
     * their organization (the Service Department), their enterprise and the
     * whole system, then lists the repairs that can be claimed.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public FileWarrantyClaimJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.system = system;

        populateTable();
    }

    /**
     * Fills the table with the Completed repair orders that do not have a
     * claim yet. Column 0 holds the repair order itself (it shows its ID).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblRepairs.getModel();
        model.setRowCount(0);
        SimpleDateFormat format = new SimpleDateFormat("MMM d, yyyy");

        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RepairOrderRequest) {
                RepairOrderRequest repair = (RepairOrderRequest) request;
                boolean completed = RepairOrderRequest.Status.Completed.getValue().equals(repair.getStatus());
                if (completed && findClaim(repair) == null) {
                    Object[] row = new Object[6];
                    row[0] = repair;
                    if (repair.getRecallNotice() == null) {
                        row[1] = "-";
                    }
                    else {
                        row[1] = repair.getRecallNotice().getRecallCampaignId();
                    }
                    row[2] = repair.getVin();
                    row[3] = repair.getCustomerName();
                    row[4] = repair.getLaborHours();
                    if (repair.getResolveDate() == null) {
                        row[5] = "-";
                    }
                    else {
                        row[5] = format.format(repair.getResolveDate());
                    }
                    model.addRow(row);
                }
            }
        }
    }

    /**
     * Returns the claim already filed for this repair, or null if there is
     * none. A Rejected claim does not count, so the advisor can file again
     * with corrected amounts.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private WarrantyClaimRequest findClaim(RepairOrderRequest repair) {
        Organization warrantyClaims = system.findOrganization(enterprise, Organization.Type.WarrantyClaims);
        if (warrantyClaims == null) {
            return null;
        }
        for (WorkRequest request : warrantyClaims.getWorkQueue().getWorkRequestList()) {
            if (request instanceof WarrantyClaimRequest) {
                WarrantyClaimRequest claim = (WarrantyClaimRequest) request;
                boolean rejected = WarrantyClaimRequest.Status.Rejected.getValue().equals(claim.getStatus());
                if (claim.getRepairOrder() == repair && !rejected) {
                    return claim;
                }
            }
        }
        return null;
    }

    /**
     * Works out the parts cost for one car from the parts order that Norte
     * Parts delivered for this recall: the order's total cost divided by the
     * number of cars in the recall. Returns -1 when no parts were delivered yet.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private double findPartsCostPerCar(RecallNoticeRequest recall) {
        if (recall == null || recall.getAffectedVins().isEmpty()) {
            return -1;
        }
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof ShipmentRequest) {
                ShipmentRequest shipment = (ShipmentRequest) request;
                boolean delivered = ShipmentRequest.Status.Delivered.getValue().equals(shipment.getStatus());
                if (delivered && shipment.getPartsOrder() != null && shipment.getPartsOrder().getRecallNotice() == recall) {
                    return shipment.getPartsOrder().getTotalCost() / recall.getAffectedVins().size();
                }
            }
        }
        return -1;
    }

    /**
     * Turns the text into an amount of money. Shows a message and returns -1
     * if it is not a number from 0 to 10,000.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private double readAmount(String text, String fieldName) {
        try {
            double amount = Double.parseDouble(text.trim());
            if (amount < 0 || amount > 10000) {
                JOptionPane.showMessageDialog(this, fieldName + " must be between 0 and 10,000.");
                return -1;
            }
            return amount;
        }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, fieldName + " must be a number, for example 180.00.");
            return -1;
        }
    }

    /**
     * Checks the form and shows a message for the first problem found.
     * Returns true only when the claim can be filed.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private boolean validateForm() {
        if (selectedRepair == null) {
            JOptionPane.showMessageDialog(this, "Please select a repair in the table and click Use Selected Repair.");
            return false;
        }
        if (findClaim(selectedRepair) != null) {
            JOptionPane.showMessageDialog(this, "Repair " + selectedRepair.getRepairOrderId() + " already has a claim.");
            return false;
        }
        double laborCost = readAmount(txtLaborCost.getText(), "Labor Cost");
        if (laborCost == -1) {
            return false;
        }
        double partsCost = readAmount(txtPartsCost.getText(), "Parts Cost");
        if (partsCost == -1) {
            return false;
        }
        if (laborCost + partsCost == 0) {
            JOptionPane.showMessageDialog(this, "The claim total must be more than $0.");
            return false;
        }
        return true;
    }

    /**
     * Empties the claim fields after a claim is filed.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void clearForm() {
        selectedRepair = null;
        lblRepairOrderValue.setText("-");
        txtLaborCost.setText("");
        txtPartsCost.setText("");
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
        lblRepairs = new javax.swing.JLabel();
        scrollRepairs = new javax.swing.JScrollPane();
        tblRepairs = new javax.swing.JTable();
        btnUseSelectedRepair = new javax.swing.JButton();
        lblRepairOrder = new javax.swing.JLabel();
        lblRepairOrderValue = new javax.swing.JLabel();
        lblLaborCost = new javax.swing.JLabel();
        txtLaborCost = new javax.swing.JTextField();
        lblLaborHint = new javax.swing.JLabel();
        lblPartsCost = new javax.swing.JLabel();
        txtPartsCost = new javax.swing.JTextField();
        lblPartsHint = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnFileClaim = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("File Warranty Claim");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        lblRepairs.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRepairs.setText("Completed repairs that do not have a claim yet:");
        add(lblRepairs, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 400, -1));

        tblRepairs.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Repair Order", "Recall", "VIN", "Customer", "Labor Hours", "Completed On"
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
        scrollRepairs.setViewportView(tblRepairs);

        add(scrollRepairs, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 130, 820, 170));

        btnUseSelectedRepair.setText("Use Selected Repair");
        btnUseSelectedRepair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUseSelectedRepairActionPerformed(evt);
            }
        });
        add(btnUseSelectedRepair, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 315, 180, -1));

        lblRepairOrder.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblRepairOrder.setText("Repair Order:");
        add(lblRepairOrder, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 370, 140, -1));

        lblRepairOrderValue.setText("-");
        add(lblRepairOrderValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 370, 400, -1));

        lblLaborCost.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblLaborCost.setText("Labor Cost ($):");
        add(lblLaborCost, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 410, 140, -1));

        add(txtLaborCost, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 410, 150, -1));

        lblLaborHint.setText("Labor is paid at $120 per hour.");
        add(lblLaborHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 410, 300, -1));

        lblPartsCost.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblPartsCost.setText("Parts Cost ($):");
        add(lblPartsCost, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 450, 140, -1));

        add(txtPartsCost, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 450, 150, -1));

        lblPartsHint.setText("Parts cost per car comes from the delivered parts order.");
        add(lblPartsHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 450, 400, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 510, 100, -1));

        btnFileClaim.setText("File Claim");
        btnFileClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFileClaimActionPerformed(evt);
            }
        });
        add(btnFileClaim, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 510, 150, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Picks the repair in the selected row and suggests the amounts:
     * labor hours times the labor rate, and the parts cost for one car.
     * The advisor can change both before filing.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnUseSelectedRepairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUseSelectedRepairActionPerformed
        int selectedRow = tblRepairs.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a repair first.");
            return;
        }

        selectedRepair = (RepairOrderRequest) tblRepairs.getValueAt(selectedRow, 0);
        lblRepairOrderValue.setText(selectedRepair.getRepairOrderId() + " - " + selectedRepair.getMessage());
        txtLaborCost.setText(String.format("%.2f", selectedRepair.getLaborHours() * LABOR_RATE));

        double partsCost = findPartsCostPerCar(selectedRepair.getRecallNotice());
        if (partsCost >= 0) {
            txtPartsCost.setText(String.format("%.2f", partsCost));
        }
        else {
            txtPartsCost.setText("");
        }
    }//GEN-LAST:event_btnUseSelectedRepairActionPerformed

    /**
     * Checks the form, creates the warranty claim and sends it to this
     * enterprise's Warranty & Claims. The advisor keeps the same request in
     * their own queue, so they can follow its status.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnFileClaimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFileClaimActionPerformed
        if (!validateForm()) {
            return;
        }

        Organization warrantyClaims = system.findOrganization(enterprise, Organization.Type.WarrantyClaims);
        if (warrantyClaims == null) {
            JOptionPane.showMessageDialog(this, "Warranty & Claims was not found. Please ask the Enterprise Admin to create it.");
            return;
        }

        WarrantyClaimRequest claim = new WarrantyClaimRequest();
        claim.setClaimId(system.nextId("WC"));
        claim.setRepairOrder(selectedRepair);
        claim.setLaborCost(Double.parseDouble(txtLaborCost.getText().trim()));
        claim.setPartsCost(Double.parseDouble(txtPartsCost.getText().trim()));
        claim.setMessage("Claim for repair " + selectedRepair.getRepairOrderId());

        // Send it: the same request goes in both queues
        claim.setSender(account);
        account.getWorkQueue().getWorkRequestList().add(claim);
        warrantyClaims.getWorkQueue().getWorkRequestList().add(claim);

        JOptionPane.showMessageDialog(this, "Claim " + claim.getClaimId() + " for $" + String.format("%.2f", claim.getTotal())
                + " was sent to Warranty & Claims.");
        clearForm();
        populateTable();
    }//GEN-LAST:event_btnFileClaimActionPerformed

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
    private javax.swing.JButton btnFileClaim;
    private javax.swing.JButton btnUseSelectedRepair;
    private javax.swing.JLabel lblLaborCost;
    private javax.swing.JLabel lblLaborHint;
    private javax.swing.JLabel lblPartsCost;
    private javax.swing.JLabel lblPartsHint;
    private javax.swing.JLabel lblRepairOrder;
    private javax.swing.JLabel lblRepairOrderValue;
    private javax.swing.JLabel lblRepairs;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrollRepairs;
    private javax.swing.JTable tblRepairs;
    private javax.swing.JTextField txtLaborCost;
    private javax.swing.JTextField txtPartsCost;
    // End of variables declaration//GEN-END:variables
}
