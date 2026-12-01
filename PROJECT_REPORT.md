# College Mini Project Report
## Banking Account Management System (BlueTrust Online Banking)

---

### 1. Project Abstract

The **Banking Account Management System** is a full-stack web application designed to digitize core personal banking operations through a modern, responsive, and secure browser interface. Developed using **Java 21**, **Spring Boot**, **Spring MVC**, **Spring Data JPA**, **Spring Security**, **Thymeleaf**, and **MySQL**, the system enables customers to register securely, open multiple bank accounts (Savings, Checking, Business), perform deposits and withdrawals, execute real-time fund transfers between accounts, inspect detailed transaction histories, export CSV statements, and manage their customer profiles.

Unlike legacy console-based banking programs, this project delivers a real-world online banking experience styled in a clean blue-and-white theme with a responsive sidebar, summary metric cards, live balance previews, recipient verification, and strict transactional integrity. Security is enforced using **BCrypt password hashing**, role-based route protection, server-side Bean Validation, CSRF tokens, and pessimistic database locking to prevent overdrafts and race conditions.

---

### 2. Objectives

1. Replace command-line banking prototypes with an intuitive, responsive web interface usable on both desktop and mobile devices.
2. Implement secure customer authentication and session management using Spring Security and BCrypt password encryption.
3. Provide complete CRUD and financial transaction workflows backed by a relational MySQL database via Spring Data JPA / Hibernate.
4. Guarantee financial data integrity using ACID transactions (`@Transactional`), input validation, and strict insufficient-balance checks on withdrawals and transfers.
5. Maintain an auditable transaction ledger with filtering, search, and downloadable CSV statements.

---

### 3. Technology Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript, Thymeleaf | Responsive UI, dynamic server rendering, live balance previews, recipient lookup |
| **Backend** | Java 21, Spring Boot 3.4, Spring MVC | REST & MVC request handling, validation, business logic |
| **Security** | Spring Security 6, BCryptPasswordEncoder | Session authentication, password hashing, CSRF protection |
| **Persistence** | Spring Data JPA, Hibernate ORM, MySQL 8 | Object-relational mapping, pessimistic locking, ACID transactions |
| **Testing** | JUnit 5, Spring Boot Test, MockMvc | Service unit tests and authenticated web integration tests |

---

### 4. System Architecture

The application follows a layered **Model–View–Controller (MVC) + Service–Repository** architecture:

1. **Presentation Layer (Thymeleaf + CSS/JS):** Renders responsive HTML templates (`login`, `register`, `dashboard`, `accounts`, `deposit`, `withdraw`, `transfer`, `transactions`, `profile`, `error`) and enhances UX with JavaScript balance previews and AJAX recipient verification.
2. **Controller Layer (`com.banking.controller`):** Validates form DTOs with `@Valid`, binds authenticated customer records via `@ControllerAdvice`, delegates business logic to services, and handles flash feedback messages.
3. **Service Layer (`com.banking.service`):** Enforces domain rules (duplicate email checks, insufficient balance checks, self-transfer prevention, atomic double-entry ledger updates) inside `@Transactional` boundaries.
4. **Repository & Database Layer (`com.banking.repository` & MySQL):** Persists `users`, `bank_accounts`, and `transactions` tables with foreign-key constraints, indexes, and pessimistic write locks (`LockModeType.PESSIMISTIC_WRITE`).

---

### 5. Module Descriptions

1. **Authentication & Registration Module (`AuthController`, `SecurityConfig`, `CustomUserDetailsService`, `UserService`)**
   - Handles new customer registration with duplicate email detection, password confirmation validation, unique `CUST-XXXXXX` ID generation, and BCrypt password hashing.
   - Manages login authentication, unauthorized access redirection, and secure session logout.

2. **Dashboard Module (`DashboardController`)**
   - Aggregates total portfolio balance, total credits, total debits, and transaction counts.
   - Renders the primary account hero card (holder name, copyable account number, balance, quick actions) alongside recent transactions and account cards.

3. **Bank Account Management Module (`AccountController`, `BankAccountService`)**
   - Displays all accounts owned by the customer and lets customers open new Savings, Checking, or Business accounts with unique 10-digit account numbers and optional opening deposits.
   - Provides `/api/accounts/lookup` JSON verification for transfer recipients.

4. **Deposit & Withdrawal Module (`TransactionController`, `TransactionService`)**
   - Processes deposits and withdrawals using pessimistic database row locking.
   - Prevents negative/zero amounts and blocks withdrawals when requested amount exceeds available balance.

5. **Fund Transfer Module (`TransactionController`, `TransactionService`)**
   - Executes atomic transfers between two accounts: validates source ownership, verifies recipient account existence and active status, blocks same-account transfers and insufficient-balance transfers, updates both balances, and writes paired `TRANSFER_OUT` and `TRANSFER_IN` ledger entries.

6. **Transaction History & Statement Export Module (`TransactionController`, `TransactionRepository`)**
   - Lists chronological transactions with server-side filters (Account, Transaction Type), live JavaScript keyword search, and downloadable CSV export (`/transactions/export`).

7. **Customer Profile & Security Module (`ProfileController`, `UserService`)**
   - Displays customer metadata and enables updating personal contact details (`fullName`, `phone`, `address`) as well as securely changing passwords after verifying the current password.

---

### 6. Database Schema Summary

- **`users`**: `id` (PK), `customer_id` (UNIQUE), `full_name`, `email` (UNIQUE), `phone`, `address`, `password` (BCrypt), `role`, `created_at`
- **`bank_accounts`**: `id` (PK), `account_number` (UNIQUE), `account_name`, `account_type`, `balance`, `branch_name`, `status`, `user_id` (FK -> `users.id`), `created_at`
- **`transactions`**: `id` (PK), `reference_number` (UNIQUE), `transaction_type`, `amount`, `balance_after`, `description`, `counterparty_acct`, `counterparty_name`, `status`, `bank_account_id` (FK -> `bank_accounts.id`), `created_at`

---

### 7. Sample Login Credentials

- **Customer 1:** `aarav@bankdemo.com` / `Demo@1234` (Accounts: `1001002001`, `1001002002`)
- **Customer 2:** `priya@bankdemo.com` / `Demo@1234` (Account: `1002003001`)

---

### 8. Testing & Verification

Automated tests in `src/test/java/com/banking/BankingSystemTests.java` verify:
- Password hashing and duplicate email rejection during registration.
- Deposits, withdrawals, overdraft rejection, and atomic fund transfers.
- Unauthenticated redirect to `/login` and authenticated rendering of all 7 core banking pages.

---

### 9. Conclusion

The **Banking Account Management System** successfully demonstrates how Java Spring Boot, Thymeleaf, Spring Security, Spring Data JPA, and MySQL work together to build a secure, production-structured web application. All core banking workflows—account creation, deposits, withdrawals, transfers, transaction tracking, and profile management—operate reliably through a clean, responsive blue-and-white user interface suitable for academic demonstration and further extension.
