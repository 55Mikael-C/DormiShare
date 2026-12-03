# DormiShare

**CS 2105 – Object-Oriented Programming | Team 10**

A JavaFX desktop app that helps boarding house and dormitory owners track rooms and tenants, split electric and water bills fairly, and print billing statements.

---

## 1. Project Title

**DormiShare: Boarding House and Utility Splitter**

## 2. Project Description

DormiShare is a local desktop application built with Java 21 and JavaFX. A landlord or caretaker organizes a property into **Locations → Rooms → Tenants**, logs the exact electric and water bills received, and lets the program compute how much each tenant owes. The split is based on how many days each tenant actually stayed (days present minus days away) and, for properties with sub-meters, on each room's measured consumption.

Everything is saved to a local JSON file, so no database or internet connection is needed. For each tenant, the app can also generate a printable PDF billing statement showing rent, electric share, water share, and the total amount due.

The interface uses a dark, translucent theme over a looping background video.

## 3. Problem Being Addressed

In many boarding houses and dormitories, the owner receives one electric bill and one water bill for the whole property and divides them among tenants by hand. This is error-prone and often disputed because:

- Tenants move in or out in the middle of a billing period.
- Tenants go home for days or weeks and should not be charged for utilities while away.
- Some properties have sub-meters per room, while others only have the main meter.
- Records are kept in notebooks or chat messages, so computations are hard to verify and statements are hard to produce.

DormiShare replaces this manual process with a consistent, transparent computation and a saved history of every bill.

## 4. Project Objectives

1. Model a boarding house using classes for locations, rooms, tenants, bills, and bill shares, built on a shared `BaseEntity` parent class.
2. Compute each tenant's utility share fairly using tenant-days and, where available, room sub-meter readings.
3. Guarantee that the shares always add up exactly to the bill, to the centavo.
4. Track rent and utility payment status per tenant.
5. Persist all data locally in JSON so nothing is lost when the app closes.
6. Generate a clear PDF statement per tenant.
7. Apply core OOP principles (encapsulation, abstraction, inheritance, polymorphism, composition) in a working application.

## 5. Target Users

- Boarding house and dormitory owners or landlords
- Caretakers or property managers who collect rent and utility payments
- Small apartment and compound owners who rent out multiple rooms or units

## 6. Main Features

- **Location management:** add, edit, and delete properties, and mark whether each has electric and/or water sub-meters.
- **Room management:** set the room name, capacity, monthly rent, and starting meter readings.
- **Tenant management:** record move-in and move-out dates, with a warning when a room is over capacity.
- **Away periods:** record date ranges when a tenant was away. Those days are not billed for utilities.
- **Utility bill logging (electric and water):** enter the period and the exact bill total, with a **live preview** of every tenant's share before saving.
- **Two billing modes (Strategy pattern):**
  - *No sub-meter:* the bill is split by billable tenant-days across the whole property.
  - *Sub-metered:* the bill is split by each room's consumption, then by billable tenant-days among the roommates in that room.
- **Rounding safety:** any centavo difference is added to the largest share, so the total always matches the bill.
- **Overlap warning:** the app asks for confirmation if a bill of the same utility and period already exists.
- **Payment tracking:** per-tenant rent and utility status (Paid or Pending), shown as colored badges and rolled up per room and per location.
- **Bill history:** a Utilities & Bills page listing every logged bill, with details and delete.
- **PDF statements:** a download button next to each tenant exports a statement (rent + electric share + water share = total due).
- **Search and navigation:** a sidebar, breadcrumbs, and a search bar that filters the current table.
- **Slide-over drawer:** all forms open in a side panel so the user never leaves the current table.
- **Dark theme with video background:** translucent dark cards over a muted, looping `.mp4`, running full screen. An **Exit** item in the sidebar saves and closes the app.
- **Safe automatic saving:** every change is written to `dormishare_data.json` through a temp file and an atomic move, so a crash cannot corrupt the data. An unreadable file is backed up as `.corrupt` instead of being deleted.
- **Sample data:** on first launch, the app loads sample locations, rooms, and tenants so it can be explored right away.

