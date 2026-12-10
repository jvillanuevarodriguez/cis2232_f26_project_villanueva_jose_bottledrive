# Bottle Drive Log

CIS-2232 Advanced Object-Oriented Programming 

## Project

**Repository:** cis2232_f26_project_villanueva_jose_bottledrive
**Application name:** bottledrive
**Base colour:** Sea green (#2E8B57)


## Development team

| Role                 | Name            | Responsibility                                                                                                       |
| -------------------- | --------------- | -------------------------------------------------------------------------------------------------------------------- |
| BA / Business Client | Kay Pitre       | Defines the project requirements, donation fields, reports, and visual colour. Reviews and approves the application. |
| Developer            | Jose Villanueva | Builds the application and maintains this repository.                                                                |
| Project Manager / QA | Joseph L   | Tracks progress and verifies the application against the requirements.                                               |

## Description

Bottle Drive Log is a web application for recording donations received during a fundraising bottle drive. It keeps a history of each donation and calculates the refund amount based on the number and type of containers received and the deposit rate for each type.

## What one record represents

One record represents one donation received on one date. It includes the depositor’s name, the donation date, the number of small and large containers, and the deposit rate for each container type. The application calculates and stores the refund for each type and the total refund for that donation.

## Fields captured

One database table: bottle_donation.

| Field | Type | Description |
|---|---|---|
| id | int | Unique row identifier. |
| createdDateTime | datetime | Set by the system when the row is saved. |
| depositorName | String | Name of the person who brought in the containers. |
| donationDate | date | Date of the donation (yyyy-MM-dd). |
| smallContainerCount | int | Number of containers under 500 mL. |
| largeContainerCount | int | Number of containers 500 mL and over. |
| smallContainerRate | decimal | Deposit paid per small container, such as 0.10. |
| largeContainerRate | decimal | Deposit paid per large container, such as 0.25. |
| smallRefund | decimal | Calculated refund for small containers. |
| largeRefund | decimal | Calculated refund for large containers. |
| totalRefund | decimal | Total calculated refund for the donation. |
| notes | String | Optional free-text notes. |

## Calculations

smallRefund = smallContainerCount × smallContainerRate

largeRefund = largeContainerCount × largeContainerRate

totalRefund = smallRefund + largeRefund

All three amounts are rounded to two decimal places and stored with the donation record.

## Validation rules

- Depositor name is required.
- Both container counts must be zero or greater.
- At least one container count must be greater than zero.
- Both container rates must be greater than zero.

## Report requirements

### Report by date
The user enters a start date and an end date. The report will show the donations within that range, including both dates, and the total refund collected.

A chart will show the total refund for each day.

### Report by depositor
The user enters a depositor's name. The report will show their donations and the total refund they have contributed.

### Report output
Both reports will show the donation dates, depositor names, container counts, and refund amounts.

The reports will use JDBC and DAO classes to get the data. Results will appear on the page and will also be saved to a text file in C:\cis2232\. The filename will include the report type and the current date and time.

If no donations match, the page will show a message saying no results were found.
  

## Version control

GitHub is used to store the project code and track work through Issues. The repository should be public so the instructor and project team can access it.

## Repository organization

| Deliverable | Description | Location |
|---|---|---|
| Assignment 1 | Console application with file storage. | [Assignment 1](Assignment/cis2232_a1_villanueva_jose/) |
| Assignment 2 | Business calculation with TDD and JUnit tests, including AI-generated tests. | [Assignment 2](Assignment/cis2232_f26_assignment2_bottledrive/) |
| Assignment 3 | Console and JOptionPane threads sharing donation data. | [Assignment 3](Assignment/cis2232_f26_assignment3_bottledrive/) |
| Assignment 4 | City search and seven-day weather forecast using the Open-Meteo API. | [Assignment 4](Assignment/cis2232_f26_assignment4_bottledrive/) |
| Sprint 1 | Initial version of the Bottle Drive web application. | [Sprint 1](Sprint/Sprint1/bottledrive/) |
| Sprint 2 | Donation reports, daily chart, and text file output. | [Sprint 2](Sprint/Sprint2/bottledrive/) |
| Sprint 3 | Donation list, add, edit, and delete forms with Spring Data JPA and validation. | [Sprint 3](Sprint/Sprint3/bottledrive) |
| Sprint 5 | Final donation workflow, search, business validation, and unit tests. | [Sprint 5](Sprint/Sprint5/bottledrive/) |
| Project requirements | Topic document provided by the BA. | [Requirements](Project/Project_Topic_Document_Pitre_Kay.docx) |

## Sprint 1 — Initial web application

Sprint 1 has been completed and graded.

The deliverables included:
- The README with project information and required fields.
- The project colour specified by the BA.
- The application name and server port 8080.
- The createDatabase.sql script.

The Sprint 1 web application is stored in Sprint/Sprint1/bottledrive.
The BA's topic document is stored in Project.
Sprint 4 continued in `Sprint/Sprint3/bottledrive`. Sprint 5 is stored separately at `Sprint/Sprint5/bottledrive`.

## Sprint 2 — Reports

The Sprint 2 application is stored in Sprint/Sprint2/bottledrive.

This sprint includes:
- Reports by date range and depositor name using JDBC.
- Total refunds for each report.
- A chart showing refund totals by day.
- Text reports saved in C:\cis2232.
- Messages for invalid date ranges and no results.

### Developer testing

| Test | Result |
|---|---|
| October 20–21: three donations, total $10.00 | Passed |
| October 20 only: one donation, total $2.00 | Passed |
| Start date after end date: validation message shown | Passed |
| Test Donor: two donations, total $6.00 | Passed |
| Unknown depositor: no results and $0.00 in the text file | Passed |
| Daily chart: $2.00 on October 20 and $8.00 on October 21 | Passed |
| Both reports saved to text files | Passed |

## Sprint 3 — MVC CRUD with Spring Data JPA and Validation

The Bottle Drive Log application provides CRUD functionality for bottle donations using Spring MVC and Spring Data JPA.

### Functionality

- List all bottle donations.
- Add a donation.
- Edit an existing donation.
- Delete a donation.
- Calculate small, large, and total refunds when a donation is saved.
- Display validation messages for invalid input.

### Validation rules

- Depositor name is required.
- Donation date is required.
- Container counts must be zero or greater.
- At least one container count must be greater than zero.
- Container rates must be greater than zero.

### Refund calculation

- Small refund = small container count × small container rate
- Large refund = large container count × large container rate
- Total refund = small refund + large refund

Refund amounts are rounded to two decimal places and saved with the donation.

### Running the application

1. Start MySQL.
2. For a fresh installation, run [createDatabase.sql](Sprint/Sprint3/bottledrive/src/main/resources/db/mysql/createDatabase.sql) once. It creates the `cis2232_bottledrive` database, the `bottle_donation` table, and five sample donations.
3. Open `Sprint/Sprint3/bottledrive` in IntelliJ and run `TheApplication`.
4. Open http://localhost:8080/ in a browser.
5. From the main menu, select **Bottle Donations → View donations**. The list, add, and edit pages use the application's shared navigation and styling.

### Sample data check

Tested the setup script in an empty database using phpMyAdmin. It loaded five donations dated November 20–24, 2026, with a combined refund of $183.50.

## Sprint 5 — Project Finalization

Open [Sprint/Sprint5/bottledrive](Sprint/Sprint5/bottledrive/) as a Maven project and
use Java 17. Start MySQL with the existing Bottle Drive database, or use the
[setup script](Sprint/Sprint5/bottledrive/src/main/resources/db/mysql/createDatabase.sql)
for a fresh database. Stop any older copy of the application before starting this
one on port 8080.

- Open **Bottle Donations → View donations**. Search by part of a depositor's name,
  regardless of case, and use **Clear** to restore the full list.
- Add a donation dated today or earlier. A future date is rejected in the form,
  REST API, and GraphQL mutation. The app rounds each refund to two decimals
  before adding them.
- Run `mvn test` from `Sprint/Sprint5/bottledrive`: two REST service unit tests and
  two refund calculation unit tests.
- For the protected donation endpoint, set `BOTTLEDRIVE_GOOGLE_CLIENT_ID` and
  `BOTTLEDRIVE_GOOGLE_ALLOWED_EMAIL` in your local run configuration. No client
  secret is needed by the app to validate ID tokens.

See [Work Item 8](https://github.com/jvillanuevarodriguez/cis2232_f26_project_villanueva_jose_bottledrive/issues/9) for the review and handoff checklist.
