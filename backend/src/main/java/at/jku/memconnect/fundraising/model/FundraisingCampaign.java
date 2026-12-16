package at.jku.memconnect.fundraising.model;

import java.math.BigDecimal;
import java.time.Instant;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A fundraising campaign ("Request a Fund"). MemConnect doesn't handle money: donations happen on the
 * linked platform (e.g. GoFundMe), and an admin updates raisedAmount for the progress bar.
 */
@Entity
@Table(name = "fundraising_campaign")
@Getter
@Setter
@NoArgsConstructor
public class FundraisingCampaign extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "requester_name", nullable = false, length = 100)
    private String requesterName;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 5000) // TEXT in PostgreSQL
    private String description;

    @Column(name = "goal_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal goalAmount;

    @Column(name = "raised_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal raisedAmount = BigDecimal.ZERO;

    /** Supporting image or external campaign link. */
    @Column(name = "link_url", length = 500)
    private String linkUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignStatus status = CampaignStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;
}
