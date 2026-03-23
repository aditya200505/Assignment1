package org.example.assignment_demo1.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.UserForm;
import org.example.assignment_demo1.service.UserService;
import org.example.assignment_demo1.repository.RoleRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        model.addAttribute("roles", roleRepository.findAllByOrderByNameAsc());
        return "users/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String save(@Valid @ModelAttribute("userForm") UserForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAllByOrderByNameAsc());
            return "users/form";
        }
        try {
            userService.save(form);
            redirectAttributes.addFlashAttribute("message", "User saved successfully");
            return "redirect:/users";
        } catch (RuntimeException ex) {
            model.addAttribute("roles", roleRepository.findAllByOrderByNameAsc());
            bindingResult.reject("user.save.failed", ex.getMessage());
            return "users/form";
        }
    }
}
