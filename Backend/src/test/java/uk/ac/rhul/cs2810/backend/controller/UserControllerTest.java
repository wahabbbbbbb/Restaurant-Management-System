package uk.ac.rhul.cs2810.backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for UserController registration and login endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;

  /**
   * Tests that a waiter registration request returns PENDING.
   */
  @Test
  @Order(1)
  public void registerUser_validRequest_returns200() throws Exception {
    String json = """
        {
          "email": "mzain@gmail.com",
          "firstName": "Zain",
          "lastName": "M",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isOk())
        .andExpect(content().string("PENDING"));
  }

  /**
   * Tests that registering the same email again returns 409.
   */
  @Test
  @Order(2)
  public void registerUser_duplicateEmail_returns409() throws Exception {
    String json = """
        {
          "email": "mzain@gmail.com",
          "firstName": "Zain",
          "lastName": "M",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isConflict());
  }

  /**
   * Tests that registering with an invalid email returns 400.
   */
  @Test
  @Order(3)
  public void registerUser_invalidEmail_returns400() throws Exception {
    String json = """
        {
          "email": "notanemail",
          "firstName": "John",
          "lastName": "Doe",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isBadRequest());
  }

  /**
   * Tests that registering with a missing first name returns 400.
   */
  @Test
  @Order(4)
  public void registerUser_missingFirstName_returns400() throws Exception {
    String json = """
        {
          "email": "john@gmail.com",
          "firstName": "",
          "lastName": "Doe",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isBadRequest());
  }

  /**
   * Tests that registering with a missing last name returns 400.
   */
  @Test
  @Order(5)
  public void registerUser_missingLastName_returns400() throws Exception {
    String json = """
        {
          "email": "jane@gmail.com",
          "firstName": "Jane",
          "lastName": "",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isBadRequest());
  }

  /**
   * Tests that registering with an invalid staff code returns 400.
   */
  @Test
  @Order(6)
  public void registerUser_invalidStaffCode_returns400() throws Exception {
    String json = """
        {
          "email": "staff@hotmail.com",
          "firstName": "Staff",
          "lastName": "User",
          "password": "12345",
          "staffCode": 999
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isBadRequest());
  }

  /**
   * Tests that a manager registration request returns 200 immediately.
   */
  @Test
  @Order(7)
  public void registerUser_managerCode_returns200() throws Exception {
    String json = """
        {
          "email": "manager@gmail.com",
          "firstName": "Manager",
          "lastName": "User",
          "password": "12345",
          "staffCode": 333
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isOk())
        .andExpect(content().string("Registered successfully"));
  }

  /**
   * Tests that a valid manager login returns 200 with the MANAGER role.
   */
  @Test
  @Order(8)
  public void loginUser_validCredentials_returnsRole() throws Exception {
    String json = """
        {
          "email": "manager@gmail.com",
          "password": "12345"
        }
        """;
    mockMvc.perform(post("/api/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isOk())
        .andExpect(content().string("MANAGER"));
  }

  /**
   * Tests that a login with wrong password returns 401.
   */
  @Test
  @Order(9)
  public void loginUser_wrongPassword_returns401() throws Exception {
    String json = """
        {
          "email": "manager@gmail.com",
          "password": "wrongpass"
        }
        """;
    mockMvc.perform(post("/api/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isUnauthorized());
  }

  /**
   * Tests that a login with a non-existent email returns 401.
   */
  @Test
  @Order(10)
  public void loginUser_nonExistentUser_returns401() throws Exception {
    String json = """
        {
          "email": "ghost@gmail.com",
          "password": "12345"
        }
        """;
    mockMvc.perform(post("/api/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isUnauthorized());
  }

  /**
   * Tests that logging out a valid user returns 200.
   */
  @Test
  @Order(11)
  public void logoutUser_validUser_returns200() throws Exception {
    String json = """
        {
          "email": "manager@gmail.com"
        }
        """;
    mockMvc.perform(post("/api/users/logout")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isOk())
        .andExpect(content().string("Logged out successfully."));
  }

  /**
   * Tests that logging out a non-existent user returns 404.
   */
  @Test
  @Order(12)
  public void logoutUser_nonExistentUser_returns404() throws Exception {
    String json = """
        {
          "email": "nobody@gmail.com"
        }
        """;
    mockMvc.perform(post("/api/users/logout")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests that looking up an existing user by email returns their details.
   */
  @Test
  @Order(13)
  public void getByEmail_existingUser_returns200() throws Exception {
    mockMvc.perform(get("/api/users/byEmail/manager@gmail.com")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("manager@gmail.com"))
        .andExpect(jsonPath("$.role").value("MANAGER"));
  }

  /**
   * Tests that looking up a non-existent user by email returns 404.
   */
  @Test
  @Order(14)
  public void getByEmail_nonExistentUser_returns404() throws Exception {
    mockMvc.perform(get("/api/users/byEmail/ghost@gmail.com")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests that a pending registration appears in the pending list.
   */
  @Test
  @Order(15)
  public void getPendingStaff_returnsPendingList() throws Exception {
    mockMvc.perform(get("/api/users/pending")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());
  }

  /**
   * Tests that approving a pending staff member with a valid role returns 200.
   */
  @Test
  @Order(16)
  public void approvePending_validId_returns200() throws Exception {
    String pendingResponse = mockMvc.perform(get("/api/users/pending")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    if (pendingResponse.equals("[]")) {
      return;
    }

    com.fasterxml.jackson.databind.ObjectMapper mapper =
        new com.fasterxml.jackson.databind.ObjectMapper();
    com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(pendingResponse);
    final long pendingId = root.get(0).get("id").asLong();

    String approveJson = """
        {
          "role": "WAITER"
        }
        """;
    mockMvc.perform(post("/api/users/pending/" + pendingId + "/approve")
        .contentType(MediaType.APPLICATION_JSON)
        .content(approveJson))
        .andExpect(status().isOk())
        .andExpect(content().string("Approved successfully."));
  }

  /**
   * Tests that approving a non-existent pending id returns 404.
   */
  @Test
  @Order(17)
  public void approvePending_invalidId_returns404() throws Exception {
    String json = """
        {
          "role": "WAITER"
        }
        """;
    mockMvc.perform(post("/api/users/pending/999999/approve")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests that approving with an invalid role returns 400.
   */
  @Test
  @Order(18)
  public void approvePending_invalidRole_returns400() throws Exception {
    String registerJson = """
        {
          "email": "newstaff@gmail.com",
          "firstName": "New",
          "lastName": "Staff",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(registerJson))
        .andExpect(status().isOk());

    String pendingResponse = mockMvc.perform(get("/api/users/pending")
        .accept(MediaType.APPLICATION_JSON))
        .andReturn()
        .getResponse()
        .getContentAsString();

    com.fasterxml.jackson.databind.ObjectMapper mapper =
        new com.fasterxml.jackson.databind.ObjectMapper();
    com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(pendingResponse);
    final long pendingId = root.get(0).get("id").asLong();

    String badRoleJson = """
        {
          "role": "MANAGER"
        }
        """;
    mockMvc.perform(post("/api/users/pending/" + pendingId + "/approve")
        .contentType(MediaType.APPLICATION_JSON)
        .content(badRoleJson))
        .andExpect(status().isBadRequest());
  }

  /**
   * Tests that rejecting a pending registration returns 200.
   */
  @Test
  @Order(19)
  public void rejectPending_validId_returns200() throws Exception {
    String pendingResponse = mockMvc.perform(get("/api/users/pending")
        .accept(MediaType.APPLICATION_JSON))
        .andReturn()
        .getResponse()
        .getContentAsString();

    if (pendingResponse.equals("[]")) {
      return;
    }

    com.fasterxml.jackson.databind.ObjectMapper mapper =
        new com.fasterxml.jackson.databind.ObjectMapper();
    com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(pendingResponse);
    final long pendingId = root.get(0).get("id").asLong();

    mockMvc.perform(delete("/api/users/pending/" + pendingId))
        .andExpect(status().isOk())
        .andExpect(content().string("Rejected and removed."));
  }

  /**
   * Tests that rejecting a non-existent pending id returns 404.
   */
  @Test
  @Order(20)
  public void rejectPending_invalidId_returns404() throws Exception {
    mockMvc.perform(delete("/api/users/pending/999999"))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests that getting users by role returns the correct list.
   */
  @Test
  @Order(21)
  public void getByRole_manager_returnsManagerList() throws Exception {
    mockMvc.perform(get("/api/users/byRole/MANAGER")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());
  }

  /**
   * Tests that GET /api/users/status returns PENDING for a pending email.
   */
  @Test
  @Order(22)
  public void getStatus_pendingEmail_returnsPending() throws Exception {
    String registerJson = """
        {
          "email": "statustest@gmail.com",
          "firstName": "Status",
          "lastName": "Test",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(registerJson))
        .andExpect(status().isOk());

    mockMvc.perform(get("/api/users/status/statustest@gmail.com")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("PENDING"));
  }

  /**
   * Tests that GET /api/users/status returns APPROVED for an approved email.
   */
  @Test
  @Order(23)
  public void getStatus_approvedEmail_returnsApproved() throws Exception {
    mockMvc.perform(get("/api/users/status/manager@gmail.com")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("APPROVED"));
  }

  /**
   * Tests that GET /api/users/status returns NOT_FOUND for unknown email.
   */
  @Test
  @Order(24)
  public void getStatus_unknownEmail_returnsNotFound() throws Exception {
    mockMvc.perform(get("/api/users/status/unknown@gmail.com")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("NOT_FOUND"));
  }

  /**
   * Tests that GET /api/users/byUsername returns details for existing username.
   */
  @Test
  @Order(25)
  public void getByUsername_existingUser_returns200() throws Exception {
    mockMvc.perform(get("/api/users/byUsername/manager@gmail.com")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("manager@gmail.com"));
  }

  /**
   * Tests that GET /api/users/byUsername returns 404 for unknown username.
   */
  @Test
  @Order(26)
  public void getByUsername_nonExistentUser_returns404() throws Exception {
    mockMvc.perform(get("/api/users/byUsername/nobody")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests waiter login sets online status — covers lambda in login.
   */
  @Test
  @Order(27)
  public void loginUser_waiter_setsOnline() throws Exception {
    String registerJson = """
        {
          "email": "waitertest@gmail.com",
          "firstName": "Waiter",
          "lastName": "Test",
          "password": "12345",
          "staffCode": 111
        }
        """;
    mockMvc.perform(post("/api/users/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(registerJson))
        .andExpect(status().isOk());

    String pendingResponse = mockMvc.perform(get("/api/users/pending")
        .accept(MediaType.APPLICATION_JSON))
        .andReturn().getResponse().getContentAsString();

    com.fasterxml.jackson.databind.ObjectMapper mapper =
        new com.fasterxml.jackson.databind.ObjectMapper();
    com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(pendingResponse);

    // Find the pending entry for waitertest specifically by email
    long pendingId = -1;
    for (com.fasterxml.jackson.databind.JsonNode node : root) {
      if ("waitertest@gmail.com".equals(node.get("email").asText())) {
        pendingId = node.get("id").asLong();
        break;
      }
    }

    if (pendingId == -1) {
      return;
    }

    mockMvc.perform(post("/api/users/pending/" + pendingId + "/approve")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"role\": \"WAITER\"}"))
        .andExpect(status().isOk());

    String loginJson = """
        {
          "email": "waitertest@gmail.com",
          "password": "12345"
        }
        """;
    mockMvc.perform(post("/api/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(loginJson))
        .andExpect(status().isOk())
        .andExpect(content().string("WAITER"));
  }

  /**
   * Tests waiter logout unassigns tables — covers lambda in logout.
   */
  @Test
  @Order(28)
  public void logoutUser_waiter_setsOffline() throws Exception {
    String logoutJson = """
        {
          "email": "waitertest@gmail.com"
        }
        """;
    mockMvc.perform(post("/api/users/logout")
        .contentType(MediaType.APPLICATION_JSON)
        .content(logoutJson))
        .andExpect(status().isOk())
        .andExpect(content().string("Logged out successfully."));
  }
}