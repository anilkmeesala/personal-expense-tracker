I want you to generate a JavaFX desktop application project called Personal Expense Tracker with the following requirements:

Tech Stack

Frontend/UI: JavaFX

Database: SQLite (default) with support for MySQL

ORM/DB Layer: JDBC or a lightweight abstraction

Build Tool: Maven or Gradle

Core Features

Add Expense

Default date = current system date, but editable.

Fields:

Expense Title

Amount

Category (Dropdown: Food, Transport, Utilities, Entertainment, Other)

Date (DatePicker)

Description (Multiline TextArea)

Location (TextField, optional)

View Expenses (Panel Style)

Show expenses as small panels/cards instead of a plain table.

Each panel should display:

Title, Amount, Category, Date, Location, Description.

At the bottom of each panel, include Edit and Delete buttons.

Layout: Grid/List view of expense panels.

Totals (Day, Week, Month, Year) should appear at the top.

Search Bar: Users can search expenses by title, category, or description.

Filters: Date range and category filters.

Analytics / Charts

Category-wise distribution (Pie Chart).

Monthly trend (Line/Bar Chart).

Yearly summary (Bar Chart).

Export to Excel

Export filtered expenses into Excel.

Include headers and totals.

Themes (UX/UI)

Clean, modern, and responsive design.

Support for Dark Mode, Light Mode, and Vivid Color Theme.

Toggle themes from settings or toolbar.

Architecture & Code Requirements

Follow MVC or MVVM pattern.

Use DAO pattern for database operations.

Provide config/option to switch between SQLite & MySQL.

Separate services for:

Expense management (CRUD)

Analytics

Excel export

Include example seed data for testing.

Deliverables

Full JavaFX project with source code.

SQL schema for SQLite & MySQL.

Documented code with comments.

README with build/run instructions.
