package org.example.assignment_demo1.repository;

import org.example.assignment_demo1.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    @Query("""
            select ir
            from IssueRecord ir
            join fetch ir.book b
            join fetch b.author
            join fetch ir.borrower
            where ir.returnedAt is null
            order by ir.issuedAt desc
            """)
    List<IssueRecord> findActiveIssues();

    @Query("""
            select ir
            from IssueRecord ir
            join fetch ir.book b
            join fetch b.author
            join fetch ir.borrower
            where ir.borrower.username = :username
            order by ir.issuedAt desc
            """)
    List<IssueRecord> findByBorrowerUsernameOrderByIssuedAtDesc(@Param("username") String username);

    @Query("""
            select ir
            from IssueRecord ir
            join fetch ir.book b
            join fetch b.author
            join fetch ir.borrower
            where ir.id = :id
            """)
    Optional<IssueRecord> findDetailedById(@Param("id") Long id);

    long countByReturnedAtIsNull();

    long countByBorrowerUsernameAndReturnedAtIsNull(String username);

    long countByBookIdAndReturnedAtIsNull(Long bookId);
}
