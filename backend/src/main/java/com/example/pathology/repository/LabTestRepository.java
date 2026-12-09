package com.example.pathology.repository;

import com.example.pathology.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface LabTestRepository extends JpaRepository<LabTest, Long> {
  List<LabTest> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
