package com.example.hr.absence;

import com.example.hr.config.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbsenceService {
  private final AbsenceRepository repo;

  public AbsenceDto request(AbsenceRequest req, UserPrincipal me) {
    if (me.getEmployeeId() == null || me.getEmployeeId().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only employees can request absence");
    }
    if (req.toDate().isBefore(req.fromDate())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "toDate must be after fromDate");
    }

    var saved = repo.save(AbsenceEntity.builder()
      .employeeId(me.getEmployeeId())
      .fromDate(req.fromDate())
      .toDate(req.toDate())
      .reason(req.reason())
      .status("REQUESTED")
      .createdAt(Instant.now())
      .build());

    return AbsenceDto.from(saved);
  }

  public List<AbsenceDto> mine(UserPrincipal me) {
    if (me.getEmployeeId() == null || me.getEmployeeId().isBlank()) return List.of();
    return repo.findByEmployeeIdOrderByCreatedAtDesc(me.getEmployeeId()).stream()
      .map(AbsenceDto::from)
      .toList();
  }
}
