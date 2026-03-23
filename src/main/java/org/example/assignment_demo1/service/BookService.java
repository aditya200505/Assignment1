package org.example.assignment_demo1.service;

import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.BookForm;
import org.example.assignment_demo1.entity.Author;
import org.example.assignment_demo1.entity.Book;
import org.example.assignment_demo1.repository.AuthorRepository;
import org.example.assignment_demo1.repository.BookRepository;
import org.example.assignment_demo1.repository.IssueRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final IssueRecordRepository issueRecordRepository;

    @Transactional(readOnly = true)
    public List<Book> findAll(String query) {
        if (query == null || query.isBlank()) {
            return bookRepository.findAllByOrderByTitleAsc();
        }
        return bookRepository.search(query.trim());
    }

    @Transactional(readOnly = true)
    public Book getRequired(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }

    @Transactional
    public Book save(BookForm form) {
        Author author = authorRepository.findById(form.getAuthorId())
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));

        Book book = form.getId() == null ? new Book() : getRequired(form.getId());
        long activeIssues = form.getId() == null ? 0 : issueRecordRepository.countByBookIdAndReturnedAtIsNull(form.getId());

        int totalCopies = form.getTotalCopies();
        if (totalCopies < activeIssues) {
            throw new IllegalStateException("Total copies cannot be less than active issues");
        }

        book.setIsbn(form.getIsbn().trim());
        book.setTitle(form.getTitle().trim());
        book.setCategory(form.getCategory());
        book.setAuthor(author);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(totalCopies - (int) activeIssues);
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(Long id) {
        long activeIssues = issueRecordRepository.countByBookIdAndReturnedAtIsNull(id);
        if (activeIssues > 0) {
            throw new IllegalStateException("Return all active issues before deleting this book");
        }
        if (issueRecordRepository.findAll().stream().anyMatch(record -> record.getBook().getId().equals(id))) {
            throw new IllegalStateException("Cannot delete a book with issue history");
        }
        bookRepository.deleteById(id);
    }
}
