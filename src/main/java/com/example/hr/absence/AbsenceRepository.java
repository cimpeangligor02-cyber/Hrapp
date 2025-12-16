package com.example.hr.absence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AbsenceRepository extends JpaRepository<AbsenceEntity, String> {
  List<AbsenceEntity> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);
}
