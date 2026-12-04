package Business.WorkQueue;

import java.util.Date;

/**
 * Request 3 (cross-enterprise): the Recall Manager at Sharin Motors orders
 * replacement parts from Norte Parts' Production organization.
 * Its Shipped and Delivered statuses are set by the ShipmentRequest.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class PartsOrderRequest extends WorkRequest {

    // The steps this request moves through, in order.
    public enum Status {
        Ordered("Ordered"),
        Accepted("Accepted"),
        InProduction("In Production"),
        Shipped("Shipped"),
        Delivered("Delivered"),
        Rejected("Rejected");

        private String value;

        private Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Shows the readable name, like "Accepted", in drop-downs.
         * Written by: Christopher Ogden (NUID 003959375)
         */
        @Override
        public String toString() {
            return value;
        }
    }

    private String orderId;
    private RecallNoticeRequest recallNotice;
    private String partNumber;
    private int quantity;
    private double unitPrice;
    private String shipToDealer;
    private Date neededBy;

    /**
     * Creates a new request with the first status, "Ordered".
     * The request date is set by WorkRequest.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public PartsOrderRequest() {
        super();
        setStatus(Status.Ordered);
    }

    /**
     * Changes the status using the Status list above, so a misspelled
     * status will not compile. Saves the readable value in WorkRequest.
     * When the request ends (Delivered or Rejected) it also records the resolve date.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public void setStatus(Status status) {
        setStatus(status.getValue());
        if (status == Status.Delivered || status == Status.Rejected) {
            setResolveDate(new Date());
        }
    }

    /**
     * Returns the total cost of the order (quantity times unit price).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public double getTotalCost() {
        return quantity * unitPrice;
    }

    /** Returns the order ID, for example "PO-1003". Written by: Christopher Ogden (NUID 003959375) */
    public String getOrderId() {
        return orderId;
    }

    /** Sets the order ID, for example "PO-1003". Written by: Christopher Ogden (NUID 003959375) */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    /** Returns the recall this order is for. Written by: Christopher Ogden (NUID 003959375) */
    public RecallNoticeRequest getRecallNotice() {
        return recallNotice;
    }

    /** Sets the recall this order is for. Written by: Christopher Ogden (NUID 003959375) */
    public void setRecallNotice(RecallNoticeRequest recallNotice) {
        this.recallNotice = recallNotice;
    }

    /** Returns the part number to make. Written by: Christopher Ogden (NUID 003959375) */
    public String getPartNumber() {
        return partNumber;
    }

    /** Sets the part number to make. Written by: Christopher Ogden (NUID 003959375) */
    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    /** Returns the number of parts ordered. Written by: Christopher Ogden (NUID 003959375) */
    public int getQuantity() {
        return quantity;
    }

    /** Sets the number of parts ordered. Written by: Christopher Ogden (NUID 003959375) */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** Returns the price of one part. Written by: Christopher Ogden (NUID 003959375) */
    public double getUnitPrice() {
        return unitPrice;
    }

    /** Sets the price of one part. Written by: Christopher Ogden (NUID 003959375) */
    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    /** Returns the dealer the parts are shipped to. Written by: Christopher Ogden (NUID 003959375) */
    public String getShipToDealer() {
        return shipToDealer;
    }

    /** Sets the dealer the parts are shipped to. Written by: Christopher Ogden (NUID 003959375) */
    public void setShipToDealer(String shipToDealer) {
        this.shipToDealer = shipToDealer;
    }

    /** Returns the date the parts are needed by. Written by: Christopher Ogden (NUID 003959375) */
    public Date getNeededBy() {
        return neededBy;
    }

    /** Sets the date the parts are needed by. Written by: Christopher Ogden (NUID 003959375) */
    public void setNeededBy(Date neededBy) {
        this.neededBy = neededBy;
    }

    /**
     * Shows the request's ID in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return orderId;
    }
}
