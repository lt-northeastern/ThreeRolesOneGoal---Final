/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.norte;

import Business.UserAccount.UserAccount;
import Business.WorkQueue.PartsOrderRequest;
import java.awt.CardLayout;
import java.awt.Component;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Screen where the Production Planner works on one parts order: assigns it to
 * themselves, accepts it, starts production or rejects it.
 *
 * @author Luke Tomlinson (NUID 003989857)
 */
public class ProcessPartsOrderJPanel extends javax.swing.JPanel {

    JPanel userProcessContainer;
    UserAccount account;
    PartsOrderRequest order;

    /**
     * Creates the screen for one parts order and saves the screen container,
     * the logged-in account and the order, then shows the order's details.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    public ProcessPartsOrderJPanel(JPanel userProcessContainer, UserAccount account, PartsOrderRequest order) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.order = order;

        displayOrder();
    }

    /**
     * Fills the labels with the parts order's details, then turns on only the
     * buttons that make sense for its current status. Written by: Luke
     * Tomlinson (NUID 003989857)
     */
    private void displayOrder() {
        lblOrderIDValue.setText(order.getOrderId());
        lblPartsValue.setText(order.getPartNumber());
        lblQuantityValue.setText(String.valueOf(order.getQuantity()));
        lblUnitPriceValue.setText(String.format("$%.2f", order.getUnitPrice()));
        lblShipToDealerValue.setText(order.getShipToDealer());

        if (order.getNeededBy() == null) {
            lblNeedByValue.setText("-");
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
            lblNeedByValue.setText(dateFormat.format(order.getNeededBy()));
        }

        lblStatusValue.setText(order.getStatus());
        if (order.getReceiver() == null) {
            lblAssignedToValue.setText("Unassigned");
        } else {
            lblAssignedToValue.setText(order.getReceiver().getUsername());
        }

        updateButtons();
    }

