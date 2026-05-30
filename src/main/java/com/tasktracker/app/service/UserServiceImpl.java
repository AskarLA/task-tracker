package com.tasktracker.app.service;

import com.tasktracker.app.dto.UserRequest;
import com.tasktracker.app.dto.UserResponse;
import com.tasktracker.app.entity.User;
import com.tasktracker.app.exception.ResourceNotFoundException;
import com.tasktracker.app.mapper.TaskTrackerMapper;
import com.tasktracker.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final TaskTrackerMapper mapper;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, TaskTrackerMapper mapper) {
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    public UserResponse createUser(UserRequest request) {
        User user = mapper.toEntity(request);
        User saved = userRepository.save(user);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapper.toResponse(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
