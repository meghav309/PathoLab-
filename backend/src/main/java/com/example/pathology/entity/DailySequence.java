package com.example.pathology.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class DailySequence {
  @Id private LocalDate sequenceDate;

  @Column(nullable = false)
  private int lastNumber;
}
