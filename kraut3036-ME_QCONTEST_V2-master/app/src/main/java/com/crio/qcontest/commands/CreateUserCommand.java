package com.crio.qcontest.commands;

import java.util.List;

import com.crio.qcontest.entities.User;
import com.crio.qcontest.services.UserService;

public class CreateUserCommand implements ICommand {

    private final UserService userService;

    public CreateUserCommand(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void invoke(List<String> tokens) {
        if (tokens == null || tokens.size() < 2) {
            throw new IllegalArgumentException("Invalid command. Usage: CreateUser <userName>");
        }

        String userName = tokens.get(1);
        User user = userService.createUser(userName);

        // Print exactly what the test expects
        System.out.println("User Id: " + user.getId());
    }
}