    /**
     * Returns true when the order is assigned to the person who is logged in.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private boolean isAssignedToMe() {
        if (order.getReceiver() == null) {
            return false;
        }
        return order.getReceiver().getUsername().equals(account.getUsername());
    }

    /**
     * Turns on only the buttons that fit the order's status and who it is
     * assigned to, and shows a hint telling the planner what to do next.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void updateButtons() {
        btnAssign.setEnabled(false);
        btnAccept.setEnabled(false);
        btnStartProduction.setEnabled(false);
        btnReject.setEnabled(false);

        String status = order.getStatus();

        if (status.equals(PartsOrderRequest.Status.Ordered.getValue())) {
            if (order.getReceiver() == null) {
                btnAssign.setEnabled(true);
                lblNextStep.setText("Assign this order to yourself to work on it.");
            } else if (isAssignedToMe()) {
                btnAccept.setEnabled(true);
                btnReject.setEnabled(true);
                lblNextStep.setText("Accept the order, or reject it if Norte can't fill it.");
            } else {
                lblNextStep.setText("This order is assigned to another planner.");
            }
        } else if (status.equals(PartsOrderRequest.Status.Accepted.getValue())) {
            if (isAssignedToMe()) {
                btnStartProduction.setEnabled(true);
                btnReject.setEnabled(true);
                lblNextStep.setText("Start production when the line is ready.");
            } else {
                lblNextStep.setText("This order is assigned to another planner.");
            }
        } else if (status.equals(PartsOrderRequest.Status.InProduction.getValue())) {
            lblNextStep.setText("Go back and send a batch for inspection.");
        } else if (status.equals(PartsOrderRequest.Status.Shipped.getValue())) {
            lblNextStep.setText("The parts are on the way to the dealer.");
        } else if (status.equals(PartsOrderRequest.Status.Delivered.getValue())) {
            lblNextStep.setText("Order complete. The dealer has the parts.");
        } else if (status.equals(PartsOrderRequest.Status.Rejected.getValue())) {
            lblNextStep.setText("This order was rejected. No further steps.");
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblOrderID = new javax.swing.JLabel();
        lblPart = new javax.swing.JLabel();
        lblQuantity = new javax.swing.JLabel();
        lblUnitPrice = new javax.swing.JLabel();
        lblAssignedTo = new javax.swing.JLabel();
        lblShipToDealer = new javax.swing.JLabel();
        lblNeedBy = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnAssign = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        btnAccept = new javax.swing.JButton();
        btnStartProduction = new javax.swing.JButton();
        lblOrderIDValue = new javax.swing.JLabel();
        lblPartsValue = new javax.swing.JLabel();
        lblQuantityValue = new javax.swing.JLabel();
        lblUnitPriceValue = new javax.swing.JLabel();
        lblShipToDealerValue = new javax.swing.JLabel();
        lblNeedByValue = new javax.swing.JLabel();
        lblStatusValue = new javax.swing.JLabel();
        lblAssignedToValue = new javax.swing.JLabel();
        lblNextStep = new javax.swing.JLabel();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblOrderID.setText("Order ID:");
        add(lblOrderID, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 141, -1, -1));

        lblPart.setText("Part:");
        add(lblPart, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 182, -1, -1));

        lblQuantity.setText("Quantity:");
        add(lblQuantity, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 223, -1, -1));

        lblUnitPrice.setText("Unit Price:");
        add(lblUnitPrice, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 264, -1, -1));

        lblAssignedTo.setText("Assigned To:");
        add(lblAssignedTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 270, -1, -1));

        lblShipToDealer.setText("Ship to Dealer:");
        add(lblShipToDealer, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 138, -1, -1));

        lblNeedBy.setText("Needed By:");
        add(lblNeedBy, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 179, -1, -1));

        lblStatus.setText("Status:");
        add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(416, 220, -1, -1));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setText("Process Parts Order ");
        add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(306, 27, 187, -1));

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(17, 13, -1, -1));

        btnAssign.setText("Assign To Me");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });
        add(btnAssign, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 390, -1, -1));

        btnReject.setText("Reject");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        add(btnReject, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 390, -1, -1));

        btnAccept.setText("Accept");
        btnAccept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAcceptActionPerformed(evt);
            }
        });
        add(btnAccept, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 390, -1, -1));

        btnStartProduction.setText("Start Production");
        btnStartProduction.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartProductionActionPerformed(evt);
            }
        });
        add(btnStartProduction, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 390, -1, -1));

        lblOrderIDValue.setText("-");
        add(lblOrderIDValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 140, 140, -1));

        lblPartsValue.setText("-");
        add(lblPartsValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 180, 140, -1));

        lblQuantityValue.setText("-");
        add(lblQuantityValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 220, 140, -1));

        lblUnitPriceValue.setText("-");
        add(lblUnitPriceValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 270, 140, -1));

        lblShipToDealerValue.setText("-");
        add(lblShipToDealerValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 140, 140, -1));

        lblNeedByValue.setText("-");
        add(lblNeedByValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 180, 140, -1));

        lblStatusValue.setText("-");
        add(lblStatusValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 220, 140, -1));

        lblAssignedToValue.setText("-");
        add(lblAssignedToValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 270, 140, -1));

        lblNextStep.setText("-");
        add(lblNextStep, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 70, 530, -1));
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Assigns the parts order to the logged-in planner so they can work on it.
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        if (order.getReceiver() != null) {
            JOptionPane.showMessageDialog(this, order.getOrderId() + " is already assigned to " + order.getReceiver().getUsername() + ".");
            return;
        }

        order.setReceiver(account);
        displayOrder();
        JOptionPane.showMessageDialog(this, order.getOrderId() + " is now assigned to you.");
    }//GEN-LAST:event_btnAssignActionPerformed
    /**
     * Accepts the parts order (Ordered to Accepted). Only the assigned planner
     * can do this. Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnAcceptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcceptActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this order to yourself first.");
            return;
        }
        if (!order.getStatus().equals(PartsOrderRequest.Status.Ordered.getValue())) {
            JOptionPane.showMessageDialog(this, "Only an order that is Ordered can be accepted.");
            return;
        }

        order.setStatus(PartsOrderRequest.Status.Accepted);
        displayOrder();
        JOptionPane.showMessageDialog(this, order.getOrderId() + " accepted.");
    }//GEN-LAST:event_btnAcceptActionPerformed

    /**
     * Rejects the parts order after asking the planner to confirm. Only allowed
     * before production starts (Ordered or Accepted). Written by: Luke
     * Tomlinson (NUID 003989857)
     */
    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this order to yourself first.");
            return;
        }
        String status = order.getStatus();
        if (!status.equals(PartsOrderRequest.Status.Ordered.getValue())
                && !status.equals(PartsOrderRequest.Status.Accepted.getValue())) {
            JOptionPane.showMessageDialog(this, "An order can only be rejected before production starts.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Reject " + order.getOrderId() + "? This can't be undone.", "Reject Parts Order", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        order.setStatus(PartsOrderRequest.Status.Rejected);
        displayOrder();
        JOptionPane.showMessageDialog(this, order.getOrderId() + " rejected.");
    }//GEN-LAST:event_btnRejectActionPerformed

    /**
     * Starts production on an accepted parts order (Accepted to In Production).
     * Written by: Luke Tomlinson (NUID 003989857)
     */
    private void btnStartProductionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartProductionActionPerformed
        if (!isAssignedToMe()) {
            JOptionPane.showMessageDialog(this, "Assign this order to yourself first.");
            return;
        }
        if (!order.getStatus().equals(PartsOrderRequest.Status.Accepted.getValue())) {
            JOptionPane.showMessageDialog(this, "Accept the order before starting production.");
            return;
        }

        order.setStatus(PartsOrderRequest.Status.InProduction);
        displayOrder();
        JOptionPane.showMessageDialog(this, order.getOrderId() + " is now In Production.");    }//GEN-LAST:event_btnStartProductionActionPerformed
    /**
     * Goes back to the Production Planner work area and refreshes its table so
     * it shows this order's latest status. Written by: Luke Tomlinson (NUID
     * 003989857)
     */
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        Component[] componentArray = userProcessContainer.getComponents();
        Component component = componentArray[componentArray.length - 1];
        ProductionPlannerWorkAreaJPanel workArea = (ProductionPlannerWorkAreaJPanel) component;
        workArea.populateTable();
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAccept;
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnStartProduction;
    private javax.swing.JLabel lblAssignedTo;
    private javax.swing.JLabel lblAssignedToValue;
    private javax.swing.JLabel lblNeedBy;
    private javax.swing.JLabel lblNeedByValue;
    private javax.swing.JLabel lblNextStep;
    private javax.swing.JLabel lblOrderID;
    private javax.swing.JLabel lblOrderIDValue;
    private javax.swing.JLabel lblPart;
    private javax.swing.JLabel lblPartsValue;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblQuantityValue;
    private javax.swing.JLabel lblShipToDealer;
    private javax.swing.JLabel lblShipToDealerValue;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnitPrice;
    private javax.swing.JLabel lblUnitPriceValue;
    // End of variables declaration//GEN-END:variables
}
