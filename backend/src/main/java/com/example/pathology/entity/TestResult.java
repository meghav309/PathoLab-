package com.example.pathology.entity;

import jakarta.persistence.*;
import java.time.*;
import lombok.*;

@Entity
@Getter
@Setter
public class TestResult {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", unique = true, nullable = false)
  private TestOrder order;

  @Column(nullable = false)
  private String resultValue;

  @Column(length = 2000)
  private String technicianNotes;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ResultFlag flag;

  @Column(nullable = false)
  private LocalDateTime completedAt;
}
