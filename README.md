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
