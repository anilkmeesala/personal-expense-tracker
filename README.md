# Personal Expense Tracker

A comprehensive JavaFX desktop application for tracking personal expenses with advanced features including analytics, budgeting, and multi-user support.

## Features

### Core Features

- ✅ **Add Expense**: Create expenses with title, amount, category, date, description, and location
- ✅ **View Expenses**: Interactive card-based display with search, filters, and pagination
- ✅ **Edit/Delete Expenses**: Full CRUD operations with confirmation dialogs
- ✅ **Analytics & Charts**: Pie charts, line charts, and bar charts for expense analysis
- ✅ **Export to Excel**: Export filtered or all expenses with professional formatting
- ✅ **Search & Filters**: Real-time search by title/description, date range, and category filters
- ✅ **Dynamic Totals**: Live calculation of day, week, month, and year totals
- ✅ **Themes**: Light, dark, and vivid color themes with smooth transitions
- 🔄 **Budget Management**: Set budgets per category with alerts and progress tracking (UI placeholder)
- 🔄 **Recurring Expenses**: Support for weekly/monthly recurring entries (UI placeholder)
- 🔄 **User Authentication**: Secure login with password hashing (demo user implemented)
- 🔄 **Import Functionality**: JSON and SQL dump import/export (UI placeholder)

### Advanced Features

- Responsive design with keyboard navigation
- Real-time search with instant results
- Advanced filters (date range, category)
- Dynamic totals with live updates
- Professional UI with modern styling
- Comprehensive error handling and validation

## Tech Stack

- **Frontend/UI**: JavaFX 11.0.2 with FXML, CSS, and JavaFX Charts
- **Database**: SQLite (default) with MySQL support
- **ORM/DB Layer**: JDBC with custom DAO abstraction
- **Build Tool**: Maven
- **Additional Libraries**:
  - Apache POI 5.2.4 for Excel export
  - JavaFX Charts for analytics visualization
  - SLF4J for logging
  - JBCrypt for password hashing
  - JUnit 5 for testing

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- For MySQL support: MySQL Server 5.7+

## Quick Start

1. **Clone and build**:

   ```bash
   git clone <repository-url>
   cd personal-expense-tracker
   mvn clean install
   ```

2. **Run the application**:
   ```bash
   mvn javafx:run
   ```

The application will start with sample data pre-loaded for demonstration purposes.

## Installation & Setup

1. **Clone the repository**:

   ```bash
   git clone <repository-url>
   cd personal-expense-tracker
   ```

2. **Build the project**:

   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn javafx:run
   ```

## Configuration

### Database Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database type: sqlite or mysql
db.type=sqlite

# SQLite configuration
db.sqlite.path=expense_tracker.db

# MySQL configuration
db.mysql.url=jdbc:mysql://localhost:3306/expense_tracker
db.mysql.username=your_username
db.mysql.password=your_password
```

### Switching Between Databases

1. Update `application.properties` with desired database type
2. For MySQL, ensure the database exists and user has proper permissions
3. Restart the application

## Project Structure

```
src/
├── main/
│   ├── java/com/expensetracker/
│   │   ├── Main.java                    # Application entry point
│   │   ├── model/                       # Data models
│   │   │   ├── Expense.java
│   │   │   ├── Category.java
│   │   │   ├── User.java
│   │   │   ├── Budget.java
│   │   │   └── RecurringExpense.java
│   │   ├── dao/                         # Data Access Objects
│   │   │   ├── ExpenseDAO.java
│   │   │   └── impl/
│   │   │       └── ExpenseDAOImpl.java
│   │   ├── services/                    # Business logic services
│   │   │   ├── ExpenseService.java
│   │   │   ├── AnalyticsService.java
│   │   │   └── ExportService.java
│   │   ├── view/                        # JavaFX views
│   │   │   ├── MainViewController.java
│   │   │   ├── AddExpenseDialogController.java
│   │   │   ├── EditExpenseDialogController.java
│   │   │   └── AnalyticsController.java
│   │   ├── viewmodel/                   # MVVM view models
│   │   └── utils/                       # Utility classes
│   │       ├── DatabaseManager.java
│   │       └── SchemaInitializer.java
│   └── resources/
│       ├── application.properties       # Configuration
│       ├── schema-sqlite.sql           # SQLite schema
│       ├── schema-mysql.sql            # MySQL schema
│       ├── fxml/                       # FXML layouts
│       │   ├── MainView.fxml
│       │   ├── AddExpenseDialog.fxml
│       │   ├── EditExpenseDialog.fxml
│       │   └── AnalyticsView.fxml
│       └── styles/                     # Application styles
│           ├── light-theme.css
│           ├── dark-theme.css
│           └── vivid-theme.css
└── test/
    └── java/com/expensetracker/         # Unit tests
```

## Database Schema

### SQLite Schema

- `users`: User accounts with hashed passwords
- `categories`: Expense categories (default + user-defined)
- `expenses`: Main expense records
- `budgets`: Category-based budgets
- `recurring_expenses`: Automated recurring entries

### MySQL Schema

Same structure with MySQL-specific optimizations and foreign key constraints.

## Usage

### First Time Setup

1. Launch the application
2. Create a user account or login
3. Add default categories or create custom ones
4. Start adding expenses

### Adding Expenses

1. Click "Add Expense" button
2. Fill in required fields (title, amount, category)
3. Optional: Add date, description, location
4. Save the expense

### Viewing Expenses

- Use search bar for quick lookup
- Apply filters for specific date ranges or categories
- Switch between grid and list views
- Sort by date, amount, or category

### Analytics

- View category distribution in pie chart
- Track monthly trends in line chart
- Monitor yearly summaries in bar chart
- Export charts as images

### Exporting Data

1. Apply desired filters
2. Click "Export" button
3. Choose Excel or PDF format
4. Select destination folder

## Development

### Running Tests

```bash
mvn test
```

### Building for Distribution

```bash
mvn clean package
```

### Code Style

- Follow Java naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public APIs
- Handle exceptions appropriately with logging

## Troubleshooting

### Common Issues

**Application won't start**

- Ensure Java 11+ is installed
- Check Maven installation
- Verify database configuration

**Database connection errors**

- For SQLite: Ensure write permissions in application directory
- For MySQL: Verify server is running and credentials are correct

**UI not displaying correctly**

- Check JavaFX runtime version
- Ensure CSS files are in correct location

**Charts not displaying**

- Ensure JavaFX Charts dependency is properly downloaded
- Check that the Analytics view is loading correctly
- Verify that there is sufficient data for chart generation

### Logs

Application logs are written to console and can be configured in `application.properties`.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Screenshots

_Add screenshots here showing the main interface, add expense dialog, analytics charts, etc._

## Version History

- **1.0.0**: Complete expense tracking application
  - Full CRUD operations (Add, View, Edit, Delete expenses)
  - Advanced analytics with interactive charts (Pie, Line, Bar)
  - Professional Excel export with formatting
  - Real-time search and filtering (date range, category)
  - Dynamic totals calculation (day, week, month, year)
  - Multiple themes (Light, Dark, Vivid) with smooth transitions
  - SQLite and MySQL database support
  - Sample data pre-loaded for demonstration
  - Modern JavaFX UI with responsive design
