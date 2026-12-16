package at.jku.memconnect.membuddy.model;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A reply from a volunteer, specialist or admin. */
@Entity
@Table(name = "membuddy_reply")
@Getter
@Setter
@NoArgsConstructor
public class MembuddyReply extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "message_id", nullable = false)
    private MembuddyMessage message;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responder_id", nullable = false)
    private User responder;

    @Column(nullable = false, length = 2000) // TEXT in PostgreSQL
    private String content;
}
