package org.zuzukov.soapauthorization.endpoint;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.zuzukov.soapauthorization.dto.UserWithRolesDto;
import org.zuzukov.soapauthorization.dto.UserWithoutRolesDto;
import org.zuzukov.soapauthorization.entity.Role;
import org.zuzukov.soapauthorization.entity.Users;
import org.zuzukov.soapauthorization.service.UserService;
import org.zuzukov.soapauthorization.soap.gen.*;
import org.zuzukov.soapauthorization.validate.UserValidator;

import java.util.ArrayList;
import java.util.List;

@Endpoint
public class UserEndpoint {
    private static final String NAMESPACE_URI = "http://zuzukov.org/soapauthorization/soap";

    @Autowired
    private UserService userService;

    @Autowired
    private UserValidator userValidator;

    // 1. Получить всех пользователей без ролей
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getAllUsersWithoutRolesRequest")
    @ResponsePayload
    public GetAllUsersWithoutRolesResponse getAllUsersWithoutRoles(
            @RequestPayload GetAllUsersWithoutRolesRequest request) {

        GetAllUsersWithoutRolesResponse response = new GetAllUsersWithoutRolesResponse();
        response.setSuccess(true);

        try {
            List<UserWithoutRolesDto> users = userService.findAllWithoutRoles();

            GetAllUsersWithoutRolesResponse.Users usersWrapper = new GetAllUsersWithoutRolesResponse.Users();
            List<UserWithoutRoles> soapUsers = new ArrayList<>();

            for (UserWithoutRolesDto userDto : users) {
                UserWithoutRoles soapUser = new UserWithoutRoles();
                soapUser.setId(userDto.getId());
                soapUser.setName(userDto.getName());
                soapUser.setLogin(userDto.getLogin());
                soapUsers.add(soapUser);
            }

            usersWrapper.getUser().addAll(soapUsers);
            response.setUsers(usersWrapper);

        } catch (Exception e) {
            response.setSuccess(false);
            addError(response, "system", "Internal server error: " + e.getMessage());
        }

        return response;
    }

    // 2. Получить пользователя по ID с ролями
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getUserByIdRequest")
    @ResponsePayload
    public GetUserByIdResponse getUserById(@RequestPayload GetUserByIdRequest request) {

        GetUserByIdResponse response = new GetUserByIdResponse();

        try {
            UserWithRolesDto userDto = userService.findById(request.getId());

            if (userDto == null) {
                response.setSuccess(false);
                addError(response, "id", "User with id " + request.getId() + " not found");
                return response;
            }

            UserWithRoles soapUser = new UserWithRoles();
            soapUser.setId(userDto.getId());
            soapUser.setName(userDto.getName());
            soapUser.setLogin(userDto.getLogin());

            // Конвертируем роли
            if (userDto.getRoles() != null && !userDto.getRoles().isEmpty()) {
                UserWithRoles.Roles rolesWrapper = new UserWithRoles.Roles();
                for (Role role : userDto.getRoles()) {
                    rolesWrapper.getRole().add(RoleType.fromValue(role.name()));
                }
                soapUser.setRoles(rolesWrapper);
            }

            response.setUser(soapUser);
            response.setSuccess(true);

        } catch (Exception e) {
            response.setSuccess(false);
            addError(response, "system", "Internal server error: " + e.getMessage());
        }

        return response;
    }

    // 3. Удалить пользователя
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "deleteUserRequest")
    @ResponsePayload
    public DeleteUserResponse deleteUser(@RequestPayload DeleteUserRequest request) {

        DeleteUserResponse response = new DeleteUserResponse();

        try {
            Users user = new Users();
            user.setId(request.getId());

            boolean deleted = userService.delete(user);

            if (deleted) {
                response.setSuccess(true);
            } else {
                response.setSuccess(false);
                addError(response, "id", "User with id " + request.getId() + " not found");
            }

        } catch (Exception e) {
            response.setSuccess(false);
            addError(response, "system", "Internal server error: " + e.getMessage());
        }

        return response;
    }

    // 4. Добавить нового пользователя
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "addUserRequest")
    @ResponsePayload
    public AddUserResponse addUser(@RequestPayload AddUserRequest request) {

        AddUserResponse response = new AddUserResponse();

        try {
            Users user = convertToEntity(request.getUser());

            // Валидация
            if (!userValidator.validateUser(user)) {
                response.setSuccess(false);
                addValidationErrors(response, user);
                return response;
            }

            userService.save(user);

            response.setSuccess(true);
            response.setUserId(user.getId());

        } catch (Exception e) {
            response.setSuccess(false);
            addError(response, "system", "Internal server error: " + e.getMessage());
        }

        return response;
    }

    // 5. Обновить пользователя
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateUserRequest")
    @ResponsePayload
    public UpdateUserResponse updateUser(@RequestPayload UpdateUserRequest request) {

        UpdateUserResponse response = new UpdateUserResponse();

        try {
            Users user = convertToEntity(request.getUser());

            // Валидация
            if (!userValidator.validateUser(user)) {
                response.setSuccess(false);
                addValidationErrors(response, user);
                return response;
            }

            boolean updated = userService.update(user);

            if (updated) {
                response.setSuccess(true);
            } else {
                response.setSuccess(false);
                addError(response, "id", "User with id " + user.getId() + " not found");
            }

        } catch (Exception e) {
            response.setSuccess(false);
            addError(response, "system", "Internal server error: " + e.getMessage());
        }

        return response;
    }

    // Вспомогательные методы
    private Users convertToEntity(UserInput userInput) {
        Users user = new Users();

        if (userInput.getId() != null) {
            user.setId(userInput.getId());
        }
        user.setName(userInput.getName());
        user.setLogin(userInput.getLogin());
        user.setPassword(userInput.getPassword());

        // Конвертируем роли
        List<Role> roles = new ArrayList<>();
        if (userInput.getRoles() != null && userInput.getRoles().getRole() != null) {
            for (RoleType roleType : userInput.getRoles().getRole()) {
                roles.add(Role.valueOf(roleType.value()));
            }
        }
        user.setRoles(roles);

        return user;
    }

    private void addError(BaseResponse response, String field, String message) {
        if (response.getErrors() == null) {
            response.setErrors(new BaseResponse.Errors());
        }

        ValidationError error = new ValidationError();
        error.setField(field);
        error.setMessage(message);

        response.getErrors().getError().add(error);
    }

    private void addValidationErrors(BaseResponse response, Users user) {
        if (user.getName() == null || user.getName().isEmpty()) {
            addError(response, "name", "Name is required");
        }
        if (user.getLogin() == null || user.getLogin().isEmpty()) {
            addError(response, "login", "Login is required");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            addError(response, "password", "Password is required");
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

            if (!hasUppercase) {
                addError(response, "password", "Password must contain at least one uppercase letter");
            }
            if (!hasDigit) {
                addError(response, "password", "Password must contain at least one digit");
            }
        }
    }
}