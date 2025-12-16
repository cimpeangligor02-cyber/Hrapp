package com.example.hr.feedback;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class NoopAiPolishClient implements AiPolishClient {
  @Override public String polish(String input) { return input; }
}
