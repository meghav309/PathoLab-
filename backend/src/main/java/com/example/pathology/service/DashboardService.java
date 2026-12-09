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
public class DashboardService {
  private final TestOrderRepository orders;
  private final LabTestRepository tests;

  public Summary summary() {
    return new Summary(
        orders.countByOrderDate(LocalDate.now()),
        orders.countByStatus(OrderStatus.PENDING),
        orders.countByStatus(OrderStatus.COMPLETED),
        tests.count());
  }
}
