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
public class OrderService {
  private final TestOrderRepository orders;
  private final LabTestRepository tests;
  private final OrderNumberGenerator numbers;

  @Transactional
  public OrderView create(OrderInput input) {
    LabTest test =
        tests
            .findById(input.testId())
            .orElseThrow(() -> new ResourceNotFoundException("Test not found."));
    LocalDate date = input.orderDate() == null ? LocalDate.now() : input.orderDate();
    TestOrder order = new TestOrder();
    order.setOrderNo(numbers.next(date));
    order.setOrderDate(date);
    order.setPatientName(input.patientName().trim());
    order.setPhone(input.phone());
    order.setTest(test);
    order.setStatus(OrderStatus.PENDING);
    order.setCreatedAt(LocalDateTime.now());
    return OrderView.of(orders.save(order));
  }

  public OrderView get(long id) {
    return orders
        .findById(id)
        .map(OrderView::of)
        .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
  }

  public List<OrderView> today() {
    return orders.findByOrderDateOrderByCreatedAtDescIdDesc(LocalDate.now()).stream()
        .map(OrderView::of)
        .toList();
  }

  public List<OrderView> list(OrderStatus status) {
    var rows =
        status == null
            ? orders.findAllByOrderByCreatedAtDescIdDesc()
            : orders.findByStatusOrderByCreatedAtDescIdDesc(status);
    return rows.stream().map(OrderView::of).toList();
  }
}
