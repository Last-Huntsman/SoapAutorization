package org.zuzukov.soapauthorization.endpoint;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.zuzukov.soapauthorization.entity.Users;
import org.zuzukov.soapauthorization.service.UserService;
import org.zuzukov.soapauthorization.soap.gen.AddUserRequest;
import org.zuzukov.soapauthorization.soap.gen.AddUserResponse;

@Endpoint
public class UserEndpoint {
    private static final String NAMESPACE_URI = "http://zuzukov.org/soapauthorization/soap";

    private final UserService userService;

    @Autowired
    public UserEndpoint(UserService userService) {
        this.userService = userService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "addUserRequest")
    @ResponsePayload
    public AddUserResponse addUser(@RequestPayload AddUserRequest request) {
        Users user = new Users();
        user.setId(request.getUser().getId());
        user.setName(request.getUser().getName());
        user.setPassword(request.getUser().getPassword());

        userService.save(user);
        AddUserResponse response = new AddUserResponse();
        response.setSuccess(true);
        response.setUserId(request.getUser().getId());
        return response;

    }
}