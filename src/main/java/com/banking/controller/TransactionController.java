package com.banking.controller;

import com.banking.dto.AmountOperationRequest;
import com.banking.dto.TransferRequest;
import com.banking.exception.BankingException;
import com.banking.model.BankAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.model.User;
import com.banking.service.BankAccountService;
import com.banking.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Handles deposit, withdrawal, fund transfer, and transaction history views.
 */
@Controller
public class TransactionController {

    private final BankAccountService bankAccountService;
    private final TransactionService transactionService;

    public TransactionController(
            BankAccountService bankAccountService,
            TransactionService transactionService) {
        this.bankAccountService = bankAccountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/deposit")
    public String depositPage(
            @ModelAttribute("currentUser") User user,
            @RequestParam(required = false) Long accountId,
            Model model) {
        List<BankAccount> accounts = bankAccountService.getAccountsForUser(user);
        model.addAttribute("accounts", accounts);
        if (!model.containsAttribute("depositRequest")) {
            AmountOperationRequest req = new AmountOperationRequest();
            if (accountId != null) {
                req.setAccountId(accountId);
            } else if (!accounts.isEmpty()) {
                req.setAccountId(accounts.get(0).getId());
            }
            model.addAttribute("depositRequest", req);
        }
        return "deposit";
    }

    @PostMapping("/deposit")
    public String processDeposit(
            @ModelAttribute("currentUser") User user,
            @Valid @ModelAttribute("depositRequest") AmountOperationRequest depositRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            return "deposit";
        }
        try {
            Transaction tx = transactionService.deposit(user, depositRequest);
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Deposited $%,.2f into account %s. Reference: %s",
                            tx.getAmount(), tx.getBankAccount().getAccountNumber(), tx.getReferenceNumber()));
            return "redirect:/deposit?accountId=" + tx.getBankAccount().getId();
        } catch (BankingException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            return "deposit";
        }
    }

    @GetMapping("/withdraw")
    public String withdrawPage(
            @ModelAttribute("currentUser") User user,
            @RequestParam(required = false) Long accountId,
            Model model) {
        List<BankAccount> accounts = bankAccountService.getAccountsForUser(user);
        model.addAttribute("accounts", accounts);
        if (!model.containsAttribute("withdrawRequest")) {
            AmountOperationRequest req = new AmountOperationRequest();
            if (accountId != null) {
                req.setAccountId(accountId);
            } else if (!accounts.isEmpty()) {
                req.setAccountId(accounts.get(0).getId());
            }
            model.addAttribute("withdrawRequest", req);
        }
        return "withdraw";
    }

    @PostMapping("/withdraw")
    public String processWithdraw(
            @ModelAttribute("currentUser") User user,
            @Valid @ModelAttribute("withdrawRequest") AmountOperationRequest withdrawRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            return "withdraw";
        }
        try {
            Transaction tx = transactionService.withdraw(user, withdrawRequest);
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Withdrew $%,.2f from account %s. Reference: %s",
                            tx.getAmount(), tx.getBankAccount().getAccountNumber(), tx.getReferenceNumber()));
            return "redirect:/withdraw?accountId=" + tx.getBankAccount().getId();
        } catch (BankingException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            return "withdraw";
        }
    }

    @GetMapping("/transfer")
    public String transferPage(
            @ModelAttribute("currentUser") User user,
            @RequestParam(required = false) Long accountId,
            Model model) {
        List<BankAccount> accounts = bankAccountService.getAccountsForUser(user);
        model.addAttribute("accounts", accounts);
        if (!model.containsAttribute("transferRequest")) {
            TransferRequest req = new TransferRequest();
            if (accountId != null) {
                req.setSourceAccountId(accountId);
            } else if (!accounts.isEmpty()) {
                req.setSourceAccountId(accounts.get(0).getId());
            }
            model.addAttribute("transferRequest", req);
        }
        return "transfer";
    }

    @PostMapping("/transfer")
    public String processTransfer(
            @ModelAttribute("currentUser") User user,
            @Valid @ModelAttribute("transferRequest") TransferRequest transferRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            return "transfer";
        }
        try {
            Transaction tx = transactionService.transfer(user, transferRequest);
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Transferred $%,.2f to account %s. Reference: %s",
                            tx.getAmount(), tx.getCounterpartyAccount(), tx.getReferenceNumber()));
            return "redirect:/transfer?accountId=" + tx.getBankAccount().getId();
        } catch (BankingException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            return "transfer";
        }
    }

    @GetMapping("/transactions")
    public String transactionHistory(
            @ModelAttribute("currentUser") User user,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) TransactionType type,
            Model model) {
        List<BankAccount> accounts = bankAccountService.getAccountsForUser(user);
        List<Transaction> transactions = transactionService.getFilteredTransactions(user, accountId, type);

        model.addAttribute("accounts", accounts);
        model.addAttribute("transactions", transactions);
        model.addAttribute("transactionTypes", TransactionType.values());
        model.addAttribute("selectedAccountId", accountId);
        model.addAttribute("selectedType", type);
        model.addAttribute("totalCredits", transactionService.sumByDirection(transactions, true));
        model.addAttribute("totalDebits", transactionService.sumByDirection(transactions, false));
        return "transactions";
    }

    @GetMapping("/transactions/export")
    public void exportCsv(
            @ModelAttribute("currentUser") User user,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) TransactionType type,
            HttpServletResponse response) throws IOException {
        List<Transaction> transactions = transactionService.getFilteredTransactions(user, accountId, type);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"transactions.csv\"");

        try (PrintWriter writer = response.getWriter()) {
            writer.println("Reference,Date,Account Number,Type,Amount,Balance After,Description,Status");
            for (Transaction tx : transactions) {
                writer.printf("%s,%s,%s,%s,%.2f,%.2f,\"%s\",%s%n",
                        tx.getReferenceNumber(),
                        tx.getCreatedAt(),
                        tx.getBankAccount().getAccountNumber(),
                        tx.getTransactionType().name(),
                        tx.getAmount(),
                        tx.getBalanceAfter(),
                        escapeCsv(tx.getDescription()),
                        tx.getStatus().name());
            }
        }
    }

    private String escapeCsv(String input) {
        return input == null ? "" : input.replace("\"", "\"\"");
    }
}