## 7. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Main programming language |
| JavaFX (controls, media) | Graphical user interface and background video |
| JavaFX CSS (`DormiShare.css`) | Dark theme styling |
| Gson | Saving and loading data as JSON |
| OpenPDF (`com.lowagie.text`) | Generating PDF statements |
| Maven | Dependency management and building |
| VS Code | Development environment |
| Git / GitHub | Version control and collaboration |

## 8. Team Members and Roles

| Member | Role |
|---|---|
| Mikael Enrico D. Catapang | Project Leader |
| Cyv F. Ramos | Lead Programmer |
| Joseph Arby M. Mercado | Documentation |

## 9. OOP Concepts Demonstrated

### Encapsulation
Every model class (`Location`, `Room`, `Tenant`, `BillRecord`, `TenantBillShare`, `DateRange`, `AppData`) keeps its fields `private` and exposes them only through getters and setters.

### Abstraction
- **Abstract class:** `BaseEntity` declares the abstract method `getDisplayName()`, so every entity must define how it is shown, and it cannot be instantiated on its own.
- **Interface:** `BillingStrategy` defines *what* a billing method must do (`allocate()` and `getName()`) without saying *how*.
- **Service classes** hide the details from the UI: `BillingCalculatorService` (billing), `JsonStorageService` (loading and saving), and `PdfExportService` (building the PDF).

### Inheritance
Two class hierarchies were written for this project:

```
BaseEntity (abstract: id, getDisplayName(), toString())
├── Location
├── Room
├── Tenant
└── BillRecord

BillingStrategy (interface)
└── AbstractBillingStrategy (shared day-counting and helper methods)
    ├── ProratedBillingStrategy
    └── SubMeteredBillingStrategy
```

`BaseEntity` removes the duplicated `id` field and `toString()` code from four classes. `AbstractBillingStrategy` holds the day-counting logic that both billing strategies share.

The project also extends JavaFX and Gson classes: `DormiShareApp extends Application`, `Drawer extends VBox`, `LogBillForm extends VBox`, and `LocalDateAdapter extends TypeAdapter<LocalDate>`.

### Polymorphism
- **Runtime polymorphism (overriding through a parent type):**
  - `BillingCalculatorService.calculate()` asks `strategyFor(location, utility)` for a `BillingStrategy` and calls `allocate()`. It does not know whether it received `ProratedBillingStrategy` or `SubMeteredBillingStrategy`, and the correct version runs at runtime.
  - `BaseEntity.toString()` calls the abstract `getDisplayName()`. JavaFX lists, tables, and combo boxes call `toString()` on `Location`, `Room`, and `Tenant` objects, and each class supplies its own text.
  - `BillingStrategy.getName()` is implemented differently by each strategy.
- **Method overriding (framework):** `start()` in `DormiShareApp`, `updateItem()` in custom `TableCell`s, and `read()` and `write()` in `LocalDateAdapter`.
- **Method overloading:** constructors in `Location`, `Room`, `Tenant`, and `JsonStorageService`.
- **Generics and functional interfaces:** reusable table helpers such as `UiKit.textCol`, `badgeCol`, `occupancyCol`, and `chevronCol` work with any row type through `Function` and `Consumer`.

### Composition / Aggregation
The data is a "has-a" hierarchy: `AppData` has `Location`s, a `Location` has `Room`s and `BillRecord`s, a `Room` has `Tenant`s, a `Tenant` has `DateRange`s, and a `BillRecord` has `TenantBillShare`s. `BillingCalculatorService` also *has* one instance of each billing strategy.

### Enumerations and Records
- `UtilityType` (ELECTRIC, WATER) and `PaymentStatus` (PAID, PENDING) are enums, and `MainView` also uses a private `Level` enum for navigation.
- `PdfExportService.Statement` and `MainView.BillRow` are Java records.

### Separation of Concerns
```
com.DormiShare
├── DormiShareApp.java                  # entry point
├── model/                              # BaseEntity and data classes
├── service/                            # billing strategies, storage, PDF export
├── ui/                                 # JavaFX views and reusable UI helpers
└── util/                               # JSON date adapter
```

