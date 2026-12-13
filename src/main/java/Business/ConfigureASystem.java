package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Role.AdminRole;
import Business.Role.ClaimsProcessorRole;
import Business.Role.ProductionPlannerRole;
import Business.Role.QualityInspectorRole;
import Business.Role.RecallManagerRole;
import Business.Role.Role;
import Business.Role.SafetyEngineerRole;
import Business.Role.ServiceAdvisorRole;
import Business.Role.ServiceTechnicianRole;
import Business.Role.ShippingCoordinatorRole;
import Business.Role.SystemAdminRole;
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
import java.util.Date;

/**
 *
 * @author rrheg
 */
public class ConfigureASystem {

    // Every demo account uses this password. It already meets the strong
    // password rule (8+ characters, upper case, lower case, digit, symbol).
    private static final String DEMO_PASSWORD = "Demo@2025";

    // The models Sharin Motors builds, and the code each one has in its VINs
    private static final String[] MODELS = {"Sharin Kaze", "Sharin Hoshi", "Sharin Umi", "Sharin Sora"};
    private static final String[] MODEL_CODES = {"4C5A1", "7H2B3", "6U1E2", "3S7D5"};
    // The VIN letter for each model year from 2019 to 2026
    // (VINs never use I, O, Q, U, Z or 0 for the year)
    private static final String YEAR_CODES = "KLMNPRST";
    private static final int FIRST_YEAR = 2019;
    private static final int LAST_YEAR = 2025;
    private static final int CARS_PER_YEAR = 3;

