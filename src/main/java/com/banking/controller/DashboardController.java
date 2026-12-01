package com.banking.controller;

import com.banking.model.BankAccount;
import com.banking.model.Transaction;
import com.banking.model.User;
import com.banking.service.BankAccountService;
import com.banking.service.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * Displays the customer's main banking dashboard with balances, accounts, and recent activity.
 */
@Controller
public class DashboardController {

    private final BankAccountService bankAccountService;
    private final TransactionService transactionService;

    public DashboardController(
            BankAccountService bankAccountService,
            TransactionService transactionService) {
        this.bankAccountService = bankAccountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @ModelAttribute("currentUser") User user,
            @RequestParam(required = false) Long accountId,
            Model model) {
        List<BankAccount> accounts = bankAccountService.getAccountsForUser(user);
        BankAccount primaryAccount = accounts.stream()
                .filter(a -> accountId != null && a.getId().equals(accountId))
                .findFirst()
                .orElse(accounts.isEmpty() ? null : accounts.get(0));

        List<Transaction> allUserTransactions = transactionService.getFilteredTransactions(user, null, null);
        List<Transaction> recentTransactions = transactionService.getRecentTransactions(user, 6);

        BigDecimal totalBalance = bankAccountService.getTotalBalance(user);
        BigDecimal totalCredits = transactionService.sumByDirection(allUserTransactions, true);
        BigDecimal totalDebits = transactionService.sumByDirection(allUserTransactions, false);

        model.addAttribute("accounts", accounts);
        model.addAttribute("primaryAccount", primaryAccount);
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("totalCredits", totalCredits);
        model.addAttribute("totalDebits", totalDebits);
        model.addAttribute("transactionCount", allUserTransactions.size());
        model.addAttribute("recentTransactions", recentTransactions);

        return "dashboard";
    }
}
