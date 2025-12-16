package com.example.hr.users;

import com.example.hr.employee.EmployeeEntity;
import com.example.hr.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

  private final UserRepository userRepo;
  private final EmployeeRepository employeeRepo;
  private final PasswordEncoder encoder;

  @Override
  public void run(String... args) {
    if (userRepo.count() > 0) return;

    var aliceEmp = employeeRepo.save(EmployeeEntity.builder()
      .fullName("Alice Johnson")
      .title("Software Engineer")
      .department("Engineering")
      .personalEmail("alice.personal@example.com")
      .phone("+40 700 000 001")
      .address("Bucharest")
      .emergencyContact("Mom: +40 700 111 111")
      .build());

    var bobEmp = employeeRepo.save(EmployeeEntity.builder()
      .fullName("Bob Ionescu")
      .title("QA Engineer")
      .department("Engineering")
      .personalEmail("bob.personal@example.com")
      .phone("+40 700 000 002")
      .address("Cluj")
      .emergencyContact("Wife: +40 700 222 222")
      .build());

    var managerEmp = employeeRepo.save(EmployeeEntity.builder()
      .fullName("Mona Manager")
      .title("Engineering Manager")
      .department("Engineering")
      .build());

    aliceEmp.setManagerEmployeeId(managerEmp.getId());
    bobEmp.setManagerEmployeeId(managerEmp.getId());
    employeeRepo.save(aliceEmp);
    employeeRepo.save(bobEmp);

    userRepo.save(UserEntity.builder()
      .username("manager")
      .passwordHash(encoder.encode("pass"))
      .role(Role.MANAGER)
      .employeeId(managerEmp.getId())
      .build());

    userRepo.save(UserEntity.builder()
      .username("alice")
      .passwordHash(encoder.encode("pass"))
      .role(Role.EMPLOYEE)
      .employeeId(aliceEmp.getId())
      .build());

    userRepo.save(UserEntity.builder()
      .username("bob")
      .passwordHash(encoder.encode("pass"))
      .role(Role.EMPLOYEE)
      .employeeId(bobEmp.getId())
      .build());
  }
}
