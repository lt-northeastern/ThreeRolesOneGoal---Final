package Business.WorkQueue;

import java.util.Date;

/**
 * Request 1 (cross-organization): a Safety Engineer at Sharin Motors reports a
 * defective part to Recall Operations, which decides whether to launch a recall.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class DefectReportRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Submitted("Submitted"),
        UnderReview("Under Review"),
        RecallApproved("Recall Approved"),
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

    private String reportId;
    private String partNumber;
    private String partName;
    private String defectDescription;
    private String severity;
    private String affectedModel;
    private int modelYearFrom;
    private int modelYearTo;

    /**
     * Creates a new request with the first status, "Submitted".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public DefectReportRequest() {
        super();
        setStatus(Status.Submitted);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Recall Approved or Rejected) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.RecallApproved || status == Status.Rejected) {
            setResolveDate(new Date());
        }
    }

    /** Returns the report ID, for example "DR-1001". Written by: Christopher Ogden (NUID 003959375) */
    public String getReportId() {
        return reportId;
    }

    /** Sets the report ID, for example "DR-1001". Written by: Christopher Ogden (NUID 003959375) */
    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    /** Returns the part number of the defective part. Written by: Christopher Ogden (NUID 003959375) */
    public String getPartNumber() {
        return partNumber;
    }

    /** Sets the part number of the defective part. Written by: Christopher Ogden (NUID 003959375) */
    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    /** Returns the name of the defective part. Written by: Christopher Ogden (NUID 003959375) */
    public String getPartName() {
        return partName;
    }

    /** Sets the name of the defective part. Written by: Christopher Ogden (NUID 003959375) */
    public void setPartName(String partName) {
        this.partName = partName;
    }

    /** Returns the description of the defect. Written by: Christopher Ogden (NUID 003959375) */
    public String getDefectDescription() {
        return defectDescription;
    }

    /** Sets the description of the defect. Written by: Christopher Ogden (NUID 003959375) */
    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    /** Returns the severity: Low, Medium, High or Critical. Written by: Christopher Ogden (NUID 003959375) */
    public String getSeverity() {
        return severity;
    }

    /** Sets the severity: Low, Medium, High or Critical. Written by: Christopher Ogden (NUID 003959375) */
    public void setSeverity(String severity) {
        this.severity = severity;
    }

    /** Returns the car model that uses the part. Written by: Christopher Ogden (NUID 003959375) */
    public String getAffectedModel() {
        return affectedModel;
    }

    /** Sets the car model that uses the part. Written by: Christopher Ogden (NUID 003959375) */
    public void setAffectedModel(String affectedModel) {
        this.affectedModel = affectedModel;
    }

    /** Returns the first model year affected. Written by: Christopher Ogden (NUID 003959375) */
    public int getModelYearFrom() {
        return modelYearFrom;
    }

    /** Sets the first model year affected. Written by: Christopher Ogden (NUID 003959375) */
    public void setModelYearFrom(int modelYearFrom) {
        this.modelYearFrom = modelYearFrom;
    }

    /** Returns the last model year affected. Written by: Christopher Ogden (NUID 003959375) */
    public int getModelYearTo() {
        return modelYearTo;
    }

    /** Sets the last model year affected. Written by: Christopher Ogden (NUID 003959375) */
    public void setModelYearTo(int modelYearTo) {
        this.modelYearTo = modelYearTo;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return reportId;
    }
}
