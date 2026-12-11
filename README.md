# ThreeRolesOneGoal---Final
Hemanth Bezawada, Christopher Ogden and Luke Tomlinson INFO5100 Final Project - Fall 2026

## Global Vehicle Safety Network

One network linking three enterprises in three countries:

- **Sharin Motors** (carmaker, Japan): Quality & Safety, Recall Operations
- **Norte Parts** (parts supplier, Mexico): Production, Logistics
- **Liberty Auto Group** (dealer network, USA): Service Department, Warranty & Claims

## Demo logins

Every account's password is `Demo@2025`.

| Username | Role | Enterprise · Organization |
|---|---|---|
| `sysadmin` | System Admin | whole system |
| `sharin.admin` | Enterprise Admin | Sharin Motors |
| `norte.admin` | Enterprise Admin | Norte Parts |
| `liberty.admin` | Enterprise Admin | Liberty Auto Group |
| `safety.engineer` | Safety Engineer | Sharin Motors · Quality & Safety |
| `recall.manager` | Recall Manager | Sharin Motors · Recall Operations |
| `production.planner` | Production Planner | Norte Parts · Production |
| `quality.inspector` | Quality Inspector | Norte Parts · Production |
| `shipping.coord` | Shipping Coordinator | Norte Parts · Logistics |
| `service.advisor` | Service Advisor | Liberty Auto Group · Service Department |
| `service.tech` | Service Technician | Liberty Auto Group · Service Department |
| `claims.processor` | Claims Processor | Liberty Auto Group · Warranty & Claims |

After pulling changes to the Business classes, delete `Databank.db4o` in the project folder before running, so the app rebuilds this data.

## How the code is organized

| Package | What goes there | Owner |
|---|---|---|
| `Business.Enterprise`, `Business.Organization`, `Business.Role` | Network structure (shared) | Shared: change only through a small PR |
| `Business.WorkQueue` | The 8 work request classes (shared) | Shared: change only through a small PR |
| `Business.ConfigureASystem` | Starting data and demo logins (shared) | Shared: change only through a small PR |
| `ui.sharin` | Sharin Motors screens | Sharin owner |
| `ui.norte` | Norte Parts screens | Norte owner |
| `ui.liberty` | Liberty Auto Group screens | Liberty owner |

## How to build a screen

The DefectReport flow is the example to copy: `ui.sharin.SafetyEngineerWorkAreaJPanel`, `ui.sharin.ReportDefectJPanel` and `ui.sharin.RecallManagerWorkAreaJPanel`.

1. **Create the screen in your package.** New > JPanel Form. Use the Design view; never edit `initComponents()` by hand.
2. **Constructor.** Work areas receive `(userProcessContainer, account, organization, enterprise, system)`. Other screens receive only what they need. Save each one in a field.
3. **Open another screen** from a button:
   ```java
   NextJPanel next = new NextJPanel(userProcessContainer, account, enterprise, system);
   userProcessContainer.add("NextJPanel", next);
   CardLayout layout = (CardLayout) userProcessContainer.getLayout();
   layout.next(userProcessContainer);
   ```
4. **Go back** and refresh the screen underneath:
   ```java
   userProcessContainer.remove(this);
   Component[] componentArray = userProcessContainer.getComponents();
   Component component = componentArray[componentArray.length - 1];
   MyWorkAreaJPanel workArea = (MyWorkAreaJPanel) component;
   workArea.populateTable();
   CardLayout layout = (CardLayout) userProcessContainer.getLayout();
   layout.previous(userProcessContainer);
   ```
5. **Tables.** Put the request itself in column 0 (it shows its ID), so a button can get it back with `(WorkRequest) table.getValueAt(selectedRow, 0)`. Always check `getSelectedRow() < 0` first and show a message.
6. **Validate every form** before using it and show a `JOptionPane` message for the first problem (see `ReportDefectJPanel.validateForm()`).

## How to send and receive a request

**Send:** create the request, give it an ID and its fields, then put the same object in two queues:

```java
PartsOrderRequest order = new PartsOrderRequest();          // starts as "Ordered"
order.setOrderId(system.nextId("PO"));
// ... set the fields ...
Organization production = system.findOrganization(Organization.Type.Production);
order.setSender(account);
account.getWorkQueue().getWorkRequestList().add(order);      // sender can follow it
production.getWorkQueue().getWorkRequestList().add(order);   // receiver can work on it
```

Use `system.findOrganization(enterprise, Organization.Type.X)` when the request must go to one specific enterprise.

**Receive:** list `organization.getWorkQueue()`, let the user click "Assign to Me" (`request.setReceiver(account)`), then move it on with its own status list:

```java
order.setStatus(PartsOrderRequest.Status.Accepted);
```

Always use the `Status` enum, never a typed string: the enum version also records the resolve date and updates linked requests (a delivered shipment updates its parts order, a completed repair updates its recall).

