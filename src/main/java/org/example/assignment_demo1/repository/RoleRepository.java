package org.example.assignment_demo1.repository;

import org.example.assignment_demo1.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByNameIgnoreCase(String name);

    List<Role> findAllByOrderByNameAsc();

    List<Role> findByNameIn(Collection<String> names);
}
