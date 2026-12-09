package com.example.pathology.controller;

import com.example.pathology.dto.Models.*;
import com.example.pathology.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
  private final DashboardService dashboard;

  @GetMapping("/summary")
  public Summary summary() {
    return dashboard.summary();
  }
}
