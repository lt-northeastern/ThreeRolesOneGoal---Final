# Phase 2 Handoff: Global Vehicle Safety Network

**Read this whole file before writing any code.** It describes what Phase 1 built, the rules everyone follows, and exactly what each Phase 2 owner builds.

How to use it with an AI agent: give the agent this file, then say which enterprise you own, for example: *"I am the Norte Parts owner. Help me build my screens."* The agent should work only on that enterprise's section.

---

## 1. The project in one paragraph

INFO 5100 final project (Fall 2026), team ThreeRolesOneGoal: Hemanth Bezawada, Christopher Ogden, Luke Tomlinson. A Java Swing app (NetBeans, Maven, Java 17) built on the course's **EcoSystemDemo** template. It models an automotive safety recall across three companies in three countries: **Sharin Motors** (carmaker, Japan) finds a defective part and launches a recall; **Norte Parts** (parts supplier, Mexico) makes, inspects and ships replacement parts; **Liberty Auto Group** (dealer network, USA) repairs the cars, files warranty claims and gets reimbursed. Every step is a work request passed between organizations.

**Deadline:** project due **Sunday, December 13, 2026**.

| Phase | Dates | What happens |
|---|---|---|
| 2. Parallel build | Dec 3–9 | Each owner builds their enterprise's screens and one platform feature, on their own branch |
| 3. Integration | Dec 9–11 | All three run one recall through the whole chain and fix the handoffs |
| 4. Wrap-up | Dec 11–13 | README, component diagram, demo video (each person demos their own enterprise) |

---

## 2. Repository and branches

- Repo: `lt-northeastern/ThreeRolesOneGoal---Final`
- Phase 1 is in two PRs: **PR 1** (`phase1-structure`) and **PR 2** (`phase1-requests`). Merge PR 1 first, then PR 2, both with "Create a merge commit".
- **Start Phase 2 only after both are merged.** Then create your branch from `main`: `sharin`, `norte` or `liberty`.
- Commit small and often. Open a PR when a role (or your whole enterprise) is done; GitHub fills in the team PR template.

---

## 3. Rules everyone follows

These come from the team and the course. The agent must follow them.

1. **Follow the EcoSystemDemo template's patterns.** Copy how the existing screens do things; don't invent new architecture.
2. **Write code as simply as possible.** Entry-level course: plain loops, if/else, `instanceof` and casts, no streams or lambdas beyond Swing listeners, no extra libraries beyond what's in `pom.xml`.
3. **Every function gets a short, plain comment** ending with the author's name and NUID, in this format:
   ```java
   /**
    * Fills the table with the parts orders waiting in Production.
    * Written by: <Your Name> (NUID <your NUID>)
    */
   ```
4. **Build screens in the NetBeans designer** (New > JPanel Form, then Design view). Never hand-edit `initComponents()` or the variable declarations; NetBeans regenerates them from the `.form` file.
   - **Agent and human split:** the human lays out the screen in the designer. The agent writes the logic (constructor fields, `populateTable()`, validation, button handler bodies) and tells the human exactly which components to add and what to name them (right-click > Change Variable Name).
5. **Stay in your own package.** `ui.sharin`, `ui.norte` or `ui.liberty`, plus any new Business package you own (see your section).
6. **Shared files change only through a small PR the whole team knows about:** the enums in `Enterprise`, `Organization`, `Role`; the 8 request classes in `Business.WorkQueue`; `WorkRequest`; `EcoSystem`; `ConfigureASystem`; `MainJFrame`; the admin screens.
7. **No Swing objects inside Business classes.** DB4O saves the whole `EcoSystem` to `Databank.db4o`; it cannot store Swing components.
8. **Delete `Databank.db4o` whenever a Business class changes**, or the app will not start correctly. It is in `.gitignore`.
9. **Always set status with the enum:** `request.setStatus(PartsOrderRequest.Status.Accepted)`. Never `setStatus("Accepted")`: the enum version also records the resolve date and updates linked requests.
10. **Every form is validated** before use, with a `JOptionPane` message for the first problem. **Every table action checks** `getSelectedRow() < 0` first. No exceptions may reach the Output window.

