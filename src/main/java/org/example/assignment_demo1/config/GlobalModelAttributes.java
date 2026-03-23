package org.example.assignment_demo1.config;

import org.example.assignment_demo1.entity.User;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("currentUserName")
    public String currentUserName() {
        Authentication authentication = authentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user.getFullName();
        }
        return authentication.getName();
    }

    @ModelAttribute("currentRoles")
    public List<String> currentRoles() {
        Authentication authentication = authentication();
        if (authentication == null) {
            return List.of();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user.getRoles().stream().map(role -> role.getName().toUpperCase()).toList();
        }
        return List.of();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        return currentRoles().contains("ADMIN");
    }

    @ModelAttribute("isStaff")
    public boolean isStaff() {
        return isAdmin() || currentRoles().contains("LIBRARIAN");
    }

    private Authentication authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return authentication;
    }
}
