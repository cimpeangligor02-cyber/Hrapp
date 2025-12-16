package com.example.hr.absence;

import com.example.hr.config.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/absences")
public class AbsenceController {

  private final AbsenceService service;

  @PostMapping
  public AbsenceDto request(@Valid @RequestBody AbsenceRequest req,
                            @AuthenticationPrincipal UserPrincipal me) {
    return service.request(req, me);
  }

  @GetMapping("/mine")
  public List<AbsenceDto> mine(@AuthenticationPrincipal UserPrincipal me) {
    return service.mine(me);
  }
}