---

## 4. What Phase 1 built

### Structure (class chain from the template)

```
EcoSystem (singleton, extends Organization)
 └─ Network "Global Vehicle Safety Network"
     ├─ CarmakerEnterprise      "Sharin Motors"       → QualitySafetyOrganization, RecallOperationsOrganization
     ├─ PartsSupplierEnterprise "Norte Parts"         → ProductionOrganization, LogisticsOrganization
     └─ DealerNetworkEnterprise "Liberty Auto Group"  → ServiceDepartmentOrganization, WarrantyClaimsOrganization
```

Every Organization (and Enterprise, and EcoSystem) has an `EmployeeDirectory`, a `UserAccountDirectory` and a `WorkQueue`. Each `UserAccount` also has its own `WorkQueue` (requests that person sent).

Organization names equal their type value: "Quality & Safety", "Recall Operations", "Production", "Logistics", "Service Department", "Warranty & Claims".

### Roles and logins (password for every account: `Demo@2025`)

| Username | Role | Enterprise · Organization | Work area class |
|---|---|---|---|
| `sysadmin` | System Admin | whole system | `ui.SystemAdminWorkArea.SystemAdminWorkAreaJPanel` |
| `sharin.admin`, `norte.admin`, `liberty.admin` | Enterprise Admin | each enterprise | `ui.AdministrativeRole.AdminWorkAreaJPanel` |
| `safety.engineer` | Safety Engineer | Sharin · Quality & Safety | `ui.sharin.SafetyEngineerWorkAreaJPanel` |
| `recall.manager` | Recall Manager | Sharin · Recall Operations | `ui.sharin.RecallManagerWorkAreaJPanel` |
| `production.planner` | Production Planner | Norte · Production | `ui.norte.ProductionPlannerWorkAreaJPanel` |
| `quality.inspector` | Quality Inspector | Norte · Production | `ui.norte.QualityInspectorWorkAreaJPanel` |
| `shipping.coord` | Shipping Coordinator | Norte · Logistics | `ui.norte.ShippingCoordinatorWorkAreaJPanel` |
| `service.advisor` | Service Advisor | Liberty · Service Department | `ui.liberty.ServiceAdvisorWorkAreaJPanel` |
| `service.tech` | Service Technician | Liberty · Service Department | `ui.liberty.ServiceTechnicianWorkAreaJPanel` |
| `claims.processor` | Claims Processor | Liberty · Warranty & Claims | `ui.liberty.ClaimsProcessorWorkAreaJPanel` |

Each role class is in `Business.Role` (for example `ProductionPlannerRole`), and `createWorkArea(...)` returns the work area above. The Norte and Liberty work areas are **starting screens**: a title plus Enterprise / Organization / Logged in as labels (`lblTitle`, `lblEnterpriseValue`, `lblOrganizationValue`, `lblUserValue`). You add your tables and buttons to them.

Every work area constructor receives:
```java
(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem system)
```
and saves each one in a field with the same name.

### Useful methods (already written)

| Method | What it does |
|---|---|
| `system.findOrganization(Organization.Type.X)` | First organization of that type in the network (there is one of each) |
| `system.findOrganization(enterprise, Organization.Type.X)` | That type inside one specific enterprise |
| `system.nextId("PO")` | Next unique ID ("PO-1017"). Saved in `Databank.db4o`, so it survives restarts |
| `system.checkIfUserIsUnique(username)` | True if no account anywhere uses the username |
| `organization.getWorkQueue().getWorkRequestList()` | Requests waiting in an organization |
| `account.getWorkQueue().getWorkRequestList()` | Requests this person sent |

ID prefixes: DR defect report, RC recall, PO parts order, BT batch, SH shipment, RO repair order, WC warranty claim, INV reimbursement.

### The example screens to copy

