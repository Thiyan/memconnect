package at.jku.memconnect.fundraising;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.repository.CategoryRepository;
import at.jku.memconnect.support.TestUsers;
import at.jku.memconnect.support.TestUsers.Registered;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FundraisingControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private long communityId;

    @BeforeEach
    void category() {
        communityId = categoryRepository.findByTypeOrderBySortOrderAscNameAsc(CategoryType.FUNDRAISING).stream()
                .findFirst()
                .orElseGet(() -> {
                    Category c = new Category();
                    c.setType(CategoryType.FUNDRAISING);
                    c.setName("Community");
                    c.setSlug("community");
                    return categoryRepository.save(c);
                }).getId();
    }

    @Test
    void requestNeedsLoginAndValidation() throws Exception {
        mockMvc.perform(post("/api/v1/fundraising/campaigns").contentType(MediaType.APPLICATION_JSON)
                        .content(json(campaign("Title", "100")))).andExpect(status().isUnauthorized());

        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        mockMvc.perform(auth(post("/api/v1/fundraising/campaigns"), alex.token()).content(json(campaign("Title", "-20"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.goalAmount").value("Enter an amount greater than zero."));
    }

    @Test
    void pendingUntilApprovedThenPublicWithProgress() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        String admin = admin();
        String title = "Support a local initiative " + UUID.randomUUID();

        long id = id(mockMvc.perform(auth(post("/api/v1/fundraising/campaigns"), alex.token()).content(json(campaign(title, "5000"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.canEdit").value(true)));

        // not public yet
        mockMvc.perform(get("/api/v1/fundraising/campaigns").param("q", title))
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/v1/fundraising/campaigns/" + id)).andExpect(status().isNotFound());
        mockMvc.perform(auth(get("/api/v1/fundraising/campaigns/" + id), alex.token())).andExpect(status().isOk());
        mockMvc.perform(auth(get("/api/v1/fundraising/my-campaigns"), alex.token()))
                .andExpect(jsonPath("$.content[0].id").value(id));

        // admin approves
        mockMvc.perform(auth(get("/api/v1/fundraising/review"), alex.token())).andExpect(status().isForbidden());
        mockMvc.perform(auth(get("/api/v1/fundraising/review"), admin))
                .andExpect(jsonPath("$.content[*].id", hasItem((int) id)));
        mockMvc.perform(auth(post("/api/v1/fundraising/campaigns/" + id + "/approve"), admin))
                .andExpect(jsonPath("$.status").value("APPROVED"));
        mockMvc.perform(auth(post("/api/v1/fundraising/campaigns/" + id + "/approve"), admin))
                .andExpect(status().isConflict());
        mockMvc.perform(auth(get("/api/v1/notifications"), alex.token()))
                .andExpect(jsonPath("$.content[*].type", hasItem("CAMPAIGN_REVIEWED")));

        // raised amount -> progress bar
        mockMvc.perform(auth(put("/api/v1/fundraising/campaigns/" + id + "/raised-amount"), admin)
                        .content(json(Map.of("raisedAmount", 2100))))
                .andExpect(jsonPath("$.progressPercent").value(42));

        // public now; email hidden from visitors
        mockMvc.perform(get("/api/v1/fundraising/campaigns").param("q", title))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].progressPercent").value(42))
                .andExpect(jsonPath("$.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.content[0].requesterName").value("Alex Morgan"));

        // reviewed campaigns can't be edited by the requester
        mockMvc.perform(auth(put("/api/v1/fundraising/campaigns/" + id), alex.token()).content(json(campaign(title, "6000"))))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectedStaysHiddenAndOthersCantEdit() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        Registered sam = TestUsers.register(mockMvc, objectMapper, "VOLUNTEER");
        String admin = admin();
        long id = id(mockMvc.perform(auth(post("/api/v1/fundraising/campaigns"), alex.token())
                .content(json(campaign("Wellbeing " + UUID.randomUUID(), "2000")))));

        mockMvc.perform(auth(put("/api/v1/fundraising/campaigns/" + id), sam.token()).content(json(campaign("Hijack", "1"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(auth(post("/api/v1/fundraising/campaigns/" + id + "/reject"), admin)
                        .content(json(Map.of("note", "Please add more details"))))
                .andExpect(jsonPath("$.status").value("REJECTED"));
        mockMvc.perform(get("/api/v1/fundraising/campaigns/" + id)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/fundraising/campaigns").param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem((int) id))));
    }

    @Test
    void requesterCanWithdrawPendingRequest() throws Exception {
        Registered alex = TestUsers.register(mockMvc, objectMapper, "CAREGIVER");
        long id = id(mockMvc.perform(auth(post("/api/v1/fundraising/campaigns"), alex.token())
                .content(json(campaign("Withdraw me", "50")))));
        mockMvc.perform(auth(delete("/api/v1/fundraising/campaigns/" + id), alex.token())).andExpect(status().isNoContent());
        mockMvc.perform(auth(get("/api/v1/fundraising/campaigns/" + id), alex.token())).andExpect(status().isNotFound());
    }

    // ---------- helpers ----------

    private Map<String, Object> campaign(String title, String goal) {
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("requesterName", "Alex Morgan");
        m.put("email", "alex@example.com");
        m.put("categoryId", communityId);
        m.put("goalAmount", goal);
        m.put("description", "Help provide essential resources and practical support to people in need.");
        m.put("linkUrl", "https://www.gofundme.com/f/example");
        return m;
    }

    private String admin() throws Exception {
        return TestUsers.adminToken(mockMvc, objectMapper, userRepository, passwordEncoder);
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder req, String token) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private long id(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
