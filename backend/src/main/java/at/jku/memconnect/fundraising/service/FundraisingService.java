package at.jku.memconnect.fundraising.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.category.dto.CategoryResponse;
import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.service.CategoryService;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.exception.ConflictException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.fundraising.dto.CampaignRequest;
import at.jku.memconnect.fundraising.dto.CampaignResponse;
import at.jku.memconnect.fundraising.dto.RaisedAmountRequest;
import at.jku.memconnect.fundraising.dto.ReviewRequest;
import at.jku.memconnect.fundraising.model.CampaignStatus;
import at.jku.memconnect.fundraising.model.FundraisingCampaign;
import at.jku.memconnect.fundraising.repository.CampaignRepository;
import at.jku.memconnect.fundraising.repository.CampaignSpecifications;
import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FundraisingService {

    private static final int MAX_PAGE_SIZE = 50;

    private final CampaignRepository repository;
    private final CategoryService categoryService;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    // ---------- public ----------

    /** "Fundraising List": approved campaigns only, newest first. */
    @Transactional(readOnly = true)
    public PageResponse<CampaignResponse> listApproved(Long categoryId, String query, int page, int size) {
        return list(Specification.allOf(CampaignSpecifications.hasStatus(CampaignStatus.APPROVED),
                CampaignSpecifications.inCategory(categoryId), CampaignSpecifications.matches(query)), page, size);
    }

    /** Approved campaigns are public; pending/rejected ones only for the requester and admins. */
    @Transactional(readOnly = true)
    public CampaignResponse get(Long id) {
        FundraisingCampaign c = find(id);
        if (c.getStatus() != CampaignStatus.APPROVED && !isOwner(c) && !currentUser.isAdmin()) {
            throw new NotFoundException("Campaign", id);
        }
        return toResponse(c);
    }

    // ---------- requester ----------

    @Transactional(readOnly = true)
    public PageResponse<CampaignResponse> listMine(int page, int size) {
        return list(CampaignSpecifications.createdBy(currentUser.id()), page, size);
    }

    @Transactional
    public CampaignResponse create(CampaignRequest req) {
        FundraisingCampaign c = new FundraisingCampaign();
        c.setCreatedBy(currentUser.get());
        apply(c, req);
        return toResponse(repository.save(c));
    }

    /** The requester can edit while the request is pending. */
    @Transactional
    public CampaignResponse update(Long id, CampaignRequest req) {
        FundraisingCampaign c = findOwnPending(id);
        apply(c, req);
        return toResponse(repository.saveAndFlush(c));
    }

    @Transactional
    public void delete(Long id) {
        FundraisingCampaign c = find(id);
        if (currentUser.isAdmin()) {
            repository.delete(c);
            return;
        }
        repository.delete(findOwnPending(id));
    }

    // ---------- admin ("Fundraising Approvals") ----------

    @Transactional(readOnly = true)
    public PageResponse<CampaignResponse> listForReview(CampaignStatus status, int page, int size) {
        return list(CampaignSpecifications.hasStatus(status == null ? CampaignStatus.PENDING : status), page, size);
    }

    @Transactional
    public CampaignResponse approve(Long id, ReviewRequest review) {
        return decide(id, CampaignStatus.APPROVED, review);
    }

    @Transactional
    public CampaignResponse reject(Long id, ReviewRequest review) {
        return decide(id, CampaignStatus.REJECTED, review);
    }

    @Transactional
    public CampaignResponse updateRaised(Long id, RaisedAmountRequest req) {
        FundraisingCampaign c = find(id);
        if (c.getStatus() != CampaignStatus.APPROVED) {
            throw new ConflictException("Only approved campaigns can be updated.");
        }
        c.setRaisedAmount(req.raisedAmount());
        return toResponse(repository.saveAndFlush(c));
    }

    // ---------- helpers ----------

    private CampaignResponse decide(Long id, CampaignStatus decision, ReviewRequest review) {
        FundraisingCampaign c = find(id);
        if (c.getStatus() != CampaignStatus.PENDING) {
            throw new ConflictException("This request has already been reviewed.");
        }
        c.setStatus(decision);
        c.setReviewedBy(currentUser.get());
        c.setReviewedAt(Instant.now());
        repository.saveAndFlush(c);

        if (c.getCreatedBy() != null) {
            String title = (decision == CampaignStatus.APPROVED ? "Your campaign is live: " : "Your campaign was not approved: ")
                    + c.getTitle();
            if (review != null && StringUtils.hasText(review.note())) {
                title += " (" + review.note().trim() + ")";
            }
            notificationService.notify(c.getCreatedBy(), NotificationType.CAMPAIGN_REVIEWED, title,
                    "/fundraising/" + c.getId());
        }
        return toResponse(c);
    }

    private PageResponse<CampaignResponse> list(Specification<FundraisingCampaign> spec, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<FundraisingCampaign> result = repository.findAll(spec, pageable);
        return PageResponse.of(result, result.getContent().stream().map(this::toResponse).toList());
    }

    private FundraisingCampaign find(Long id) {
        return repository.findWithDetailsById(id).orElseThrow(() -> new NotFoundException("Campaign", id));
    }

    private FundraisingCampaign findOwnPending(Long id) {
        FundraisingCampaign c = find(id);
        if (!isOwner(c)) {
            throw new AccessDeniedException("You can only change your own campaign requests");
        }
        if (c.getStatus() != CampaignStatus.PENDING) {
            throw new ConflictException("Reviewed campaigns can't be changed. Contact an admin.");
        }
        return c;
    }

    private boolean isOwner(FundraisingCampaign c) {
        return currentUser.isSignedIn() && c.getCreatedBy() != null
                && c.getCreatedBy().getId().equals(currentUser.id());
    }

    private void apply(FundraisingCampaign c, CampaignRequest req) {
        c.setTitle(req.title().trim());
        c.setRequesterName(req.requesterName().trim());
        c.setEmail(req.email().trim());
        c.setCategory(categoryService.require(req.categoryId(), CategoryType.FUNDRAISING));
        c.setGoalAmount(req.goalAmount());
        c.setDescription(req.description().trim());
        c.setLinkUrl(StringUtils.hasText(req.linkUrl()) ? req.linkUrl().trim() : null);
    }

    static int progressPercent(BigDecimal raised, BigDecimal goal) {
        if (goal == null || goal.signum() <= 0 || raised == null) {
            return 0;
        }
        return raised.multiply(BigDecimal.valueOf(100)).divide(goal, 0, RoundingMode.DOWN).min(BigDecimal.valueOf(100))
                .intValue();
    }

    private CampaignResponse toResponse(FundraisingCampaign c) {
        boolean privileged = isOwner(c) || currentUser.isAdmin();
        return new CampaignResponse(c.getId(), c.getTitle(), c.getDescription(), CategoryResponse.from(c.getCategory()),
                c.getGoalAmount(), c.getRaisedAmount(), progressPercent(c.getRaisedAmount(), c.getGoalAmount()),
                c.getLinkUrl(), c.getStatus(), c.getRequesterName(), privileged ? c.getEmail() : null,
                c.getCreatedAt(), c.getReviewedAt(), isOwner(c) && c.getStatus() == CampaignStatus.PENDING);
    }
}