## 10. Instructions for Running the Program

### Requirements
- JDK 21 or newer
- Maven (or an IDE with Maven support, such as VS Code with the Java Extension Pack)
- The background video at `src/main/resources/videos/PixelCity by Very Sleepy, via Steam Workshop.mp4` (included in the repository). The app will not start without it.

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/55Mikael-C/DormiShare.git
   cd DormiShare
   ```
2. Build the project:
   ```bash
   mvn clean compile
   ```
3. Run the application:
   ```bash
   mvn javafx:run
   ```
   Alternatively, open the project in VS Code and run `DormiShareApp.java`, the class with the `main` method.
4. On first launch, the app creates `dormishare_data.json` in the working folder with sample data.

### Basic usage
1. Open **Locations** and click **+ New Location** (or use the sample data).
2. Open a location and add rooms with **+ New Room**.
3. Open a room and add tenants with **+ Add Tenant**. Right-click a tenant to manage away dates or toggle payment status.
4. Go back to the room list and click **Log Utility Bill**. Enter the period, the exact bill total, and the meter readings if the property has sub-meters. Review the live preview, then click **Confirm & Save Bills**.
5. Open a room and click the download icon beside a tenant to export their PDF statement.
6. Use **Exit** at the bottom of the sidebar to save and close. The app runs full screen.

> **Tip:** To reset to the sample data, close the app and delete `dormishare_data.json`.

## 11. Sample Screenshots

| Screen | Screenshot |
|---|---|
| Locations list | ![Locations](screenshots/locations.png) |
| Rooms list | ![Rooms](screenshots/rooms.png) |
| Tenants list | ![Tenants](screenshots/tenants.png) |
| Log Utility Bill with live preview | ![Log Bill](screenshots/log-bill.png) |
| Utilities & Bills history | ![Bills](screenshots/bills.png) |
| Generated PDF statement | ![PDF Statement](screenshots/pdf-statement.png) |

## 12. Known Limitations

- **Electric and water only:** other utilities, such as internet, are not supported yet.
- **Single user, local only:** data lives in one JSON file on one computer, with no login, sync, or multi-user access.
- **Simple payment tracking:** rent and utility status are Paid/Pending flags, with no record of payment dates, amounts, or history. Logging a new bill resets the billed tenants' utility status to Pending.
- **No undo for bill deletion:** deleting a bill record does not roll back the rooms' last meter readings.
- **Rent is not prorated:** the statement uses the full monthly rent, even if a tenant moved in or out mid-month.
- **PDF covers only the latest billing period** that includes the tenant, and a bill must already be logged.
- **Meter readings are required for every room** when a utility is sub-metered, and a room that used units but has no tenants blocks the calculation.
- **Video dependency:** the app needs `PixelCity by Very Sleepy, via Steam Workshop.mp4` in its resources and a JavaFX setup that includes the media module.
- **Peso only:** currency and formatting are fixed to Philippine pesos.
- **No automated tests:** the billing logic was verified manually through the UI.

## 13. Future Improvements

- Support more utilities (internet, gas) and a configurable list of bill types.
- Record partial payments, payment dates, and a full payment history with printable receipts.
- Prorate rent for partial months.
- Add a dashboard with unpaid balances and consumption charts.
- Allow editing of saved bills, with automatic rollback of meter readings.
- Export statements for all tenants in a room at once, plus a monthly owner report.
- Add JUnit tests for `BillingCalculatorService`.
- Switch money calculations from `double` to `BigDecimal`.
- Add backup and restore, and optional cloud sync.
- Add SMS or email reminders for pending payments.
- Add a light theme toggle and a fallback when the background video is missing.

## 14. Project Contributors

- **Mikael Enrico D. Catapang**: Project Leader
- **Cyv F. Ramos**: Lead Programmer
- **Joseph Arby M. Mercado**: Documentation

**Course:** CS 2105, Object-Oriented Programming
**Team:** Team 10