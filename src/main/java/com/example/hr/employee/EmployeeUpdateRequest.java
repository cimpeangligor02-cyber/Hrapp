package com.example.hr.employee;

import jakarta.validation.constraints.NotBlank;

public record EmployeeUpdateRequest(
  @NotBlank String fullName,
  @NotBlank String title,
  @NotBlank String department,
  String personalEmail,
  String phone,
  String address,
  String emergencyContact,
  String managerEmployeeId
) {}
