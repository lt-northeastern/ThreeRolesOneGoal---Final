package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.DefectReportRequest;
import Business.WorkQueue.PartsOrderRequest;
import Business.WorkQueue.QualityInspectionRequest;
import Business.WorkQueue.RecallNoticeRequest;
import Business.WorkQueue.ReimbursementRequest;
import Business.WorkQueue.RepairOrderRequest;
import Business.WorkQueue.ShipmentRequest;
import Business.WorkQueue.WarrantyClaimRequest;
import Business.WorkQueue.WorkRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;
import net.datafaker.Faker;

/**
 * Adds extra test data on top of the fixed sample data in ConfigureASystem,
 * so the screens and the reports have realistic numbers: more defect
 * reports, and a third recall with 12 to 19 cars whose repairs and warranty
 * claims are in every status. Customer names and other details come from
 * DataFaker. It runs once, on the first start (when there is no Databank.db4o).
 *
 * @author Hemanth Bezawada (NUID 002059527)
 */
public class FakerDataGenerator {

    // Same seed every time, so every first run creates the same data for the demo
    private static final long SEED = 5100;

    // What Liberty Auto Group charges per hour of recall repair work
    private static final double LABOR_RATE = 120.0;

    // A real VIN (a 2003 Honda Accord) so the NHTSA lookup can be shown end to end
    private static final String REAL_VIN = "1HGCM82633A004352";

