# Bank Account System (Java OOP Mini Project)

A menu-driven console application that demonstrates core Object-Oriented
Programming concepts. Plain Java (JDK 17+), no libraries, no build tools.

## Build and run

```bash
# from the project root (the folder containing src/)
javac -d out src/bank/*.java
java -cp out bank.Main
```

## Project structure

```
src/bank/
  Transactable.java                interface: deposit(), withdraw()
  Account.java                     abstract base class (shared logic)
  SavingsAccount.java              extends Account, Rs. 500 minimum balance, interest
  CurrentAccount.java              extends Account, Rs. 5000 overdraft
  InsufficientFundsException.java  custom checked exception
  Bank.java                        holds the accounts, safe transfer
  Main.java                        menu-driven entry point
```

## Where each OOP concept appears (search for `// OOP:` in the code)

| Concept | Where | How |
|---|---|---|
| Encapsulation | `Account` | Private fields; getters only; no `setBalance()`. Balance changes only through `deposit`, `withdraw`, interest. `reduceBalance()` is `protected`. |
| Abstraction | `Account`, `Transactable` | Abstract class with abstract `withdraw()` and `getAccountType()`; interface says WHAT, not HOW. |
| Inheritance | `SavingsAccount`, `CurrentAccount` | Both `extends Account` and reuse its fields, `deposit()`, `printStatement()`. |
| Polymorphism | `Bank.transfer`, `Main.withdraw` | `account.withdraw()` is called on an `Account` reference; the Savings or Current version runs at runtime (overriding). |
| Composition | `Bank` | A `Bank` HAS-A `List<Account>`. |
| Exception handling | `InsufficientFundsException` | Custom checked exception carrying the shortfall; caught in `Main`. |

## Business rules

- Savings: Rs. 500 must remain after a withdrawal. Interest rate 4%.
- Current: balance may go down to -Rs. 5000, never below.
- Deposits and withdrawals must be greater than zero.
- Account numbers: Savings `S101, S102...`, Current `C201, C202...`.
- Transfers: not to the same account, not to/from unknown accounts, and if the
  withdrawal fails nothing is deposited.

## Likely viva questions

1. **Why is `Account` abstract?** There is no such thing as a plain "account" here; each type has its own withdrawal rule, so the base class cannot define `withdraw()`.
2. **Where is polymorphism?** `from.withdraw(amount)` in `Bank.transfer()`. `from` is an `Account`, the actual object decides which rule runs.
3. **Why is the transfer safe?** `withdraw()` runs first and throws on failure, so the `deposit()` line is never reached.
4. **Why a checked exception?** The compiler forces every caller to handle the "not enough funds" case.
5. **Why no `setBalance()`?** Encapsulation: otherwise any code could change money without rules or a transaction log.
6. **Overloading vs overriding?** `withdraw()` is overridden (same signature, different class). Constructors are the overloaded/chained part (`super(...)`).
7. **Interface vs abstract class?** Interface: pure contract. Abstract class: contract plus shared fields and code.
8. **Why `checked` vs `IllegalArgumentException`?** Bad input (programmer/user error) uses an unchecked exception; a business-rule failure (insufficient funds) uses the checked one.
