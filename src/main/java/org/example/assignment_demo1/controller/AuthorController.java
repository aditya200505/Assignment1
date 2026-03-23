package org.example.assignment_demo1.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.AuthorForm;
import org.example.assignment_demo1.entity.Author;
import org.example.assignment_demo1.service.AuthorService;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("authors", authorService.findAll());
        return "authors/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String createForm(Model model) {
        model.addAttribute("authorForm", new AuthorForm());
        return "authors/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String editForm(@PathVariable Long id, Model model) {
        Author author = authorService.getRequired(id);
        AuthorForm form = new AuthorForm();
        form.setId(author.getId());
        form.setName(author.getName());
        form.setBiography(author.getBiography());
        model.addAttribute("authorForm", form);
        return "authors/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String save(@Valid @ModelAttribute("authorForm") AuthorForm form,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "authors/form";
        }
        try {
            authorService.save(form);
            redirectAttributes.addFlashAttribute("message", "Author saved successfully");
            return "redirect:/authors";
        } catch (RuntimeException ex) {
            bindingResult.reject("author.save.failed", ex.getMessage());
            return "authors/form";
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            authorService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Author deleted");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/authors";
    }
}
