# Change logs

This log covers changes from `235f63a` (“before testing”) through `cf35b83`
(`origin/main`), including commits `788b0cc` and `cf35b83`.

## Database-backed application state

- Added JSON persistence for users, equipment, and borrowing reports under
  `src/databases/`.
- Added `EquipmentRepository` to load and save each of the 11 equipment types.
- Added `ReportRepository` with report lookup/filtering and persistence support.
- Updated `UserRepository` to use the singular, lowercase files
  `admin.json`, `faculty.json`, and `student.json`, and to save supplied live
  account lists.
- Renamed `JSONRepository` to `JsonRepository` and configured Jackson to
  serialize Java time values, including report dates, as ISO date strings.
- Added Jackson's Java Time module dependency to the project.
- Updated `AppController` to load user, equipment, and report data when the
  application starts, replacing the seeded workspace as the active data source.
- Split state persistence into user, equipment, and report save operations.
  Successful student/faculty registration, borrowing, issuing, returning,
  equipment addition/removal, and logout now save the affected application
  state. Equipment saves use the current in-memory equipment lists.
- Added empty constructors to persisted model classes so Jackson can
  deserialize them. Excluded the computed `maxBorrowDays` getter from JSON.
- Added initial JSON data for admin, faculty, student, all equipment
  categories, and reports. Removed the old empty `Users.json` and
  `Students.json` files.

## Borrowing and report support

- Added a default constructor and setters for report fields needed for JSON
  deserialization.
- Added report repository operations for finding records by ID, borrower, or
  equipment, listing active and overdue reports, adding reports, and saving
  report changes.
- Updated the dashboard and borrowing screens to read their displayed data
  from the controller's loaded application state.
- Added UI error feedback when database writes fail during registration,
  equipment changes, borrowing, returns, or logout.

## Equipment and interface updates

- Changed equipment condition values from `GOOD`, `FAIR`, and `DAMAGED` to
  `WORKING` and `DAMAGED`, updating equipment creation and seeded examples to
  use `WORKING`.
- Expanded equipment category grouping to include extension cords, chargers,
  mice, and VGA adapters as accessories and peripherals.
- Clarified dashboard inventory labels to count individual items rather than
  equipment records.
- Updated the JavaFX application launch path and controller constructors to
  initialize database-backed application state.
