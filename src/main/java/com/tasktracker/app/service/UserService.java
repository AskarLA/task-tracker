package com.tasktracker.app.service;

import com.tasktracker.app.dto.UserRequest;
import com.tasktracker.app.dto.UserResponse;
import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    void deleteUser(Long id);
}
