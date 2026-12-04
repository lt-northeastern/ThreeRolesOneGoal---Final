package Business.WorkQueue;

import java.util.Date;

/**
 * Request 5 (cross-organization): Norte Parts' Production Planner asks
 * Logistics to ship a batch that passed inspection.
 * Picked Up marks the parts order Shipped; Delivered marks it Delivered.
 * When it is Delivered, the shipping screen also adds this request to
 * Liberty Auto Group's Service Department queue so the dealer knows the
 * parts have arrived.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class ShipmentRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Ready("Ready"),
        PickedUp("Picked Up"),
        InTransit("In Transit"),
        Delivered("Delivered");

        private String value;

        private Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "Picked Up", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    private String shipmentId;
    private PartsOrderRequest partsOrder;
    private String batchNumber;
    private String carrier;
    private String trackingNumber;
    private String destinationDealer;
    private Date deliveredDate;

    /**
     * Creates a new request with the first status, "Ready".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ShipmentRequest() {
        super();
        setStatus(Status.Ready);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Delivered) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Delivered) {
            setResolveDate(new Date());
        }
        // Keep the parts order's status in step with the shipment
        if (status == Status.PickedUp && partsOrder != null) {
            partsOrder.setStatus(PartsOrderRequest.Status.Shipped);
        }
        if (status == Status.Delivered) {
            deliveredDate = new Date();
            if (partsOrder != null) {
                partsOrder.setStatus(PartsOrderRequest.Status.Delivered);
            }
        }
    }

    /** Returns the shipment ID, for example "SH-1005". Written by: Christopher Ogden (NUID 003959375) */
    public String getShipmentId() {
        return shipmentId;
    }

    /** Sets the shipment ID, for example "SH-1005". Written by: Christopher Ogden (NUID 003959375) */
    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    /** Returns the parts order being shipped. Written by: Christopher Ogden (NUID 003959375) */
    public PartsOrderRequest getPartsOrder() {
        return partsOrder;
    }

    /** Sets the parts order being shipped. Written by: Christopher Ogden (NUID 003959375) */
    public void setPartsOrder(PartsOrderRequest partsOrder) {
        this.partsOrder = partsOrder;
    }

    /** Returns the batch number being shipped. Written by: Christopher Ogden (NUID 003959375) */
    public String getBatchNumber() {
        return batchNumber;
    }

    /** Sets the batch number being shipped. Written by: Christopher Ogden (NUID 003959375) */
    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    /** Returns the shipping company. Written by: Christopher Ogden (NUID 003959375) */
    public String getCarrier() {
        return carrier;
    }

    /** Sets the shipping company. Written by: Christopher Ogden (NUID 003959375) */
    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    /** Returns the carrier's tracking number. Written by: Christopher Ogden (NUID 003959375) */
    public String getTrackingNumber() {
        return trackingNumber;
    }

    /** Sets the carrier's tracking number. Written by: Christopher Ogden (NUID 003959375) */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /** Returns the dealer the parts go to. Written by: Christopher Ogden (NUID 003959375) */
    public String getDestinationDealer() {
        return destinationDealer;
    }

    /** Sets the dealer the parts go to. Written by: Christopher Ogden (NUID 003959375) */
    public void setDestinationDealer(String destinationDealer) {
        this.destinationDealer = destinationDealer;
    }

    /** Returns the date the parts were delivered. Written by: Christopher Ogden (NUID 003959375) */
    public Date getDeliveredDate() {
        return deliveredDate;
    }

    /** Sets the date the parts were delivered. Written by: Christopher Ogden (NUID 003959375) */
    public void setDeliveredDate(Date deliveredDate) {
        this.deliveredDate = deliveredDate;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return shipmentId;
    }
}
