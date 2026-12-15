package com.educonnect.educonnect;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class StudentRegistrationIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private StudentRepository studentRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        studentRepository.deleteAll();
    }

    @Test
    void homeAndRegisterPagesExposeExpectedLinksAndFields() throws Exception {
        mockMvc.perform(get("/home.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Student Registration")))
                .andExpect(content().string(containsString("href=\"/register\"")))
                .andExpect(content().string(containsString("Student Login")))
                .andExpect(content().string(containsString("Admin Login")));

        mockMvc.perform(get("/login.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/register\"")));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Student Registration")))
                .andExpect(content().string(containsString("href=\"/register\"")))
                .andExpect(content().string(containsString("href=\"/login.html\"")))
                .andExpect(content().string(containsString("href=\"/admin-login.html\"")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Full Name")))
                .andExpect(content().string(containsString("Email")))
                .andExpect(content().string(containsString("Password")))
                .andExpect(content().string(containsString("Course")))
                .andExpect(content().string(containsString("/students/register")));

        mockMvc.perform(get("/register.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"));
    }

    @Test
    void registerStudentSavesRecordPreventsDuplicatesAndAllowsLogin() throws Exception {
        String payload = """
                {
                  "name": "Alice Johnson",
                  "email": "Alice.Johnson@Example.com",
                  "password": "StrongPass123",
                  "course": "B.Tech CSE"
                }
                """;

        mockMvc.perform(post("/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.student.name").value("Alice Johnson"))
                .andExpect(jsonPath("$.student.email").value("alice.johnson@example.com"))
                .andExpect(jsonPath("$.student.course").value("B.Tech CSE"))
                .andExpect(content().string(not(containsString("StrongPass123"))));

        assertEquals(1, studentRepository.count());
        assertTrue(studentRepository.findByEmailIgnoreCase("alice.johnson@example.com").isPresent());

        // Duplicate email (even with different case/whitespace) must be rejected
        String duplicatePayload = """
                {
                  "name": "Alice Clone",
                  "email": "  ALICE.JOHNSON@example.com ",
                  "password": "AnotherPassword",
                  "course": "MCA"
                }
                """;

        mockMvc.perform(post("/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A student with this email is already registered."));

        assertEquals(1, studentRepository.count());

        // Newly registered student can log in
        String loginPayload = """
                {
                  "email": "Alice.Johnson@Example.com",
                  "password": "StrongPass123"
                }
                """;

        mockMvc.perform(post("/students/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Login successful")));

        // Wrong password fails
        String wrongPasswordPayload = """
                {
                  "email": "alice.johnson@example.com",
                  "password": "WrongPassword"
                }
                """;

        mockMvc.perform(post("/students/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPasswordPayload))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Invalid email or password")));

        // Profile loads for newly registered student
        mockMvc.perform(get("/students/profile").param("email", "alice.johnson@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Johnson"))
                .andExpect(jsonPath("$.course").value("B.Tech CSE"));
    }

    @Test
    void registerRejectsMissingFieldsAndInvalidEmail() throws Exception {
        String missingCourse = """
                {
                  "name": "Bob",
                  "email": "bob@example.com",
                  "password": "secret",
                  "course": "   "
                }
                """;

        mockMvc.perform(post("/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingCourse))
                .andExpect(status().isBadRequest());

        String badEmail = """
                {
                  "name": "Bob",
                  "email": "not-an-email",
                  "password": "secret",
                  "course": "BCA"
                }
                """;

        mockMvc.perform(post("/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badEmail))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminLoginAndExistingEndpointsRemainWorking() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/admin/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"EduConnect@123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Admin login successful")));

        mockMvc.perform(get("/admin/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").exists());

        mockMvc.perform(get("/attendance")).andExpect(status().isOk());
        mockMvc.perform(get("/marks")).andExpect(status().isOk());
        mockMvc.perform(get("/quiz")).andExpect(status().isOk());
        mockMvc.perform(get("/notes")).andExpect(status().isOk());
    }
}
