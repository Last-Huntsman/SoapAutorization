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

    public List<UserWithRolesDto> findAllWithRoles() {
        return userRepository
                .findAll()
                .stream()
                .map(user -> new UserWithRolesDto(
                        user.getId(),
                        user.getName(),
                        user.getLogin(),
                        user.getRoles()))
                .toList();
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
            userRepository.save(user);
            return true;
        }
       return false;
    }
}

