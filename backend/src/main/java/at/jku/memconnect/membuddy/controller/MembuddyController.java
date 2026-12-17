package at.jku.memconnect.membuddy.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.membuddy.dto.MessageRequest;
import at.jku.memconnect.membuddy.dto.MessageResponse;
import at.jku.memconnect.membuddy.dto.MyMessagesResponse;
import at.jku.memconnect.membuddy.dto.ReplyRequest;
import at.jku.memconnect.membuddy.dto.ReplyResponse;
import at.jku.memconnect.membuddy.dto.SentMessageResponse;
import at.jku.memconnect.membuddy.model.MessageStatus;
import at.jku.memconnect.membuddy.service.MembuddyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "MemBuddy", description = "Share what's on your mind; volunteers and specialists reply")
@RestController
@RequestMapping("/api/v1/membuddy")
@RequiredArgsConstructor
public class MembuddyController {

    private final MembuddyService service;

    @Operation(summary = "Quick-message buttons")
    @GetMapping("/quick-messages")
    public List<String> quickMessages() {
        return MembuddyService.QUICK_MESSAGES;
    }

    @Operation(summary = "Send a message (typed or quick); volunteers are notified")
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public SentMessageResponse send(@Valid @RequestBody MessageRequest request) {
        return service.send(request);
    }

    @Operation(summary = "Your messages with replies, plus crisis numbers")
    @GetMapping("/messages/mine")
    public MyMessagesResponse mine() {
        return service.mine();
    }

    @Operation(summary = "One message with replies (author or helpers)")
    @GetMapping("/messages/{id}")
    public MessageResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Edit your message (only before a reply)")
    @PutMapping("/messages/{id}")
    public MessageResponse edit(@PathVariable Long id, @Valid @RequestBody MessageRequest request) {
        return service.edit(id, request);
    }

    @Operation(summary = "Delete your message")
    @DeleteMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "Mark your message as done")
    @PostMapping("/messages/{id}/done")
    public MessageResponse markDone(@PathVariable Long id) {
        return service.setStatus(id, MessageStatus.DONE);
    }

    @Operation(summary = "Reopen your message")
    @PostMapping("/messages/{id}/reopen")
    public MessageResponse reopen(@PathVariable Long id) {
        return service.setStatus(id, MessageStatus.OPEN);
    }

    @Operation(summary = "Open messages you haven't joined yet, unanswered first (volunteers, specialists, admins)")
    @GetMapping("/requests")
    public List<MessageResponse> openRequests() {
        return service.openRequests();
    }

    @Operation(summary = "Conversations you took part in, open or done (volunteers, specialists, admins)")
    @GetMapping("/conversations")
    public List<MessageResponse> myConversations() {
        return service.myConversations();
    }

    @Operation(summary = "Reply in a conversation (the author, or volunteers, specialists, admins)")
    @PostMapping("/messages/{id}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public ReplyResponse reply(@PathVariable Long id, @Valid @RequestBody ReplyRequest request) {
        return service.reply(id, request);
    }
}
