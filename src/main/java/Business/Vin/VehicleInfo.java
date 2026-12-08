package Business.Vin;

/**
 * The car behind a VIN: make, model and model year.
 * It comes from the NHTSA lookup, or from the Service Advisor typing it in
 * when the lookup does not work (then enteredManually is true).
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class VehicleInfo {

    private String vin;
    private String make;
    private String model;
    private int modelYear;
    private boolean enteredManually;

    /**
     * Creates an empty vehicle. The fields are filled in with the setters.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public VehicleInfo() {
        enteredManually = false;
    }

    /** Returns the 17-character VIN. Written by: Hemanth Bezawada (NUID 002059527) */
    public String getVin() {
        return vin;
    }

    /** Sets the 17-character VIN. Written by: Hemanth Bezawada (NUID 002059527) */
    public void setVin(String vin) {
        this.vin = vin;
    }

    /** Returns the make, for example "HONDA". Written by: Hemanth Bezawada (NUID 002059527) */
    public String getMake() {
        return make;
    }

    /** Sets the make, for example "HONDA". Written by: Hemanth Bezawada (NUID 002059527) */
    public void setMake(String make) {
        this.make = make;
    }

    /** Returns the model, for example "Accord". Written by: Hemanth Bezawada (NUID 002059527) */
    public String getModel() {
        return model;
    }

    /** Sets the model, for example "Accord". Written by: Hemanth Bezawada (NUID 002059527) */
    public void setModel(String model) {
        this.model = model;
    }

    /** Returns the model year, or 0 when it is not known. Written by: Hemanth Bezawada (NUID 002059527) */
    public int getModelYear() {
        return modelYear;
    }

    /** Sets the model year. Written by: Hemanth Bezawada (NUID 002059527) */
    public void setModelYear(int modelYear) {
        this.modelYear = modelYear;
    }

    /** Returns true when the advisor typed the details in by hand. Written by: Hemanth Bezawada (NUID 002059527) */
    public boolean isEnteredManually() {
        return enteredManually;
    }

    /** Sets whether the advisor typed the details in by hand. Written by: Hemanth Bezawada (NUID 002059527) */
    public void setEnteredManually(boolean enteredManually) {
        this.enteredManually = enteredManually;
    }

    /**
     * Shows the car as "2003 HONDA Accord".
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    @Override
    public String toString() {
        return modelYear + " " + make + " " + model;
    }
}
