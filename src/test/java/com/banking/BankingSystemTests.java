package com.banking;

import com.banking.dto.AmountOperationRequest;
import com.banking.dto.CreateAccountRequest;
import com.banking.dto.RegisterRequest;
import com.banking.dto.TransferRequest;
import com.banking.exception.BankingException;
import com.banking.model.AccountType;
import com.banking.model.BankAccount;
import com.banking.model.User;
import com.banking.repository.BankAccountRepository;
import com.banking.service.BankAccountService;
import com.banking.service.TransactionService;
import com.banking.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BankingSystemTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private BankAccountService bankAccountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void registrationHashesPasswordAndRejectsDuplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test Customer");
        req.setEmail("testuser@example.com");
        req.setPhone("+91 99999 88888");
        req.setAddress("100 Park Street, Kolkata");
        req.setPassword("Secure@123");
        req.setConfirmPassword("Secure@123");

        User created = userService.registerCustomer(req);
        assertNotNull(created.getId());
        assertTrue(created.getCustomerId().startsWith("CUST-"));
        assertNotEquals("Secure@123", created.getPassword());
        assertTrue(passwordEncoder.matches("Secure@123", created.getPassword()));

        assertThrows(BankingException.class, () -> userService.registerCustomer(req));
    }

    @Test
    void depositWithdrawAndTransferEnforceBalanceValidation() {
        User alice = createUser("alice@example.com", "Alice Roy");
        User bob = createUser("bob@example.com", "Bob Das");

        BankAccount aliceAcct = openAccount(alice, "Alice Savings", new BigDecimal("500.00"));
        BankAccount bobAcct = openAccount(bob, "Bob Checking", new BigDecimal("100.00"));

        AmountOperationRequest dep = new AmountOperationRequest();
        dep.setAccountId(aliceAcct.getId());
        dep.setAmount(new BigDecimal("200.00"));
        transactionService.deposit(alice, dep);
        assertEquals(new BigDecimal("700.00"), bankAccountService.getOwnedAccount(aliceAcct.getId(), alice).getBalance());

        AmountOperationRequest wd = new AmountOperationRequest();
        wd.setAccountId(aliceAcct.getId());
        wd.setAmount(new BigDecimal("150.00"));
        transactionService.withdraw(alice, wd);
        assertEquals(new BigDecimal("550.00"), bankAccountService.getOwnedAccount(aliceAcct.getId(), alice).getBalance());

        AmountOperationRequest overdraft = new AmountOperationRequest();
        overdraft.setAccountId(aliceAcct.getId());
        overdraft.setAmount(new BigDecimal("1000.00"));
        assertThrows(BankingException.class, () -> transactionService.withdraw(alice, overdraft));

        TransferRequest transfer = new TransferRequest();
        transfer.setSourceAccountId(aliceAcct.getId());
        transfer.setTargetAccountNumber(bobAcct.getAccountNumber());
        transfer.setAmount(new BigDecimal("250.00"));
        transfer.setDescription("Rent Split");
        transactionService.transfer(alice, transfer);

        assertEquals(new BigDecimal("300.00"), bankAccountService.getOwnedAccount(aliceAcct.getId(), alice).getBalance());
        assertEquals(new BigDecimal("350.00"), bankAccountService.getOwnedAccount(bobAcct.getId(), bob).getBalance());

        TransferRequest tooLarge = new TransferRequest();
        tooLarge.setSourceAccountId(aliceAcct.getId());
        tooLarge.setTargetAccountNumber(bobAcct.getAccountNumber());
        tooLarge.setAmount(new BigDecimal("999.00"));
        assertThrows(BankingException.class, () -> transactionService.transfer(alice, tooLarge));
    }

    @Test
    void publicAuthPagesRenderAndProtectedRoutesRedirect() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Meera Krishnan")
                        .param("email", "meera@example.com")
                        .param("phone", "+91 98765 11223")
                        .param("address", "22 Anna Salai, Chennai")
                        .param("password", "Meera@1234")
                        .param("confirmPassword", "Meera@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "aarav@bankdemo.com", roles = "USER")
    void authenticatedUserCanPerformAllWebOperations() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aarav Sharma")))
                .andExpect(content().string(containsString("1001002001")));

        mockMvc.perform(get("/accounts")).andExpect(status().isOk());
        mockMvc.perform(get("/deposit")).andExpect(status().isOk());
        mockMvc.perform(get("/withdraw")).andExpect(status().isOk());
        mockMvc.perform(get("/transfer")).andExpect(status().isOk());
        mockMvc.perform(get("/transactions")).andExpect(status().isOk());
        mockMvc.perform(get("/profile")).andExpect(status().isOk());

        mockMvc.perform(get("/transactions/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")));

        mockMvc.perform(get("/api/accounts/lookup").param("accountNumber", "1002003001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.found").value(true))
                .andExpect(jsonPath("$.holderName").value("Priya Nair"));

        BankAccount primary = bankAccountRepository.findByAccountNumber("1001002001").orElseThrow();

        // Create new account via web form
        mockMvc.perform(post("/accounts")
                        .with(csrf())
                        .param("accountName", "Travel Reserve")
                        .param("accountType", "SAVINGS")
                        .param("branchName", "Bengaluru Branch")
                        .param("initialDeposit", "1000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/accounts"));

        // Deposit via web form
        mockMvc.perform(post("/deposit")
                        .with(csrf())
                        .param("accountId", primary.getId().toString())
                        .param("amount", "500.00")
                        .param("description", "Web Deposit Test"))
                .andExpect(status().is3xxRedirection());

        // Withdraw exceeding balance returns form with error message
        mockMvc.perform(post("/withdraw")
                        .with(csrf())
                        .param("accountId", primary.getId().toString())
                        .param("amount", "999999.00")
                        .param("description", "Too Large"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Insufficient balance")));

        // Valid transfer via web form
        mockMvc.perform(post("/transfer")
                        .with(csrf())
                        .param("sourceAccountId", primary.getId().toString())
                        .param("targetAccountNumber", "1002003001")
                        .param("amount", "250.00")
                        .param("description", "Web Transfer Test"))
                .andExpect(status().is3xxRedirection());

        // Profile update via web form
        mockMvc.perform(post("/profile/update")
                        .with(csrf())
                        .param("fullName", "Aarav Sharma")
                        .param("phone", "+91 98765 43210")
                        .param("address", "42 MG Road, Bengaluru, Karnataka 560001"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    private User createUser(String email, String name) {
        RegisterRequest req = new RegisterRequest();
        req.setFullName(name);
        req.setEmail(email);
        req.setPhone("+91 90000 11111");
        req.setAddress("123 Main Road, Mumbai");
        req.setPassword("Pass@1234");
        req.setConfirmPassword("Pass@1234");
        return userService.registerCustomer(req);
    }

    private BankAccount openAccount(User user, String name, BigDecimal initial) {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountName(name);
        req.setAccountType(AccountType.SAVINGS);
        req.setBranchName("Main Branch");
        req.setInitialDeposit(initial);
        return bankAccountService.createAccount(user, req);
    }
}
