package Business.WorkQueue;

import java.util.ArrayList;
import java.util.Date;

/**
 * Request 8 (cross-enterprise): the Claims Processor at Liberty Auto Group
 * bundles approved warranty claims and asks Sharin Motors' Recall
 * Operations to pay them back.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ReimbursementRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Submitted("Submitted"),
        UnderReview("Under Review"),
        Approved("Approved"),
        Paid("Paid"),
        Rejected("Rejected");

        private String value;

        private Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "Under Review", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    private String invoiceNumber;
    private String recallCampaignId;
    private ArrayList<WarrantyClaimRequest> claims;
    private double amount;
    private Date paidDate;

    /**
     * Creates a new request with the first status, "Submitted".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ReimbursementRequest() {
        super();
        claims = new ArrayList<WarrantyClaimRequest>();
        amount = 0;
        setStatus(Status.Submitted);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Paid or Rejected) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Paid || status == Status.Rejected) {
            setResolveDate(new Date());
        }
        if (status == Status.Paid) {
            paidDate = new Date();
        }
    }

    /**
     * Adds an approved warranty claim and adds its total to the amount.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void addClaim(WarrantyClaimRequest claim) {
        if (claim != null) {
            claims.add(claim);
            amount = amount + claim.getTotal();
        }
    }

    /** Returns the invoice number, for example "INV-1008". Written by: Christopher Ogden (NUID 003959375) */
    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    /** Sets the invoice number, for example "INV-1008". Written by: Christopher Ogden (NUID 003959375) */
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    /** Returns the recall campaign the claims belong to. Written by: Christopher Ogden (NUID 003959375) */
    public String getRecallCampaignId() {
        return recallCampaignId;
    }

    /** Sets the recall campaign the claims belong to. Written by: Christopher Ogden (NUID 003959375) */
    public void setRecallCampaignId(String recallCampaignId) {
        this.recallCampaignId = recallCampaignId;
    }

    /** Returns the list of warranty claims being paid back. Written by: Christopher Ogden (NUID 003959375) */
    public ArrayList<WarrantyClaimRequest> getClaims() {
        return claims;
    }

    /** Sets the list of warranty claims being paid back. Written by: Christopher Ogden (NUID 003959375) */
    public void setClaims(ArrayList<WarrantyClaimRequest> claims) {
        this.claims = claims;
    }

    /** Returns the total amount requested. Written by: Christopher Ogden (NUID 003959375) */
    public double getAmount() {
        return amount;
    }

    /** Sets the total amount requested. Written by: Christopher Ogden (NUID 003959375) */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /** Returns the date the reimbursement was paid. Written by: Christopher Ogden (NUID 003959375) */
    public Date getPaidDate() {
        return paidDate;
    }

    /** Sets the date the reimbursement was paid. Written by: Christopher Ogden (NUID 003959375) */
    public void setPaidDate(Date paidDate) {
        this.paidDate = paidDate;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return invoiceNumber;
    }
}
