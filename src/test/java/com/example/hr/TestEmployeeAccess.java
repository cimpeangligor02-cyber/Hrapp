package com.example.hr;

import com.example.hr.employee.EmployeeRepository;
import com.example.hr.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TestEmployeeAccess {

  @Autowired MockMvc mvc;
  @Autowired EmployeeRepository employeeRepo;

  @Test
  void coworker_shouldSeeNonSensitiveOnly() throws Exception {
    String token = ApiTestSupport.loginAndGetToken(mvc, "bob", "pass");
    String aliceEmployeeId = employeeRepo.findAll().stream()
      .filter(e -> "Alice Johnson".equals(e.getFullName()))
      .findFirst().orElseThrow().getId();

    mvc.perform(get("/api/employees/" + aliceEmployeeId)
        .header("Authorization", ApiTestSupport.bearer(token)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.fullName").value("Alice Johnson"))
      .andExpect(jsonPath("$.department").value("Engineering"))
      .andExpect(jsonPath("$.personalEmail").doesNotExist())
      .andExpect(jsonPath("$.phone").doesNotExist())
      .andExpect(jsonPath("$.address").doesNotExist());
  }

  @Test
  void owner_shouldSeeSensitive() throws Exception {
    String token = ApiTestSupport.loginAndGetToken(mvc, "alice", "pass");
    String aliceEmployeeId = employeeRepo.findAll().stream()
      .filter(e -> "Alice Johnson".equals(e.getFullName()))
      .findFirst().orElseThrow().getId();

    mvc.perform(get("/api/employees/" + aliceEmployeeId)
        .header("Authorization", ApiTestSupport.bearer(token)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.personalEmail").exists())
      .andExpect(jsonPath("$.phone").exists());
  }

  @Test
  void manager_canUpdateAnyone() throws Exception {
    String token = ApiTestSupport.loginAndGetToken(mvc, "manager", "pass");
    String bobEmployeeId = employeeRepo.findAll().stream()
      .filter(e -> "Bob Ionescu".equals(e.getFullName()))
      .findFirst().orElseThrow().getId();

    String body = "{"
      + "\"fullName\":\"Bob Ionescu\","
      + "\"title\":\"QA Engineer II\","
      + "\"department\":\"Engineering\","
      + "\"personalEmail\":\"bob.personal@example.com\","
      + "\"phone\":\"+40 700 000 002\","
      + "\"address\":\"Cluj\","
      + "\"emergencyContact\":\"Wife: +40 700 222 222\","
      + "\"managerEmployeeId\":\"\""
      + "}";

    mvc.perform(put("/api/employees/" + bobEmployeeId)
        .header("Authorization", ApiTestSupport.bearer(token))
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.title").value("QA Engineer II"));
  }

  @Test
  void coworker_cannotUpdateOthers() throws Exception {
    String token = ApiTestSupport.loginAndGetToken(mvc, "bob", "pass");
    String aliceEmployeeId = employeeRepo.findAll().stream()
      .filter(e -> "Alice Johnson".equals(e.getFullName()))
      .findFirst().orElseThrow().getId();

    String body = "{"
      + "\"fullName\":\"Alice Johnson\","
      + "\"title\":\"Hacked\","
      + "\"department\":\"Engineering\","
      + "\"personalEmail\":\"alice.personal@example.com\","
      + "\"phone\":\"+40 700 000 001\","
      + "\"address\":\"Bucharest\","
      + "\"emergencyContact\":\"Mom: +40 700 111 111\","
      + "\"managerEmployeeId\":\"\""
      + "}";

    mvc.perform(put("/api/employees/" + aliceEmployeeId)
        .header("Authorization", ApiTestSupport.bearer(token))
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
      .andExpect(status().isForbidden());
  }
}
