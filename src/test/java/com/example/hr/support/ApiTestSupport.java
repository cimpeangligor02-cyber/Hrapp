package com.example.hr.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public final class ApiTestSupport {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private ApiTestSupport() {}

  public static String loginAndGetToken(MockMvc mvc, String username, String password) throws Exception {
    var res = mvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
      .andReturn()
      .getResponse()
      .getContentAsString();

    JsonNode node = MAPPER.readTree(res);
    return node.get("token").asText();
  }

  public static String bearer(String token) {
    return "Bearer " + token;
  }
}
