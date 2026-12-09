package com.example.pathology.controller;

import com.example.pathology.dto.Models.*;
import com.example.pathology.service.*;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tests")
@RequiredArgsConstructor
public class LabTestController {
  private final LabTestService tests;

  @GetMapping
  public List<TestView> list(@RequestParam(defaultValue = "") String name) {
    return tests.list(name);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TestView create(@Valid @RequestBody TestInput input) {
    return tests.create(input);
  }
}
