package com.example.pathology.repository;

import com.example.pathology.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
  Optional<TestResult> findByOrderId(long id);

  List<TestResult> findAllByOrderByCompletedAtDescIdDesc();
}