`ui.sharin.SafetyEngineerWorkAreaJPanel`, `ui.sharin.ReportDefectJPanel` and `ui.sharin.RecallManagerWorkAreaJPanel` show every pattern you need:
- **list requests:** `populateTable()`, with the request object in column 0
- **open a screen and go back:** CardLayout, with the Back button refreshing the screen underneath
- **validate a form:** `validateForm()` returns false after the first message
- **send a request:** put the same object in both queues
- **receive one:** "Assign to Me", then a status change

The README has copy-paste code for each pattern. **Layout style to match:** Absolute Layout, title in Tahoma 24 bold at (80, 40), header labels at y = 100 / 130 / 160, then a table at about (80, 200), and buttons below it.

### Sending and receiving (the pattern every screen uses)

```java
// SEND
PartsOrderRequest order = new PartsOrderRequest();        // constructor sets the first status
order.setOrderId(system.nextId("PO"));
// ... set fields ...
order.setMessage("short description shown in tables");
Organization production = system.findOrganization(Organization.Type.Production);
order.setSender(account);
account.getWorkQueue().getWorkRequestList().add(order);     // sender can follow it
production.getWorkQueue().getWorkRequestList().add(order);  // receiver can work on it

// RECEIVE (from a table row)
WorkRequest request = (WorkRequest) table.getValueAt(selectedRow, 0);
if (request.getReceiver() == null) { request.setReceiver(account); }   // "Assign to Me"
((PartsOrderRequest) request).setStatus(PartsOrderRequest.Status.Accepted);
```

An organization's queue can hold several request types (Production holds PartsOrders and QualityInspections), so filter with `instanceof` when filling a table.

---

## 5. The 8 request classes (`Business.WorkQueue`, frozen)

All extend the template's `WorkRequest`:
- **Fields:** `message`, `sender`, `receiver`, `status` (String), `requestDate`, `resolveDate`.
- **Status:** each class has a nested `Status` enum, and its constructor sets the first status.
- **Resolve date:** set automatically when a request reaches a final status.
- **toString():** returns the request's ID.

| # | Class | From → To | Scope | Status flow (final in **bold**) | Extra fields and methods |
|---|---|---|---|---|---|
| 1 | `DefectReportRequest` | Safety Engineer → Sharin Recall Operations | cross-org | Submitted → Under Review → **Recall Approved** / **Rejected** | reportId, partNumber, partName, defectDescription, severity (Low/Medium/High/Critical), affectedModel, modelYearFrom, modelYearTo |
| 2 | `RecallNoticeRequest` | Recall Manager → Liberty Service Department | cross-enterprise | Issued → Acknowledged → Repairs In Progress → **Closed** | recallCampaignId, defectReport, affectedVins (ArrayList<String>), remedyInstructions, repairDeadline, vehiclesRepaired; `addRepairedVehicle()` |
| 3 | `PartsOrderRequest` | Recall Manager → Norte Production | cross-enterprise | Ordered → Accepted → In Production → Shipped → **Delivered** / **Rejected** | orderId, recallNotice, partNumber, quantity, unitPrice, shipToDealer, neededBy; `getTotalCost()` |
| 4 | `QualityInspectionRequest` | Production Planner → Quality Inspector (same org) | within org | Requested → Inspecting → **Passed** / **Failed** | batchNumber, partsOrder, sampleSize, defectsFound, passed (`isPassed()`), inspectorNotes |
| 5 | `ShipmentRequest` | Production Planner → Norte Logistics | cross-org | Ready → Picked Up → In Transit → **Delivered** | shipmentId, partsOrder, batchNumber, carrier, trackingNumber, destinationDealer, deliveredDate |
| 6 | `RepairOrderRequest` | Service Advisor → Service Technician (same org) | within org | Scheduled → In Repair → **Completed** | repairOrderId, recallNotice, vin, customerName, laborHours, technicianNotes |
| 7 | `WarrantyClaimRequest` | Service Advisor → Liberty Warranty & Claims | cross-org | Submitted → Under Review → **Approved** / **Rejected** | claimId, repairOrder, laborCost, partsCost; `getTotal()` |
| 8 | `ReimbursementRequest` | Claims Processor → Sharin Recall Operations | cross-enterprise | Submitted → Under Review → Approved → **Paid** / **Rejected** | invoiceNumber, recallCampaignId, claims (ArrayList<WarrantyClaimRequest>), amount, paidDate; `addClaim(claim)` adds the claim and its total to `amount` |

