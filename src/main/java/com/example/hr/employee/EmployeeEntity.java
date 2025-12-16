package com.example.hr.employee;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeEntity {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Column(nullable = false) private String fullName;
  @Column(nullable = false) private String title;
  @Column(nullable = false) private String department;

  private String personalEmail;
  private String phone;
  private String address;
  private String emergencyContact;

  private String managerEmployeeId;
}
