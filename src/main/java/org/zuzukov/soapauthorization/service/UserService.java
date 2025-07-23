package org.zuzukov.soapauthorization.service;

import org.springframework.stereotype.Service;
import org.zuzukov.soapauthorization.dto.UserWithRolesDto;
import org.zuzukov.soapauthorization.dto.UserWithoutRolesDto;
import org.zuzukov.soapauthorization.entity.Role;
import org.zuzukov.soapauthorization.entity.User;
import org.zuzukov.soapauthorization.repository.RoleRepository;
import org.zuzukov.soapauthorization.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public List<UserWithoutRolesDto> findAllWithoutRoles() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDtoWithoutRoles)
                .collect(Collectors.toList());
    }

    public Optional<UserWithRolesDto> findById(Long id) {
        if (id == null) return Optional.empty();

        return userRepository.findById(id)
                .map(this::convertToDtoWithRoles);
    }

    public boolean delete(Long id) {
        if (id == null || !userRepository.existsById(id)) {
            return false;
        }

        userRepository.deleteById(id);
        return true;
    }

    public Long save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        if (user.getRoles() != null) {
            Set<Role> managedRoles = user.getRoles().stream()
                    .map(role -> roleRepository.findByName(role.getName()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            user.setRoles( managedRoles);
        }

        return userRepository.save(user).getId();
    }

    public boolean update(User user) {
        if (user == null || user.getId() == null) return false;

        return userRepository.findById(user.getId())
                .map(existingUser -> {
                    updateUserFields(existingUser, user);
                    userRepository.save(existingUser);
                    return true;
                })
                .orElse(false);
    }

    private void updateUserFields(User existing, User updated) {
        existing.setName(updated.getName());
        existing.setLogin(updated.getLogin());
        existing.setPassword(updated.getPassword());

        // Обновляем роли
        existing.getRoles().clear();
        if (updated.getRoles() != null) {
            Set<Role> managedRoles = updated.getRoles().stream()
                    .map(role -> roleRepository.findByName(role.getName()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            existing.getRoles().addAll(managedRoles);
        }
    }

    private UserWithoutRolesDto convertToDtoWithoutRoles(User user) {
        return new UserWithoutRolesDto(
                user.getId(),
                user.getName(),
                user.getLogin(),
                user.getPassword()
        );
    }

    private UserWithRolesDto convertToDtoWithRoles(User user) {
        return new UserWithRolesDto(
                user.getId(),
                user.getName(),
                user.getLogin(),
                user.getPassword(),
                user.getRoles()
        );
    }
}