package org.zuzukov.soapauthorization.endpoint;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.zuzukov.soapauthorization.dto.UserWithRolesDto;
import org.zuzukov.soapauthorization.dto.UserWithoutRolesDto;
import org.zuzukov.soapauthorization.entity.Role;
import org.zuzukov.soapauthorization.entity.User;
import org.zuzukov.soapauthorization.service.UserService;
import org.zuzukov.soapauthorization.soap.gen.*;
import org.zuzukov.soapauthorization.validate.RoleMapper;
import org.zuzukov.soapauthorization.validate.UserValidator;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
@Endpoint
public class UserEndpoint {
    private static final String NAMESPACE_URI = "http://zuzukov.org/soapauthorization/soap";
    private final UserValidator userValidator;
    private final UserService userService;

    @Autowired
    public UserEndpoint(UserValidator userValidator, UserService userService) {
        this.userValidator = userValidator;
        this.userService = userService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getAllUsersWithoutRolesRequest")
    @ResponsePayload
    public GetAllUsersWithoutRolesResponse getAllUsersWithoutRoles(@RequestPayload GetAllUsersWithoutRolesRequest request) {
        GetAllUsersWithoutRolesResponse response = new GetAllUsersWithoutRolesResponse();
        response.setSuccess(true);

        List<UserWithoutRolesDto> userDtos = userService.findAllWithoutRoles();

        List<UserWithoutRoles> soapUsers = userDtos.stream()
                .map(dto -> {
                    UserWithoutRoles user = new UserWithoutRoles();
                    user.setId(dto.getId());
                    user.setName(dto.getName());
                    user.setLogin(dto.getLogin());
                    // Не возвращаем пароль в ответе
                    return user;
                })
                .collect(Collectors.toList());

        if (!soapUsers.isEmpty()) {
            GetAllUsersWithoutRolesResponse.Users usersWrapper = new GetAllUsersWithoutRolesResponse.Users();
            usersWrapper.getUser().addAll(soapUsers);
            response.setUsers(usersWrapper);
        }

        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getUserByIdRequest")
    @ResponsePayload
    public GetUserByIdResponse getUserById(@RequestPayload GetUserByIdRequest request) {
        GetUserByIdResponse response = new GetUserByIdResponse();

        Optional<UserWithRolesDto> userOptional = userService.findById(request.getId());
        if (userOptional.isEmpty()) {
            response.setSuccess(false);
            return response;
        }

        UserWithRolesDto user = userOptional.get();
        UserWithRoles userWithRoles = new UserWithRoles();
        userWithRoles.setId(user.getId());
        userWithRoles.setName(user.getName());
        userWithRoles.setLogin(user.getLogin());
        // Не возвращаем пароль в ответе

        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            UserWithRoles.Roles soapRoles = new UserWithRoles.Roles();
            // Конвертируем Set в List для SOAP
            soapRoles.getRole().addAll(
                    user.getRoles().stream()
                            .map(RoleMapper::toSoap)
                            .collect(Collectors.toList()) // Явно указываем сбор в List
            );
            userWithRoles.setRoles(soapRoles);
        }

        response.setSuccess(true);
        response.setUser(userWithRoles);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "deleteUserRequest")
    @ResponsePayload
    public DeleteUserResponse deleteUser(@RequestPayload DeleteUserRequest request) {
        DeleteUserResponse response = new DeleteUserResponse();
        response.setSuccess(userService.delete(request.getId()));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "addUserRequest")
    @ResponsePayload
    public AddUserResponse addUser(@RequestPayload AddUserRequest request) {
        AddUserResponse response = new AddUserResponse();

        if (request.getUser() == null) {
            response.setSuccess(false);
            return response;
        }

        User userWithRoles = mapSoapToEntity(request.getUser());
        response = validateAndBuildResponse(response, userWithRoles);

        if (response.isSuccess()) {
            Long userId = userService.save(userWithRoles);
            response.setSuccess(userId != null);
            response.setUserId(userId);
        }

        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateUserRequest")
    @ResponsePayload
    public UpdateUserResponse updateUser(@RequestPayload UpdateUserRequest request) {
        UpdateUserResponse response = new UpdateUserResponse();

        if (request.getUser() == null || request.getUser().getId() == null) {
            response.setSuccess(false);
            return response;
        }

        User userWithRoles = mapSoapToEntity(request.getUser());
        response = validateAndBuildResponse(response, userWithRoles);

        if (response.isSuccess()) {
            response.setSuccess(userService.update(userWithRoles));
        }

        return response;
    }

    private User mapSoapToEntity(UserInput soapUser) {
        User user = new User();
        user.setId(soapUser.getId());
        user.setName(soapUser.getName());
        user.setLogin(soapUser.getLogin());
        user.setPassword(soapUser.getPassword());

        if (soapUser.getRoles() != null) {
            Set<Role> roles = soapUser.getRoles().getRole().stream()
                    .map(role -> RoleMapper.toEntity(role))
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }

        return user;
    }

    private <T extends BaseResponse> T validateAndBuildResponse(T response, User user) {
        List<ValidationError> errors = userValidator.validate(user);
        if (!errors.isEmpty()) {
            response.setSuccess(false);
            BaseResponse.Errors soapErrors = new BaseResponse.Errors();
            soapErrors.getError().addAll(errors);
            response.setErrors(soapErrors);
        } else {
            response.setSuccess(true);
        }
        return response;
    }
}