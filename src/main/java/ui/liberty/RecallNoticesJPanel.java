package ui.liberty;

import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.RepairOrderRequest;
import Business.WorkQueue.ShipmentRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.awt.Component;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Screen where the Service Advisor receives recall notices from Sharin Motors.
 * The advisor assigns a recall to themselves and acknowledges it, and can
 * see its affected VINs, the repair instructions, the deadline, how many
 * cars are repaired, and whether Norte Parts has delivered the parts.
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class RecallNoticesJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    Organization organization;

    /**
     * Creates the screen and saves the screen container, the logged-in
     * account and their organization (the Service Department).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public RecallNoticesJPanel(JPanel userProcessContainer, UserAccount account, Organization organization) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;

        populateTable();
    }

    /**
     * Fills the table with the recall notices in the Service Department queue.
     * Column 0 holds the recall itself (it shows its ID).
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblRecalls.getModel();
        model.setRowCount(0);

        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RecallNoticeRequest) {
                RecallNoticeRequest recall = (RecallNoticeRequest) request;
                Object[] row = new Object[7];
                row[0] = recall;
                if (recall.getDefectReport() == null) {
                    row[1] = "-";
                }
                else {
                    row[1] = recall.getDefectReport().getPartName();
                }
                row[2] = recall.getStatus();
                row[3] = recall.getVehiclesRepaired() + " of " + recall.getAffectedVins().size();
                row[4] = formatDate(recall.getRepairDeadline());
                if (findDeliveredShipment(recall) == null) {
                    row[5] = "No";
                }
                else {
                    row[5] = "Yes";
                }
                if (recall.getReceiver() == null) {
                    row[6] = "Not assigned";
                }
                else {
                    row[6] = recall.getReceiver().getUsername();
                }
                model.addRow(row);
            }
        }
    }

    /**
     * Returns the recall in the selected table row, or null (with a
     * message) when no row is selected.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private RecallNoticeRequest getSelectedRecall() {
        int selectedRow = tblRecalls.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a recall first.");
            return null;
        }
        return (RecallNoticeRequest) tblRecalls.getValueAt(selectedRow, 0);
    }

    /**
     * Looks in the Service Department queue for a delivered parts shipment
     * that belongs to this recall. Norte Parts' Logistics puts it there when
     * the parts arrive. Returns null if the parts have not arrived yet.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private ShipmentRequest findDeliveredShipment(RecallNoticeRequest recall) {
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof ShipmentRequest) {
                ShipmentRequest shipment = (ShipmentRequest) request;
                boolean delivered = ShipmentRequest.Status.Delivered.getValue().equals(shipment.getStatus());
                if (delivered && shipment.getPartsOrder() != null && shipment.getPartsOrder().getRecallNotice() == recall) {
                    return shipment;
                }
            }
        }
        return null;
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
     * Writes all the details of one recall into the details box.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void showDetails(RecallNoticeRequest recall) {
        String text = "Recall " + recall.getRecallCampaignId() + " (" + recall.getStatus() + ")\n";
        text = text + recall.getMessage() + "\n";
        if (recall.getDefectReport() != null) {
            text = text + "Defect: " + recall.getDefectReport().getDefectDescription()
                    + " (" + recall.getDefectReport().getSeverity() + ")\n";
        }
        text = text + "Repair to do: " + recall.getRemedyInstructions() + "\n";
        text = text + "Repair deadline: " + formatDate(recall.getRepairDeadline()) + "\n";
        text = text + "Cars repaired: " + recall.getVehiclesRepaired() + " of " + recall.getAffectedVins().size() + "\n";

        ShipmentRequest shipment = findDeliveredShipment(recall);
        if (shipment == null) {
            text = text + "Parts: not delivered yet\n";
        }
        else {
            text = text + "Parts: delivered on " + formatDate(shipment.getDeliveredDate())
                    + " (shipment " + shipment.getShipmentId() + ", batch " + shipment.getBatchNumber() + ")\n";
        }

        text = text + "\nAffected cars:\n";
        for (String vin : recall.getAffectedVins()) {
            RepairOrderRequest repair = findRepairOrder(recall, vin);
            if (repair == null) {
                text = text + "  " + vin + "   no repair order yet\n";
            }
            else {
                text = text + "  " + vin + "   " + repair.getRepairOrderId() + " " + repair.getStatus() + "\n";
            }
        }

        txtDetails.setText(text);
        txtDetails.setCaretPosition(0);
    }

    /**
     * Shows a date as "Dec 6, 2026", or "-" when there is no date.
     * Written by: Hemanth Bezawada (NUID 002059527)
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
        scrollRecalls = new javax.swing.JScrollPane();
        tblRecalls = new javax.swing.JTable();
        btnAssignToMe = new javax.swing.JButton();
        btnAcknowledge = new javax.swing.JButton();
        btnViewDetails = new javax.swing.JButton();
        lblDetails = new javax.swing.JLabel();
        scrollDetails = new javax.swing.JScrollPane();
        txtDetails = new javax.swing.JTextArea();
        btnBack = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTitle.setText("Recall Notices");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));

        tblRecalls.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Recall ID", "Defective Part", "Status", "Cars Repaired", "Repair Deadline", "Parts Arrived", "Assigned To"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollRecalls.setViewportView(tblRecalls);

        add(scrollRecalls, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 100, 820, 160));

        btnAssignToMe.setText("Assign to Me");
        btnAssignToMe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignToMeActionPerformed(evt);
            }
        });
        add(btnAssignToMe, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 280, 140, -1));

        btnAcknowledge.setText("Acknowledge");
        btnAcknowledge.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAcknowledgeActionPerformed(evt);
            }
        });
        add(btnAcknowledge, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 280, 140, -1));

        btnViewDetails.setText("View Details");
        btnViewDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewDetailsActionPerformed(evt);
            }
        });
        add(btnViewDetails, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 280, 140, -1));

        lblDetails.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblDetails.setText("Recall details:");
        add(lblDetails, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 330, 300, -1));

        txtDetails.setEditable(false);
        txtDetails.setColumns(20);
        txtDetails.setLineWrap(true);
        txtDetails.setRows(8);
        txtDetails.setWrapStyleWord(true);
        scrollDetails.setViewportView(txtDetails);

        add(scrollDetails, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 360, 820, 200));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 580, 100, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Makes the logged-in advisor the person working on the selected recall.
     * A recall that someone already has cannot be taken.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnAssignToMeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignToMeActionPerformed
        RecallNoticeRequest recall = getSelectedRecall();
        if (recall == null) {
            return;
        }
        if (recall.getReceiver() != null) {
            JOptionPane.showMessageDialog(this, "This recall is already assigned to " + recall.getReceiver().getUsername() + ".");
            return;
        }

        recall.setReceiver(account);
        populateTable();
    }//GEN-LAST:event_btnAssignToMeActionPerformed

    /**
     * Moves the selected recall from Issued to Acknowledged, which tells
     * Sharin Motors the dealer has it. Only works for a recall assigned to
     * the logged-in advisor.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnAcknowledgeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcknowledgeActionPerformed
        RecallNoticeRequest recall = getSelectedRecall();
        if (recall == null) {
            return;
        }
        if (recall.getReceiver() != account) {
            JOptionPane.showMessageDialog(this, "Please assign this recall to yourself first.");
            return;
        }
        if (!RecallNoticeRequest.Status.Issued.getValue().equals(recall.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only an Issued recall can be acknowledged. This one is " + recall.getStatus() + ".");
            return;
        }

        recall.setStatus(RecallNoticeRequest.Status.Acknowledged);
        populateTable();
        showDetails(recall);
        JOptionPane.showMessageDialog(this, "Recall " + recall.getRecallCampaignId() + " is acknowledged. You can now create repair orders for it.");
    }//GEN-LAST:event_btnAcknowledgeActionPerformed

    /**
     * Shows the details of the selected recall in the box below the table.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private void btnViewDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewDetailsActionPerformed
        RecallNoticeRequest recall = getSelectedRecall();
        if (recall == null) {
            return;
        }
        showDetails(recall);
    }//GEN-LAST:event_btnViewDetailsActionPerformed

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
    private javax.swing.JButton btnAcknowledge;
    private javax.swing.JButton btnAssignToMe;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnViewDetails;
    private javax.swing.JLabel lblDetails;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrollDetails;
    private javax.swing.JScrollPane scrollRecalls;
    private javax.swing.JTable tblRecalls;
    private javax.swing.JTextArea txtDetails;
    // End of variables declaration//GEN-END:variables
}
