# ThreeRolesOneGoal---Final
Hemanth Bezawada, Christopher Ogden and Luke Tomlinson INFO5100 Final Project - Fall 2026

## Global Vehicle Safety Network

One network linking three enterprises in three countries:

- **Sharin Motors** (carmaker, Japan): Quality & Safety, Recall Operations
- **Norte Parts** (parts supplier, Mexico): Production, Logistics
- **Liberty Auto Group** (dealer network, USA): Service Department, Warranty & Claims

## Demo logins

Every account's password is `Demo@2025`. Any new login made on the admin screens needs a strong password and a username no one else has (see [Administration](#administration-all-enterprises)).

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
| `Business.Vehicle` | Every car Sharin Motors built (VIN, model, model year) | Sharin owner |
| `Business.UserAccount.PasswordValidator` | The strong password check for every new login | Sharin owner (platform feature) |
| `Business.InputValidator` | Shared form checks: usernames, names, part numbers, money amounts and text length | Sharin owner |
| `ui.MainJFrame`, `ui.Theme`, `ui.WelcomeJPanel` | Main window, app-wide color theme and start page | Shared, Sharin owner |
| `ui.SystemAdminWorkArea`, `ui.AdministrativeRole` | System Admin and Enterprise Admin screens | Shared, Sharin owner |
| `ui.sharin` | Sharin Motors screens | Sharin owner |
| `ui.norte` | Norte Parts screens | Norte owner |
| `Business.Report`, `ui.reports` | ReportService and the Recall Reports screen | Norte owner (platform feature) |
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

## Documents

Everything submitted with the project is in `docs/`:

| File | What it is |
|---|---|
| [`Project_Proposal.pdf`](docs/Project_Proposal.pdf) | Project proposal |
| [`Global_Vehicle_Safety_Network.pptx`](docs/Global_Vehicle_Safety_Network.pptx) ([PDF](docs/Global_Vehicle_Safety_Network.pdf)) | Presentation slides |
| [`UML_Class_Diagram.pdf`](docs/UML_Class_Diagram.pdf) | UML class diagram (structure, work requests, recall flow) |
| [`Component_Diagram.pdf`](docs/Component_Diagram.pdf) | High-level component diagram |

## Theme and start page

- **Theme:** `ui.Theme.apply()` runs once at the start of `MainJFrame.main()`, before the Nimbus look and feel is turned on. It sets the shared Nimbus colors (light grey background, navy controls, blue selected rows and an amber outline on the field being typed in), so every screen and message box uses the same look without any screen setting its own colors.
- **Sign-in bar:** the login panel on the left is dark blue with white labels.
- **Start page:** `ui.WelcomeJPanel` shows the app's name and a sedan picture when the app opens and again after logout (`MainJFrame.showWelcome()`). Its background matches the picture's near-white background.
- **Changing the picture:** replace `src/main/resources/images/sedan-wireframe.png` with a PNG about 1,100 pixels wide and keep the same file name, then Clean and Build. The start page will not open if the file is missing or renamed.

## Sharin Motors (carmaker, Japan)

Owner: Christopher Ogden (NUID 003959375). Package `ui.sharin`, plus `Business.Vehicle`, `Business.UserAccount.PasswordValidator`, `Business.InputValidator`, the theme and start page (`ui.Theme`, `ui.WelcomeJPanel`) and the admin screens in `ui.SystemAdminWorkArea` and `ui.AdministrativeRole`.

Sharin starts every recall and closes it: its engineers find the defect, its recall office decides, tells the dealer which cars to fix, orders the parts from Norte, and finally pays the dealer back for the repairs.

| Role | Login | Screens | What they do |
|---|---|---|---|
| Safety Engineer | `safety.engineer` | Work area, Report Defect, Defect Status | Reports a defective part to Recall Operations and follows each report to its decision, including the recall launched from it and how many cars have been repaired |
| Recall Manager | `recall.manager` | Work area, Review Defect, Launch Recall, Review Reimbursement, Recall Reports | Reviews defect reports, launches recalls (recall notice to Liberty + parts order to Norte) and reviews and pays Liberty's reimbursement invoices |

- **Sends:** DefectReport (Quality & Safety to Recall Operations, cross-organization), RecallNotice (to Liberty's Service Department, cross-enterprise), PartsOrder (to Norte's Production, cross-enterprise)
- **Processes:** DefectReport (Submitted > Under Review > Recall Approved or Rejected) and Reimbursement from Liberty (Submitted > Under Review > Approved > Paid, or Rejected)

### Sharin screens

