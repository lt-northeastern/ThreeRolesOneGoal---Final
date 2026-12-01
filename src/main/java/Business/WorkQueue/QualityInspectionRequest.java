package Business.WorkQueue;

import java.util.Date;

/**
 * Request 4 (within one organization): Norte Parts' Production Planner asks
 * the Quality Inspector to check a production batch. If it fails, the
 * parts order stays "In Production" and the planner sends a new inspection
 * for the reworked batch.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class QualityInspectionRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Requested("Requested"),
        Inspecting("Inspecting"),
        Passed("Passed"),
        Failed("Failed");

        private String value;

        private Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "Inspecting", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    private String batchNumber;
    private PartsOrderRequest partsOrder;
    private int sampleSize;
    private int defectsFound;
    private boolean passed;
    private String inspectorNotes;

    /**
     * Creates a new request with the first status, "Requested".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public QualityInspectionRequest() {
        super();
        setStatus(Status.Requested);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Passed or Failed) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Passed || status == Status.Failed) {
            setResolveDate(new Date());
        }
        if (status == Status.Passed) {
            passed = true;
        }
        if (status == Status.Failed) {
            passed = false;
        }
    }

    /** Returns the batch number, for example "BT-1004". Written by: Christopher Ogden (NUID 003959375) */
    public String getBatchNumber() {
        return batchNumber;
    }

    /** Sets the batch number, for example "BT-1004". Written by: Christopher Ogden (NUID 003959375) */
    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    /** Returns the parts order this batch was made for. Written by: Christopher Ogden (NUID 003959375) */
    public PartsOrderRequest getPartsOrder() {
        return partsOrder;
    }

    /** Sets the parts order this batch was made for. Written by: Christopher Ogden (NUID 003959375) */
    public void setPartsOrder(PartsOrderRequest partsOrder) {
        this.partsOrder = partsOrder;
    }

    /** Returns the number of parts checked. Written by: Christopher Ogden (NUID 003959375) */
    public int getSampleSize() {
        return sampleSize;
    }

    /** Sets the number of parts checked. Written by: Christopher Ogden (NUID 003959375) */
    public void setSampleSize(int sampleSize) {
        this.sampleSize = sampleSize;
    }

    /** Returns the number of bad parts found. Written by: Christopher Ogden (NUID 003959375) */
    public int getDefectsFound() {
        return defectsFound;
    }

    /** Sets the number of bad parts found. Written by: Christopher Ogden (NUID 003959375) */
    public void setDefectsFound(int defectsFound) {
        this.defectsFound = defectsFound;
    }

    /** Returns the result: true if the batch passed. Written by: Christopher Ogden (NUID 003959375) */
    public boolean isPassed() {
        return passed;
    }

    /** Sets the result: true if the batch passed. Written by: Christopher Ogden (NUID 003959375) */
    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    /** Returns the inspector's notes. Written by: Christopher Ogden (NUID 003959375) */
    public String getInspectorNotes() {
        return inspectorNotes;
    }

    /** Sets the inspector's notes. Written by: Christopher Ogden (NUID 003959375) */
    public void setInspectorNotes(String inspectorNotes) {
        this.inspectorNotes = inspectorNotes;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return batchNumber;
    }
}
