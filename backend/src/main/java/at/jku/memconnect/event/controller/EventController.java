package at.jku.memconnect.event.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import at.jku.memconnect.event.dto.EventRequest;
import at.jku.memconnect.event.dto.EventResponse;
import at.jku.memconnect.event.dto.EventVolunteerResponse;
import at.jku.memconnect.event.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Events", description = "Community events and volunteers accepting them")
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService service;

    @Operation(summary = "Events: scope=upcoming (default), mine, accepted; q = keyword")
    @GetMapping
    public PageResponse<EventResponse> list(
            @RequestParam(defaultValue = "upcoming") String scope,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.list(scope, query, page, size);
    }

    @Operation(summary = "One event")
    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Create an event")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Edit an upcoming event (organizer or admin)")
    @PutMapping("/{id}")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Cancel an event and notify its volunteers (organizer or admin)")
    @PostMapping("/{id}/cancel")
    public EventResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @Operation(summary = "Accept an event as a volunteer")
    @PostMapping("/{id}/volunteers")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public EventResponse accept(@PathVariable Long id) {
        return service.accept(id);
    }

    @Operation(summary = "Withdraw from an event you accepted")
    @DeleteMapping("/{id}/volunteers/me")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public EventResponse withdraw(@PathVariable Long id) {
        return service.withdraw(id);
    }

    @Operation(summary = "Volunteers on the event (organizer or admin)")
    @GetMapping("/{id}/volunteers")
    public List<EventVolunteerResponse> volunteers(@PathVariable Long id) {
        return service.volunteers(id);
    }
}
