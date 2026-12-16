package at.jku.memconnect.fundraising.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import at.jku.memconnect.fundraising.model.CampaignStatus;
import at.jku.memconnect.fundraising.model.FundraisingCampaign;

public final class CampaignSpecifications {

    private CampaignSpecifications() {
    }

    public static Specification<FundraisingCampaign> hasStatus(CampaignStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<FundraisingCampaign> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<FundraisingCampaign> createdBy(Long userId) {
        return (root, query, cb) -> userId == null ? null : cb.equal(root.get("createdBy").get("id"), userId);
    }

    /** "Search campaigns...": title and description. */
    public static Specification<FundraisingCampaign> matches(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return null;
            }
            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern));
        };
    }
}
