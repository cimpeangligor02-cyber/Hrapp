package com.example.hr.feedback;

import com.example.hr.config.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees/{employeeId}/feedback")
public class FeedbackController {
  private final FeedbackService service;

  @PostMapping
  public FeedbackDto create(@PathVariable String employeeId,
                            @Valid @RequestBody FeedbackRequest req,
                            @AuthenticationPrincipal UserPrincipal me) {
    return service.leave(employeeId, req, me);
  }

  @GetMapping
  public List<FeedbackDto> list(@PathVariable String employeeId,
                               @AuthenticationPrincipal UserPrincipal me) {
    return service.list(employeeId, me);
  }
}
