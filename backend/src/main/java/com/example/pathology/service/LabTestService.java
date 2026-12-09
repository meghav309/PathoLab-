package com.example.pathology.service;

import com.example.pathology.dto.Models.*;
import com.example.pathology.entity.*;
import com.example.pathology.exception.*;
import com.example.pathology.repository.*;
import com.example.pathology.util.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LabTestService {
  private final LabTestRepository tests;

  public List<TestView> list(String name) {
    return tests.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim()).stream()
        .map(TestView::of)
        .toList();
  }

  @Transactional
  public TestView create(TestInput input) {
    LabTest test = new LabTest();
    test.setName(input.name().trim());
    test.setCode(input.code().trim().toUpperCase(Locale.ROOT));
    test.setSampleType(input.sampleType().trim());
    test.setNormalRange(input.normalRange().trim());
    test.setPrice(input.price());
    test.setCreatedAt(LocalDateTime.now());
    return TestView.of(tests.saveAndFlush(test));
  }
}
