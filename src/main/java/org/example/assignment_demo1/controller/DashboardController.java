package org.example.assignment_demo1.controller;

import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.entity.User;
import org.example.assignment_demo1.repository.AuthorRepository;
import org.example.assignment_demo1.repository.BookRepository;
import org.example.assignment_demo1.repository.IssueRecordRepository;
import org.example.assignment_demo1.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final IssueRecordRepository issueRecordRepository;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User currentUser, Model model) {
        model.addAttribute("bookCount", bookRepository.count());
        model.addAttribute("authorCount", authorRepository.count());
        model.addAttribute("activeIssueCount", issueRecordRepository.countByReturnedAtIsNull());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("borrowedCount", issueRecordRepository.countByBorrowerUsernameAndReturnedAtIsNull(currentUser.getUsername()));
        return "dashboard";
    }
}
