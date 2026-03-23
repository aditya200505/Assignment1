package org.example.assignment_demo1.repository;

import org.example.assignment_demo1.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = "author")
    List<Book> findAllByOrderByTitleAsc();

    @EntityGraph(attributePaths = "author")
    @Query("""
            select b
            from Book b
            where lower(b.title) like lower(concat('%', :keyword, '%'))
               or lower(b.isbn) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(b.category, '')) like lower(concat('%', :keyword, '%'))
            order by b.title
            """)
    List<Book> search(@Param("keyword") String keyword);

    @EntityGraph(attributePaths = "author")
    Optional<Book> findById(Long id);

    boolean existsByIsbnIgnoreCase(String isbn);

    long countByAuthorId(Long authorId);
}
