package at.jku.memconnect.membuddy.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.common.exception.ConflictException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.emergency.dto.EmergencyContactResponse;
import at.jku.memconnect.membuddy.dto.MessageRequest;
import at.jku.memconnect.membuddy.dto.MessageResponse;
import at.jku.memconnect.membuddy.dto.MyMessagesResponse;
import at.jku.memconnect.membuddy.dto.PersonDto;
import at.jku.memconnect.membuddy.dto.ReplyRequest;
import at.jku.memconnect.membuddy.dto.ReplyResponse;
import at.jku.memconnect.membuddy.dto.SentMessageResponse;
import at.jku.memconnect.membuddy.model.MembuddyMessage;
import at.jku.memconnect.membuddy.model.MembuddyReply;
import at.jku.memconnect.membuddy.model.MessageStatus;
import at.jku.memconnect.membuddy.repository.MembuddyMessageRepository;
import at.jku.memconnect.membuddy.repository.MembuddyReplyRepository;
import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.service.NotificationService;
import at.jku.memconnect.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;

/**
 * MemBuddy: caregivers and patients share what is on their mind; volunteers, specialists and admins
 * reply, and the author and helpers keep talking in one conversation until the author marks it done.
 * Open conversations are visible to all helpers; done ones only to the author and the helpers who took part.
 * Helpers see the author's first name only.
 */
@Service
@RequiredArgsConstructor
public class MembuddyService {

    /** The quick-message buttons on the MemBuddy screen. */
    public static final List<String> QUICK_MESSAGES = List.of(
            "I need help", "I need to talk", "I feel depressed", "I feel overwhelmed");

    private static final int MAX_OPEN_REQUESTS = 100;

    private final MembuddyMessageRepository messageRepository;
    private final MembuddyReplyRepository replyRepository;
    private final UserRepository userRepository;
    private final ResourceService resourceService;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    // ---------- author ----------

    @Transactional
    public SentMessageResponse send(MessageRequest req) {
        User me = currentUser.get();
        MembuddyMessage message = new MembuddyMessage();
        message.setUser(me);
        message.setContent(req.content().trim());
        messageRepository.save(message);

        List<User> helpers = new ArrayList<>(userRepository.findByRole(Role.VOLUNTEER));
        helpers.addAll(userRepository.findByRole(Role.SPECIALIST));
        for (User helper : helpers) {
            if (!helper.getId().equals(me.getId())) {
                notificationService.notify(helper, NotificationType.MEMBUDDY_MESSAGE,
                        "New MemBuddy message from " + PersonDto.from(me).firstName(),
                        "/membuddy/requests/" + message.getId());
            }
        }
        return new SentMessageResponse(toResponses(List.of(message)).getFirst(), crisisContacts());
    }

