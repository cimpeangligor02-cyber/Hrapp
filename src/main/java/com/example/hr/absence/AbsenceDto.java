package com.example.hr.absence;

import java.time.Instant;
import java.time.LocalDate;

public record AbsenceDto(
  String id,
  String employeeId,
  LocalDate fromDate,
  LocalDate toDate,
  String reason,
  String status,
  Instant createdAt
) {
  public static AbsenceDto from(AbsenceEntity e) {
    return new AbsenceDto(e.getId(), e.getEmployeeId(), e.getFromDate(), e.getToDate(),
      e.getReason(), e.getStatus(), e.getCreatedAt());
  }
}