    /**
     * Creates the extra requests. Does nothing if an organization or a
     * demo account it needs is missing.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    public static void generate(EcoSystem system) {
        Faker faker = new Faker(new Random(SEED));

        // Contact details for the seeded employees (own Faker, so the
        // requests below stay the same as before)
        fillEmployeeDetails(system);

        // The organizations that send and receive requests
        Organization qualitySafety = system.findOrganization(Organization.Type.QualitySafety);
        Organization recallOperations = system.findOrganization(Organization.Type.RecallOperations);
        Organization production = system.findOrganization(Organization.Type.Production);
        Organization logistics = system.findOrganization(Organization.Type.Logistics);
        Organization serviceDepartment = system.findOrganization(Organization.Type.ServiceDepartment);
        Organization warrantyClaims = system.findOrganization(Organization.Type.WarrantyClaims);
        if (qualitySafety == null || recallOperations == null || production == null
                || logistics == null || serviceDepartment == null || warrantyClaims == null) {
            return;
        }

        // The people who send and process them
        UserAccount safetyEngineer = getAccount(qualitySafety, "safety.engineer");
        UserAccount recallManager = getAccount(recallOperations, "recall.manager");
        UserAccount productionPlanner = getAccount(production, "production.planner");
        UserAccount qualityInspector = getAccount(production, "quality.inspector");
        UserAccount shippingCoordinator = getAccount(logistics, "shipping.coord");
        UserAccount serviceAdvisor = getAccount(serviceDepartment, "service.advisor");
        UserAccount serviceTechnician = getAccount(serviceDepartment, "service.tech");
        UserAccount claimsProcessor = getAccount(warrantyClaims, "claims.processor");
        if (safetyEngineer == null || recallManager == null || productionPlanner == null || qualityInspector == null
                || shippingCoordinator == null || serviceAdvisor == null || serviceTechnician == null || claimsProcessor == null) {
            return;
        }

        // ---------- More defect reports, one in each review status ----------

        DefectReportRequest waiting = createDefectReport(system, faker, "Rear wiper motor",
                "Motor can overheat and stop working", "Low", "Sharin Hoshi");
        sendRequest(waiting, safetyEngineer, recallOperations);

        DefectReportRequest inReview = createDefectReport(system, faker, "Steering column bolt",
                "Bolt can come loose over time", "High", "Sharin Kaze");
        sendRequest(inReview, safetyEngineer, recallOperations);
        inReview.setReceiver(recallManager);
        inReview.setStatus(DefectReportRequest.Status.UnderReview);

        DefectReportRequest rejected = createDefectReport(system, faker, "Cup holder latch",
                "Latch can break when pressed hard", "Low", "Sharin Umi");
        sendRequest(rejected, safetyEngineer, recallOperations);
        rejected.setReceiver(recallManager);
        rejected.setStatus(DefectReportRequest.Status.Rejected);

        // ---------- Recall 3: seat belt pretensioner, many cars ----------

        DefectReportRequest defect3 = createDefectReport(system, faker, "Seat belt pretensioner",
                "Pretensioner may not fire in a crash", "Critical", "Sharin Sora");
        sendRequest(defect3, safetyEngineer, recallOperations);
        defect3.setReceiver(recallManager);
        defect3.setStatus(DefectReportRequest.Status.RecallApproved);

        RecallNoticeRequest recall3 = new RecallNoticeRequest();
        recall3.setRecallCampaignId(system.nextId("RC"));
        recall3.setDefectReport(defect3);
        int carCount = faker.number().numberBetween(12, 20);
        for (int i = 0; i < carCount; i++) {
            recall3.getAffectedVins().add(makeVin(301 + i));
        }
        recall3.getAffectedVins().add(REAL_VIN);
        recall3.setRemedyInstructions("Replace both front seat belt pretensioners with part " + defect3.getPartNumber() + "-R");
        recall3.setRepairDeadline(daysFromToday(90));
        recall3.setMessage("Recall: seat belt pretensioner, " + defect3.getAffectedModel() + " "
                + defect3.getModelYearFrom() + "-" + defect3.getModelYearTo());
        sendRequest(recall3, recallManager, serviceDepartment);
        recall3.setReceiver(serviceAdvisor);
        recall3.setStatus(RecallNoticeRequest.Status.Acknowledged);

        // Parts for recall 3: ordered, inspected, shipped and delivered to the dealer
        PartsOrderRequest order3 = new PartsOrderRequest();
        order3.setOrderId(system.nextId("PO"));
        order3.setRecallNotice(recall3);
        order3.setPartNumber(defect3.getPartNumber() + "-R");
        order3.setQuantity(recall3.getAffectedVins().size());
        order3.setUnitPrice(64.20);
        order3.setShipToDealer("Liberty Auto Group");
        order3.setNeededBy(daysFromToday(20));
        order3.setMessage("Replacement pretensioners for recall " + recall3.getRecallCampaignId());
        sendRequest(order3, recallManager, production);
        order3.setReceiver(productionPlanner);
        order3.setStatus(PartsOrderRequest.Status.InProduction);

        QualityInspectionRequest inspection3 = new QualityInspectionRequest();
        inspection3.setBatchNumber(system.nextId("BT"));
        inspection3.setPartsOrder(order3);
        inspection3.setSampleSize(3);
        inspection3.setDefectsFound(0);
        inspection3.setInspectorNotes("All samples fired correctly");
        inspection3.setMessage("Please inspect the pretensioner batch");
        sendRequest(inspection3, productionPlanner, production);
        inspection3.setReceiver(qualityInspector);
        inspection3.setStatus(QualityInspectionRequest.Status.Passed);

        ShipmentRequest shipment3 = new ShipmentRequest();
        shipment3.setShipmentId(system.nextId("SH"));
        shipment3.setPartsOrder(order3);
        shipment3.setBatchNumber(inspection3.getBatchNumber());
        shipment3.setCarrier(faker.options().option("Pacific Freight Lines", "Sierra Cargo", "Monterrey Express"));
        shipment3.setTrackingNumber(faker.numerify("TRK-#######"));
        shipment3.setDestinationDealer("Liberty Auto Group");
        shipment3.setMessage("Ship batch " + inspection3.getBatchNumber() + " to Liberty Auto Group");
        sendRequest(shipment3, productionPlanner, logistics);
        shipment3.setReceiver(shippingCoordinator);
        shipment3.setStatus(ShipmentRequest.Status.PickedUp);
        shipment3.setStatus(ShipmentRequest.Status.InTransit);
        shipment3.setStatus(ShipmentRequest.Status.Delivered);
        // The dealer sees that the parts arrived
        serviceDepartment.getWorkQueue().getWorkRequestList().add(shipment3);

        // Repairs: 6 completed, 2 in repair, 2 scheduled, the rest still to book
        ArrayList<RepairOrderRequest> completedRepairs = new ArrayList<RepairOrderRequest>();
        for (int i = 0; i < 10; i++) {
            String vin = recall3.getAffectedVins().get(i);
            RepairOrderRequest repair = new RepairOrderRequest();
            repair.setRepairOrderId(system.nextId("RO"));
            repair.setRecallNotice(recall3);
            repair.setVin(vin);
            repair.setCustomerName(faker.name().fullName());
            repair.setMessage(faker.number().numberBetween(defect3.getModelYearFrom(), defect3.getModelYearTo() + 1)
                    + " Sharin Sora for " + repair.getCustomerName());
            sendRequest(repair, serviceAdvisor, serviceDepartment);

            if (i < 6) {
                repair.setReceiver(serviceTechnician);
                repair.setStatus(RepairOrderRequest.Status.InRepair);
                repair.setLaborHours(faker.number().numberBetween(10, 31) / 10.0);
                repair.setTechnicianNotes(faker.options().option(
                        "Both pretensioners replaced and tested",
                        "Pretensioners replaced, seat belt warning light cleared",
                        "Replaced pretensioners and checked the airbag control module"));
                repair.setStatus(RepairOrderRequest.Status.Completed);
                completedRepairs.add(repair);
            }
            else if (i < 8) {
                repair.setReceiver(serviceTechnician);
                repair.setStatus(RepairOrderRequest.Status.InRepair);
            }
        }

        // Warranty claims for the completed repairs, in every status
        ArrayList<WarrantyClaimRequest> paidClaims = new ArrayList<WarrantyClaimRequest>();
        for (int i = 0; i < completedRepairs.size(); i++) {
            RepairOrderRequest repair = completedRepairs.get(i);
            WarrantyClaimRequest claim = new WarrantyClaimRequest();
            claim.setClaimId(system.nextId("WC"));
            claim.setRepairOrder(repair);
            claim.setLaborCost(repair.getLaborHours() * LABOR_RATE);
            claim.setPartsCost(order3.getUnitPrice());
            claim.setMessage("Claim for repair " + repair.getRepairOrderId());
            sendRequest(claim, serviceAdvisor, warrantyClaims);

            if (i < 3) {
                // Approved: the first two get paid back below, the third is left to request
                claim.setReceiver(claimsProcessor);
                claim.setStatus(WarrantyClaimRequest.Status.UnderReview);
                claim.setStatus(WarrantyClaimRequest.Status.Approved);
                if (i < 2) {
                    paidClaims.add(claim);
                }
            }
            else if (i == 3) {
                claim.setReceiver(claimsProcessor);
                claim.setStatus(WarrantyClaimRequest.Status.UnderReview);
            }
            else if (i == 4) {
                claim.setReceiver(claimsProcessor);
                claim.setStatus(WarrantyClaimRequest.Status.UnderReview);
                claim.setStatus(WarrantyClaimRequest.Status.Rejected);
            }
            // i == 5 stays Submitted
        }

        // A reimbursement that Sharin Motors has already paid
        ReimbursementRequest paid = new ReimbursementRequest();
        paid.setInvoiceNumber(system.nextId("INV"));
        paid.setRecallCampaignId(recall3.getRecallCampaignId());
        for (WarrantyClaimRequest claim : paidClaims) {
            paid.addClaim(claim);
        }
        paid.setMessage("Reimbursement for recall " + recall3.getRecallCampaignId() + " (" + paidClaims.size() + " claims)");
        sendRequest(paid, claimsProcessor, recallOperations);
        paid.setReceiver(recallManager);
        paid.setStatus(ReimbursementRequest.Status.UnderReview);
        paid.setStatus(ReimbursementRequest.Status.Approved);
        paid.setStatus(ReimbursementRequest.Status.Paid);
    }

    /**
     * Gives every employee without an email a work email, a phone number and
     * an age, so the Manage Employees tables show full details. The email is
     * made from the name and the enterprise, like
     * emily.carter@libertyautogroup.com.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static void fillEmployeeDetails(EcoSystem system) {
        Faker faker = new Faker(new Random(SEED + 1));
        fillEmployeeDetails(system, "vehiclesafetynetwork.org", faker);
        for (Network network : system.getNetworkList()) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                String domain = enterprise.getName().toLowerCase().replace(" ", "") + ".com";
                fillEmployeeDetails(enterprise, domain, faker);
                for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    fillEmployeeDetails(organization, domain, faker);
                }
            }
        }
    }

    /**
     * Fills in the details of the employees of one organization (or
     * enterprise) that have no email yet.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static void fillEmployeeDetails(Organization organization, String domain, Faker faker) {
        for (Employee employee : organization.getEmployeeDirectory().getEmployeeList()) {
            if (employee.getEmail() == null || employee.getEmail().isEmpty()) {
                employee.setEmail(employee.getName().toLowerCase().replace(" ", ".") + "@" + domain);
                employee.setPhone(faker.numerify("555-###-####"));
                employee.setAge(faker.number().numberBetween(25, 61));
            }
        }
    }

    /**
     * Creates a defect report for a Sharin model with a made-up part number
     * and model years.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static DefectReportRequest createDefectReport(EcoSystem system, Faker faker, String partName,
            String description, String severity, String model) {
        DefectReportRequest report = new DefectReportRequest();
        report.setReportId(system.nextId("DR"));
        report.setPartNumber("SM-" + faker.letterify("??").toUpperCase() + "-" + faker.numerify("####"));
        report.setPartName(partName);
        report.setDefectDescription(description);
        report.setSeverity(severity);
        report.setAffectedModel(model);
        int yearFrom = faker.number().numberBetween(2019, 2023);
        report.setModelYearFrom(yearFrom);
        report.setModelYearTo(yearFrom + faker.number().numberBetween(1, 3));
        report.setMessage(partName + ": " + description);
        return report;
    }

    /**
     * Makes a VIN in the same made-up format as the other sample VINs:
     * 17 letters and digits, without I, O or Q.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static String makeVin(int serialNumber) {
        String serial = String.valueOf(serialNumber);
        while (serial.length() < 6) {
            serial = "0" + serial;
        }
        return "JSR3S7D52NK" + serial;
    }

    /**
     * Sends a request the same way the screens do: the sender keeps it in
     * their own queue, and the receiving organization gets the same request.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static void sendRequest(WorkRequest request, UserAccount sender, Organization receivingOrganization) {
        request.setSender(sender);
        sender.getWorkQueue().getWorkRequestList().add(request);
        receivingOrganization.getWorkQueue().getWorkRequestList().add(request);
    }

    /**
     * Finds the account with this username in an organization.
     * Returns null if there is no such account.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static UserAccount getAccount(Organization organization, String username) {
        for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
            if (account.getUsername().equals(username)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Returns the date that is the given number of days from today.
     * Written by: Hemanth Bezawada (NUID 002059527)
     */
    private static Date daysFromToday(int days) {
        long oneDay = 24L * 60 * 60 * 1000;
        return new Date(System.currentTimeMillis() + days * oneDay);
    }
}
