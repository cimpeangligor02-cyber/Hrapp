package com.example.hr.absence;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "absence_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AbsenceEntity {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Column(nullable = false)
  private String employeeId;

  @Column(nullable = false)
  private LocalDate fromDate;

  @Column(nullable = false)
  private LocalDate toDate;

  @Column(nullable = false)
  private String reason;

  @Column(nullable = false)
  private String status;

  @Column(nullable = false)
  private Instant createdAt;
}
