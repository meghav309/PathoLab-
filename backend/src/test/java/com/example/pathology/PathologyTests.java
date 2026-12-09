package com.example.pathology;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.pathology.dto.Models.*;
import com.example.pathology.entity.*;
import com.example.pathology.exception.ResourceNotFoundException;
import com.example.pathology.repository.*;
import com.example.pathology.service.OrderService;
import com.example.pathology.util.*;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class PathologyTests {
  @Test
  void generatorFormatsDatabaseSequenceForOrderDate() {
    var date = LocalDate.of(2026, 1, 9);
    var jdbc = mock(JdbcTemplate.class);
    when(jdbc.queryForObject(anyString(), eq(Integer.class), eq(date))).thenReturn(12);
    assertEquals("ORD-20260109-0012", new OrderNumberGenerator(jdbc).next(date));
  }

  @Test
  void rangeIncludesBoundariesAndFlagsOutsideValues() {
    assertEquals(ResultFlag.NORMAL, ResultFlagEvaluator.evaluate("-2 - 5 mg/dL", "-2"));
    assertEquals(ResultFlag.NORMAL, ResultFlagEvaluator.evaluate("-2 - 5 mg/dL", "5"));
    assertEquals(ResultFlag.ABNORMAL, ResultFlagEvaluator.evaluate("-2 - 5 mg/dL", "5.01"));
  }

  @Test
  void uninterpretableValuesRemainUnknown() {
    assertEquals(ResultFlag.UNKNOWN, ResultFlagEvaluator.evaluate("panel", "5"));
    assertEquals(ResultFlag.UNKNOWN, ResultFlagEvaluator.evaluate("5 - 2", "3"));
    assertEquals(ResultFlag.UNKNOWN, ResultFlagEvaluator.evaluate("2 - 5", "trace"));
  }

  @Test
  void missingTestPreventsOrderAndNumberAllocation() {
    var orders = mock(TestOrderRepository.class);
    var tests = mock(LabTestRepository.class);
    var numbers = mock(OrderNumberGenerator.class);
    when(tests.findById(3L)).thenReturn(Optional.empty());
    assertThrows(
        ResourceNotFoundException.class,
        () ->
            new OrderService(orders, tests, numbers)
                .create(new OrderInput("Demo Patient", "9000000000", 3L, null)));
    verifyNoInteractions(orders, numbers);
  }
}
