package at.jku.memconnect.event.model;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A volunteer who accepted an event. One row per (event, volunteer); withdrawing sets CANCELLED. */
@Entity
@Table(name = "event_volunteer",
        uniqueConstraints = @UniqueConstraint(name = "event_volunteer_unique", columnNames = {"event_id", "volunteer_id"}))
@Getter
@Setter
@NoArgsConstructor
public class EventVolunteer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private User volunteer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventVolunteerStatus status = EventVolunteerStatus.ACCEPTED;
}
