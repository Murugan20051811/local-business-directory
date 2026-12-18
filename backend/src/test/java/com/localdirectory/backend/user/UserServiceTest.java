package com.localdirectory.backend.user;

import com.localdirectory.backend.auth.UserResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Test
    void updateName_trimsNameAndPreservesEmailAndRole() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService service = new UserService(userRepository);
        User user = new User();
        user.setId("u1");
        user.setName("Old Name");
        user.setEmail("owner@example.com");
        user.setRole(Role.OWNER);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = service.updateName(user, new UpdateProfileRequest("  New Name  "));

        assertThat(response.name()).isEqualTo("New Name");
        assertThat(response.email()).isEqualTo("owner@example.com");
        assertThat(response.role()).isEqualTo("OWNER");
        verify(userRepository).save(user);
    }
}
