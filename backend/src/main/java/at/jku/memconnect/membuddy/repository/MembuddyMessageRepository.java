package at.jku.memconnect.membuddy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import at.jku.memconnect.membuddy.model.MembuddyMessage;
import at.jku.memconnect.membuddy.model.MessageStatus;

public interface MembuddyMessageRepository extends JpaRepository<MembuddyMessage, Long> {

    @EntityGraph(attributePaths = {"user"})
    Optional<MembuddyMessage> findWithUserById(Long id);

    @EntityGraph(attributePaths = {"user"})
    List<MembuddyMessage> findByUserIdOrderByCreatedAtDesc(Long userId);

    /** Open messages, oldest first (the service puts unanswered ones on top). */
    @EntityGraph(attributePaths = {"user"})
    List<MembuddyMessage> findByStatusOrderByCreatedAtAsc(MessageStatus status, Pageable pageable);

    /** Messages (any status) that a helper has replied to, newest first. */
    @EntityGraph(attributePaths = {"user"})
    @Query("select m from MembuddyMessage m where m.id in "
            + "(select r.message.id from MembuddyReply r where r.responder.id = :helperId) "
            + "order by m.createdAt desc")
    List<MembuddyMessage> findEngagedBy(@Param("helperId") Long helperId);
}
