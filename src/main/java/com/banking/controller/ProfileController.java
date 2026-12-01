package com.banking.controller;

import com.banking.dto.PasswordChangeRequest;
import com.banking.dto.ProfileUpdateRequest;
import com.banking.exception.BankingException;
import com.banking.model.User;
import com.banking.service.BankAccountService;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Displays customer profile details and handles contact updates and password changes.
 */
@Controller
public class ProfileController {

    private final UserService userService;
    private final BankAccountService bankAccountService;

    public ProfileController(UserService userService, BankAccountService bankAccountService) {
        this.userService = userService;
        this.bankAccountService = bankAccountService;
    }

    @GetMapping("/profile")
    public String profilePage(@ModelAttribute("currentUser") User user, Model model) {
        populateProfileModel(user, model);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @ModelAttribute("currentUser") User user,
            @Valid @ModelAttribute("profileUpdateRequest") ProfileUpdateRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateProfileModel(user, model);
            return "profile";
        }
        userService.updateProfile(user, request);
        redirectAttributes.addFlashAttribute("successMessage", "Your profile information has been updated.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(
            @ModelAttribute("currentUser") User user,
            @Valid @ModelAttribute("passwordChangeRequest") PasswordChangeRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateProfileModel(user, model);
            return "profile";
        }
        try {
            userService.changePassword(user, request);
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully.");
            return "redirect:/profile";
        } catch (BankingException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateProfileModel(user, model);
            return "profile";
        }
    }

    private void populateProfileModel(User user, Model model) {
        model.addAttribute("accounts", bankAccountService.getAccountsForUser(user));
        model.addAttribute("totalBalance", bankAccountService.getTotalBalance(user));

        if (!model.containsAttribute("profileUpdateRequest")) {
            ProfileUpdateRequest updateReq = new ProfileUpdateRequest();
            updateReq.setFullName(user.getFullName());
            updateReq.setPhone(user.getPhone());
            updateReq.setAddress(user.getAddress());
            model.addAttribute("profileUpdateRequest", updateReq);
        }
        if (!model.containsAttribute("passwordChangeRequest")) {
            model.addAttribute("passwordChangeRequest", new PasswordChangeRequest());
        }
    }
}
