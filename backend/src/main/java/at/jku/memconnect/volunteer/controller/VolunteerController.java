package at.jku.memconnect.volunteer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.volunteer.dto.DashboardResponse;
import at.jku.memconnect.volunteer.dto.HoursResponse;
import at.jku.memconnect.volunteer.dto.LogHoursRequest;
import at.jku.memconnect.volunteer.dto.SupportRequestResponse;
import at.jku.memconnect.volunteer.service.SupportRequestService;
import at.jku.memconnect.volunteer.service.VolunteerDashboardService;
import at.jku.memconnect.volunteer.service.VolunteerHoursService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Volunteer", description = "Volunteer dashboard, tasks and hours")
@RestController
@RequestMapping("/api/v1/volunteer")
@RequiredArgsConstructor
public class VolunteerController {

    private final SupportRequestService supportRequestService;
    private final VolunteerHoursService hoursService;
    private final VolunteerDashboardService dashboardService;

    @Operation(summary = "Stat cards for the volunteer dashboard")
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public DashboardResponse dashboard() {
        return dashboardService.forCurrentUser();
    }

    @Operation(summary = "My tasks (accepted requests) with status Pending / Upcoming / Completed")
    @GetMapping("/tasks")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public PageResponse<SupportRequestResponse> tasks(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return supportRequestService.listMyTasks(page, size);
    }

    @Operation(summary = "Log hours for an event or a completed task")
    @PostMapping("/hours")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('VOLUNTEER')")
    public HoursResponse logHours(@Valid @RequestBody LogHoursRequest request) {
        return hoursService.log(request);
    }

    @Operation(summary = "My logged hours")
    @GetMapping("/hours")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public List<HoursResponse> myHours() {
        return hoursService.mine();
    }

    @Operation(summary = "Hours waiting for my verification (organizers, requesters, admins)")
    @GetMapping("/hours/pending-verification")
    public List<HoursResponse> pendingVerification() {
        return hoursService.pendingForMe();
    }

    @Operation(summary = "Verify logged hours")
    @PostMapping("/hours/{id}/verify")
    public HoursResponse verify(@PathVariable Long id) {
        return hoursService.verify(id);
    }

    @Operation(summary = "Reject logged hours")
    @PostMapping("/hours/{id}/reject")
    public HoursResponse reject(@PathVariable Long id) {
        return hoursService.reject(id);
    }
}
