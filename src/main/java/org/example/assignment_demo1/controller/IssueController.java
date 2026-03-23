package org.example.assignment_demo1.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.IssueForm;
import org.example.assignment_demo1.entity.User;
import org.example.assignment_demo1.repository.BookRepository;
import org.example.assignment_demo1.repository.UserRepository;
import org.example.assignment_demo1.service.IssueRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/issues")
public class IssueController {

    private final IssueRecordService issueRecordService;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String list(Model model) {
        model.addAttribute("activeIssues", issueRecordService.findActiveIssues());
        return "issues/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String createForm(Model model) {
        model.addAttribute("issueForm", new IssueForm());
        model.addAttribute("books", bookRepository.findAllByOrderByTitleAsc());
        model.addAttribute("users", userRepository.findAllByOrderByFullNameAsc());
        return "issues/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String save(@Valid @ModelAttribute("issueForm") IssueForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("books", bookRepository.findAllByOrderByTitleAsc());
            model.addAttribute("users", userRepository.findAllByOrderByFullNameAsc());
            return "issues/form";
        }
        try {
            issueRecordService.issueBook(form);
            redirectAttributes.addFlashAttribute("message", "Book issued successfully");
            return "redirect:/issues";
        } catch (RuntimeException ex) {
            model.addAttribute("books", bookRepository.findAllByOrderByTitleAsc());
            model.addAttribute("users", userRepository.findAllByOrderByFullNameAsc());
            bindingResult.reject("issue.save.failed", ex.getMessage());
            return "issues/form";
        }
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            issueRecordService.returnIssue(id);
            redirectAttributes.addFlashAttribute("message", "Book returned successfully");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/issues";
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public String mine(@AuthenticationPrincipal User currentUser, Model model) {
        model.addAttribute("history", issueRecordService.findHistoryForUsername(currentUser.getUsername()));
        return "issues/mine";
    }
}