| Screen | What it does |
|---|---|
| **Safety Engineer work area** | Lists every defect report the engineer sent with its status and reviewer. Report Defect and View Details open the next screens |
| **Report Defect** | Part number, part name, description, severity (Low to Critical), car model (picked from Sharin's models) and model years. Sends a DefectReport (`DR-`) to Recall Operations |
| **Defect Status** | One report's details and decision, and the recall launched from it with its repair progress (for example 2 of 4 cars repaired) |
| **Recall Manager work area** | One queue for defect reports and dealer invoices. Assign to Me confirms and says what to do next; Start Review moves a defect report to Under Review after listing similar reports. Reports opens Norte's Recall Reports screen |
| **Review Defect** | Approve Recall or Reject, each with a confirmation |
| **Launch Recall** | Picks an approved defect without a recall (its description is shown) and the dealer. The VINs are filled in with every Sharin car the defect covers and can be edited. Sends the RecallNotice (`RC-`) and the PartsOrder (`PO-`) in one step |
| **Review Reimbursement** | Checks every warranty claim on a dealer's invoice, then Approve, Mark Paid or Reject |

### Walkthrough with the seed data

Delete `Databank.db4o` first so the IDs below match.

1. `safety.engineer` > select DR-1001 > View Details: recall RC-1002 for the driver airbag inflator, 2 of 4 cars repaired.
2. `recall.manager` > select DR-1016 (fuel pump relay, Sharin Kaze 2023-2024) > Assign to Me > Start Review. The confirmation lists DR-1001 as a similar report (same model, overlapping years) > Yes. DR-1016 is now Under Review.
3. Review Defect > Approve Recall > Yes > Back.
4. Launch Recall > DR-1016 is picked, its description is shown and 7 Sharin Kaze VINs are filled in with quantity 7. Dealer Liberty Auto Group, repair instructions, 60 days, unit price 18.40, parts needed in 21 days > Launch Recall > Yes. On fresh data this creates RC-1042 and PO-1043.
5. `service.advisor` > Recall Notices: RC-1042 is listed, 0 of 7 repaired. The parts order is in Norte Production's queue as Ordered.
6. `recall.manager` > select INV-1012 > Assign to Me (it goes straight to Under Review) > Review Reimbursement: claim WC-1010 for $305.50 shows OK and "All checks passed" > Approve > Yes > Mark Paid > Yes.
7. `claims.processor`: INV-1012 shows Paid with today's date.

### Rules and checks

- **Report Defect:**
  - Every field is required. Part number: 3 to 20 letters, digits and hyphens (for example `SM-FP-3305`). Part name: 2 to 60 characters starting with a letter. Description: at most 500 characters.
  - Affected Model is a drop-down of the models in Sharin's list of cars, so a recall can always find the cars a defect covers.
  - Model years must fall inside the years that model was built (for example 2019 to 2025), and To cannot be before From.
- **Assign before deciding:** a request must be assigned to you before you can review, approve, reject or pay it, and only the next status is allowed.
- **Similar-report check (Start Review):** before a report goes Under Review, the Recall Manager sees every other report on the same part (number or name) or the same model with overlapping years, with its status and any recall it already has, so one problem never gets two recalls.
- **Launch Recall:**
  - Only Recall Approved defects without a recall are offered.
  - Each VIN must be valid (`VinLookupService.isValidVin`), listed once, a car Sharin built, and the model and a model year the defect covers.
  - Repair instructions are required (at most 500 characters), and the replacement part number follows the same rule as on Report Defect.
  - Repair deadline 1 to 365 days. Parts quantity at least one per car (at most 10,000). Unit price is a dollar amount with up to 2 decimals (for example `42.75`; `NaN`, `1e3` and `18.405` are refused), more than 0 and at most 10,000. The parts must be needed before the repair deadline.
- **Review Reimbursement:** each claim must be approved by the dealer, for a completed repair, on the same recall, for a car in the recall, and not already on another invoice that was not rejected. The invoice amount must equal the claims total. An invoice with any problem cannot be approved; Mark Paid only after Approve; Reject only while Under Review.

### Sharin's list of cars (`Business.Vehicle`)

`EcoSystem.getVehicleDirectory()` holds every car Sharin built. `ConfigureASystem` adds 84 sample cars (three of each model, Kaze, Hoshi, Umi and Sora, for every year from 2019 to 2025) and the Sharin cars in the sample recalls. Each sample VIN is `JSR` (Sharin), the model's code, a check digit, the model-year letter, the plant `K` and a serial number: `JSR4C5A10PK500013` is a 2023 Sharin Kaze. `findVehicles(model, yearFrom, yearTo)` gives Launch Recall its list of cars.

This list was added to `EcoSystem`, so delete `Databank.db4o` after pulling it. An older file still opens, but the list is empty and every VIN is refused as "not a car built by Sharin Motors".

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

## Norte Parts (parts supplier, Mexico)

Owner: Luke Tomlinson (NUID 003989857). Package `ui.norte`, plus `Business.Report` and `ui.reports`.

Norte makes the replacement parts for every recall. Its planners take Sharin's parts order into production, its inspector checks each batch before it can leave, and its shipping office delivers the passed batches to the dealer named on the order.

| Role | Login | Screens | What they do |
|---|---|---|---|
| Production Planner | `production.planner` | Work area, Process Parts Order, Request Inspection, Request Shipment | Accepts or rejects Sharin's parts orders, starts production, sends each batch to Quality and ships the batches that passed |
| Quality Inspector | `quality.inspector` | Work area, Inspect Batch | Inspects a sample of each batch and passes or fails it. Only a passed batch can be shipped |
| Shipping Coordinator | `shipping.coord` | Work area, Process Shipment | Records the carrier and tracking number and moves each shipment to Delivered, which tells Liberty the parts have arrived |

- **Sends:** QualityInspection (Production to the Quality Inspector, `BT-`), Shipment (Production to Logistics, cross-organization, `SH-`)
- **Processes:** PartsOrder from Sharin (Ordered > Accepted > In Production > Shipped > Delivered, or Rejected), QualityInspection (Requested > Inspecting > Passed or Failed), Shipment (Ready > Picked Up > In Transit > Delivered)
- **Delivers to Liberty:** a delivered shipment is added to Liberty's Service Department queue, so the recall shows "Parts Arrived"
- **Linked statuses:** a shipment that is Picked Up moves its parts order to Shipped, and a Delivered shipment moves it to Delivered (done inside `ShipmentRequest.setStatus`)

### Norte screens

| Screen | What it does |
|---|---|
| **Production Planner work area** | One table for parts orders and the inspection batches sent for them, with type, assignee and status. Process Order, Request Inspection, Request Shipment and Refresh |
| **Process Parts Order** | Part, quantity, unit price, dealer and need-by date. Assign to Me, then Accept, Start Production, or Reject (with a confirmation). Only the button for the next step is enabled, and a hint says what to do next |
| **Request Inspection** | Sends one batch of an In Production order to Quality with a sample size and a message. Creates a new `BT-` batch number |
| **Request Shipment** | Lists only this order's batches that Passed and have not been shipped yet. Sends a Shipment (`SH-`) with the carrier to Logistics, addressed to the order's dealer |
| **Quality Inspector work area** | Every batch with its parts order, sample size, assignee and status. Inspect opens the batch |
| **Inspect Batch** | Assign to Me > Start Inspecting > enter defects found and notes > Mark Passed or Mark Failed (with a confirmation). The fields lock once the batch is decided |
| **Shipping Coordinator work area** | Every shipment with its parts order, batch, destination dealer, assignee and status. Process Shipment opens it |
| **Process Shipment** | Assign to Me > carrier and tracking number > Picked Up > In Transit > Delivered (with a confirmation) |

### Walkthrough with the seed parts order PO-1015

Delete `Databank.db4o` first so the IDs below match. PO-1015 is Sharin's order for 6 brake hoses (recall RC-1014), waiting as Ordered.

1. `production.planner` > select PO-1015 > Process Order > Assign to Me > Accept > Start Production > Back. PO-1015 is In Production.
2. Request Inspection > sample size 2 > Send. A new batch (`BT-`) shows in the table as Requested.
3. `quality.inspector` > select the batch > Inspect > Assign to Me > Start Inspecting > defects found 1, notes "Crimp fitting cracked" > Mark Failed > Yes.
4. `production.planner` > PO-1015 > Request Inspection again for a second batch > Send. `quality.inspector` > Inspect > Assign to Me > Start Inspecting > defects found 0 > Mark Passed.
5. `production.planner` > PO-1015 > Request Shipment: only the passed batch is offered (the failed one never is) > carrier `Pacific Freight Lines` > Send.
6. `shipping.coord` > select the new shipment > Process Shipment > Assign to Me > tracking number > Picked Up (PO-1015 is now Shipped) > In Transit > Delivered > Yes. PO-1015 is now Delivered.
7. `service.advisor` > Recall Notices: RC-1014 shows the parts have arrived.

The seed data also has PO-1003 In Production with batch BT-1004 Passed, batch BT-1005 waiting for the Quality Inspector, and shipment SH-1006 Ready for the Shipping Coordinator, so every Norte screen has something to work on.

### Rules and checks

- Every table button checks that a row is selected first.
- **Assign before acting:** a request must be assigned to you before you can change it, and only the next status is allowed. A request assigned to someone else is read only.
- **Parts orders:** Accept only from Ordered, Start Production only after Accept, Reject only before production starts.
- **Inspection:** only an In Production order can be sent. Sample size is a whole number from 1 to the order quantity. Defects found is a whole number from 0 to the sample size. A batch can only pass with 0 defects found; failing a batch needs notes and a confirmation.
- **Shipping:** only an In Production order can be shipped, only a Passed batch can go, and a batch can only be shipped once. Carrier and tracking number are required before Picked Up. Delivered asks you to confirm.

### Recall Reports (platform feature)

`Business.Report.ReportService` turns the work queues into numbers, and `ui.reports.RecallReportsJPanel(userProcessContainer, system)` shows them in four tables. It opens from the Reports button on the Recall Manager work area; Refresh reloads the numbers.

| Table | Built from |
|---|---|
| **Recall Progress** | Every recall with cars repaired, cars affected and % done: `recallCompletion(recall)` is repaired / affected VINs, and 0 when a recall has no VINs |
| **Parts Ordered By Status** | `countByStatus(workQueue)` on the parts orders in Norte's Production queue (inspection batches are left out) |
| **Open Requests By Organization** | `openRequestsByOrganization(network)` counts the requests with no resolve date in each organization, and `unassignedRequestsByOrganization(network)` how many of those nobody has taken yet |
| **Reimbursements Paid** | `reimbursementTotal(enterprise)` adds up the Paid invoices each dealer sent to Sharin |

## Administration (all enterprises)

Built by Christopher Ogden (NUID 003959375). The admin screens are shared by all three enterprises.

### Logins and passwords

`Business.UserAccount.PasswordValidator` checks every new password: at least 8 characters, an upper case letter, a lower case letter, a digit and a symbol (`Demo@2025` passes). `isStrong(password)` says yes or no, and `problems(password)` lists what is missing, which the screen shows in its message.

Usernames on Manage User Accounts and Manage Enterprise Admins must be 3 to 30 letters, digits, dots, hyphens or underscores (for example `aiko.admin`), with no spaces, and not used anywhere else in the system (`EcoSystem.checkIfUserIsUnique`), across every enterprise and the System Admin.

Names are checked too (`Business.InputValidator`), on Add and Update:

- **Network and enterprise names:** 2 to 50 characters, starting with a letter or digit, using letters, digits, spaces and `& . ' -`, and containing at least one letter (`Asia & Pacific Network` passes; `!!!` and `2026` do not).
- **Enterprise admin names:** a person's name: letters, spaces and `. ' -`, 2 to 40 characters (`12345` is refused).

### Create, Read, Update and Delete

Every admin screen has a table and Add, Update, Delete and Clear buttons. Click a row to load it into the form. Update and Delete ask for confirmation, and nothing that is still in use can be deleted.

| Screen | Who | Update | Delete |
|---|---|---|---|
| Manage Networks | `sysadmin` | Rename (no blank or duplicate names) | Only a network with no enterprises |
| Manage Enterprises | `sysadmin` | Rename; the network and type stay the same | Only an enterprise with no organizations (its admin logins go with it) |
| Manage Enterprise Admins | `sysadmin` | Name, and the password if one is typed (must be strong); the username and enterprise stay the same | Never an enterprise's last admin |
| Manage Organizations | Enterprise Admin | None: an organization is its type, and requests find organizations by type | Only an empty organization (no employees, logins or requests) |
| Manage Employees | Enterprise Admin | Name, email, phone and age, with the same checks as Add; an employee stays in their organization | Only an employee without a login |
| Manage User Accounts | Enterprise Admin | Role and password; a login with requests keeps its role | Only a login with no requests (sent or assigned); the employee stays |

- **Organization types:** each enterprise only offers its own two types (`Enterprise.getSupportedOrganizationTypes()`) and can have one of each, because requests are sent to the first organization of a type.
- **Work areas:** the System Admin work area shows a tree of every network, enterprise and organization and a summary (networks, enterprises, organizations, user accounts, requests). The Enterprise Admin work area shows the enterprise's type and a summary of its organizations, employees, logins and requests. Both refresh when you come back from a Manage screen.
- **Employees:** the email, phone and age fields and their checks are Hemanth's; the Login column, Update and Delete were added on top.
