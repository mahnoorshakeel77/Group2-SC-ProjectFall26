# H&M Teams three-tier architecture

## Request flow

`ui -> business -> data -> MySQL`

For reads, data objects return from the data tier through the business tier to the UI. The model classes are located under `business/model` and are shared domain objects, not a separate architectural tier.

## Tiers

### Presentation tier: `src/hmteams/ui`
Swing frames and panels display information, collect input, and call business controllers. UI layout and behavior are unchanged.

### Business tier: `src/hmteams/business`
Role controllers validate input and apply business rules. Domain models and shared formatting/password utilities are also grouped here. Controllers call data facades rather than JDBC directly.

### Data tier: `src/hmteams/data`
`AdministratorFacade`, `TeacherFacade` and `StudentFacade` execute SQL and map database rows to domain models. `DatabaseConnection` opens JDBC connections, and `DatabaseSupport` provides shared JDBC mapping and BLOB helpers.

## Database connection
Database connection settings and connection behavior remain in `DatabaseConnection`. The URL, username and password can still be configured through the existing `hmteams.db.*` system properties or `HM_TEAMS_DB_*` environment variables.

## Transactions
Creating an assignment and its recipients, creating a material and its attachments/notifications, saving a submission and its files, and saving an account with its profile are grouped in database transactions. A failure rolls the transaction back so related records are not left half-saved.
