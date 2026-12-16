package at.jku.memconnect.forum;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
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

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.repository.CategoryRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ForumControllerTest {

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

    private Long caregivingId;

    @BeforeEach
    void setUp() {
        // Flyway is off in tests, so seed a forum category here
        caregivingId = categoryRepository.findByTypeOrderBySortOrderAscNameAsc(CategoryType.FORUM).stream()
                .filter(c -> c.getName().equals("Caregiving & Daily Care"))
                .findFirst()
                .orElseGet(() -> {
                    Category c = new Category();
                    c.setType(CategoryType.FORUM);
                    c.setName("Caregiving & Daily Care");
                    c.setSlug("caregiving");
                    c.setColor("teal");
                    c.setSortOrder(1);
                    return categoryRepository.save(c);
                }).getId();
    }

    @Test
    void anyoneCanListButCreatingNeedsLogin() throws Exception {
        mockMvc.perform(get("/api/v1/forum/posts")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/forum/categories")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/forum/posts").contentType(MediaType.APPLICATION_JSON)
                        .content(json(postBody("Hello", "World"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createListSearchAndFilter() throws Exception {
        String token = registerAndLogin();
        String unique = "routine-" + UUID.randomUUID();

        create(token, postBody("Tips for a daily care " + unique, "What has worked well for you?"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.author.initial").value("A"))
                .andExpect(jsonPath("$.category.name").value("Caregiving & Daily Care"))
                .andExpect(jsonPath("$.canEdit").value(true));

        mockMvc.perform(get("/api/v1/forum/posts").param("q", unique.toUpperCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].replyCount").value(0))
                .andExpect(jsonPath("$.content[0].canEdit").value(false)); // anonymous viewer

        mockMvc.perform(get("/api/v1/forum/posts").param("categoryId", caregivingId.toString()).param("q", unique))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/v1/forum/categories"))
                .andExpect(jsonPath("$[*].name", hasItem("Caregiving & Daily Care")));
    }

    @Test
    void validationMessagesMatchTheDesign() throws Exception {
        String token = registerAndLogin();
        create(token, postBody("", "details"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").value("Enter a topic or headline."));

        Map<String, Object> badCategory = postBody("Title", "Body");
        badCategory.put("categoryId", 999999);
        create(token, badCategory).andExpect(status().isBadRequest());
    }

    @Test
    void onlyTheAuthorCanEditOrDelete() throws Exception {
        String alex = registerAndLogin();
        String sam = registerAndLogin();
        long postId = id(create(alex, postBody("Original", "Text")));

        Map<String, Object> edit = postBody("Edited", "New text");
        mockMvc.perform(auth(put("/api/v1/forum/posts/" + postId), sam).content(json(edit)))
                .andExpect(status().isForbidden());
        mockMvc.perform(auth(put("/api/v1/forum/posts/" + postId), alex).content(json(edit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Edited"));

        mockMvc.perform(auth(delete("/api/v1/forum/posts/" + postId), sam)).andExpect(status().isForbidden());
        mockMvc.perform(auth(delete("/api/v1/forum/posts/" + postId), alex)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/forum/posts/" + postId)).andExpect(status().isNotFound());
    }

    @Test
    void adminCanDeleteAnyPost() throws Exception {
        String alex = registerAndLogin();
        long postId = id(create(alex, postBody("To remove", "Text")));
        mockMvc.perform(auth(delete("/api/v1/forum/posts/" + postId), adminToken()))
                .andExpect(status().isNoContent());
    }

    @Test
    void repliesAreAddedAndCounted() throws Exception {
        String alex = registerAndLogin();
        String sam = registerAndLogin();
        long postId = id(create(alex, postBody("Question " + UUID.randomUUID(), "Text")));

        String reply = json(Map.of("body", "Keeping the same order every morning helps."));
        long commentId = id(mockMvc.perform(auth(post("/api/v1/forum/posts/" + postId + "/comments"), sam).content(reply))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.canDelete").value(true)));

        mockMvc.perform(get("/api/v1/forum/posts/" + postId))
                .andExpect(jsonPath("$.comments.length()").value(1))
                .andExpect(jsonPath("$.comments[0].body").value("Keeping the same order every morning helps."));

        mockMvc.perform(auth(delete("/api/v1/forum/comments/" + commentId), alex)).andExpect(status().isForbidden());
        mockMvc.perform(auth(delete("/api/v1/forum/comments/" + commentId), sam)).andExpect(status().isNoContent());

        mockMvc.perform(auth(post("/api/v1/forum/posts/" + postId + "/comments"), sam)
                        .content(json(Map.of("body", " "))))
                .andExpect(status().isBadRequest());
    }

    // ---------- helpers ----------

    private Map<String, Object> postBody(String title, String body) {
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("body", body);
        m.put("categoryId", caregivingId);
        return m;
    }

    private ResultActions create(String token, Map<String, Object> body) throws Exception {
        return mockMvc.perform(auth(post("/api/v1/forum/posts"), token).content(json(body)));
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder req, String token) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private String registerAndLogin() throws Exception {
        Map<String, Object> form = new HashMap<>();
        form.put("fullName", "Alex Morgan");
        form.put("email", "forum-" + UUID.randomUUID() + "@example.com");
        form.put("phone", "+43 660 1234567");
        form.put("postalCode", "4040");
        form.put("role", "CAREGIVER");
        form.put("password", "secret123");
        form.put("confirmPassword", "secret123");
        form.put("acceptTerms", true);
        form.put("acceptPrivacy", true);
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(json(form)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }

    private String adminToken() throws Exception {
        String email = "admin-" + UUID.randomUUID() + "@example.com";
        User admin = new User();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode("admin1234"));
        admin.setDisplayName("Admin");
        admin.setRole(Role.ADMIN);
        admin.setTermsAcceptedAt(Instant.now());
        admin.setPrivacyAcceptedAt(Instant.now());
        userRepository.save(admin);
        String response = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", "admin1234"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }

    private long id(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
