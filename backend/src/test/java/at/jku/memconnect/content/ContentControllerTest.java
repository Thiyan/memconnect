package at.jku.memconnect.content;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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
import at.jku.memconnect.support.TestUsers;

/** Categories, Knowledge Base, Resource Directory and Emergency Contacts. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void writesNeedAdmin() throws Exception {
        String user = TestUsers.caregiverToken(mockMvc, objectMapper);
        Map<String, Object> category = Map.of("type", "KNOWLEDGE", "name", "Not allowed");

        mockMvc.perform(post("/api/v1/categories").contentType(MediaType.APPLICATION_JSON).content(json(category)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(auth(post("/api/v1/categories"), user).content(json(category)))
                .andExpect(status().isForbidden());
        mockMvc.perform(auth(post("/api/v1/articles"), user).content(json(Map.of("title", "T", "body", "B"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(auth(post("/api/v1/resources"), user).content(json(Map.of("name", "N"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void knowledgeBaseListSearchDetailAndOrder() throws Exception {
        String admin = admin();
        long categoryId = createCategory(admin, "KNOWLEDGE", "Understanding " + UUID.randomUUID());
        String tag = "kb" + UUID.randomUUID().toString().substring(0, 8);

        long second = createArticle(admin, "Stages " + tag, categoryId, 20);
        long first = createArticle(admin, "What is dementia " + tag, categoryId, 10);

        mockMvc.perform(get("/api/v1/articles").param("q", tag))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].id").value(first))   // sortOrder 10 before 20
                .andExpect(jsonPath("$.content[1].id").value(second))
                .andExpect(jsonPath("$.content[0].category.id").value(categoryId));

        mockMvc.perform(get("/api/v1/articles/" + first))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body").value("Full text"))
                .andExpect(jsonPath("$.source").value("https://www.alz.org/alzheimers-dementia/what-is-dementia"));

        mockMvc.perform(get("/api/v1/articles/999999")).andExpect(status().isNotFound());

        // an article can't use a resource category
        long resourceCategory = createCategory(admin, "RESOURCE", "Healthcare " + UUID.randomUUID());
        Map<String, Object> wrong = article("Wrong", resourceCategory, 1);
        mockMvc.perform(auth(post("/api/v1/articles"), admin).content(json(wrong))).andExpect(status().isBadRequest());

        mockMvc.perform(auth(put("/api/v1/articles/" + first), admin).content(json(article("Updated " + tag, categoryId, 10))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated " + tag));
        mockMvc.perform(auth(delete("/api/v1/articles/" + second), admin)).andExpect(status().isNoContent());
    }

    @Test
    void resourceDirectoryFiltersAndEmergencyNumbers() throws Exception {
        String admin = admin();
        long emergency = createCategory(admin, "RESOURCE", "Emergency " + UUID.randomUUID());
        long healthcare = createCategory(admin, "RESOURCE", "Healthcare " + UUID.randomUUID());
        String town = "Town" + UUID.randomUUID().toString().substring(0, 6);

        Map<String, Object> hospital = resource("Kepler Test Hospital", healthcare, town, "4020");
        hospital.put("phone", "+43 5 7680 83-0");
        long hospitalId = id(mockMvc.perform(auth(post("/api/v1/resources"), admin).content(json(hospital)))
                .andExpect(status().isCreated()));

        Map<String, Object> ambulance = resource("Ambulance " + town, emergency, null, null);
        ambulance.put("phone", "144");
        ambulance.put("emergencyNumber", true);
        ambulance.put("emergencyLevel", "URGENT");
        ambulance.put("sortOrder", -100);
        mockMvc.perform(auth(post("/api/v1/resources"), admin).content(json(ambulance))).andExpect(status().isCreated());

        // search by keyword, category and "near"
        mockMvc.perform(get("/api/v1/resources").param("q", "kepler test"))
                .andExpect(jsonPath("$.content[*].id", hasItem((int) hospitalId)));
        mockMvc.perform(get("/api/v1/resources").param("categoryId", String.valueOf(healthcare)))
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get("/api/v1/resources").param("near", town.toLowerCase()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Kepler Test Hospital"));

        // chips with counts
        mockMvc.perform(get("/api/v1/resources/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[?(@.id == " + healthcare + ")].count").value(1));

        // emergency contacts come from the directory
        mockMvc.perform(get("/api/v1/emergency-contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].number", hasItem("144")))
                .andExpect(jsonPath("$[*].title", hasItem("Ambulance " + town)));

        // an emergency number needs a phone
        Map<String, Object> noPhone = resource("No phone", emergency, null, null);
        noPhone.put("emergencyNumber", true);
        mockMvc.perform(auth(post("/api/v1/resources"), admin).content(json(noPhone)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void categoriesByTypeAndDeleteInUse() throws Exception {
        String admin = admin();
        long categoryId = createCategory(admin, "KNOWLEDGE", "In use " + UUID.randomUUID());
        createArticle(admin, "Uses the category", categoryId, 1);

        mockMvc.perform(get("/api/v1/categories").param("type", "KNOWLEDGE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) categoryId)));

        mockMvc.perform(auth(delete("/api/v1/categories/" + categoryId), admin)).andExpect(status().isConflict());
    }

    // ---------- helpers ----------

    private String admin() throws Exception {
        return TestUsers.adminToken(mockMvc, objectMapper, userRepository, passwordEncoder);
    }

    private long createCategory(String admin, String type, String name) throws Exception {
        return id(mockMvc.perform(auth(post("/api/v1/categories"), admin)
                        .content(json(Map.of("type", type, "name", name))))
                .andExpect(status().isCreated()));
    }

    private long createArticle(String admin, String title, long categoryId, int sortOrder) throws Exception {
        return id(mockMvc.perform(auth(post("/api/v1/articles"), admin).content(json(article(title, categoryId, sortOrder))))
                .andExpect(status().isCreated()));
    }

    private static Map<String, Object> article(String title, long categoryId, int sortOrder) {
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("summary", "Short description");
        m.put("body", "Full text");
        m.put("source", "https://www.alz.org/alzheimers-dementia/what-is-dementia");
        m.put("icon", "file-text");
        m.put("categoryId", categoryId);
        m.put("sortOrder", sortOrder);
        return m;
    }

    private static Map<String, Object> resource(String name, long categoryId, String city, String postalCode) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("categoryId", categoryId);
        m.put("description", "Test resource");
        m.put("city", city);
        m.put("postalCode", postalCode);
        return m;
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
