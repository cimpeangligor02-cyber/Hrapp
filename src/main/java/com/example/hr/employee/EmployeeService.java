package com.example.hr.employee;

import com.example.hr.config.UserPrincipal;
import com.example.hr.users.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
  private final EmployeeRepository repo;

  public List<EmployeeView> listDirectory() {
    return repo.findAll().stream()
      .map(e -> new EmployeeView(e.getId(), e.getFullName(), e.getTitle(), e.getDepartment()))
      .toList();
  }

  public Object getEmployee(String employeeId, UserPrincipal me) {
    var emp = repo.findById(employeeId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

    boolean isOwner = me.getEmployeeId() != null && me.getEmployeeId().equals(employeeId);
    boolean isManager = me.getRole() == Role.MANAGER;

    if (isOwner || isManager) return toDto(emp);
    return new EmployeeView(emp.getId(), emp.getFullName(), emp.getTitle(), emp.getDepartment());
  }

  public EmployeeDto updateEmployee(String employeeId, EmployeeUpdateRequest req, UserPrincipal me) {
    boolean isOwner = me.getEmployeeId() != null && me.getEmployeeId().equals(employeeId);
    boolean isManager = me.getRole() == Role.MANAGER;
    if (!(isOwner || isManager)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");

    var emp = repo.findById(employeeId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

    emp.setFullName(req.fullName());
    emp.setTitle(req.title());
    emp.setDepartment(req.department());
    emp.setPersonalEmail(req.personalEmail());
    emp.setPhone(req.phone());
    emp.setAddress(req.address());
    emp.setEmergencyContact(req.emergencyContact());
    emp.setManagerEmployeeId(req.managerEmployeeId());

    repo.save(emp);
    return toDto(emp);
  }

  private EmployeeDto toDto(EmployeeEntity e) {
    return EmployeeDto.builder()
      .id(e.getId())
      .fullName(e.getFullName())
      .title(e.getTitle())
      .department(e.getDepartment())
      .personalEmail(e.getPersonalEmail())
      .phone(e.getPhone())
      .address(e.getAddress())
      .emergencyContact(e.getEmergencyContact())
      .managerEmployeeId(e.getManagerEmployeeId())
      .build();
  }
}
