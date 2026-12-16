package at.jku.memconnect.emergency.controller;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.emergency.dto.EmergencyContactResponse;
import at.jku.memconnect.resource.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Emergency Contacts page and the "Emergency" button. The numbers are resources with
 * emergencyNumber = true; admins edit them through /api/v1/resources.
 */
@Tag(name = "Emergency Contacts", description = "Emergency numbers from the Resource Directory")
@RestController
@RequestMapping("/api/v1/emergency-contacts")
@RequiredArgsConstructor
public class EmergencyContactController {

    private final ResourceService resourceService;

    @Operation(summary = "Emergency numbers in display order (public)")
    @GetMapping
    @Transactional(readOnly = true)
    public List<EmergencyContactResponse> list() {
        return resourceService.emergencyNumbers().stream().map(EmergencyContactResponse::from).toList();
    }
}
