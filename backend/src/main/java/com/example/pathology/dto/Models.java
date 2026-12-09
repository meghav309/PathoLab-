package com.example.pathology.dto;

import com.example.pathology.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public final class Models {
  private Models() {}

  public record TestInput(
      @NotBlank @Size(max = 255) String name,
      @NotBlank @Size(max = 255) String code,
      @NotBlank @Size(max = 255) String sampleType,
      @NotBlank @Size(max = 255) String normalRange,
      @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal price) {}

  public record OrderInput(
      @NotBlank
          @Pattern(
              regexp = "(?s).*\\S.*\\S.*",
              message = "must contain at least two non-space characters")
          @Size(max = 255)
          String patientName,
      @NotBlank @Pattern(regexp = "[0-9]{10}", message = "must be exactly 10 digits") String phone,
      @NotNull @Positive Long testId,
      LocalDate orderDate) {}

  public record ResultInput(
      @NotBlank @Size(max = 255) String resultValue, @Size(max = 2000) String technicianNotes) {}

  public record TestView(
      Long id,
      String name,
      String code,
      String sampleType,
      String normalRange,
      BigDecimal price,
      LocalDateTime createdAt) {
    public static TestView of(LabTest t) {
      return new TestView(
          t.getId(),
          t.getName(),
          t.getCode(),
          t.getSampleType(),
          t.getNormalRange(),
          t.getPrice(),
          t.getCreatedAt());
    }
  }

  public record OrderView(
      Long id,
      String orderNo,
      String patientName,
      String phone,
      TestView test,
      LocalDate orderDate,
      OrderStatus status,
      LocalDateTime createdAt) {
    public static OrderView of(TestOrder o) {
      return new OrderView(
          o.getId(),
          o.getOrderNo(),
          o.getPatientName(),
          o.getPhone(),
          TestView.of(o.getTest()),
          o.getOrderDate(),
          o.getStatus(),
          o.getCreatedAt());
    }
  }

  public record ResultView(
      Long id,
      OrderView order,
      String resultValue,
      String technicianNotes,
      ResultFlag flag,
      LocalDateTime completedAt) {
    public static ResultView of(TestResult r) {
      return new ResultView(
          r.getId(),
          OrderView.of(r.getOrder()),
          r.getResultValue(),
          r.getTechnicianNotes(),
          r.getFlag(),
          r.getCompletedAt());
    }
  }

  public record Summary(long today, long pending, long completed, long totalTests) {}
}
