package com.localdirectory.backend.business;

import com.localdirectory.backend.user.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/owner/dashboard")
public class OwnerDashboardController {

    private final OwnerDashboardService dashboardService;

    public OwnerDashboardController(OwnerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public OwnerDashboardResponse getDashboard(@AuthenticationPrincipal User owner) {
        return dashboardService.getDashboard(owner);
    }
}
