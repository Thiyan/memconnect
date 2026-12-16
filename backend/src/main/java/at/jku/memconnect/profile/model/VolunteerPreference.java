package at.jku.memconnect.profile.model;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** "Volunteering Preferences (optional)" from the registration form. */
@Entity
@Table(name = "volunteer_preference")
@Getter
@Setter
@NoArgsConstructor
public class VolunteerPreference extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_type", length = 20)
    private AvailabilityType availabilityType;

    @Column(name = "weekly_hours", length = 30)
    private String weeklyHours;

    @Column(name = "preferred_days", length = 500)
    private String preferredDays;
}
