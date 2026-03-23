package org.example.assignment_demo1.service;

import lombok.RequiredArgsConstructor;
import org.example.assignment_demo1.dto.RegisterForm;
import org.example.assignment_demo1.dto.UserForm;
import org.example.assignment_demo1.entity.Role;
import org.example.assignment_demo1.entity.User;
import org.example.assignment_demo1.repository.RoleRepository;
import org.example.assignment_demo1.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByFullNameAsc();
    }

    @Transactional(readOnly = true)
    public User getRequired(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public User save(UserForm form) {
        User user = form.getId() == null ? new User() : getRequired(form.getId());

        user.setUsername(form.getUsername().trim());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setFullName(form.getFullName().trim());
        user.setActive(Boolean.TRUE.equals(form.getActive()));
        user.setRoles(resolveRoles(form.getRoleIds()));
        return userRepository.save(user);
    }

    @Transactional
    public User registerMember(RegisterForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalStateException("Username already exists");
        }

        Role memberRole = roleRepository.findByNameIgnoreCase("MEMBER")
                .orElseThrow(() -> new IllegalStateException("Member role is not configured"));

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setFullName(form.getFullName().trim());
        user.setActive(true);
        user.setRoles(new LinkedHashSet<>(Set.of(memberRole)));
        return userRepository.save(user);
    }

    private Set<Role> resolveRoles(List<Long> roleIds) {
        Set<Role> roles = new LinkedHashSet<>();
        if (roleIds == null) {
            return roles;
        }
        for (Long roleId : roleIds) {
            roleRepository.findById(roleId).ifPresent(roles::add);
        }
        return roles;
    }
}
