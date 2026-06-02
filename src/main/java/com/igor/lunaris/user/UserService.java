package com.igor.lunaris.user;

import com.igor.lunaris.common.exception.ForbiddenException;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.security.CurrentUser;
import com.igor.lunaris.user.dto.UpdateUserRequest;
import com.igor.lunaris.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(CurrentUser currentUser) {
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateCurrentUser(CurrentUser currentUser, UpdateUserRequest request) {
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name());
        }

        if (request.email() != null && !request.email().isBlank()) {
            if (userRepository.existsByEmail(request.email()) && 
                    !user.getEmail().equals(request.email())) {
                throw new ForbiddenException("Email already in use");
            }
            user.setEmail(request.email());
            user.setEmailVerified(false); // Require verification for new email
        }

        userRepository.save(user);
        log.info("User updated: {}", user.getId());

        return userMapper.toResponse(user);
    }
}
