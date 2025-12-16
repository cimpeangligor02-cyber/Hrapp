package com.example.hr.absence;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AbsenceRequest(
  @NotNull LocalDate fromDate,
  @NotNull LocalDate toDate,
  @NotBlank String reason
) {}
