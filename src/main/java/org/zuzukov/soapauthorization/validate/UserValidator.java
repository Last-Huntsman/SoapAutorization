package org.zuzukov.soapauthorization.validate;

import org.springframework.stereotype.Component;
import org.zuzukov.soapauthorization.entity.User;
@Component
public class UserValidator {
    public boolean validateUser(User user) {
        if (user == null) {
            return false;
        }
        if (user.getName() == null || user.getName().isEmpty()) {
            return false;
        }
        if (user.getLogin() == null || user.getLogin().isEmpty()) {
            return false;
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return false;
        }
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

        return hasUppercase && hasDigit;
    }
}
