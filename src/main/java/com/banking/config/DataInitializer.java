package com.banking.config;

import com.banking.model.*;
import com.banking.repository.BankAccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Populates demo customers, bank accounts, and sample transactions when the database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            BankAccountRepository bankAccountRepository,
            TransactionRepository transactionRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        String encodedDemoPassword = passwordEncoder.encode("Demo@1234");

        User aarav = new User();
        aarav.setCustomerId("CUST-1001");
        aarav.setFullName("Aarav Sharma");
        aarav.setEmail("aarav@bankdemo.com");
        aarav.setPhone("+91 98765 43210");
        aarav.setAddress("42 MG Road, Bengaluru, Karnataka 560001");
        aarav.setPassword(encodedDemoPassword);
        aarav.setRole("ROLE_USER");
        aarav = userRepository.save(aarav);

        User priya = new User();
        priya.setCustomerId("CUST-1002");
        priya.setFullName("Priya Nair");
        priya.setEmail("priya@bankdemo.com");
        priya.setPhone("+91 91234 56789");
        priya.setAddress("18 Marine Drive, Kochi, Kerala 682031");
        priya.setPassword(encodedDemoPassword);
        priya.setRole("ROLE_USER");
        priya = userRepository.save(priya);

        BankAccount aaravSavings = createAccount(
                "1001002001", "Primary Savings", AccountType.SAVINGS,
                new BigDecimal("12450.00"), "Bengaluru Central Branch", aarav);

        BankAccount aaravChecking = createAccount(
                "1001002002", "Everyday Checking", AccountType.CHECKING,
                new BigDecimal("3820.50"), "Indiranagar Branch", aarav);

        BankAccount priyaSavings = createAccount(
                "1002003001", "Horizon Savings", AccountType.SAVINGS,
                new BigDecimal("8950.00"), "Kochi Harbour Branch", priya);

        LocalDateTime now = LocalDateTime.now();

        List<Transaction> seedTx = List.of(
                buildTx("TXN-SEED0001", TransactionType.DEPOSIT, "10000.00", "10000.00",
                        "Opening Account Deposit", null, null, aaravSavings, now.minusDays(12)),
                buildTx("TXN-SEED0002", TransactionType.DEPOSIT, "3200.00", "13200.00",
                        "Monthly Salary Credit", null, null, aaravSavings, now.minusDays(7)),
                buildTx("TXN-SEED0003", TransactionType.WITHDRAWAL, "250.00", "12950.00",
                        "ATM Cash Withdrawal", null, null, aaravSavings, now.minusDays(5)),
                buildTx("TXN-SEED0004", TransactionType.TRANSFER_OUT, "500.00", "12450.00",
                        "Monthly Rent Share (To Priya Nair)", "1002003001", "Priya Nair", aaravSavings, now.minusDays(2)),
                buildTx("TXN-SEED0005", TransactionType.DEPOSIT, "4200.00", "4200.00",
                        "Checking Initial Funding", null, null, aaravChecking, now.minusDays(6)),
                buildTx("TXN-SEED0006", TransactionType.WITHDRAWAL, "379.50", "3820.50",
                        "Utility & Broadband Bill", null, null, aaravChecking, now.minusDays(1)),
                buildTx("TXN-SEED0007", TransactionType.DEPOSIT, "8450.00", "8450.00",
                        "Opening Account Deposit", null, null, priyaSavings, now.minusDays(10)),
                buildTx("TXN-SEED0008", TransactionType.TRANSFER_IN, "500.00", "8950.00",
                        "Monthly Rent Share (From Aarav Sharma)", "1001002001", "Aarav Sharma", priyaSavings, now.minusDays(2))
        );

        transactionRepository.saveAll(seedTx);
    }

    private BankAccount createAccount(
            String accountNumber,
            String name,
            AccountType type,
            BigDecimal balance,
            String branch,
            User owner) {
        BankAccount account = new BankAccount();
        account.setAccountNumber(accountNumber);
        account.setAccountName(name);
        account.setAccountType(type);
        account.setBalance(balance);
        account.setBranchName(branch);
        account.setStatus("ACTIVE");
        account.setUser(owner);
        return bankAccountRepository.save(account);
    }

    private Transaction buildTx(
            String ref,
            TransactionType type,
            String amount,
            String balanceAfter,
            String desc,
            String counterpartyAcct,
            String counterpartyName,
            BankAccount account,
            LocalDateTime createdAt) {
        Transaction tx = new Transaction();
        tx.setReferenceNumber(ref);
        tx.setTransactionType(type);
        tx.setAmount(new BigDecimal(amount));
        tx.setBalanceAfter(new BigDecimal(balanceAfter));
        tx.setDescription(desc);
        tx.setCounterpartyAccount(counterpartyAcct);
        tx.setCounterpartyName(counterpartyName);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setBankAccount(account);
        tx.setCreatedAt(createdAt);
        return tx;
    }
}
