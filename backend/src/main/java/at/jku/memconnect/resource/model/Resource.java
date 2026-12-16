package at.jku.memconnect.resource.model;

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
 * A contact point in the Resource Directory: hospital, police, Red Cross, doctor, counselling service...
 * Emergency numbers (144, 133, 142) are resources with emergencyNumber = true; they feed the
 * Emergency Contacts page.
 */
@Entity
@Table(name = "resource")
@Getter
@Setter
@NoArgsConstructor
public class Resource extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(length = 1000)
    private String description;

    @Column(length = 300)
    private String address;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(length = 100)
    private String city;

    @Column(length = 50)
    private String phone;

    @Column(length = 255)
    private String email;

    @Column(length = 300)
    private String website;

    @Column(name = "opening_hours", length = 300)
    private String openingHours;

    /** True for numbers shown on the Emergency Contacts page. */
    @Column(name = "is_emergency_number", nullable = false)
    private boolean emergencyNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "emergency_level", length = 20)
    private EmergencyLevel emergencyLevel;

    /** Display order (lower first); "Sort by: Relevance" uses it. */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
}
