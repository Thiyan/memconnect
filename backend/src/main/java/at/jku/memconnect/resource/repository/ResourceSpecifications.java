package at.jku.memconnect.resource.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import at.jku.memconnect.resource.model.Resource;

/** Optional filters for the directory; null or blank means "no filter". */
public final class ResourceSpecifications {

    private ResourceSpecifications() {
    }

    public static Specification<Resource> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    /** "Nearby": the same city, or a postal code starting with the given digits. */
    public static Specification<Resource> near(String cityOrPostalCode) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(cityOrPostalCode)) {
                return null;
            }
            String value = cityOrPostalCode.trim().toLowerCase(Locale.ROOT);
            return cb.or(
                    cb.equal(cb.lower(root.get("city")), value),
                    cb.like(root.get("postalCode"), value + "%"));
        };
    }

    /** "Search by service, keyword or location". */
    public static Specification<Resource> matches(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return null;
            }
            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("city")), pattern),
                    cb.like(cb.lower(root.get("address")), pattern),
                    cb.like(cb.lower(root.get("postalCode")), pattern),
                    cb.like(cb.lower(root.get("category").get("name")), pattern));
        };
    }
}
