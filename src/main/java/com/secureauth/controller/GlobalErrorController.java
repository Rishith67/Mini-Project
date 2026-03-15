package com.secureauth.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class GlobalErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object errorMessage = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object requestUri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int status = 500;
        if (statusCode != null) {
            status = Integer.parseInt(statusCode.toString());
        }

        // For 200 "errors" — this means a redirect landed on /error by mistake
        // Just send them back to login
        if (status == 200) {
            return "redirect:/login";
        }

        String message;
        switch (status) {
            case 400: message = "Bad request. Please check your input."; break;
            case 401: message = "Authentication required. Please log in."; break;
            case 403: message = "Access denied. You don't have permission to view this page."; break;
            case 404: message = "Page not found: " + (requestUri != null ? requestUri : "unknown"); break;
            case 500: message = "Internal server error. Please try again later."; break;
            default:  message = errorMessage != null && !errorMessage.toString().isEmpty()
                               ? errorMessage.toString()
                               : HttpStatus.valueOf(status).getReasonPhrase();
        }

        model.addAttribute("status", status);
        model.addAttribute("message", message);
        return "error";
    }
}
