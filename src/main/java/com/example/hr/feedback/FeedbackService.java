package com.example.hr.feedback;

import com.example.hr.config.UserPrincipal;
import com.example.hr.users.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {
  private final FeedbackRepository repo;
  private final AiPolishClient ai;

  public FeedbackDto leave(String toEmployeeId, FeedbackRequest req, UserPrincipal me) {
    if (me.getEmployeeId() != null && me.getEmployeeId().equals(toEmployeeId)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot leave feedback for yourself");
    }

    String polished = req.polishWithAi() ? ai.polish(req.text()) : null;

    var saved = repo.save(FeedbackEntity.builder()
      .toEmployeeId(toEmployeeId)
      .fromUserId(me.getId())
      .rawText(req.text())
      .polishedText(polished)
      .createdAt(Instant.now())
      .build());

    return FeedbackDto.from(saved);
  }

  public List<FeedbackDto> list(String employeeId, UserPrincipal me) {
    boolean isOwner = me.getEmployeeId() != null && me.getEmployeeId().equals(employeeId);
    boolean isManager = me.getRole() == Role.MANAGER;
    if (!isOwner && !isManager) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");

    return repo.findByToEmployeeIdOrderByCreatedAtDesc(employeeId).stream()
      .map(FeedbackDto::from)
      .toList();
  }
}
