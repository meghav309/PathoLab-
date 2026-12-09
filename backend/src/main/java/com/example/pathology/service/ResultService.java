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
public class ResultService {
  private final TestResultRepository results;
  private final TestOrderRepository orders;

  /** Serialize completion attempts on the parent order before checking its lifecycle state. */
  @Transactional
  public ResultView complete(long id, ResultInput input) {
    TestOrder order =
        orders.lockById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found."));
    if (order.getStatus() == OrderStatus.COMPLETED)
      throw new ConflictException("This order already has a result.");
    TestResult result = new TestResult();
    result.setOrder(order);
    result.setResultValue(input.resultValue().trim());
    result.setTechnicianNotes(
        input.technicianNotes() == null ? "" : input.technicianNotes().trim());
    result.setFlag(
        ResultFlagEvaluator.evaluate(order.getTest().getNormalRange(), result.getResultValue()));
    result.setCompletedAt(LocalDateTime.now());
    order.setStatus(OrderStatus.COMPLETED);
    return ResultView.of(results.save(result));
  }

  public ResultView get(long id) {
    return results
        .findByOrderId(id)
        .map(ResultView::of)
        .orElseThrow(() -> new ResourceNotFoundException("No completed result for this order."));
  }

  public List<ResultView> list() {
    return results.findAllByOrderByCompletedAtDescIdDesc().stream().map(ResultView::of).toList();
  }
}
