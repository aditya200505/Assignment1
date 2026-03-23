package org.example.assignment_demo1.service;

import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.AuthorForm;
import org.example.assignment_demo1.entity.Author;
import org.example.assignment_demo1.repository.AuthorRepository;
import org.example.assignment_demo1.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public List<Author> findAll() {
        return authorRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Author getRequired(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));
    }

    @Transactional
    public Author save(AuthorForm form) {
        Author author = form.getId() == null ? new Author() : getRequired(form.getId());
        author.setName(form.getName().trim());
        author.setBiography(form.getBiography());
        return authorRepository.save(author);
    }

    @Transactional
    public void delete(Long id) {
        if (bookRepository.countByAuthorId(id) > 0) {
            throw new IllegalStateException("Delete the books for this author first");
        }
        authorRepository.deleteById(id);
    }
}
