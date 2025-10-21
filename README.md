# 💰 Splitwise - Expense Sharing Application

A full-featured, modern expense sharing application built with **Java Swing**, **MySQL**, and **JDBC**. Features a beautiful Apple-inspired UI design with comprehensive expense tracking, splitting, and settlement capabilities.

![Java](https://img.shields.io/badge/Java-17+-orange) ![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue) ![License](https://img.shields.io/badge/License-MIT-green)

---

## ✨ Features

### 🔐 User Management
- **Secure Registration & Login** - SHA-256 password encryption
- **User Profiles** - Customizable currency preferences
- **Multi-user Support** - Add and manage multiple users

### 💸 Expense Management
- **Add Expenses** - Track all your shared expenses
- **Multiple Split Types**:
  - Equal split among all participants
  - Exact amounts per person
  - Percentage-based splits
  - Itemized splitting (individual items)
- **Categories** - Organize expenses by type (Food, Transport, Entertainment, etc.)
- **Multi-Currency Support** - INR, USD, EUR, GBP, JPY, CAD, AUD, SGD, AED, CNY

### 💵 Balance & Settlement
- **Real-time Balance Calculations** - See who owes whom instantly
- **Simplified Debts** - Automatic debt simplification logic
- **One-Click Settlements** - Record payments between users
- **Balance History** - Track all settlements over time

### 📊 Analytics & Reports
- **Expense History** - Complete transaction history with search
- **Category-wise Analytics** - See spending patterns
- **Export to CSV/PDF** - Generate expense reports
- **Spending Trends** - Visual charts and graphs

### 🎨 Modern UI/UX
- **Apple-Inspired Design** - Clean, minimal, and beautiful
- **Responsive Layout** - Smooth navigation and transitions
- **Custom Components** - Rounded panels, modern buttons, styled text fields
- **Hover Effects** - Interactive button states
- **Color Scheme**:
  - Primary: `#418AF2` (Blue)
  - Secondary: `#D62B70` (Pink)
  - Success: `#19CEB3` (Teal)
  - Background: `#FFFFFF` (White)
  - Text: `#222222` (Dark Gray)

---

## 🛠️ Tech Stack

- **Frontend**: Java Swing (Custom UI Components)
- **Backend**: Core Java (MVC Architecture)
- **Database**: MySQL 8.0+
- **Connection**: JDBC (java.sql.*)
- **Build**: Manual compilation (No Maven/Gradle)

---

## 📁 Project Structure

```
SplitwiseApp/
├── src/
│   ├── Main.java                    # Application entry point
│   ├── model/                       # Data models
│   │   ├── User.java
│   │   ├── Expense.java
│   │   ├── ExpenseItem.java
│   │   ├── Settlement.java
│   │   ├── Transaction.java
│   │   ├── Currency.java
│   │   ├── Group.java
│   │   └── Balance.java
│   ├── controller/                  # Business logic
│   │   ├── UserController.java
│   │   └── ExpenseController.java
│   ├── view/                        # UI frames
│   │   ├── LoginFrame.java
│   │   ├── RegisterFrame.java
│   │   ├── DashboardFrame.java
│   │   └── components/              # Custom UI components
│   │       ├── RoundedPanel.java
│   │       ├── ModernButton.java
│   │       └── ModernTextField.java
│   └── util/                        # Utilities
│       ├── DatabaseConnection.java
│       └── AppUtils.java
├── sql/
│   └── schema.sql                   # Database schema
├── lib/
│   └── mysql-connector-j-8.0.33.jar # MySQL JDBC driver
├── resources/                       # Images, icons (optional)
├── README.md
├── run.bat                          # Windows run script
└── run.sh                           # Unix/Mac run script
```

---

## 🚀 Getting Started

### Prerequisites

1. **Java Development Kit (JDK) 17 or higher**
   ```bash
   java -version
   ```

2. **MySQL Server 8.0 or higher**
   ```bash
   mysql --version
   ```

3. **MySQL JDBC Driver** (already included in `lib/` folder)

### Installation Steps

#### 1. Clone or Download the Project
```bash
cd "C:\Users\YourName\Desktop"
# Project is already in SplitwiseApp folder
```

#### 2. Set Up the Database

**Start MySQL Server** (if not already running):
```powershell
# Windows
net start MySQL84

# Or check service status
Get-Service -Name "*mysql*"
```

**Create the Database**:
```bash
mysql -u root
```

```sql
SOURCE sql/schema.sql;
-- Or manually:
-- DROP DATABASE IF EXISTS splitwise_app;
-- CREATE DATABASE splitwise_app;
-- USE splitwise_app;
-- Then copy and paste the contents of sql/schema.sql
```

**Verify Database Creation**:
```bash
mysql -u root splitwise_app -e "SHOW TABLES;"
```

You should see 9 tables:
- `users`
- `groups`
- `user_groups`
- `expenses`
- `expense_items`
- `expense_participants`
- `settlements`
- `transactions`
- `currencies`

#### 3. Configure Database Connection

Edit `src/util/DatabaseConnection.java` if needed:
```java
private static final String JDBC_URL = "jdbc:mysql://localhost:3306/splitwise_app...";
private static final String USERNAME = "root";
private static final String PASSWORD = ""; // Change if you have a password
```

#### 4. Compile the Project

**Windows (PowerShell)**:
```powershell
cd SplitwiseApp

# Create bin directory
New-Item -ItemType Directory -Force -Path bin

# Compile all Java files
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin (Get-ChildItem -Path "src" -Filter "*.java" -Recurse).FullName
```

**Unix/Mac**:
```bash
cd SplitwiseApp

# Create bin directory
mkdir -p bin

# Compile all Java files
find src -name "*.java" -print | xargs javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin
```

#### 5. Run the Application

**Windows (PowerShell)**:
```powershell
java -cp "bin;lib/mysql-connector-j-8.0.33.jar" Main
```

**Unix/Mac**:
```bash
java -cp "bin:lib/mysql-connector-j-8.0.33.jar" Main
```

**Or use the provided scripts**:
```bash
# Windows
./run.bat

# Unix/Mac
chmod +x run.sh
./run.sh
```

---

## 👤 Default Test Accounts

The database comes with pre-populated test accounts:

| Email | Password | Currency |
|-------|----------|----------|
| `john.doe@email.com` | `password123` | USD |
| `jane.smith@email.com` | `password123` | INR |
| `mike.johnson@email.com` | `password123` | EUR |
| `sarah.wilson@email.com` | `password123` | INR |
| `david.brown@email.com` | `password123` | GBP |

---

## 📖 Usage Guide

### 1. **Login / Register**
- Launch the app and login with existing credentials
- Or click "Sign Up" to create a new account
- Choose your preferred currency during registration

### 2. **Dashboard**
- View your balance summary:
  - Total Expenses
  - Money You Owe
  - Money Owed to You
- See recent expenses
- Quick access to all features

### 3. **Add Expense**
- Click "➕ Add Expense" in the sidebar
- Fill in:
  - **Description**: What was the expense for?
  - **Amount**: Total amount spent
  - **Currency**: Select currency
  - **Category**: Choose category (Food, Transport, etc.)
  - **Split Type**: Equal, Exact, or Percentage
  - **Participants**: Select who to split with
- Click "Add Expense" to save

### 4. **View Balances**
- Click "💵 Balances" to see all outstanding balances
- Green amounts = Money owed to you
- Red amounts = Money you owe
- Click "Settle Up" to record a payment

### 5. **Settlement**
- When you pay someone, click "Settle Up" on their balance
- Confirm the payment
- Balance updates automatically

### 6. **Expense History**
- Click "📊 History" to view all expenses
- See date, description, category, amount, and payer
- Search and filter expenses

### 7. **Settings**
- View and edit your profile
- Change currency preference
- Update personal information

---

## 🎨 UI Screenshots

### Login Screen
- Modern gradient background
- Rounded white card design
- Clean input fields with placeholders
- Primary blue action button

### Dashboard
- Summary cards showing financial overview
- Recent expenses list
- Side navigation panel
- Top bar with user info

### Add Expense
- Comprehensive form with all fields
- Participant selection with checkboxes
- Category and split type dropdowns
- Large, prominent submit button

### Balances View
- List of all outstanding balances
- Color-coded amounts (red = owe, green = owed)
- Settle up buttons for quick payments
- Empty state for settled up users

---

## 🔧 Troubleshooting

### Database Connection Error
**Problem**: `SQLException: Access denied for user 'root'@'localhost'`

**Solution**:
1. Check MySQL is running: `Get-Service -Name "*mysql*"`
2. Verify password in `DatabaseConnection.java`
3. Test connection: `mysql -u root -p`

### Class Not Found Error
**Problem**: `ClassNotFoundException: com.mysql.cj.jdbc.Driver`

**Solution**:
1. Verify `mysql-connector-j-8.0.33.jar` is in `lib/` folder
2. Include it in classpath when running:
   ```
   java -cp "bin;lib/mysql-connector-j-8.0.33.jar" Main
   ```

### Compilation Errors
**Problem**: `error: cannot find symbol`

**Solution**:
1. Ensure all source files are present in `src/` directory
2. Compile with proper classpath:
   ```
   javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/**/*.java
   ```

### UI Not Displaying Correctly
**Problem**: Components overlap or don't show

**Solution**:
1. Check Java version (requires JDK 17+)
2. Try different look and feel in `Main.java`
3. Resize window if using absolute layouts

---

## 🚀 Advanced Features (Optional Enhancements)

### Add Charts and Analytics
- Install **JFreeChart** library
- Create pie charts for category spending
- Line graphs for spending trends
- Bar charts for user comparisons

### Export Reports
- Add Apache POI for Excel export
- Use iText for PDF generation
- Export expense history as CSV

### Dark Mode
- Add theme toggle in settings
- Define dark color scheme
- Update all UI components dynamically

### Notifications
- Add Swing timers for alerts
- Toast notifications for new expenses
- Email notifications (JavaMail API)

---

## 📝 Code Style Guidelines

- **Naming**: camelCase for variables, PascalCase for classes
- **Comments**: Document all public methods and classes
- **Formatting**: 4 spaces indentation, max 120 chars per line
- **Error Handling**: Always catch SQLException and show user-friendly messages
- **UI Components**: Use helper methods to avoid code duplication

---

## 🤝 Contributing

Contributions are welcome! To contribute:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👥 Authors

- **Splitwise Team** - *Initial work*

---

## 🙏 Acknowledgments

- Inspired by the real Splitwise app
- Apple Design Guidelines for UI inspiration
- MySQL and Java communities for excellent documentation
- Contributors and testers

---

## 📞 Support

For issues, questions, or suggestions:
- Create an issue on GitHub
- Email: support@splitwise-app.com
- Documentation: Check README and inline comments

---

## 🎯 Roadmap

### Phase 1 (Current)
- ✅ User authentication
- ✅ Expense tracking
- ✅ Balance calculations
- ✅ Settlements

### Phase 2 (Upcoming)
- 📊 Charts and analytics
- 📁 PDF/CSV export
- 🌙 Dark mode
- 🔔 Notifications

### Phase 3 (Future)
- 👥 Group management
- 📱 Mobile responsive design
- 🌐 Multi-language support
- ☁️ Cloud sync

---

**Enjoy using Splitwise! Split expenses made simple.** 💰✨
