package com.crio.qcontest.services;

import java.util.List;
import java.util.stream.Collectors;

import com.crio.qcontest.entities.User;
import com.crio.qcontest.repositories.IUserRepository;

public class UserService {

    private final IUserRepository userRepository;

    public UserService(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates a new user with the given name.
     * @param name Name of the user.
     * @return Created User object.
     */
    public User createUser(String name) {
        User newUser = new User(name);
        return userRepository.save(newUser);
    }

    /**
     * Returns leaderboard sorted by score.
     * @param order Sorting order - "ASC" or "DESC".
     * @return List of users sorted by score.
     */
    public List<User> showLeaderBoard(String order) {
        List<User> allUsers = userRepository.findAll();

        if (order.equalsIgnoreCase("ASC")) {
            return allUsers.stream()
                    .sorted((u1, u2) -> Integer.compare(u1.getScore(), u2.getScore()))
                    .collect(Collectors.toList());
        } else { // Default to DESC
            return allUsers.stream()
                    .sorted((u1, u2) -> Integer.compare(u2.getScore(), u1.getScore()))
                    .collect(Collectors.toList());
        }
    }
}
