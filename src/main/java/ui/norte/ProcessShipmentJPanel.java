/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.norte;

import Business.EcoSystem;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.ShipmentRequest;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Process Shipment screen for the Norte Shipping Coordinator. Moves one
 * shipment through Ready, Picked Up, In Transit and Delivered.
 *
 * @author luke
 */
public class ProcessShipmentJPanel extends javax.swing.JPanel {

    private JPanel userProcessContainer;
    private UserAccount account;
    private EcoSystem system;
    private ShipmentRequest shipment;

    /**
     * Creates the Process Shipment screen for one shipment.
     *
     * @param userProcessContainer the card layout panel that holds the screens
     * @param account the logged-in Shipping Coordinator
     * @param system the whole ecosystem, used to find Liberty's Service
     * Department
     * @param shipment the shipment being processed
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    public ProcessShipmentJPanel(JPanel userProcessContainer, UserAccount account,
            EcoSystem system, ShipmentRequest shipment) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.system = system;
        this.shipment = shipment;
        displayShipment();
    }

    /**
     * Fills the labels and text boxes with this shipment's details, then turns
     * the buttons on or off for its current status.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void displayShipment() {
        lblShipmentValue.setText(shipment.getShipmentId());

        if (shipment.getPartsOrder() != null) {
            lblPartsOrderValue.setText(shipment.getPartsOrder().getOrderId());
        } else {
            lblPartsOrderValue.setText("-");
        }

        lblBatchValue.setText(shipment.getBatchNumber());
        lblDestinationValue.setText(shipment.getDestinationDealer());
        lblStatusValue.setText(shipment.getStatus());

        if (shipment.getReceiver() != null) {
            lblAssignedToValue.setText(shipment.getReceiver().getUsername());
        } else {
            lblAssignedToValue.setText("Unassigned");
        }

        if (shipment.getCarrier() != null) {
            txtCarrier.setText(shipment.getCarrier());
        } else {
            txtCarrier.setText("");
        }

        if (shipment.getTrackingNumber() != null) {
            txtTrackingNumber.setText(shipment.getTrackingNumber());
        } else {
            txtTrackingNumber.setText("");
        }

        updateButtons();
    }

    /**
     * Checks if this shipment is assigned to the logged-in user.
     *
     * @return true if the receiver is this user
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private boolean isAssignedToMe() {
        if (shipment.getReceiver() == null) {
            return false;
        }
        return shipment.getReceiver().getUsername().equals(account.getUsername());
    }

    /**
     * Turns on only the button for the next step and shows a hint telling the
     * user what to do next.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void updateButtons() {
        btnAssign.setEnabled(false);
        btnPickedUp.setEnabled(false);
        btnInTransit.setEnabled(false);
        btnDelivered.setEnabled(false);
        txtCarrier.setEditable(false);
        txtTrackingNumber.setEditable(false);

        String status = shipment.getStatus();

        if (!status.equals(ShipmentRequest.Status.Delivered.getValue())
                && shipment.getReceiver() != null && !isAssignedToMe()) {
            lblNextStep.setText("This shipment is assigned to another coordinator.");
            return;
        }

        if (status.equals(ShipmentRequest.Status.Ready.getValue())) {
            if (shipment.getReceiver() == null) {
                btnAssign.setEnabled(true);
                lblNextStep.setText("Next: click Assign To Me.");
            } else {
                btnPickedUp.setEnabled(true);
                txtCarrier.setEditable(true);
                txtTrackingNumber.setEditable(true);
                lblNextStep.setText("Next: enter the carrier and tracking number, then click Picked Up.");
            }
        } else if (status.equals(ShipmentRequest.Status.PickedUp.getValue())) {
            btnInTransit.setEnabled(true);
            lblNextStep.setText("Next: click In Transit when the truck leaves.");
        } else if (status.equals(ShipmentRequest.Status.InTransit.getValue())) {
            btnDelivered.setEnabled(true);
            lblNextStep.setText("Next: click Delivered when the dealer receives it.");
        } else if (status.equals(ShipmentRequest.Status.Delivered.getValue())) {
            lblNextStep.setText("Delivered. The dealer has been notified and can now install the parts.");
        } else {
            lblNextStep.setText("");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblShipment = new javax.swing.JLabel();
        lblPartsOrder = new javax.swing.JLabel();
        lblBatch = new javax.swing.JLabel();
        lblDestination = new javax.swing.JLabel();
        lblTrackingNumber = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblAssignedTo = new javax.swing.JLabel();
        lblCarrier = new javax.swing.JLabel();
        txtCarrier = new javax.swing.JTextField();
        txtTrackingNumber = new javax.swing.JTextField();
        btnBack = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        btnAssign = new javax.swing.JButton();
        lblSetShipmetnStatus = new javax.swing.JLabel();
        btnDelivered = new javax.swing.JButton();
        btnPickedUp = new javax.swing.JButton();
        btnInTransit = new javax.swing.JButton();
        lblAssignedToValue = new javax.swing.JLabel();
        lblShipmentValue = new javax.swing.JLabel();
        lblPartsOrderValue = new javax.swing.JLabel();
        lblBatchValue = new javax.swing.JLabel();
        lblDestinationValue = new javax.swing.JLabel();
        lblStatusValue = new javax.swing.JLabel();
        lblNextStep = new javax.swing.JLabel();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblShipment.setText("Shipment:");
        add(lblShipment, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 141, -1, -1));

        lblPartsOrder.setText("Parts Order:");
        add(lblPartsOrder, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 182, -1, -1));

        lblBatch.setText("Batch:");
        add(lblBatch, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 223, -1, -1));

        lblDestination.setText("Destination:");
        add(lblDestination, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 264, -1, -1));

        lblTrackingNumber.setText("Tracking Number:");
        add(lblTrackingNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 261, -1, -1));

        lblStatus.setText("Status:");
        add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 138, -1, -1));

        lblAssignedTo.setText("Assigned To:");
        add(lblAssignedTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 179, -1, -1));

        lblCarrier.setText("Carrier:");
        add(lblCarrier, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 220, -1, -1));
        add(txtCarrier, new org.netbeans.lib.awtextra.AbsoluteConstraints(556, 217, 150, -1));
        add(txtTrackingNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(556, 258, 150, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(17, 13, -1, -1));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblTitle.setText("Process Shipment");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(306, 27, 187, -1));

        btnAssign.setText("Assign To Me");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });
        add(btnAssign, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 350, -1, -1));

        lblSetShipmetnStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblSetShipmetnStatus.setText("Set Shipment Status:");
        add(lblSetShipmetnStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 360, 160, -1));

        btnDelivered.setText("Delivered");
        btnDelivered.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveredActionPerformed(evt);
            }
        });
        add(btnDelivered, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 450, 90, -1));

        btnPickedUp.setText("Picked Up");
        btnPickedUp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPickedUpActionPerformed(evt);
            }
        });
        add(btnPickedUp, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 390, -1, -1));

        btnInTransit.setText("In Transit");
        btnInTransit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInTransitActionPerformed(evt);
            }
        });
        add(btnInTransit, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 420, 90, -1));

        lblAssignedToValue.setText("-");
        add(lblAssignedToValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 180, 140, -1));

        lblShipmentValue.setText("-");
        add(lblShipmentValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 140, 140, -1));

        lblPartsOrderValue.setText("-");
        add(lblPartsOrderValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 180, 140, -1));

        lblBatchValue.setText("-");
        add(lblBatchValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 220, 140, -1));

        lblDestinationValue.setText("-");
        add(lblDestinationValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 270, 140, -1));

        lblStatusValue.setText("-");
        add(lblStatusValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 140, 140, -1));

        lblNextStep.setText("-");
        add(lblNextStep, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 70, 530, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Saves the carrier and tracking number and marks the shipment Picked Up.
     * The parts order automatically changes to Shipped.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnPickedUpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPickedUpActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this shipment to yourself first.");
            return;
        }
        if (!shipment.getStatus().equals(ShipmentRequest.Status.Ready.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a shipment that is Ready can be picked up.");
            return;
        }

        String carrier = txtCarrier.getText().trim();
        String trackingNumber = txtTrackingNumber.getText().trim();

        if (carrier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the carrier.");
            return;
        }
        if (trackingNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the tracking number.");
            return;
        }

        shipment.setCarrier(carrier);
        shipment.setTrackingNumber(trackingNumber);
        shipment.setStatus(ShipmentRequest.Status.PickedUp);
        displayShipment();
        JOptionPane.showMessageDialog(this, shipment.getShipmentId() + " picked up. The parts order is now Shipped.");
    }//GEN-LAST:event_btnPickedUpActionPerformed

    /**
     * Goes back to the Shipping Coordinator work area and refreshes its table.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        ShippingCoordinatorWorkAreaJPanel workArea = (ShippingCoordinatorWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed

        /**
     * Marks a Picked Up shipment as In Transit.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnInTransitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInTransitActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this shipment to yourself first.");
            return;
        }
        if (!shipment.getStatus().equals(ShipmentRequest.Status.PickedUp.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a shipment that is Picked Up can go In Transit.");
            return;
        }

        shipment.setStatus(ShipmentRequest.Status.InTransit);
        displayShipment();
        JOptionPane.showMessageDialog(this, shipment.getShipmentId() + " is now In Transit.");
    }//GEN-LAST:event_btnInTransitActionPerformed

    /**
     * Marks an In Transit shipment as Delivered after a confirm. The parts order
     * changes to Delivered, and the shipment is sent to Liberty's Service Department.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnDeliveredActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveredActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this shipment to yourself first.");
            return;
        }
        if (!shipment.getStatus().equals(ShipmentRequest.Status.InTransit.getValue())) {
            JOptionPane.showMessageDialog(this, "Only a shipment that is In Transit can be delivered.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Mark " + shipment.getShipmentId() + " as Delivered? This can't be undone.",
                "Deliver Shipment", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        shipment.setStatus(ShipmentRequest.Status.Delivered);

        Organization serviceDepartment = system.findOrganization(Organization.Type.ServiceDepartment);
        if (serviceDepartment != null
                && !serviceDepartment.getWorkQueue().getWorkRequestList().contains(shipment)) {
            serviceDepartment.getWorkQueue().getWorkRequestList().add(shipment);
        }

        displayShipment();
        JOptionPane.showMessageDialog(this, shipment.getShipmentId() + " delivered. Liberty's Service Department has been notified.");
    }//GEN-LAST:event_btnDeliveredActionPerformed

    /**
     * Assigns this shipment to the logged-in Shipping Coordinator.
     *
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        if (shipment.getReceiver() != null) {
            JOptionPane.showMessageDialog(this, shipment.getShipmentId() + " is already assigned to "
                    + shipment.getReceiver().getUsername() + ".");
            return;
        }

        shipment.setReceiver(account);
        displayShipment();
        JOptionPane.showMessageDialog(this, shipment.getShipmentId() + " is now assigned to you.");
    }//GEN-LAST:event_btnAssignActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnDelivered;
    private javax.swing.JButton btnInTransit;
    private javax.swing.JButton btnPickedUp;
    private javax.swing.JLabel lblAssignedTo;
    private javax.swing.JLabel lblAssignedToValue;
    private javax.swing.JLabel lblBatch;
    private javax.swing.JLabel lblBatchValue;
    private javax.swing.JLabel lblCarrier;
    private javax.swing.JLabel lblDestination;
    private javax.swing.JLabel lblDestinationValue;
    private javax.swing.JLabel lblNextStep;
    private javax.swing.JLabel lblPartsOrder;
    private javax.swing.JLabel lblPartsOrderValue;
    private javax.swing.JLabel lblSetShipmetnStatus;
    private javax.swing.JLabel lblShipment;
    private javax.swing.JLabel lblShipmentValue;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTrackingNumber;
    private javax.swing.JTextField txtCarrier;
    private javax.swing.JTextField txtTrackingNumber;
    // End of variables declaration//GEN-END:variables
}
