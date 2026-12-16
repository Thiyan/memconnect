package at.jku.memconnect.membuddy.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import at.jku.memconnect.membuddy.model.MembuddyReply;

public interface MembuddyReplyRepository extends JpaRepository<MembuddyReply, Long> {

    @EntityGraph(attributePaths = {"responder"})
    List<MembuddyReply> findByMessageIdInOrderByCreatedAtAsc(Collection<Long> messageIds);

    long countByMessageId(Long messageId);
}
