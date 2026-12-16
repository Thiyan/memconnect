package at.jku.memconnect.fundraising.controller;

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
import at.jku.memconnect.fundraising.dto.CampaignRequest;
import at.jku.memconnect.fundraising.dto.CampaignResponse;
import at.jku.memconnect.fundraising.dto.RaisedAmountRequest;
import at.jku.memconnect.fundraising.dto.ReviewRequest;
import at.jku.memconnect.fundraising.model.CampaignStatus;
import at.jku.memconnect.fundraising.service.FundraisingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Fundraising Hub", description = "Community campaigns, fund requests and admin approvals")
@RestController
@RequestMapping("/api/v1/fundraising")
@RequiredArgsConstructor
public class FundraisingController {

    private final FundraisingService service;

    // ---------- public ----------

    @Operation(summary = "Approved campaigns; search and filter by category (public)")
    @GetMapping("/campaigns")
    public PageResponse<CampaignResponse> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.listApproved(categoryId, query, page, size);
    }

    @Operation(summary = "One campaign (public if approved; requester and admins also see pending ones)")
    @GetMapping("/campaigns/{id}")
    public CampaignResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    // ---------- requester ----------

    @Operation(summary = "Request a Fund (needs admin approval before it is shown)")
    @PostMapping("/campaigns")
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse create(@Valid @RequestBody CampaignRequest request) {
        return service.create(request);
    }

    @Operation(summary = "My campaign requests, any status")
    @GetMapping("/my-campaigns")
    public PageResponse<CampaignResponse> mine(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return service.listMine(page, size);
    }

    @Operation(summary = "Edit your pending request")
    @PutMapping("/campaigns/{id}")
    public CampaignResponse update(@PathVariable Long id, @Valid @RequestBody CampaignRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Withdraw your pending request (admins: delete any campaign)")
    @DeleteMapping("/campaigns/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ---------- admin ----------

    @Operation(summary = "Fundraising Approvals: campaigns by status (default PENDING) (admin)")
    @GetMapping("/review")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<CampaignResponse> review(
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.listForReview(status, page, size);
    }

    @Operation(summary = "Approve a request; it appears in the list (admin)")
    @PostMapping("/campaigns/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public CampaignResponse approve(@PathVariable Long id, @Valid @RequestBody(required = false) ReviewRequest review) {
        return service.approve(id, review);
    }

    @Operation(summary = "Reject a request (admin)")
    @PostMapping("/campaigns/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public CampaignResponse reject(@PathVariable Long id, @Valid @RequestBody(required = false) ReviewRequest review) {
        return service.reject(id, review);
    }

    @Operation(summary = "Update the amount raised on the external platform (admin)")
    @PutMapping("/campaigns/{id}/raised-amount")
    @PreAuthorize("hasRole('ADMIN')")
    public CampaignResponse updateRaised(@PathVariable Long id, @Valid @RequestBody RaisedAmountRequest request) {
        return service.updateRaised(id, request);
    }
}
