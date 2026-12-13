package Business.Vehicle;

/**
 * One car built by Sharin Motors: its VIN, model and model year.
 * The Recall Manager uses these to find every car a recall covers.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class Vehicle {

    private String vin;
    private String model;
    private int modelYear;

    /** Returns the VIN, for example "JSR4C5A10PK500001". Written by: Christopher Ogden (NUID 003959375) */
    public String getVin() {
        return vin;
    }

    /** Sets the VIN. Written by: Christopher Ogden (NUID 003959375) */
    public void setVin(String vin) {
        this.vin = vin;
    }

    /** Returns the model, for example "Sharin Kaze". Written by: Christopher Ogden (NUID 003959375) */
    public String getModel() {
        return model;
    }

    /** Sets the model. Written by: Christopher Ogden (NUID 003959375) */
    public void setModel(String model) {
        this.model = model;
    }

    /** Returns the model year, for example 2023. Written by: Christopher Ogden (NUID 003959375) */
    public int getModelYear() {
        return modelYear;
    }

    /** Sets the model year. Written by: Christopher Ogden (NUID 003959375) */
    public void setModelYear(int modelYear) {
        this.modelYear = modelYear;
    }

    /**
     * Returns true when this car is the given model and its model year is
     * from yearFrom to yearTo, so a recall for that model and those years
     * covers it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public boolean matches(String model, int yearFrom, int yearTo) {
        return this.model.equalsIgnoreCase(model) && modelYear >= yearFrom && modelYear <= yearTo;
    }

    /**
     * Shows the VIN in tables and drop-downs.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    @Override
    public String toString() {
        return vin;
    }
}
