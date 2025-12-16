package com.example.hr.feedback;

import java.time.Instant;

public record FeedbackDto(
  String id,
  String toEmployeeId,
  String fromUserId,
  String rawText,
  String polishedText,
  Instant createdAt
) {
  public static FeedbackDto from(FeedbackEntity e) {
    return new FeedbackDto(e.getId(), e.getToEmployeeId(), e.getFromUserId(),
      e.getRawText(), e.getPolishedText(), e.getCreatedAt());
  }
}