    /**
     * Builds the starting data the first time the app runs (when there is
     * no Databank.db4o file yet): the network, the three enterprises, their
     * six organizations, one login for every role, and sample requests.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    public static EcoSystem configure(){

        EcoSystem system = EcoSystem.getInstance();

        // System admin, stored in the EcoSystem itself
        Employee employee = system.getEmployeeDirectory().createEmployee("sysadmin");
        system.getUserAccountDirectory().createUserAccount("sysadmin", DEMO_PASSWORD, employee, new SystemAdminRole());

        // The network
        Network network = system.createAndAddNetwork();
        network.setName("Global Vehicle Safety Network");

        // Sharin Motors (carmaker, Japan)
        Enterprise sharin = network.getEnterpriseDirectory().createAndAddEnterprise("Sharin Motors", Enterprise.EnterpriseType.Carmaker);
        createEnterpriseAdmin(sharin, "Kenji Watanabe", "sharin.admin");
        Organization qualitySafety = sharin.getOrganizationDirectory().createOrganization(Organization.Type.QualitySafety);
        Organization recallOperations = sharin.getOrganizationDirectory().createOrganization(Organization.Type.RecallOperations);
        createUser(qualitySafety, "Haruto Sato", "safety.engineer", new SafetyEngineerRole());
        createUser(recallOperations, "Yui Tanaka", "recall.manager", new RecallManagerRole());

        // Norte Parts (parts supplier, Mexico)
        Enterprise norte = network.getEnterpriseDirectory().createAndAddEnterprise("Norte Parts", Enterprise.EnterpriseType.PartsSupplier);
        createEnterpriseAdmin(norte, "Sofia Ramirez", "norte.admin");
        Organization production = norte.getOrganizationDirectory().createOrganization(Organization.Type.Production);
        Organization logistics = norte.getOrganizationDirectory().createOrganization(Organization.Type.Logistics);
        createUser(production, "Diego Hernandez", "production.planner", new ProductionPlannerRole());
        createUser(production, "Lucia Morales", "quality.inspector", new QualityInspectorRole());
        createUser(logistics, "Mateo Garcia", "shipping.coord", new ShippingCoordinatorRole());

        // Liberty Auto Group (dealer network, USA)
        Enterprise liberty = network.getEnterpriseDirectory().createAndAddEnterprise("Liberty Auto Group", Enterprise.EnterpriseType.DealerNetwork);
        createEnterpriseAdmin(liberty, "Ryan Mitchell", "liberty.admin");
        Organization serviceDepartment = liberty.getOrganizationDirectory().createOrganization(Organization.Type.ServiceDepartment);
        Organization warrantyClaims = liberty.getOrganizationDirectory().createOrganization(Organization.Type.WarrantyClaims);
        createUser(serviceDepartment, "Emily Carter", "service.advisor", new ServiceAdvisorRole());
        createUser(serviceDepartment, "Jake Miller", "service.tech", new ServiceTechnicianRole());
        createUser(warrantyClaims, "Olivia Brooks", "claims.processor", new ClaimsProcessorRole());

        // Every car Sharin Motors has built (Launch Recall picks a recall's cars from these)
        createVehicles(system);

        // Requests waiting in every queue, so each screen has data to work with
        createSampleRequests(system);

        // Extra test data from DataFaker (Liberty owner's platform feature)
        FakerDataGenerator.generate(system);

        // The cars in the sample recalls are Sharin cars too
        addRecallCarsToVehicles(system);

        return system;
    }

    /**
     * Creates sample requests for two recall campaigns so that every role
     * has at least one request waiting for them on the first run:
     * Recall 1 is part way through (two cars repaired, a shipment ready,
     * a claim and a reimbursement waiting). Recall 2 has just been launched.
     * A third defect report is waiting for the Recall Manager to review.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void createSampleRequests(EcoSystem system){

        // The organizations that send and receive requests
        Organization qualitySafety = system.findOrganization(Organization.Type.QualitySafety);
        Organization recallOperations = system.findOrganization(Organization.Type.RecallOperations);
        Organization production = system.findOrganization(Organization.Type.Production);
        Organization logistics = system.findOrganization(Organization.Type.Logistics);
        Organization serviceDepartment = system.findOrganization(Organization.Type.ServiceDepartment);
        Organization warrantyClaims = system.findOrganization(Organization.Type.WarrantyClaims);

        // The people who send and process them
        UserAccount safetyEngineer = getAccount(qualitySafety, "safety.engineer");
        UserAccount recallManager = getAccount(recallOperations, "recall.manager");
        UserAccount productionPlanner = getAccount(production, "production.planner");
        UserAccount qualityInspector = getAccount(production, "quality.inspector");
        UserAccount serviceAdvisor = getAccount(serviceDepartment, "service.advisor");
        UserAccount serviceTechnician = getAccount(serviceDepartment, "service.tech");
        UserAccount claimsProcessor = getAccount(warrantyClaims, "claims.processor");

        // ---------- Recall 1: airbag inflator, part way through ----------

        // 1. Defect report, approved by the Recall Manager
        DefectReportRequest defect1 = new DefectReportRequest();
        defect1.setReportId(system.nextId("DR"));
        defect1.setPartNumber("SM-AB-2210");
        defect1.setPartName("Driver airbag inflator");
        defect1.setDefectDescription("Inflator can rupture when the airbag deploys");
        defect1.setSeverity("Critical");
        defect1.setAffectedModel("Sharin Kaze");
        defect1.setModelYearFrom(2021);
        defect1.setModelYearTo(2023);
        defect1.setMessage("Airbag inflator rupture found in crash testing");
        sendRequest(defect1, safetyEngineer, recallOperations);
        defect1.setReceiver(recallManager);
        defect1.setStatus(DefectReportRequest.Status.RecallApproved);

        // 2. Recall notice to the dealer for 4 cars
        RecallNoticeRequest recall1 = new RecallNoticeRequest();
        recall1.setRecallCampaignId(system.nextId("RC"));
        recall1.setDefectReport(defect1);
        recall1.getAffectedVins().add("JSR4C5A10RK000101");
        recall1.getAffectedVins().add("JSR4C5A10RK000102");
        recall1.getAffectedVins().add("JSR4C5A10RK000103");
        recall1.getAffectedVins().add("JSR4C5A10RK000104");
        recall1.setRemedyInstructions("Replace the driver airbag inflator with part SM-AB-2210-R");
        recall1.setRepairDeadline(daysFromToday(60));
        recall1.setMessage("Recall: driver airbag inflator, Sharin Kaze 2021-2023");
        sendRequest(recall1, recallManager, serviceDepartment);
        recall1.setReceiver(serviceAdvisor);
        recall1.setStatus(RecallNoticeRequest.Status.Acknowledged);

        // 3. Parts order to Norte Parts
        PartsOrderRequest order1 = new PartsOrderRequest();
        order1.setOrderId(system.nextId("PO"));
        order1.setRecallNotice(recall1);
        order1.setPartNumber("SM-AB-2210-R");
        order1.setQuantity(4);
        order1.setUnitPrice(125.50);
        order1.setShipToDealer("Liberty Auto Group");
        order1.setNeededBy(daysFromToday(30));
        order1.setMessage("Replacement inflators for recall " + recall1.getRecallCampaignId());
        sendRequest(order1, recallManager, production);
        order1.setReceiver(productionPlanner);
        order1.setStatus(PartsOrderRequest.Status.InProduction);

        // 4a. First batch inspected and passed
        QualityInspectionRequest inspection1 = new QualityInspectionRequest();
        inspection1.setBatchNumber(system.nextId("BT"));
        inspection1.setPartsOrder(order1);
        inspection1.setSampleSize(2);
        inspection1.setDefectsFound(0);
        inspection1.setInspectorNotes("No defects found");
        inspection1.setMessage("Please inspect the first batch");
        sendRequest(inspection1, productionPlanner, production);
        inspection1.setReceiver(qualityInspector);
        inspection1.setStatus(QualityInspectionRequest.Status.Passed);

        // 4b. Second batch waiting for the Quality Inspector
        QualityInspectionRequest inspection2 = new QualityInspectionRequest();
        inspection2.setBatchNumber(system.nextId("BT"));
        inspection2.setPartsOrder(order1);
        inspection2.setSampleSize(2);
        inspection2.setMessage("Please inspect the second batch");
        sendRequest(inspection2, productionPlanner, production);

        // 5. Shipment of the passed batch, waiting for Logistics
        ShipmentRequest shipment1 = new ShipmentRequest();
        shipment1.setShipmentId(system.nextId("SH"));
        shipment1.setPartsOrder(order1);
        shipment1.setBatchNumber(inspection1.getBatchNumber());
        shipment1.setCarrier("Pacific Freight Lines");
        shipment1.setTrackingNumber("PFL-558201");
        shipment1.setDestinationDealer("Liberty Auto Group");
        shipment1.setMessage("Ship batch " + inspection1.getBatchNumber() + " to Liberty Auto Group");
        sendRequest(shipment1, productionPlanner, logistics);

        // 6a. Two repairs completed (the recall now shows 2 of 4 cars repaired)
        RepairOrderRequest repair1 = createRepairOrder(system, recall1, "JSR4C5A10RK000101", "Michael Johnson");
        sendRequest(repair1, serviceAdvisor, serviceDepartment);
        repair1.setReceiver(serviceTechnician);
        repair1.setLaborHours(1.5);
        repair1.setTechnicianNotes("Inflator replaced and tested");
        repair1.setStatus(RepairOrderRequest.Status.Completed);

        RepairOrderRequest repair2 = createRepairOrder(system, recall1, "JSR4C5A10RK000102", "Sarah Davis");
        sendRequest(repair2, serviceAdvisor, serviceDepartment);
        repair2.setReceiver(serviceTechnician);
        repair2.setLaborHours(1.75);
        repair2.setTechnicianNotes("Inflator replaced and tested");
        repair2.setStatus(RepairOrderRequest.Status.Completed);

        // 6b. Third repair waiting for the Service Technician
        RepairOrderRequest repair3 = createRepairOrder(system, recall1, "JSR4C5A10RK000103", "David Wilson");
        sendRequest(repair3, serviceAdvisor, serviceDepartment);

        // 7a. Warranty claim for repair 1, approved
        WarrantyClaimRequest claim1 = new WarrantyClaimRequest();
        claim1.setClaimId(system.nextId("WC"));
        claim1.setRepairOrder(repair1);
        claim1.setLaborCost(180.00);
        claim1.setPartsCost(125.50);
        claim1.setMessage("Claim for repair " + repair1.getRepairOrderId());
        sendRequest(claim1, serviceAdvisor, warrantyClaims);
        claim1.setReceiver(claimsProcessor);
        claim1.setStatus(WarrantyClaimRequest.Status.Approved);

        // 7b. Warranty claim for repair 2, waiting for the Claims Processor
        WarrantyClaimRequest claim2 = new WarrantyClaimRequest();
        claim2.setClaimId(system.nextId("WC"));
        claim2.setRepairOrder(repair2);
        claim2.setLaborCost(210.00);
        claim2.setPartsCost(125.50);
        claim2.setMessage("Claim for repair " + repair2.getRepairOrderId());
        sendRequest(claim2, serviceAdvisor, warrantyClaims);

        // 8. Reimbursement for the approved claim, waiting for the Recall Manager
        ReimbursementRequest reimbursement1 = new ReimbursementRequest();
        reimbursement1.setInvoiceNumber(system.nextId("INV"));
        reimbursement1.setRecallCampaignId(recall1.getRecallCampaignId());
        reimbursement1.addClaim(claim1);
        reimbursement1.setMessage("Reimbursement for recall " + recall1.getRecallCampaignId());
        sendRequest(reimbursement1, claimsProcessor, recallOperations);

        // ---------- Recall 2: brake hose, just launched ----------

        DefectReportRequest defect2 = new DefectReportRequest();
        defect2.setReportId(system.nextId("DR"));
        defect2.setPartNumber("SM-BH-1150");
        defect2.setPartName("Front brake hose");
        defect2.setDefectDescription("Hose can crack and leak brake fluid");
        defect2.setSeverity("High");
        defect2.setAffectedModel("Sharin Hoshi");
        defect2.setModelYearFrom(2022);
        defect2.setModelYearTo(2024);
        defect2.setMessage("Brake hose cracks found in warranty returns");
        sendRequest(defect2, safetyEngineer, recallOperations);
        defect2.setReceiver(recallManager);
        defect2.setStatus(DefectReportRequest.Status.RecallApproved);

        // Recall notice waiting for the Service Advisor to acknowledge it
        RecallNoticeRequest recall2 = new RecallNoticeRequest();
        recall2.setRecallCampaignId(system.nextId("RC"));
        recall2.setDefectReport(defect2);
        recall2.getAffectedVins().add("JSR7H2B34PK000201");
        recall2.getAffectedVins().add("JSR7H2B34PK000202");
        recall2.getAffectedVins().add("JSR7H2B34PK000203");
        recall2.setRemedyInstructions("Replace both front brake hoses with part SM-BH-1150-R");
        recall2.setRepairDeadline(daysFromToday(45));
        recall2.setMessage("Recall: front brake hose, Sharin Hoshi 2022-2024");
        sendRequest(recall2, recallManager, serviceDepartment);

        // Parts order waiting for the Production Planner
        PartsOrderRequest order2 = new PartsOrderRequest();
        order2.setOrderId(system.nextId("PO"));
        order2.setRecallNotice(recall2);
        order2.setPartNumber("SM-BH-1150-R");
        order2.setQuantity(6);
        order2.setUnitPrice(42.75);
        order2.setShipToDealer("Liberty Auto Group");
        order2.setNeededBy(daysFromToday(21));
        order2.setMessage("Replacement brake hoses for recall " + recall2.getRecallCampaignId());
        sendRequest(order2, recallManager, production);

        // ---------- A new defect report waiting for review ----------

        DefectReportRequest defect3 = new DefectReportRequest();
        defect3.setReportId(system.nextId("DR"));
        defect3.setPartNumber("SM-FP-3305");
        defect3.setPartName("Fuel pump relay");
        defect3.setDefectDescription("Relay can stick and stall the engine");
        defect3.setSeverity("Medium");
        defect3.setAffectedModel("Sharin Kaze");
        defect3.setModelYearFrom(2023);
        defect3.setModelYearTo(2024);
        defect3.setMessage("Stalling reports traced to the fuel pump relay");
        sendRequest(defect3, safetyEngineer, recallOperations);
    }

    /**
     * Sends a request the same way the screens do: the sender keeps it in
     * their own queue, and the receiving organization gets the same request
     * in its queue, so both see every status change.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void sendRequest(WorkRequest request, UserAccount sender, Organization receivingOrganization){
        request.setSender(sender);
        sender.getWorkQueue().getWorkRequestList().add(request);
        receivingOrganization.getWorkQueue().getWorkRequestList().add(request);
    }

    /**
     * Creates a scheduled repair order for one car in a recall.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static RepairOrderRequest createRepairOrder(EcoSystem system, RecallNoticeRequest recall, String vin, String customerName){
        RepairOrderRequest repair = new RepairOrderRequest();
        repair.setRepairOrderId(system.nextId("RO"));
        repair.setRecallNotice(recall);
        repair.setVin(vin);
        repair.setCustomerName(customerName);
        repair.setMessage("Recall repair for " + customerName);
        return repair;
    }

    /**
     * Finds the account with this username in an organization.
     * Returns null if there is no such account.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static UserAccount getAccount(Organization organization, String username){
        for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()){
            if (account.getUsername().equals(username)){
                return account;
            }
        }
        return null;
    }

    /**
     * Adds the sample cars: three of each model for every model year from
     * 2019 to 2025 (84 cars). Each VIN is "JSR" (Sharin), the model's code,
     * a check digit, the model-year letter, the plant "K" and a serial
     * number, for example JSR4C5A10PK500016 is a 2023 Sharin Kaze.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void createVehicles(EcoSystem system){
        int serialNumber = 500001;
        for (int m = 0; m < MODELS.length; m++) {
            for (int year = FIRST_YEAR; year <= LAST_YEAR; year++) {
                for (int i = 0; i < CARS_PER_YEAR; i++) {
                    String vin = "JSR" + MODEL_CODES[m] + "0" + YEAR_CODES.charAt(year - FIRST_YEAR) + "K" + serialNumber;
                    system.getVehicleDirectory().createVehicle(vin, MODELS[m], year);
                    serialNumber++;
                }
            }
        }
    }

    /**
     * Adds the cars of the sample recalls (from createSampleRequests and
     * FakerDataGenerator) to the list of Sharin cars. Each car gets the
     * model of the recall's defect, and the cars are spread over its model
     * years. VINs that do not start with "JSR" are skipped because they
     * are not Sharin cars (Faker adds a real Honda VIN to show the NHTSA
     * lookup).
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void addRecallCarsToVehicles(EcoSystem system){
        Organization serviceDepartment = system.findOrganization(Organization.Type.ServiceDepartment);
        if (serviceDepartment == null) {
            return;
        }
        for (WorkRequest request : serviceDepartment.getWorkQueue().getWorkRequestList()) {
            if (request instanceof RecallNoticeRequest) {
                RecallNoticeRequest recall = (RecallNoticeRequest) request;
                DefectReportRequest defect = recall.getDefectReport();
                if (defect == null) {
                    continue;
                }
                int yearCount = defect.getModelYearTo() - defect.getModelYearFrom() + 1;
                for (int i = 0; i < recall.getAffectedVins().size(); i++) {
                    String vin = recall.getAffectedVins().get(i);
                    boolean sharinCar = vin.startsWith("JSR");
                    if (sharinCar && system.getVehicleDirectory().findVehicle(vin) == null) {
                        int year = defect.getModelYearFrom() + (i % yearCount);
                        system.getVehicleDirectory().createVehicle(vin, defect.getAffectedModel(), year);
                    }
                }
            }
        }
    }

    /**
     * Returns the date that is the given number of days from today.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static Date daysFromToday(int days){
        long oneDay = 24L * 60 * 60 * 1000;
        return new Date(System.currentTimeMillis() + days * oneDay);
    }

    /**
     * Creates an Enterprise Admin. The employee and the account are stored in
     * the enterprise itself, the same way ManageEnterpriseAdminJPanel does it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void createEnterpriseAdmin(Enterprise enterprise, String name, String username){
        Employee employee = enterprise.getEmployeeDirectory().createEmployee(name);
        enterprise.getUserAccountDirectory().createUserAccount(username, DEMO_PASSWORD, employee, new AdminRole());
    }

    /**
     * Creates an employee in the organization and gives them a login with
     * the given role, the same way ManageUserAccountJPanel does it.
     * Written by: Christopher Ogden (NUID 003959375)
     */
    private static void createUser(Organization organization, String name, String username, Role role){
        Employee employee = organization.getEmployeeDirectory().createEmployee(name);
        organization.getUserAccountDirectory().createUserAccount(username, DEMO_PASSWORD, employee, role);
    }

}
