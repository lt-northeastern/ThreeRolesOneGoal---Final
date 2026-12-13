package Business.Vehicle;

import java.util.ArrayList;

/**
 * The list of every car Sharin Motors has built. It works like the
 * EmployeeDirectory: create cars with createVehicle, then search them.
 *
 * @author Christopher Ogden (NUID 003959375)
 */
public class VehicleDirectory {

    private ArrayList<Vehicle> vehicleList;

    /**
     * Creates an empty list of cars.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public VehicleDirectory() {
        vehicleList = new ArrayList<Vehicle>();
    }

    /** Returns every car in the list. Written by: Christopher Ogden (NUID 003959375) */
    public ArrayList<Vehicle> getVehicleList() {
        return vehicleList;
    }

    /**
     * Adds a car to the list and returns it. The VIN is saved in upper case.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Vehicle createVehicle(String vin, String model, int modelYear) {
        Vehicle vehicle = new Vehicle();
        vehicle.setVin(vin.trim().toUpperCase());
        vehicle.setModel(model);
        vehicle.setModelYear(modelYear);
        vehicleList.add(vehicle);
        return vehicle;
    }

    /**
     * Returns the car with this VIN (upper or lower case), or null if
     * Sharin did not build it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public Vehicle findVehicle(String vin) {
        for (Vehicle vehicle : vehicleList) {
            if (vehicle.getVin().equalsIgnoreCase(vin.trim())) {
                return vehicle;
            }
        }
        return null;
    }

    /**
     * Returns every car of this model with a model year from yearFrom to
     * yearTo, in the order they were added. Used to fill in the VINs of a
     * new recall.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public ArrayList<Vehicle> findVehicles(String model, int yearFrom, int yearTo) {
        ArrayList<Vehicle> matches = new ArrayList<Vehicle>();
        for (Vehicle vehicle : vehicleList) {
            if (vehicle.matches(model, yearFrom, yearTo)) {
                matches.add(vehicle);
            }
        }
        return matches;
    }
}
