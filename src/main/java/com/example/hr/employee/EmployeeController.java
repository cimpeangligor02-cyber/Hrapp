package com.example.hr.employee;

import com.example.hr.config.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

  private final EmployeeService service;

  @GetMapping
  public List<EmployeeView> list() {
    return service.listDirectory();
  }

  @GetMapping("/{employeeId}")
  public Object get(@PathVariable String employeeId, @AuthenticationPrincipal UserPrincipal me) {
    return service.getEmployee(employeeId, me);
  }

  @PutMapping("/{employeeId}")
  public EmployeeDto update(@PathVariable String employeeId,
                            @Valid @RequestBody EmployeeUpdateRequest req,
                            @AuthenticationPrincipal UserPrincipal me) {
    return service.updateEmployee(employeeId, req, me);
  }
}
