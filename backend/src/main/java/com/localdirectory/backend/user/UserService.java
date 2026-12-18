package com.localdirectory.backend.user;

import com.localdirectory.backend.auth.UserResponse;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse updateName(User user, UpdateProfileRequest request) {
        user.setName(request.name().trim());
        return UserResponse.from(userRepository.save(user));
    }
}
