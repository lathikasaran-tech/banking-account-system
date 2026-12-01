# Banking Account Management System (BlueTrust Online Banking)

A complete, full-stack, responsive **Banking Account Management System** web application built with **Java 21**, **Spring Boot**, **Spring MVC**, **Spring Data JPA**, **Spring Security**, **Thymeleaf**, **MySQL**, **HTML5**, **CSS3**, and **JavaScript**.

---

## Key Features

1. **Login & Customer Registration**
   - Secure customer registration (`/register`) with server-side Bean Validation and client-side password strength checks.
   - Passwords hashed securely using **BCrypt** (`BCryptPasswordEncoder`).
   - Spring Security form-based authentication (`/login`) and CSRF-protected session logout (`/logout`).
2. **Interactive Banking Dashboard (`/dashboard`)**
   - Displays account holder name, customer ID, primary account card, copyable account number, current balance, portfolio totals, credits/debits summary, and recent transactions.
3. **Create & Manage Bank Accounts (`/accounts`)**
   - Open new **Savings**, **Checking**, or **Business** bank accounts with automatic 10-digit account number generation and optional opening deposit.
4. **Deposit Money (`/deposit`)**
   - Deposit funds into any owned account with quick-amount chips, live post-deposit balance preview, and transaction reference generation.
5. **Withdraw Money (`/withdraw`)**
   - Withdraw funds with strict client-side and server-side **insufficient-balance prevention** plus pessimistic database row locking.
6. **Transfer Money (`/transfer`)**
   - Atomic double-entry transfers between own accounts or to other customers' accounts, featuring **live recipient verification** via `/api/accounts/lookup`.
7. **Transaction History (`/transactions`)**
   - Complete ledger displaying deposits, withdrawals, incoming transfers, and outgoing transfers with date/time, reference number, amount, resulting balance, filtering, keyword search, and **CSV statement export**.
8. **Customer Profile (`/profile`)**
   - Displays customer ID, email, member-since date, portfolio balance, and forms to update contact details and change password.
9. **Responsive Blue & White UI**
   - Professional banking layout with fixed desktop sidebar, collapsible mobile navigation drawer, stat cards, and clean data tables.

---

## Project Folder Structure

```text
bankingaccountsystem/
├── database/
│   ├── schema.sql                  # MySQL database & table DDL script
│   └── seed.sql                    # Optional SQL seed script
├── docs/
│   └── screenshots/                # Captured screenshots of website pages
├── src/
│   ├── main/
│   │   ├── java/com/banking/
│   │   │   ├── BankingAccountSystemApplication.java
│   │   │   ├── config/
│   │   │   │   ├── DataInitializer.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AccountController.java
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── CustomErrorController.java
│   │   │   │   ├── DashboardController.java
│   │   │   │   ├── GlobalControllerAdvice.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ProfileController.java
│   │   │   │   └── TransactionController.java
│   │   │   ├── dto/
│   │   │   │   ├── AmountOperationRequest.java
│   │   │   │   ├── CreateAccountRequest.java
│   │   │   │   ├── PasswordChangeRequest.java
│   │   │   │   ├── ProfileUpdateRequest.java
│   │   │   │   ├── RegisterRequest.java
│   │   │   │   └── TransferRequest.java
│   │   │   ├── exception/
│   │   │   │   └── BankingException.java
│   │   │   ├── model/
│   │   │   │   ├── AccountType.java
│   │   │   │   ├── BankAccount.java
│   │   │   │   ├── Transaction.java
│   │   │   │   ├── TransactionStatus.java
│   │   │   │   ├── TransactionType.java
│   │   │   │   └── User.java
│   │   │   ├── repository/
│   │   │   │   ├── BankAccountRepository.java
│   │   │   │   ├── TransactionRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   └── service/
│   │   │       ├── BankAccountService.java
│   │   │       ├── CustomUserDetailsService.java
│   │   │       ├── TransactionService.java
│   │   │       └── UserService.java
│   │   └── resources/
│   │       ├── application.properties       # Default MySQL configuration
│   │       ├── application-demo.properties  # Embedded H2 (MySQL mode) demo profile
│   │       ├── static/
│   │       │   ├── css/style.css
│   │       │   └── js/app.js
│   │       └── templates/
│   │           ├── fragments/layout.html
│   │           ├── accounts.html
│   │           ├── dashboard.html
│   │           ├── deposit.html
│   │           ├── error.html
│   │           ├── login.html
│   │           ├── profile.html
│   │           ├── register.html
│   │           ├── transactions.html
│   │           └── withdraw.html
│   └── test/
│       ├── java/com/banking/BankingSystemTests.java
│       └── resources/application.properties
├── mvnw / mvnw.cmd                 # Maven Wrapper (no global Maven install required)
├── pom.xml
├── PROJECT_REPORT.md               # College submission documentation
└── README.md
```

---

## Prerequisites

- **Java JDK 21** (or higher)
- **MySQL Server 8.x** (for production/standard MySQL mode)
- *Note:* The included **Maven Wrapper (`mvnw.cmd` / `./mvnw`)** downloads Maven automatically if Maven is not installed globally.

---

## Database Setup (MySQL)

1. Start your MySQL Server and log into MySQL:
   ```sql
   mysql -u root -p
   ```
2. Run the schema script to create the database and tables:
   ```sql
   SOURCE database/schema.sql;
   ```
   *(Spring Boot also auto-creates `banking_system` and updates tables via `spring.jpa.hibernate.ddl-auto=update`.)*
3. Update `src/main/resources/application.properties` if your MySQL username or password differs from `root` / `root`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/banking_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```

---

## How to Run & Test

### 1. Run with MySQL (Default)
On Windows PowerShell / CMD:
```powershell
.\mvnw.cmd spring-boot:run
```
On macOS / Linux:
```bash
./mvnw spring-boot:run
```

### 2. Quick Demo Run (Without Installing MySQL)
If MySQL is not installed yet on a test machine, run with the `demo` profile (uses H2 in MySQL compatibility mode):
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

### 3. Open in Browser
Visit: **http://localhost:8080**

### 4. Run Automated Tests
```powershell
.\mvnw.cmd test
```

---

## Sample Login Credentials

On first startup, `DataInitializer` automatically seeds two demo customers if the database is empty:

| Role | Name | Email | Password | Account Numbers |
| :--- | :--- | :--- | :--- | :--- |
| Customer 1 | Aarav Sharma | `aarav@bankdemo.com` | `Demo@1234` | `1001002001` (Savings: \$12,450.00), `1001002002` (Checking: \$3,820.50) |
| Customer 2 | Priya Nair | `priya@bankdemo.com` | `Demo@1234` | `1002003001` (Savings: \$8,950.00) |

You can also click **Auto-Fill Demo** on the login page or register a brand-new customer on `/register`.
