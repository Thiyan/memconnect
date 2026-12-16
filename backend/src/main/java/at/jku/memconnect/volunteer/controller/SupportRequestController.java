package at.jku.memconnect.volunteer.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.volunteer.dto.SupportRequestRequest;
import at.jku.memconnect.volunteer.dto.SupportRequestResponse;
import at.jku.memconnect.volunteer.service.SupportRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Support Requests", description = "Ask for help; volunteers accept requests as tasks")
@RestController
@RequestMapping("/api/v1/support-requests")
@RequiredArgsConstructor
public class SupportRequestController {

    private final SupportRequestService service;

    @Operation(summary = "Open requests, soonest first (volunteers and admins)")
    @GetMapping
    public PageResponse<SupportRequestResponse> listOpen(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return service.listOpen(page, size);
    }

    @Operation(summary = "Requests I created")
    @GetMapping("/mine")
    public PageResponse<SupportRequestResponse> listMine(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return service.listMine(page, size);
    }

    @Operation(summary = "One request (requester, assigned volunteer, volunteers while open, admins)")
    @GetMapping("/{id}")
    public SupportRequestResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Ask for help")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupportRequestResponse create(@Valid @RequestBody SupportRequestRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Edit your open request")
    @PutMapping("/{id}")
    public SupportRequestResponse update(@PathVariable Long id, @Valid @RequestBody SupportRequestRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Cancel your request")
    @PostMapping("/{id}/cancel")
    public SupportRequestResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @Operation(summary = "Accept a request as a volunteer (it becomes your task)")
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public SupportRequestResponse accept(@PathVariable Long id) {
        return service.accept(id);
    }

    @Operation(summary = "Hand a task back (assigned volunteer)")
    @PostMapping("/{id}/release")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public SupportRequestResponse release(@PathVariable Long id) {
        return service.release(id);
    }

    @Operation(summary = "Mark the task as completed (volunteer, requester or admin)")
    @PostMapping("/{id}/complete")
    public SupportRequestResponse complete(@PathVariable Long id) {
        return service.complete(id);
    }
}
