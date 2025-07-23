package org.zuzukov.soapauthorization.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zuzukov.soapauthorization.dto.UserWithRolesDto;
import org.zuzukov.soapauthorization.dto.UserWithoutRolesDto;
import org.zuzukov.soapauthorization.entity.User;
import org.zuzukov.soapauthorization.repository.UserRepository;

import java.util.List;
import java.util.Optional;
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserWithoutRolesDto> findAllWithoutRoles() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDtoWithoutRoles)
                .toList();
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
        if (user == null) return null;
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

    private void updateUserFields(User existing, User updated) {
        existing.setName(updated.getName());
        existing.setLogin(updated.getLogin());
        existing.setPassword(updated.getPassword());

        existing.getRoles().clear();
        if (updated.getRoles() != null) {
            existing.getRoles().addAll(updated.getRoles());
        }
    }
}