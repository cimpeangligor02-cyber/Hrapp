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
class TestFeedbackAndAbsence {

  @Autowired MockMvc mvc;
  @Autowired EmployeeRepository employeeRepo;

  @Test
  void coworker_canLeaveFeedback_butCannotViewList() throws Exception {
    String bobToken = ApiTestSupport.loginAndGetToken(mvc, "bob", "pass");
    String aliceEmployeeId = employeeRepo.findAll().stream()
      .filter(e -> "Alice Johnson".equals(e.getFullName()))
      .findFirst().orElseThrow().getId();

    mvc.perform(post("/api/employees/" + aliceEmployeeId + "/feedback")
        .header("Authorization", ApiTestSupport.bearer(bobToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"text\":\"Good collaboration, but could improve code reviews.\",\"polishWithAi\":false}"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.rawText").isNotEmpty());

    mvc.perform(get("/api/employees/" + aliceEmployeeId + "/feedback")
        .header("Authorization", ApiTestSupport.bearer(bobToken)))
      .andExpect(status().isForbidden());
  }

  @Test
  void owner_canViewFeedbackList() throws Exception {
    String bobToken = ApiTestSupport.loginAndGetToken(mvc, "bob", "pass");
    String aliceToken = ApiTestSupport.loginAndGetToken(mvc, "alice", "pass");
    String aliceEmployeeId = employeeRepo.findAll().stream()
      .filter(e -> "Alice Johnson".equals(e.getFullName()))
      .findFirst().orElseThrow().getId();

    mvc.perform(post("/api/employees/" + aliceEmployeeId + "/feedback")
        .header("Authorization", ApiTestSupport.bearer(bobToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"text\":\"Solid delivery and communication.\",\"polishWithAi\":false}"))
      .andExpect(status().isOk());

    mvc.perform(get("/api/employees/" + aliceEmployeeId + "/feedback")
        .header("Authorization", ApiTestSupport.bearer(aliceToken)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$").isArray());
  }

  @Test
  void employee_canRequestAbsence_andSeeMine() throws Exception {
    String aliceToken = ApiTestSupport.loginAndGetToken(mvc, "alice", "pass");

    mvc.perform(post("/api/absences")
        .header("Authorization", ApiTestSupport.bearer(aliceToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"fromDate\":\"2025-01-10\",\"toDate\":\"2025-01-12\",\"reason\":\"Vacation\"}"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.status").value("REQUESTED"));

    mvc.perform(get("/api/absences/mine")
        .header("Authorization", ApiTestSupport.bearer(aliceToken)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$").isArray());
  }
}
