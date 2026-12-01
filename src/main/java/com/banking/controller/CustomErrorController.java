package com.banking.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Renders a branded, user-friendly error page for HTTP 403/404/500 responses.
 */
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusObj = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = statusObj != null ? Integer.parseInt(statusObj.toString()) : 500;

        String title = switch (statusCode) {
            case 403 -> "Access Denied";
            case 404 -> "Page Not Found";
            default -> "Something Went Wrong";
        };

        String message = switch (statusCode) {
            case 403 -> "You do not have permission to view this resource.";
            case 404 -> "The banking page you requested could not be found.";
            default -> "An unexpected error occurred while processing your request. Please try again.";
        };

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        return "error";
    }
}
