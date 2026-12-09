package com.example.pathology.repository;

import com.example.pathology.entity.*;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {
  List<TestOrder> findByOrderDateOrderByCreatedAtDescIdDesc(LocalDate date);

  List<TestOrder> findByStatusOrderByCreatedAtDescIdDesc(OrderStatus status);

  List<TestOrder> findAllByOrderByCreatedAtDescIdDesc();

  long countByOrderDate(LocalDate date);

  long countByStatus(OrderStatus status);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from TestOrder o where o.id = :id")
  Optional<TestOrder> lockById(@Param("id") long id);
}
