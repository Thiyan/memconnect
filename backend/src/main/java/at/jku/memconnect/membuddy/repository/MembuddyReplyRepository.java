package at.jku.memconnect.membuddy.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.membuddy.model.MembuddyReply;

public interface MembuddyReplyRepository extends JpaRepository<MembuddyReply, Long> {

    @EntityGraph(attributePaths = {"responder"})
    List<MembuddyReply> findByMessageIdInOrderByCreatedAtAsc(Collection<Long> messageIds);

    /** Replies by anyone other than the given user (the author's own follow-ups don't count). */
    long countByMessageIdAndResponderIdNot(Long messageId, Long responderId);

    boolean existsByMessageIdAndResponderId(Long messageId, Long responderId);

    /** Everyone who has replied to a message. */
    @Query("select distinct r.responder from MembuddyReply r where r.message.id = :messageId")
    List<User> findRespondersOf(@Param("messageId") Long messageId);
}
