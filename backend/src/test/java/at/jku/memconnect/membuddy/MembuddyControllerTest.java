package at.jku.memconnect.membuddy;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.resource.model.EmergencyLevel;
import at.jku.memconnect.resource.model.Resource;
import at.jku.memconnect.resource.repository.ResourceRepository;
import at.jku.memconnect.support.TestUsers;
import at.jku.memconnect.support.TestUsers.Registered;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MembuddyControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ResourceRepository resourceRepository;

    @BeforeEach
    void crisisNumberExists() {
        // Flyway is off in tests, so add the 142 crisis line once
        boolean exists = resourceRepository.findByEmergencyNumberTrueOrderBySortOrderAscNameAsc().stream()
                .anyMatch(r -> "142".equals(r.getPhone()));
        if (!exists) {
            Resource r = new Resource();
            r.setName("Crisis & emotional support");
            r.setDescription("Confidential support, including for caregivers.");
            r.setPhone("142");
            r.setEmergencyNumber(true);
            r.setEmergencyLevel(EmergencyLevel.SUPPORT);
            r.setSortOrder(3);
            resourceRepository.save(r);
        }
    }

    @Test
    void sendAndListOwnMessagesWithCrisisNumbers() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");

        mockMvc.perform(auth(get("/api/v1/membuddy/quick-messages"), alex))
                .andExpect(jsonPath("$", hasItem("I feel overwhelmed")));

        send(alex, "I feel overwhelmed")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message.status").value("OPEN"))
                .andExpect(jsonPath("$.message.canEdit").value(true))
                .andExpect(jsonPath("$.crisisContacts[*].number", hasItem("142")));

        mockMvc.perform(auth(get("/api/v1/membuddy/messages/mine"), alex))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.messages[0].content").value("I feel overwhelmed"))
                .andExpect(jsonPath("$.crisisContacts[*].number", hasItem("142")));

        send(alex, " ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.content").value("Type your message or choose a quick message."));
    }

    @Test
    void volunteerRepliesAndAuthorIsNotified() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered sam = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        long id = id(send(alex, "I need to talk").andExpect(status().isCreated()), "/message/id");

        // the new message notified the volunteer
        mockMvc.perform(auth(get("/api/v1/notifications"), sam))
                .andExpect(jsonPath("$.content[*].type", hasItem("MEMBUDDY_MESSAGE")));

        // volunteers see it, with first name only
        mockMvc.perform(auth(get("/api/v1/membuddy/requests"), sam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].author.firstName").value("Alex"))
                .andExpect(jsonPath("$[?(@.id == " + id + ")].canReply").value(true));

        mockMvc.perform(auth(post("/api/v1/membuddy/messages/" + id + "/replies"), sam)
                        .content(json(Map.of("content", "I'm here. What's on your mind?"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.responder.firstName").value("Alex")); // test users are all "Alex Morgan"

        mockMvc.perform(auth(get("/api/v1/notifications/unread-count"), alex))
                .andExpect(jsonPath("$.unread").value(1));
        mockMvc.perform(auth(get("/api/v1/membuddy/messages/mine"), alex))
                .andExpect(jsonPath("$.messages[0].replyCount").value(1))
                .andExpect(jsonPath("$.messages[0].canEdit").value(false));

        // no editing after a reply
        mockMvc.perform(auth(put("/api/v1/membuddy/messages/" + id), alex).content(json(Map.of("content", "Edited"))))
                .andExpect(status().isConflict());

        // done: no more replies, and it leaves the request list
        mockMvc.perform(auth(post("/api/v1/membuddy/messages/" + id + "/done"), alex))
                .andExpect(jsonPath("$.status").value("DONE"));
        mockMvc.perform(auth(post("/api/v1/membuddy/messages/" + id + "/replies"), sam)
                        .content(json(Map.of("content", "Still there?"))))
                .andExpect(status().isConflict());
        mockMvc.perform(auth(get("/api/v1/membuddy/requests"), sam))
                .andExpect(jsonPath("$[*].id", not(hasItem((int) id))));
    }

    @Test
    void messagesArePrivate() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered other = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered volunteer = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        long id = id(send(alex, "I need help"), "/message/id");

        mockMvc.perform(auth(get("/api/v1/membuddy/messages/" + id), other)).andExpect(status().isNotFound());
        mockMvc.perform(auth(get("/api/v1/membuddy/requests"), other)).andExpect(status().isForbidden());
        mockMvc.perform(auth(post("/api/v1/membuddy/messages/" + id + "/replies"), other)
                        .content(json(Map.of("content", "Hi")))).andExpect(status().isForbidden());

        // helpers can read but not change someone else's message
        mockMvc.perform(auth(get("/api/v1/membuddy/messages/" + id), volunteer)).andExpect(status().isOk());
        mockMvc.perform(auth(delete("/api/v1/membuddy/messages/" + id), volunteer)).andExpect(status().isNotFound());
        mockMvc.perform(auth(post("/api/v1/membuddy/messages/" + id + "/done"), volunteer))
                .andExpect(status().isNotFound());

        mockMvc.perform(auth(put("/api/v1/membuddy/messages/" + id), alex).content(json(Map.of("content", "I need help today"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("I need help today"));
        mockMvc.perform(auth(delete("/api/v1/membuddy/messages/" + id), alex)).andExpect(status().isNoContent());
    }

    // ---------- helpers ----------

    private ResultActions send(Registered user, String content) throws Exception {
        return mockMvc.perform(auth(post("/api/v1/membuddy/messages"), user).content(json(Map.of("content", content))));
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder req, Registered user) {
        return req.header("Authorization", "Bearer " + user.token()).contentType(MediaType.APPLICATION_JSON);
    }

    private long id(ResultActions result, String pointer) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString()).at(pointer).asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