ID prefixes for `system.nextId()`: DR defect report, RC recall, PO parts order, BT batch, SH shipment, RO repair order, WC warranty claim, INV reimbursement.

## Working in parallel

- Edit only your own `ui` package. Shared classes change only through a small PR the whole team knows about.
- Delete `Databank.db4o` whenever Business classes change, or the app will not start.
- One branch per person (`sharin`, `norte`, `liberty`), created from `main`.

## Component diagram

![Component diagram](docs/component-diagram.png)

The screens in `ui.*` only talk to the Business layer. Every request between organizations goes through `Business.WorkQueue`, `DB4OUtil` saves the whole `EcoSystem` to `Databank.db4o`, and the only network call is the VIN lookup to NHTSA.

## Liberty Auto Group (dealer network, USA)

Owner: Hemanth Bezawada (NUID 002059527). Package `ui.liberty`, plus `Business.Vin` and `Business.FakerDataGenerator`.

| Role | Login | Screens | What they do |
|---|---|---|---|
| Service Advisor | `service.advisor` | Work area, Recall Notices, Create Repair Order, File Warranty Claim | Acknowledges recalls from Sharin, sees when Norte's parts have arrived, opens a repair order for each car (with VIN lookup), files the warranty claim once the repair is done |
| Service Technician | `service.tech` | Work area, Process Repair | Takes a repair, starts it and completes it with labor hours and notes. Completing it counts the car toward the recall |
| Claims Processor | `claims.processor` | Work area, Review Claim, Request Reimbursement | Approves or rejects warranty claims, then bundles a recall's approved claims into one reimbursement request for Sharin |

- **Sends:** RepairOrder (to the technicians), WarrantyClaim (to Warranty & Claims), Reimbursement (to Sharin's Recall Operations)
- **Processes:** RecallNotice, RepairOrder, WarrantyClaim
- **Receives:** delivered Shipments from Norte, shown as "Parts Arrived" on the recall

### Walkthrough with the seed recall RC-1014

1. `service.advisor` > Recall Notices > select RC-1014 > Assign to Me > Acknowledge.
2. Create Repair Order > RC-1014 > VIN `JSR7H2B34PK000201` > Look Up VIN. The seed VINs are made up, so NHTSA doesn't know them and the make, model and year open for typing (Sharin, Hoshi, 2023). Add a customer name and click Create.
3. `service.tech` > select the new repair order > Process Repair > Assign to Me > Start Repair > labor hours and notes > Complete Repair. RC-1014 now shows 1 of 3 cars repaired.
4. `service.advisor` > File Warranty Claim > select the repair > Use Selected Repair (labor is filled in as hours x $120) > parts cost > File Claim.
5. `claims.processor` > Review Claim > Assign to Me > Start Review > Approve. Then Request Reimbursement > RC-1014 > Submit.
6. `recall.manager` now has the reimbursement in Sharin's Recall Operations queue.

### VIN lookup (advanced feature)

`Business.Vin.VinLookupService.decodeVin(vin)` calls the free NHTSA vPIC API (`DecodeVinValues/<VIN>?format=json`) with Java's `HttpClient` and a 5 second timeout, and reads Make, Model and ModelYear from the answer. It returns `null` when the VIN is unknown, the site is down or there is no internet. The screen then lets the advisor type the car details in and marks the repair order "(car details typed in)", so the demo never gets stuck.

The format is checked first (17 letters or digits, no I, O or Q). To see a real lookup, use `1HGCM82633A004352`: it decodes to a 2003 HONDA Accord and is one of the cars in the Faker recall below.

### Test data (DataFaker)

`FakerDataGenerator.generate(system)` runs once, from `ConfigureASystem`, when there is no `Databank.db4o` yet. On top of the seed data it adds:

- 3 more defect reports (Submitted, Under Review, Rejected)
- a third recall, a seat belt pretensioner on the Sharin Sora, with 12 to 19 VINs plus the real one above, and its parts order, passed inspection and delivered shipment
- 10 repair orders for that recall (6 Completed, 2 In Repair, 2 Scheduled) with Faker customer names
- warranty claims in every status, and a Paid reimbursement

It uses `new Random(5100)`, so every first run creates the same data.

### Validation on the Liberty screens

- Every table button checks that a row is selected first.
- VIN: 17 letters or digits with no I, O or Q, must be one of the recall's cars, and only one repair order per car.
- Model year between 1980 and next year. Customer name: letters, spaces, apostrophes, periods and hyphens, up to 60 characters.
- Labor hours more than 0 and at most 24. Technician notes required.
- Labor and parts cost are numbers from 0 to 10,000, and the claim total must be more than 0.
- Status buttons only allow the next step, and only after you assign the request to yourself. Rejecting a claim asks you to confirm.
