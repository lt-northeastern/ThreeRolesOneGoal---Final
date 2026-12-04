package Business.WorkQueue;

import java.util.ArrayList;
import java.util.Date;

/**
 * Request 2 (cross-enterprise): the Recall Manager at Sharin Motors tells
 * Liberty Auto Group's Service Department which cars must be repaired.
 * It closes by itself when every affected car has been repaired.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class RecallNoticeRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Issued("Issued"),
        Acknowledged("Acknowledged"),
        RepairsInProgress("Repairs In Progress"),
        Closed("Closed");

        private String value;

        private Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "Acknowledged", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    private String recallCampaignId;
    private DefectReportRequest defectReport;
    private ArrayList<String> affectedVins;
    private String remedyInstructions;
    private Date repairDeadline;
    private int vehiclesRepaired;

    /**
     * Creates a new request with the first status, "Issued".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public RecallNoticeRequest() {
        super();
        affectedVins = new ArrayList<String>();
        vehiclesRepaired = 0;
        setStatus(Status.Issued);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Closed) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Closed) {
            setResolveDate(new Date());
        }
    }

    /**
     * Called when a repair order for this recall is Completed.
     * Adds one repaired car, moves the recall to "Repairs In Progress",
     * and closes it once every affected car has been repaired.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void addRepairedVehicle() {
        vehiclesRepaired = vehiclesRepaired + 1;
        if (vehiclesRepaired >= affectedVins.size()) {
            setStatus(Status.Closed);
        }
        else {
            setStatus(Status.RepairsInProgress);
        }
    }

    /** Returns the recall campaign ID, for example "RC-1002". Written by: Christopher Ogden (NUID 003959375) */
    public String getRecallCampaignId() {
        return recallCampaignId;
    }

    /** Sets the recall campaign ID, for example "RC-1002". Written by: Christopher Ogden (NUID 003959375) */
    public void setRecallCampaignId(String recallCampaignId) {
        this.recallCampaignId = recallCampaignId;
    }

    /** Returns the defect report this recall came from. Written by: Christopher Ogden (NUID 003959375) */
    public DefectReportRequest getDefectReport() {
        return defectReport;
    }

    /** Sets the defect report this recall came from. Written by: Christopher Ogden (NUID 003959375) */
    public void setDefectReport(DefectReportRequest defectReport) {
        this.defectReport = defectReport;
    }

    /** Returns the list of VINs of the affected cars. Written by: Christopher Ogden (NUID 003959375) */
    public ArrayList<String> getAffectedVins() {
        return affectedVins;
    }

    /** Sets the list of VINs of the affected cars. Written by: Christopher Ogden (NUID 003959375) */
    public void setAffectedVins(ArrayList<String> affectedVins) {
        this.affectedVins = affectedVins;
    }

    /** Returns the instructions for the repair. Written by: Christopher Ogden (NUID 003959375) */
    public String getRemedyInstructions() {
        return remedyInstructions;
    }

    /** Sets the instructions for the repair. Written by: Christopher Ogden (NUID 003959375) */
    public void setRemedyInstructions(String remedyInstructions) {
        this.remedyInstructions = remedyInstructions;
    }

    /** Returns the date the repairs should be done by. Written by: Christopher Ogden (NUID 003959375) */
    public Date getRepairDeadline() {
        return repairDeadline;
    }

    /** Sets the date the repairs should be done by. Written by: Christopher Ogden (NUID 003959375) */
    public void setRepairDeadline(Date repairDeadline) {
        this.repairDeadline = repairDeadline;
    }

    /** Returns the number of affected cars repaired so far. Written by: Christopher Ogden (NUID 003959375) */
    public int getVehiclesRepaired() {
        return vehiclesRepaired;
    }

    /** Sets the number of affected cars repaired so far. Written by: Christopher Ogden (NUID 003959375) */
    public void setVehiclesRepaired(int vehiclesRepaired) {
        this.vehiclesRepaired = vehiclesRepaired;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return recallCampaignId;
    }
}
