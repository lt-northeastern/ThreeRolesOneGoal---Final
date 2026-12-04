package Business.WorkQueue;

import java.util.Date;

/**
 * Request 6 (within one organization): a Service Advisor at Liberty Auto Group
 * asks a Service Technician to repair one recalled car.
 * When it is Completed, the recall counts one more car as repaired.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class RepairOrderRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Scheduled("Scheduled"),
        InRepair("In Repair"),
        Completed("Completed");

        private String value;

        private Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "In Repair", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    private String repairOrderId;
    private RecallNoticeRequest recallNotice;
    private String vin;
    private String customerName;
    private double laborHours;
    private String technicianNotes;

    /**
     * Creates a new request with the first status, "Scheduled".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public RepairOrderRequest() {
        super();
        setStatus(Status.Scheduled);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Completed) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Completed) {
            setResolveDate(new Date());
        }
        // One more car repaired for this recall
        if (status == Status.Completed && recallNotice != null) {
            recallNotice.addRepairedVehicle();
        }
    }

    /** Returns the repair order ID, for example "RO-1006". Written by: Christopher Ogden (NUID 003959375) */
    public String getRepairOrderId() {
        return repairOrderId;
    }

    /** Sets the repair order ID, for example "RO-1006". Written by: Christopher Ogden (NUID 003959375) */
    public void setRepairOrderId(String repairOrderId) {
        this.repairOrderId = repairOrderId;
    }

    /** Returns the recall this repair is for. Written by: Christopher Ogden (NUID 003959375) */
    public RecallNoticeRequest getRecallNotice() {
        return recallNotice;
    }

    /** Sets the recall this repair is for. Written by: Christopher Ogden (NUID 003959375) */
    public void setRecallNotice(RecallNoticeRequest recallNotice) {
        this.recallNotice = recallNotice;
    }

    /** Returns the VIN of the car being repaired. Written by: Christopher Ogden (NUID 003959375) */
    public String getVin() {
        return vin;
    }

    /** Sets the VIN of the car being repaired. Written by: Christopher Ogden (NUID 003959375) */
    public void setVin(String vin) {
        this.vin = vin;
    }

    /** Returns the name of the car's owner. Written by: Christopher Ogden (NUID 003959375) */
    public String getCustomerName() {
        return customerName;
    }

    /** Sets the name of the car's owner. Written by: Christopher Ogden (NUID 003959375) */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /** Returns the hours the repair took. Written by: Christopher Ogden (NUID 003959375) */
    public double getLaborHours() {
        return laborHours;
    }

    /** Sets the hours the repair took. Written by: Christopher Ogden (NUID 003959375) */
    public void setLaborHours(double laborHours) {
        this.laborHours = laborHours;
    }

    /** Returns the technician's notes. Written by: Christopher Ogden (NUID 003959375) */
    public String getTechnicianNotes() {
        return technicianNotes;
    }

    /** Sets the technician's notes. Written by: Christopher Ogden (NUID 003959375) */
    public void setTechnicianNotes(String technicianNotes) {
        this.technicianNotes = technicianNotes;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return repairOrderId;
    }
}
