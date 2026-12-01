package com.banking.controller;

import com.banking.dto.CreateAccountRequest;
import com.banking.exception.BankingException;
import com.banking.model.AccountType;
import com.banking.model.BankAccount;
import com.banking.model.User;
import com.banking.service.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Manages bank account listing, creation, and recipient account verification.
 */
@Controller
public class AccountController {

    private final BankAccountService bankAccountService;

    public AccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @GetMapping("/accounts")
    public String accountsPage(@ModelAttribute("currentUser") User user, Model model) {
        List<BankAccount> accounts = bankAccountService.getAccountsForUser(user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("accountTypes", AccountType.values());
        model.addAttribute("totalBalance", bankAccountService.getTotalBalance(user));
        if (!model.containsAttribute("createAccountRequest")) {
            model.addAttribute("createAccountRequest", new CreateAccountRequest());
        }
        return "accounts";
    }

    @PostMapping("/accounts")
    public String createAccount(
            @ModelAttribute("currentUser") User user,
            @Valid @ModelAttribute("createAccountRequest") CreateAccountRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            model.addAttribute("accountTypes", AccountType.values());
            model.addAttribute("totalBalance", bankAccountService.getTotalBalance(user));
            return "accounts";
        }
        try {
            BankAccount created = bankAccountService.createAccount(user, request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "New " + created.getAccountType().getDisplayName()
                            + " opened successfully! Account Number: " + created.getAccountNumber());
            return "redirect:/accounts";
        } catch (BankingException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
            model.addAttribute("accountTypes", AccountType.values());
            model.addAttribute("totalBalance", bankAccountService.getTotalBalance(user));
            return "accounts";
        }
    }

    /**
     * JSON endpoint used by the Transfer page to verify recipient account holder details before sending funds.
     */
    @GetMapping("/api/accounts/lookup")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> lookupAccount(@RequestParam String accountNumber) {
        return bankAccountService.findByAccountNumber(accountNumber)
                .map(account -> ResponseEntity.ok(Map.<String, Object>of(
                        "found", true,
                        "accountNumber", account.getAccountNumber(),
                        "accountName", account.getAccountName(),
                        "accountType", account.getAccountType().getDisplayName(),
                        "holderName", account.getUser().getFullName()
                )))
                .orElseGet(() -> ResponseEntity.ok(Map.of(
                        "found", false,
                        "message", "No active account matches that number."
                )));
    }
}
