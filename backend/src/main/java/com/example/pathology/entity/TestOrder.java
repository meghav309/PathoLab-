package com.example.pathology.entity;

import jakarta.persistence.*;
import java.time.*;
import lombok.*;

@Entity
@Getter
@Setter
public class TestOrder {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String orderNo;

  @Column(nullable = false)
  private String patientName;

  @Column(nullable = false)
  private String phone;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private LabTest test;

  @Column(nullable = false)
  private LocalDate orderDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status;

  @Column(nullable = false)
  private LocalDateTime createdAt;
}
