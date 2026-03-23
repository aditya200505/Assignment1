package org.example.assignment_demo1.service;

import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.IssueForm;
import org.example.assignment_demo1.entity.Book;
import org.example.assignment_demo1.entity.IssueRecord;
import org.example.assignment_demo1.entity.IssueStatus;
import org.example.assignment_demo1.entity.User;
import org.example.assignment_demo1.repository.BookRepository;
import org.example.assignment_demo1.repository.IssueRecordRepository;
import org.example.assignment_demo1.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueRecordService {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private final IssueRecordRepository issueRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<IssueRecord> findActiveIssues() {
        return issueRecordRepository.findActiveIssues();
    }

    @Transactional(readOnly = true)
    public List<IssueRecord> findHistoryForUsername(String username) {
        return issueRecordRepository.findByBorrowerUsernameOrderByIssuedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public IssueRecord getRequired(Long id) {
        return issueRecordRepository.findDetailedById(id)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found"));
    }

    @Transactional
    public IssueRecord issueBook(IssueForm form) {
        Book book = bookRepository.findById(form.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        User borrower = userRepository.findById(form.getBorrowerId())
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies for this book");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        IssueRecord record = IssueRecord.builder()
                .book(book)
                .borrower(borrower)
                .issuedAt(LocalDateTime.now())
                .dueAt(LocalDateTime.now().plusDays(DEFAULT_LOAN_DAYS))
                .status(IssueStatus.ISSUED)
                .build();

        return issueRecordRepository.save(record);
    }

    @Transactional
    public IssueRecord returnIssue(Long id) {
        IssueRecord record = getRequired(id);
        if (record.getReturnedAt() != null) {
            throw new IllegalStateException("This book has already been returned");
        }

        record.setReturnedAt(LocalDateTime.now());
        record.setStatus(IssueStatus.RETURNED);

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return issueRecordRepository.save(record);
    }
}
