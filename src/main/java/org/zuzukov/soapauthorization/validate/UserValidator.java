package org.zuzukov.soapauthorization.validate;

import org.springframework.stereotype.Component;
import org.zuzukov.soapauthorization.entity.User;
import org.zuzukov.soapauthorization.repository.RoleRepository;
import org.zuzukov.soapauthorization.soap.gen.ValidationError;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserValidator {
    private static final int MIN_PASSWORD_LENGTH = 6;
    private final RoleRepository roleRepository;

    public UserValidator(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<ValidationError> validate(User user) {
        List<ValidationError> errors = new ArrayList<>();

        if (user == null) {
            addError(errors, "user", "User cannot be null");
            return errors;
        }

        validateName(user, errors);
        validateLogin(user, errors);
        validatePassword(user, errors);
        validateRoles(user, errors);

        return errors;
    }

    private void validateName(User user, List<ValidationError> errors) {
        if (user.getName() == null || user.getName().isEmpty()) {
            addError(errors, "name", "Name is required");
        }
    }

    private void validateLogin(User user, List<ValidationError> errors) {
        if (user.getLogin() == null || user.getLogin().isEmpty()) {
            addError(errors, "login", "Login is required");
        }
    }

    private void validatePassword(User user, List<ValidationError> errors) {
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            addError(errors, "password", "Password is required");
            return;
        }


        boolean hasUppercase = false;
        boolean hasDigit = false;

        for (char ch : user.getPassword().toCharArray()) {
            if (Character.isUpperCase(ch)) hasUppercase = true;
            if (Character.isDigit(ch)) hasDigit = true;
            if (hasUppercase && hasDigit) break;
        }

        if (!hasUppercase) {
            addError(errors, "password", "Password must contain at least one uppercase letter");
        }
        if (!hasDigit) {
            addError(errors, "password", "Password must contain at least one digit");
        }
    }

    private void validateRoles(User user, List<ValidationError> errors) {
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            addError(errors, "roles", "User must have at least one role");
            return;
        }

        user.getRoles().forEach(role -> {
            if (role.getName() == null || role.getName().isEmpty()) {
                addError(errors, "roles", "Role name cannot be empty");
            } else if (roleRepository.findByName(role.getName()) == null) {
                addError(errors, "roles",
                        String.format("Role '%s' does not exist", role.getName()));
            }
        });
    }

    private void addError(List<ValidationError> errors, String field, String message) {
        ValidationError error = new ValidationError();
        error.setField(field);
        error.setMessage(message);
        errors.add(error);
    }
}