**Automatic updates built into `setStatus(Status)`, so screens must not repeat them:**
- **Shipment Picked Up:** the linked PartsOrder becomes **Shipped**.
- **Shipment Delivered:** it sets `deliveredDate`, and the linked PartsOrder becomes **Delivered**.
- **RepairOrder Completed:** it calls `recallNotice.addRepairedVehicle()`. The recall moves to **Repairs In Progress**, and to **Closed** when vehiclesRepaired equals the number of affected VINs.
- **QualityInspection Passed or Failed:** it sets `passed` to true or false.
- **Reimbursement Paid:** it sets `paidDate`.

**Failed inspection:** the parts order stays In Production, and the planner sends a new QualityInspection for the reworked batch (a new batch number).

### Seeded sample data (what each queue holds on first run)

| Queue | Requests |
|---|---|
| Sharin · Recall Operations | DR-1001 Recall Approved, INV-1012 **Submitted (waiting)**, DR-1013 Recall Approved, DR-1016 **Submitted (waiting)** |
| Norte · Production | PO-1003 In Production, BT-1004 Passed, BT-1005 **Requested (waiting)**, PO-1015 **Ordered (waiting)** |
| Norte · Logistics | SH-1006 **Ready (waiting)** (ships PO-1003, batch BT-1004) |
| Liberty · Service Department | RC-1002 Repairs In Progress (2 of 4 cars repaired), RO-1007 Completed, RO-1008 Completed, RO-1009 **Scheduled (waiting)**, RC-1014 **Issued (waiting)** |
| Liberty · Warranty & Claims | WC-1010 Approved, WC-1011 **Submitted (waiting)** |

Recall 1 (RC-1002) is a Critical airbag inflator defect on the 2021–2023 Sharin Kaze; its affected VINs are `JSR4C5A10RK000101` to `…104`. Recall 2 (RC-1014) is a High-severity brake hose defect on the 2022–2024 Sharin Hoshi; its VINs are `JSR7H2B34PK000201` to `…203`. The sample VINs are fake: they follow the real format (17 characters, no I, O or Q) but will not decode at NHTSA.

---

## 6. Norte Parts owner

**Package:** `ui.norte`, plus a new `Business.Report` package and a `ui.reports` package (both yours).

### Screens (8 + RecallReports)

