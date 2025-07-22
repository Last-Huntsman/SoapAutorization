package org.zuzukov.soapauthorization.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zuzukov.soapauthorization.dto.UserWithRolesDto;
import org.zuzukov.soapauthorization.dto.UserWithoutRolesDto;
import org.zuzukov.soapauthorization.entity.Users;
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
        Optional<Users> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            Users user = userOptional.get();
            return new UserWithRolesDto(user.getId(), user.getName(), user.getLogin(), user.getRoles());
        }
        return null;

    }

    public boolean delete(Users user) {
        Optional<Users> userOptional = userRepository.findById(user.getId());
        if (userOptional.isPresent()) {
            userRepository.delete(user);
            return true;
        }
        return false;
    }
    public void save(Users user) {
        userRepository.save(user);
    }
    public boolean update(Users user) {
        Optional<Users> userOptional = userRepository.findById(user.getId());
        if (userOptional.isPresent()) {
            Users existingUser = userOptional.get();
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

