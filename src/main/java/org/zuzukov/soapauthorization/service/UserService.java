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
    @Autowired
    UserRepository userRepository;

    public List<UserWithoutRolesDto> findAllWithoutRoles() {
        return userRepository
                .findAll()
                .stream()
                .map(user -> new UserWithoutRolesDto(
                        user.getId(),
                        user.getName(),
                        user.getLogin()))
                .toList();
    }

    public UserWithRolesDto findById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            return new UserWithRolesDto(user.getId(), user.getName(), user.getLogin(), user.getRoles());
        }
        return null;

    }

    public boolean delete(long id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            userRepository.delete(userOptional.get());
            return true;
        }
        return false;
    }
    public Long save(User user) {
        return userRepository.save(user).getId();
    }
    public boolean update(User user) {
        Optional<User> userOptional = userRepository.findById(user.getId());
        if (userOptional.isPresent()) {
            User existingUser = userOptional.get();
            existingUser.setName(user.getName());
            existingUser.setLogin(user.getLogin());
            existingUser.setPassword(user.getPassword());
            existingUser.getRoles().clear();
            existingUser.getRoles().addAll(user.getRoles());

            userRepository.save(existingUser);
            return true;
        }

        return false;
    }
}

