package Business.WorkQueue;

import java.util.Date;

/**
 * Request 7 (cross-organization): a Service Advisor at Liberty Auto Group
 * files a warranty claim with Warranty & Claims for a completed repair.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class WarrantyClaimRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Submitted("Submitted"),
        UnderReview("Under Review"),
        Approved("Approved"),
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

    private String claimId;
    private RepairOrderRequest repairOrder;
    private double laborCost;
    private double partsCost;

    /**
     * Creates a new request with the first status, "Submitted".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public WarrantyClaimRequest() {
        super();
        setStatus(Status.Submitted);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Approved or Rejected) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Approved || status == Status.Rejected) {
            setResolveDate(new Date());
        }
    }

    /**
     * Returns the total amount claimed (labor cost plus parts cost).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public double getTotal() {
        return laborCost + partsCost;
    }

    /** Returns the claim ID, for example "WC-1007". Written by: Christopher Ogden (NUID 003959375) */
    public String getClaimId() {
        return claimId;
    }

    /** Sets the claim ID, for example "WC-1007". Written by: Christopher Ogden (NUID 003959375) */
    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    /** Returns the completed repair this claim is for. Written by: Christopher Ogden (NUID 003959375) */
    public RepairOrderRequest getRepairOrder() {
        return repairOrder;
    }

    /** Sets the completed repair this claim is for. Written by: Christopher Ogden (NUID 003959375) */
    public void setRepairOrder(RepairOrderRequest repairOrder) {
        this.repairOrder = repairOrder;
    }

    /** Returns the labor cost of the repair. Written by: Christopher Ogden (NUID 003959375) */
    public double getLaborCost() {
        return laborCost;
    }

    /** Sets the labor cost of the repair. Written by: Christopher Ogden (NUID 003959375) */
    public void setLaborCost(double laborCost) {
        this.laborCost = laborCost;
    }

    /** Returns the parts cost of the repair. Written by: Christopher Ogden (NUID 003959375) */
    public double getPartsCost() {
        return partsCost;
    }

    /** Sets the parts cost of the repair. Written by: Christopher Ogden (NUID 003959375) */
    public void setPartsCost(double partsCost) {
        this.partsCost = partsCost;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return claimId;
    }
}
