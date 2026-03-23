package org.example.assignment_demo1.repository;

import org.example.assignment_demo1.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByUsernameIgnoreCase(String username);

    @EntityGraph(attributePaths = "roles")
    List<User> findAllByOrderByFullNameAsc();

    boolean existsByUsernameIgnoreCase(String username);
}