    @Transactional(readOnly = true)
    public MyMessagesResponse mine() {
        List<MessageResponse> messages = toResponses(messageRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id()));
        return new MyMessagesResponse(messages.size(), messages, crisisContacts());
    }

    /** Edit while open and before a helper has replied. */
    @Transactional
    public MessageResponse edit(Long id, MessageRequest req) {
        MembuddyMessage message = findOwn(id);
        if (message.getStatus() != MessageStatus.OPEN
                || replyRepository.countByMessageIdAndResponderIdNot(id, currentUser.id()) > 0) {
            throw new ConflictException("Messages can't be edited after a reply or once marked done.");
        }
        message.setContent(req.content().trim());
        return toResponses(List.of(messageRepository.saveAndFlush(message))).getFirst();
    }

    @Transactional
    public void delete(Long id) {
        messageRepository.delete(findOwn(id));
    }

    @Transactional
    public MessageResponse setStatus(Long id, MessageStatus status) {
        MembuddyMessage message = findOwn(id);
        message.setStatus(status);
        return toResponses(List.of(messageRepository.saveAndFlush(message))).getFirst();
    }

    // ---------- helpers (volunteers, specialists, admins) ----------

    /** Open messages the helper hasn't joined yet, unanswered first, then oldest first. */
    @Transactional(readOnly = true)
    public List<MessageResponse> openRequests() {
        requireHelper();
        Long me = currentUser.id();
        List<MembuddyMessage> open = messageRepository.findByStatusOrderByCreatedAtAsc(MessageStatus.OPEN,
                PageRequest.of(0, MAX_OPEN_REQUESTS));
        return toResponses(open).stream()
                .filter(m -> !m.author().id().equals(me)
                        && m.replies().stream().noneMatch(r -> r.responder().id().equals(me)))
                .sorted(Comparator.comparing((MessageResponse m) -> m.replyCount() > 0)
                        .thenComparing(MessageResponse::createdAt))
                .toList();
    }

    /** Conversations the helper has taken part in, open or done, newest first. */
    @Transactional(readOnly = true)
    public List<MessageResponse> myConversations() {
        requireHelper();
        return toResponses(messageRepository.findEngagedBy(currentUser.id()));
    }

    @Transactional(readOnly = true)
    public MessageResponse get(Long id) {
        MembuddyMessage message = messageRepository.findWithUserById(id)
                .orElseThrow(() -> new NotFoundException("Message", id));
        if (!canView(message)) {
            throw new NotFoundException("Message", id);
        }
        return toResponses(List.of(message)).getFirst();
    }

    /** Author or helper adds to the conversation while it is open. */
    @Transactional
    public ReplyResponse reply(Long id, ReplyRequest req) {
        MembuddyMessage message = messageRepository.findWithUserById(id)
                .orElseThrow(() -> new NotFoundException("Message", id));
        boolean author = isAuthor(message);
        if (!author) {
            requireHelper();
        }
        if (message.getStatus() != MessageStatus.OPEN) {
            throw new ConflictException("This conversation has been marked as done.");
        }
        User me = currentUser.get();
        MembuddyReply reply = new MembuddyReply();
        reply.setMessage(message);
        reply.setResponder(me);
        reply.setContent(req.content().trim());
        replyRepository.save(reply);

        String name = PersonDto.from(me).firstName();
        if (author) {
            // the author answered: tell the helpers in this conversation
            for (User helper : replyRepository.findRespondersOf(id)) {
                if (!helper.getId().equals(me.getId())) {
                    notificationService.notify(helper, NotificationType.MEMBUDDY_REPLY,
                            name + " replied in your MemBuddy conversation", "/membuddy/requests/" + id);
                }
            }
        } else {
            notificationService.notify(message.getUser(), NotificationType.MEMBUDDY_REPLY,
                    name + " replied to your MemBuddy message", "/membuddy");
        }
        return ReplyResponse.from(reply);
    }

    // ---------- internals ----------

    private MembuddyMessage findOwn(Long id) {
        return messageRepository.findWithUserById(id)
                .filter(this::isAuthor)
                .orElseThrow(() -> new NotFoundException("Message", id));
    }

    private boolean isAuthor(MembuddyMessage m) {
        return m.getUser().getId().equals(currentUser.id());
    }

    /** Author always; helpers while open, or afterwards if they took part. */
    private boolean canView(MembuddyMessage m) {
        if (isAuthor(m)) {
            return true;
        }
        if (!isHelper()) {
            return false;
        }
        return m.getStatus() == MessageStatus.OPEN
                || replyRepository.existsByMessageIdAndResponderId(m.getId(), currentUser.id());
    }

    private boolean isHelper() {
        Role role = currentUser.role();
        return role == Role.VOLUNTEER || role == Role.SPECIALIST || role == Role.ADMIN;
    }

    private void requireHelper() {
        if (!isHelper()) {
            throw new AccessDeniedException("Only volunteers, specialists and admins can answer MemBuddy messages");
        }
    }

    private List<EmergencyContactResponse> crisisContacts() {
        return resourceService.emergencyNumbers().stream().map(EmergencyContactResponse::from).toList();
    }

    private List<MessageResponse> toResponses(List<MembuddyMessage> messages) {
        if (messages.isEmpty()) {
            return List.of();
        }
        Collection<Long> ids = messages.stream().map(MembuddyMessage::getId).toList();
        Map<Long, List<ReplyResponse>> replies = replyRepository.findByMessageIdInOrderByCreatedAtAsc(ids).stream()
                .collect(Collectors.groupingBy(r -> r.getMessage().getId(),
                        Collectors.mapping(ReplyResponse::from, Collectors.toList())));
        boolean helper = isHelper();
        return messages.stream().map(m -> {
            List<ReplyResponse> list = replies.getOrDefault(m.getId(), List.of());
            boolean author = isAuthor(m);
            boolean open = m.getStatus() == MessageStatus.OPEN;
            Long authorId = m.getUser().getId();
            boolean helperReplied = list.stream().anyMatch(r -> !r.responder().id().equals(authorId));
            return new MessageResponse(m.getId(), m.getContent(), m.getStatus(), PersonDto.from(m.getUser()), list,
                    list.size(), m.getCreatedAt(), m.getUpdatedAt(),
                    author && open && !helperReplied, author, author, open && (author || helper));
        }).toList();
    }
}
