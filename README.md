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

## Project Sprints

| Sprint | What changed |
| --- | --- |
| [Sprint 1](Sprint/Sprint1/bottledrive/) | Set up the web application, MySQL database and project colour. |
| [Sprint 2](Sprint/Sprint2/bottledrive/) | Added JDBC reports, a daily refund chart and text file exports. |
| [Sprint 3](Sprint/Sprint3/bottledrive/) | Added forms to manage donations with Spring Data JPA and input validation. |
| [Sprint 4](Sprint/Sprint4/bottledrive/) | Added the REST API, GraphQL, Swagger UI, Google OAuth and REST service tests. |
| [Sprint 5](https://github.com/jvillanuevarodriguez/cis2232_f26_project_villanueva_jose_bottledrive/tree/sprint5-jose/Sprint/Sprint5/bottledrive) | Added a search by depositor name, prevented future donation dates and tested refund calculations. |
