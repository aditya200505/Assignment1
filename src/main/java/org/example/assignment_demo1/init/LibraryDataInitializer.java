package org.example.assignment_demo1.init;

import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.entity.Author;
import org.example.assignment_demo1.entity.Book;
import org.example.assignment_demo1.entity.Role;
import org.example.assignment_demo1.entity.User;
import org.example.assignment_demo1.repository.AuthorRepository;
import org.example.assignment_demo1.repository.BookRepository;
import org.example.assignment_demo1.repository.RoleRepository;
import org.example.assignment_demo1.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class LibraryDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role admin = ensureRole("ADMIN");
        Role librarian = ensureRole("LIBRARIAN");
        Role member = ensureRole("MEMBER");

        ensureUser("admin", "admin123", "System Admin", true, Set.of(admin));
        ensureUser("librarian", "lib12345", "Library Staff", true, Set.of(librarian));
        ensureUser("member", "member123", "Library Member", true, Set.of(member));

        Author rowling = ensureAuthor("J. K. Rowling", "Author of the Harry Potter series.");
        Author orwell = ensureAuthor("George Orwell", "English novelist and essayist.");
        Author martin = ensureAuthor("Robert C. Martin", "Software engineer and author.");

        ensureBook("9780747532743", "Harry Potter and the Philosopher's Stone", "Fantasy", 5, rowling);
        ensureBook("9780451524935", "1984", "Dystopian Fiction", 4, orwell);
        ensureBook("9780132350884", "Clean Code", "Software Engineering", 3, martin);
    }

    private Role ensureRole(String name) {
        return roleRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private User ensureUser(String username, String rawPassword, String fullName, boolean active, Set<Role> roles) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> userRepository.save(User.builder()
                        .username(username)
                        .password(passwordEncoder.encode(rawPassword))
                        .fullName(fullName)
                        .active(active)
                        .roles(new LinkedHashSet<>(roles))
                        .build()));
    }

    private Author ensureAuthor(String name, String biography) {
        return authorRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> authorRepository.save(Author.builder()
                        .name(name)
                        .biography(biography)
                        .build()));
    }

    private Book ensureBook(String isbn, String title, String category, int totalCopies, Author author) {
        return bookRepository.findAll().stream()
                .filter(book -> isbn.equalsIgnoreCase(book.getIsbn()))
                .findFirst()
                .orElseGet(() -> bookRepository.save(Book.builder()
                        .isbn(isbn)
                        .title(title)
                        .category(category)
                        .totalCopies(totalCopies)
                        .availableCopies(totalCopies)
                        .author(author)
                        .build()));
    }
}
