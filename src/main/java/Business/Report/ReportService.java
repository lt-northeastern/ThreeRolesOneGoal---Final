/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.Report;

import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.ReimbursementRequest;
import Business.WorkQueue.WorkQueue;
import Business.WorkQueue.WorkRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds the numbers for the Recall Reports screen.
 * Each method loops through work queues and counts or totals requests.
 *
 * Luke Tomlinson (NUID 003989857)
 */
public class ReportService {

    /**
     * Counts the requests in a work queue by their status.
     * Example: Ordered = 2, In Production = 1, Delivered = 3.
     *
     * @param workQueue the work queue to count
     * @return each status with how many requests have it
     *
     * Luke Tomlinson (NUID 003989857)
     */
    public Map<String, Integer> countByStatus(WorkQueue workQueue) {
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();

        for (WorkRequest request : workQueue.getWorkRequestList()) {
            String status = request.getStatus();
            if (counts.containsKey(status)) {
                counts.put(status, counts.get(status) + 1);
            } else {
                counts.put(status, 1);
            }
        }
        return counts;
    }

    /**
     * Works out how much of a recall is done:
     * vehicles repaired divided by the number of affected VINs.
     *
     * @param recall the recall notice
     * @return a number from 0 to 1, or 0 when the recall has no VINs
     *
     * Luke Tomlinson (NUID 003989857)
     */
    public double recallCompletion(RecallNoticeRequest recall) {
        if (recall.getAffectedVins() == null || recall.getAffectedVins().isEmpty()) {
            return 0;
        }
        return (double) recall.getVehiclesRepaired() / recall.getAffectedVins().size();
    }

    /**
     * Counts the open requests (no resolve date yet) in every organization
     * of a network. The key is "Enterprise - Organization".
     *
     * @param network the network to report on
     * @return each organization with its number of open requests
     *
     * Luke Tomlinson (NUID 003989857)
     */
    public Map<String, Integer> openRequestsByOrganization(Network network) {
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();

        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                int open = 0;
                for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
                    if (request.getResolveDate() == null) {
                        open++;
                    }
                }
                counts.put(enterprise.getName() + " - " + organization.getName(), open);
            }
        }
        return counts;
    }

    /**
     * Counts the open requests that nobody has assigned to themselves yet,
     * in every organization of a network. The key is "Enterprise - Organization".
     *
     * @param network the network to report on
     * @return each organization with its number of open, unassigned requests
     *
     * Luke Tomlinson (NUID 003989857)
     */
    public Map<String, Integer> unassignedRequestsByOrganization(Network network) {
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();

        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                int unassigned = 0;
                for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
                    if (request.getResolveDate() == null && request.getReceiver() == null) {
                        unassigned++;
                    }
                }
                counts.put(enterprise.getName() + " - " + organization.getName(), unassigned);
            }
        }
        return counts;
    }

    /**
     * Adds up the amount of every Paid reimbursement sent by the people
     * in this enterprise's organizations (for a dealer, the money it was paid back).
     *
     * @param enterprise the enterprise to total
     * @return the total paid amount in dollars
     *
     * Luke Tomlinson (NUID 003989857)
     */
    public double reimbursementTotal(Enterprise enterprise) {
        double total = 0;
        ArrayList<ReimbursementRequest> counted = new ArrayList<ReimbursementRequest>();

        for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
            for (UserAccount userAccount : organization.getUserAccountDirectory().getUserAccountList()) {
                for (WorkRequest request : userAccount.getWorkQueue().getWorkRequestList()) {
                    if (request instanceof ReimbursementRequest) {
                        ReimbursementRequest reimbursement = (ReimbursementRequest) request;
                        if (reimbursement.getStatus().equals(ReimbursementRequest.Status.Paid.getValue())
                                && !counted.contains(reimbursement)) {
                            total = total + reimbursement.getAmount();
                            counted.add(reimbursement);
                        }
                    }
                }
            }
        }
        return total;
    }
}