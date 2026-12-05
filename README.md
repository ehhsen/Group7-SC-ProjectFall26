# Group7-SC-ProjectFall26


# Scholarship Management System

**Course:** CS-322 Software Construction  
**University:** Quaid-i-Azam University, Islamabad  
**Team Members:** Mohammad Khizar & Ahsan Ali  
**Supervisor:** Dr. Onaiza Maqbool

The SRS document for this project is available in this repository.

## MVC communication and responsibilities

The project uses the **Controller as the communication point** between a screen (View), application actions, and stored data (Model/repository). Views do not make SQL calls. They send user actions to a Controller through a listener/callback; the Controller calls the repository and returns data or an operation result for the View to display.

Typical advertisement submission flow:

1. `AdvertiseScholarshipView` reads the form and calls `ScholarshipAdvertisementInputValidatorView.validate(...)` once to check required fields, selections, text limits, and dates.
2. Its `submitAdvertisement()` method creates a `ScholarshipAdvertisementModel` from valid values and calls the View's `SubmitListener`.
3. `AdvertiseScholarshipController.publish(...)` applies the publication state and calls `ScholarshipAdvertisementRepository.save(...)`.
4. `JdbcScholarshipAdvertisementRepository` persists the Model. The Controller returns an error or success result; the View displays it.

For reads and other actions, the same direction applies: a View callback requests a load/change, the Controller coordinates the repository and Model, and the View renders the returned Models or operation result. The list and management screens use Controller callbacks for refreshes as well as button actions. Filtering and table rendering remain View responsibilities.

### Controller for each screen/use case

| Controller | Purpose |
| --- | --- |
| `ScholarshipApplicationController` | Application entry point; creates the shared repository and opens the home screen. |
| `ScholarshipHomeController` | Handles home-screen navigation and opens the relevant use-case Controller. |
| `AdvertiseScholarshipController` | Receives a validated advertisement Model and coordinates publication and saving. |
| `ScholarshipAdvertisementsController` | Loads advertisement Models for the available or previous scholarship list. |
| `ManageScholarshipAdsController` | Coordinates loading, editing, publishing/unpublishing, and deleting advertisements. |
| `ReviewApplicationsController` | Opens the review screen; application-data integration is not implemented yet. |
| `CalculateMeritController` | Loads and filters eligible advertisements before opening merit calculation; application records are not integrated yet. |

### Database connection

`src/database/DatabaseConnection.java` is the single JDBC connection provider. The JDBC repository calls `DatabaseConnection.getConnection()`; this keeps the JDBC URL and credential lookup out of Views, Controllers, and Model objects. It connects to the local MySQL database `scholars_home` and reads `SCHOLARSHOME_DB_USER` and `SCHOLARSHOME_DB_PASSWORD` from the process environment. Set those variables before running the application; the password is not stored in source code.

The `ScholarshipAdvertisementRepository` interface is the storage boundary used by Controllers. `JdbcScholarshipAdvertisementRepository` is the MySQL implementation; `InMemoryScholarshipAdvertisementRepository` is an in-memory implementation for tests or development.

## Naming conventions

- Package names are lowercase and describe a layer: `controller`, `database`, `model`, `repository`, and `view`.
- Public classes and interfaces use `UpperCamelCase`; file names match public class names.
- Model and UI helper names use role suffixes where helpful, such as `ScholarshipAdvertisementModel`, `CalendarDatePickerView`, and `ScholarshipAdvertisementInputValidatorView`.
- Methods and variables use `lowerCamelCase`; constants use `UPPER_SNAKE_CASE`.
- Listener interfaces describe View-to-Controller callbacks; repository interfaces describe the persistence contract.

## GitHub Repository
https://github.com/mkhizar06/Group7-SC-ProjectFall26
