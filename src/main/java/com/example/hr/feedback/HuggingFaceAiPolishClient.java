package com.example.hr.feedback;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class HuggingFaceAiPolishClient implements AiPolishClient {

  private final RestClient rest = RestClient.create();

  @Value("${app.ai.huggingface.token:}")
  private String token;

  @Value("${app.ai.huggingface.model:google/flan-t5-small}")
  private String model;

  @Override
  @SuppressWarnings({"rawtypes","unchecked"})
  public String polish(String input) {
    if (token == null || token.isBlank()) return input;

    String prompt =
      "Rewrite this employee feedback to be constructive, professional, and concise.\n" +
      "Keep meaning. No extra facts.\n" +
      "Text:\n" + input;

    var url = "https://api-inference.huggingface.co/models/" + model;

    List resp = rest.post()
      .uri(url)
      .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
      .body(Map.of("inputs", prompt))
      .retrieve()
      .body(List.class);

    if (resp == null || resp.isEmpty()) return input;

    Object first = resp.get(0);
    if (first instanceof Map m && m.get("generated_text") != null) {
      return String.valueOf(m.get("generated_text")).trim();
    }
    return input;
  }
}
