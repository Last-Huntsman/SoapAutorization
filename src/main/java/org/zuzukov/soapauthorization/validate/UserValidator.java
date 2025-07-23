package org.zuzukov.soapauthorization.validate;

import org.springframework.stereotype.Component;
import org.zuzukov.soapauthorization.entity.User;
import org.zuzukov.soapauthorization.soap.gen.ValidationError;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserValidator {

    public List<ValidationError> validate(User user) {
        List<ValidationError> errors = new ArrayList<>();

        if (user == null) {
            ValidationError error = new ValidationError();
            error.setField("user");
            error.setMessage("User cannot be null");
            errors.add(error);
            return errors;
        }

        if (user.getName() == null || user.getName().isEmpty()) {
            ValidationError error = new ValidationError();
            error.setField("name");
            error.setMessage("Name is required");
            errors.add(error);
        }

        if (user.getLogin() == null || user.getLogin().isEmpty()) {
            ValidationError error = new ValidationError();
            error.setField("login");
            error.setMessage("Login is required");
            errors.add(error);
        }

        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            ValidationError error = new ValidationError();
            error.setField("password");
            error.setMessage("Password is required");
            errors.add(error);
        } else {
            boolean hasUppercase = false;
            boolean hasDigit = false;
            for (char ch : user.getPassword().toCharArray()) {
                if (Character.isUpperCase(ch)) {
                    hasUppercase = true;
                }
                if (Character.isDigit(ch)) {
                    hasDigit = true;
                }
            }

            if (!hasUppercase || !hasDigit) {
                ValidationError error = new ValidationError();
                error.setField("password");
                error.setMessage("Password must contain at least one uppercase letter and one digit");
                errors.add(error);
            }
        }

        return errors;
    }
}
