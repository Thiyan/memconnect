package at.jku.memconnect.event.model;

import java.time.Instant;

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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A community event ("Create Event"); volunteers can accept it ("Accept Events"). */
@Entity
@Table(name = "event")
@Getter
@Setter
@NoArgsConstructor
public class Event extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 10000) // TEXT in PostgreSQL
    private String details;

    /** Date + time from the form. */
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(nullable = false, length = 300)
    private String location;

    /** Organizer email or phone number. */
    @Column(name = "contact_info", nullable = false, length = 255)
    private String contactInfo;

    @Column(name = "attachment_url", length = 500)
    private String attachmentUrl;

    /** 0 = no volunteers needed. */
    @Column(name = "volunteers_needed", nullable = false)
    private int volunteersNeeded;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.UPCOMING;
}
