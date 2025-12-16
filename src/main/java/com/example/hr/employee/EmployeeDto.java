package com.example.hr.employee;

import lombok.Builder;

@Builder
public record EmployeeDto(
  String id,
  String fullName,
  String title,
  String department,
  String personalEmail,
  String phone,
  String address,
  String emergencyContact,
  String managerEmployeeId
) {}
