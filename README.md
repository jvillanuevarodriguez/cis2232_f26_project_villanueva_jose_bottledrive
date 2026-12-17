# Bottle Drive Log

CIS-2232 Advanced Object-Oriented Programming

## Development Team

| Role | Name |
| --- | --- |
| BA / Business Client | Kay Pitre |
| Developer | Jose Villanueva |
| Project Manager / QA | Joseph LeBlanc |

**Project colour:** Sea green (`#2E8B57`)

## Description

Bottle Drive Log tracks the containers people bring to a fundraising bottle drive. For each donation, you enter the depositor’s name, the date, and the number of small and large containers. The app uses the deposit rate for each size to calculate how much the donation adds to the fundraiser.

You can view, add, edit and delete donations.

## Fields

The `bottle_donation` table stores one row per donation.

| Field | Type | Description |
| --- | --- | --- |
| id | int | Unique donation ID |
| createdDateTime | datetime | When the donation was recorded |
| depositorName | String | Name of the person who donated |
| donationDate | date | Date of the donation |
| smallContainerCount | int | Number of containers under 500 mL |
| largeContainerCount | int | Number of containers of 500 mL or more |
| smallContainerRate | decimal | Deposit per small container |
| largeContainerRate | decimal | Deposit per large container |
| smallRefund | decimal | Refund for small containers |
| largeRefund | decimal | Refund for large containers |
| totalRefund | decimal | Total refund for the donation |
| notes | String | Optional comments |

## Refund Calculation

- Small refund = small container count × small container rate
- Large refund = large container count × large container rate
- Total refund = small refund + large refund

The app rounds each refund to two decimal places. For example, 15 small containers at $0.10 each and 4 large containers at $0.25 each add **$2.50** to the fundraiser.

## Validation Rules

- Enter the depositor’s name and the donation date.
- Counts cannot be negative. Each donation must include at least one container.
- Both deposit rates must be greater than zero.

## Reports

**By date** — Select a start and end date to see all donations in that period, including both dates. A bar chart shows the total refund for each day.

**By depositor** — Enter a name to see that person’s donations and the total amount they contributed.

Both reports appear on screen and are saved as text files in `C:\cis2232\`.

## How to Run

The current version is in `Sprint/Sprint5/bottledrive`. You need JDK 17, Maven (or the Maven bundled with IntelliJ) and MySQL on port 3306, for example through XAMPP.

1. Start MySQL.
2. For a fresh installation, run [createDatabase.sql](Sprint/Sprint5/bottledrive/src/main/resources/db/mysql/createDatabase.sql) once. It creates the `cis2232_bottledrive` database, the `bottle_donation` table and five sample donations. Running it again fails because the table already exists.
3. Make sure `spring.datasource.username` and `spring.datasource.password` in [application.properties](Sprint/Sprint5/bottledrive/src/main/resources/application.properties) match your MySQL account.
4. Open `Sprint/Sprint5/bottledrive` in IntelliJ and run `TheApplication`.
5. Open http://localhost:8080/ and select **Bottle Donations → View donations**.

The reports create `C:\cis2232\` if it does not exist, so the application needs permission to write there.

Other pages:

- Swagger UI: http://localhost:8080/swagger-ui.html
- REST client: http://localhost:8080/bottle-donations-client.html
- GraphQL: http://localhost:8080/graphql
- Secured endpoint `/apisecure/v1/user-profile`: set the environment variables `BOTTLEDRIVE_GOOGLE_CLIENT_ID` and `BOTTLEDRIVE_GOOGLE_ALLOWED_EMAIL`. While they are empty, the endpoint rejects every request.
- Tests: run `mvn test` in `Sprint/Sprint5/bottledrive`.


## Project Sprints

| Sprint | What changed |
| --- | --- |
| [Sprint 1](Sprint/Sprint1/bottledrive/) | Set up the web application, MySQL database and project colour. |
| [Sprint 2](Sprint/Sprint2/bottledrive/) | JDBC reports, a daily refund chart and text file exports. |
| [Sprint 3](Sprint/Sprint3/bottledrive/) | Forms to manage donations with Spring Data JPA and input validation. |
| [Sprint 4](Sprint/Sprint4/bottledrive/) | REST API, GraphQL, Swagger UI, Google OAuth and REST service tests. |
| [Sprint 5](Sprint/Sprint5/bottledrive/) | Search by depositor name, prevented future donation dates and tested refund calculations. |