| Role | Screen | What it does |
|---|---|---|
| Production Planner | `ProductionPlannerWorkAreaJPanel` (exists) | Table of the Production queue (PartsOrders and the planner's QualityInspections), with buttons that open the screens below |
| | `ProcessPartsOrderJPanel` | Assign to Me on a PartsOrder; move it Ordered → Accepted → In Production, or Rejected |
| | `RequestInspectionJPanel` | For an In Production order: create a `QualityInspectionRequest` (batchNumber from `nextId("BT")`, partsOrder, sampleSize) and send it to the **same** Production organization |
| | `RequestShipmentJPanel` | Only for an order that has an inspection with status **Passed**: create a `ShipmentRequest` (`nextId("SH")`, partsOrder, batchNumber, carrier, destinationDealer = order's shipToDealer) and send it to `findOrganization(Organization.Type.Logistics)` |
| Quality Inspector | `QualityInspectorWorkAreaJPanel` (exists) | Table of QualityInspectionRequests in Production |
| | `InspectBatchJPanel` | Assign to Me, then Inspecting; enter defectsFound (0 to sampleSize) and notes; set **Passed** or **Failed** |
| Shipping Coordinator | `ShippingCoordinatorWorkAreaJPanel` (exists) | Table of the Logistics queue |
| | `ProcessShipmentJPanel` | Assign to Me; enter carrier and tracking number; move Ready → Picked Up → In Transit → Delivered. **On Delivered, also add the same ShipmentRequest to Liberty's Service Department queue:** `system.findOrganization(Organization.Type.ServiceDepartment).getWorkQueue().getWorkRequestList().add(shipment)`. This is how the dealer learns the parts arrived. |

### Requests
- **Sends:** QualityInspection, Shipment.
- **Processes:** PartsOrder, QualityInspection, Shipment.

### Platform feature: the reports module
- **`Business.Report.ReportService`** (from the UML):
  - `countByStatus(WorkQueue)` returns `Map<String, Integer>`
  - `recallCompletion(RecallNoticeRequest)` returns vehiclesRepaired / affectedVins.size() as a double (return 0 when there are no VINs)
  - `openRequestsByOrganization(Network)` returns `Map<String, Integer>`, the number of requests without a resolve date in each organization
  - `reimbursementTotal(Enterprise)` returns the total `amount` of Paid ReimbursementRequests in that enterprise's organizations
- **`ui.reports.RecallReportsJPanel(userProcessContainer, system)`**: summary tables for these four reports, plus parts orders by status and reimbursement totals per dealer.
- **Coordinate with the Sharin owner,** who adds a "Reports" button to `RecallManagerWorkAreaJPanel` that opens it. It may also be added to the System Admin work area.

### Done when
production.planner, quality.inspector and shipping.coord can take PO-1015 from Ordered through Delivered. That includes one Failed inspection followed by a Passed one. The shipment then shows up in `service.advisor`'s queue, and RecallReports shows correct numbers.

---

## 7. Liberty Auto Group owner

**Package:** `ui.liberty`, plus a new `Business.Vin` package and a new `Business.FakerDataGenerator` class (all yours).

### Screens (9)

| Role | Screen | What it does |
|---|---|---|
| Service Advisor | `ServiceAdvisorWorkAreaJPanel` (exists) | Table of the Service Department queue (RecallNotices, delivered Shipments, RepairOrders), with buttons for the screens below |
| | `RecallNoticesJPanel` | Assign to Me on a RecallNotice, then **Acknowledged**. Show its affected VINs, remedy instructions, deadline and progress (repaired / affected). Delivered Shipments in the queue show that parts have arrived. |
| | `CreateRepairOrderJPanel` | Pick an Acknowledged recall. Enter a VIN that is in that recall's `affectedVins` and has no repair order yet. Look the VIN up (see below), then create a `RepairOrderRequest` (`nextId("RO")`, recallNotice, vin, customerName) and send it to the **same** Service Department |
| | `FileWarrantyClaimJPanel` | Only for a **Completed** repair order: create a `WarrantyClaimRequest` (`nextId("WC")`, repairOrder, laborCost, partsCost) and send it to `findOrganization(Organization.Type.WarrantyClaims)` |
| Service Technician | `ServiceTechnicianWorkAreaJPanel` (exists) | Table of RepairOrderRequests |
| | `ProcessRepairJPanel` | Assign to Me; Scheduled → In Repair → Completed; enter laborHours (> 0) and notes. Completing it updates the recall automatically. |
| Claims Processor | `ClaimsProcessorWorkAreaJPanel` (exists) | Table of the Warranty & Claims queue |
| | `ReviewClaimJPanel` | Assign to Me; Submitted → Under Review → Approved / Rejected |
| | `RequestReimbursementJPanel` | Choose a recall campaign. Add its **Approved** claims that aren't in any reimbursement yet with `addClaim()` (`nextId("INV")`, recallCampaignId), then send to `findOrganization(Organization.Type.RecallOperations)` |

### Requests
- **Sends:** RepairOrder, WarrantyClaim, Reimbursement.
- **Processes:** RecallNotice, RepairOrder, WarrantyClaim. Also receives delivered Shipments as "parts arrived".

### Platform feature 1: VIN lookup (advanced feature)
- **`Business.Vin.VehicleInfo`:** fields `vin`, `make`, `model`, `modelYear` (int) and `enteredManually` (boolean).
- **`Business.Vin.VinLookupService`:**
  - **`isValidVin(vin)`:** true for 17 characters, letters and digits only, no I, O or Q.
  - **`decodeVin(vin)`:** calls the free NHTSA vPIC API, `https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/<VIN>?format=json` (no key needed). Use Java's built-in `java.net.http.HttpClient` with a **5-second timeout**, and read `Make`, `Model` and `ModelYear` from the first item in `Results` with simple string searching (no JSON library). It returns **null** on any error, timeout or blank `Make`.
- **Fallback:** when `decodeVin` returns null, `CreateRepairOrderJPanel` shows a message and lets the advisor type the make, model and year (`enteredManually = true`), so the demo never gets stuck.
- **Important:** the seeded recall VINs are fake and will always use the fallback. To demo a real lookup, add a real VIN to a recall's affected VINs, or test with a well-known example such as `1HGCM82633A004352`.

### Platform feature 2: Faker test data
- **`Business.FakerDataGenerator`** uses DataFaker 2.7.0 (`import net.datafaker.Faker;`). It adds volume data on top of the fixed seed data, for example:
  - more defect reports and a third recall with 10–20 VINs
  - repairs and claims in every status, with customer names from Faker
- Build it with the same `sendRequest` pattern as `ConfigureASystem`, so that ReportService has realistic numbers.
- `ConfigureASystem` is shared, so connect it with **one line** (`FakerDataGenerator.generate(system);` at the end of `configure()`) in a small PR the team knows about.

### Done when
service.advisor, service.tech and claims.processor can take RC-1014 from Issued through a Completed repair, an Approved claim and a Submitted reimbursement. The reimbursement then appears in `recall.manager`'s queue, the VIN lookup works for a real VIN and falls back cleanly for a fake one, and the Faker data loads on first run.

---

## 8. Sharin Motors owner (for reference)

- **Package:** `ui.sharin`. The three example screens already exist.
- **Screens to add:**
  - DefectStatus
  - ReviewDefect (Under Review → Recall Approved / Rejected)
  - LaunchRecall: from an approved defect, create a RecallNotice to Liberty and a PartsOrder to Norte
  - ReviewReimbursement (Under Review → Approved → Paid / Rejected)
  - the Reports button
- **Requests:** sends DefectReport, RecallNotice, PartsOrder; processes DefectReport and Reimbursement.
- **Platform feature: strong-password login and admin CRUD fixes:**
  - a PasswordValidator with `isStrong(password)` and `problems(password)`: 8+ characters with an upper case letter, a lower case letter, a digit and a symbol
  - used in ManageUserAccount and ManageEnterpriseAdmin
  - those screens call `checkIfUserIsUnique()`
  - Manage Organization offers only the organization types that belong to that enterprise

---

## 9. Known gaps and open items

- **Screens to rebuild in the designer (Christopher):** the Phase 1 screens were generated as code. They will be rebuilt in the NetBeans designer with the same component and handler names. Don't depend on their exact layout.
- **Employee details for validation:** `Employee` only has `name` and `id`. The assignment asks for form validation of email, name and age, so the team should decide who adds `email`, `phone` and `age` to `Employee`. It's a shared file, so it needs a small PR.
- **Template ID counters:** `Employee` and `Organization` IDs use static counters that restart at 1 after the app reloads from `Databank.db4o`. Request IDs don't have this problem, because they use `system.nextId()`.
- **Multiple enterprises of one type:** routing assumes one enterprise of each type. If a second carmaker is ever added, requests must use `findOrganization(enterprise, type)`.

---

## 10. Testing checklist for every PR

- [ ] Delete `Databank.db4o`, then Clean and Build: no errors
- [ ] Log in as each of your roles (password `Demo@2025`): the work area opens and the seeded requests appear
- [ ] Run your part of the chain using the seeded requests
- [ ] Bad input and no-row-selected show a message; nothing appears in the Output window
- [ ] Log out and back in: changes are still there (saved to `Databank.db4o`)
- [ ] Check that you didn't change any file outside your packages. If you had to, list it under "Shared files changed" in the PR
