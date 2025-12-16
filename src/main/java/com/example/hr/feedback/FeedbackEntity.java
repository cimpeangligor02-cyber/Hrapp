package com.example.hr.feedback;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "feedback")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeedbackEntity {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Column(nullable = false)
  private String toEmployeeId;

  @Column(nullable = false)
  private String fromUserId;

  @Column(nullable = false, length = 4000)
  private String rawText;

  @Column(length = 4000)
  private String polishedText;

  @Column(nullable = false)
  private Instant createdAt;
}
