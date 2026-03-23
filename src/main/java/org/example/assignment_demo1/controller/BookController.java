package org.example.assignment_demo1.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.BookForm;
import org.example.assignment_demo1.entity.Book;
import org.example.assignment_demo1.repository.AuthorRepository;
import org.example.assignment_demo1.service.BookService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final AuthorRepository authorRepository;

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("books", bookService.findAll(q));
        model.addAttribute("query", q);
        return "books/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String createForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("authors", authorRepository.findAllByOrderByNameAsc());
        return "books/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String editForm(@PathVariable Long id, Model model) {
        Book book = bookService.getRequired(id);
        BookForm form = new BookForm();
        form.setId(book.getId());
        form.setIsbn(book.getIsbn());
        form.setTitle(book.getTitle());
        form.setCategory(book.getCategory());
        form.setTotalCopies(book.getTotalCopies());
        form.setAuthorId(book.getAuthor().getId());
        model.addAttribute("bookForm", form);
        model.addAttribute("authors", authorRepository.findAllByOrderByNameAsc());
        return "books/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String save(@Valid @ModelAttribute("bookForm") BookForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorRepository.findAllByOrderByNameAsc());
            return "books/form";
        }
        try {
            bookService.save(form);
            redirectAttributes.addFlashAttribute("message", "Book saved successfully");
            return "redirect:/books";
        } catch (RuntimeException ex) {
            model.addAttribute("authors", authorRepository.findAllByOrderByNameAsc());
            bindingResult.reject("book.save.failed", ex.getMessage());
            return "books/form";
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Book deleted");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/books";
    }
}
