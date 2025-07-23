package org.zuzukov.soapauthorization;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.zuzukov.soapauthorization.endpoint.UserEndpoint;
import org.zuzukov.soapauthorization.entity.Role;
import org.zuzukov.soapauthorization.repository.UserRepository;
import org.zuzukov.soapauthorization.soap.gen.AddUserRequest;
import org.zuzukov.soapauthorization.soap.gen.AddUserResponse;
import org.zuzukov.soapauthorization.soap.gen.RoleType;
import org.zuzukov.soapauthorization.soap.gen.UserInput;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserCreationSoapTest {

    @Autowired
    private UserEndpoint userEndpoint;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createUserViaSoap_ShouldSaveToDatabase() {

        AddUserRequest request = new AddUserRequest();
        UserInput userInput = new UserInput();
        userInput.setName("Тестовый Пользователь");
        userInput.setLogin("test_user");
        userInput.setPassword("Secure123");


        UserInput.Roles roles = new UserInput.Roles();
        roles.getRole().add(RoleType.USER); // Используем сгенерированный enum RoleType
        userInput.setRoles(roles);
        request.setUser(userInput);

        AddUserResponse response = userEndpoint.addUser(request);


        assertTrue(response.isSuccess());
        assertNotNull(response.getUserId());


        var savedUser = userRepository.findById(response.getUserId());
        assertTrue(savedUser.isPresent());
        assertEquals("Тестовый Пользователь", savedUser.get().getName());
        assertEquals("test_user", savedUser.get().getLogin());
        assertTrue(savedUser.get().getRoles().contains(Role.USER));
    }
}