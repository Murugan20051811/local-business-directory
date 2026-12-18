package com.localdirectory.backend.user;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public PageResponse<AdminUserResponse> list(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(userRepository.findAll(pageable).map(AdminUserResponse::from));
    }

    @PatchMapping("/{id}/enabled")
    public AdminUserResponse setEnabled(@PathVariable String id,
                                        @AuthenticationPrincipal User admin,
                                        @Valid @RequestBody EnabledRequest request) {
        if (admin.getId().equals(id) && !request.enabled()) {
            throw new ConflictException("An admin cannot disable their own account");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        user.setEnabled(request.enabled());
        return AdminUserResponse.from(userRepository.save(user));
    }
}
