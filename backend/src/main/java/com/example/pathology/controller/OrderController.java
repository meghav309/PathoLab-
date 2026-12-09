package com.example.pathology.controller;

import com.example.pathology.dto.Models.*;
import com.example.pathology.entity.OrderStatus;
import com.example.pathology.service.*;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
  private final OrderService orders;

  @GetMapping
  public List<OrderView> list(@RequestParam(required = false) OrderStatus status) {
    return orders.list(status);
  }

  @GetMapping("/today")
  public List<OrderView> today() {
    return orders.today();
  }

  @GetMapping("/{id}")
  public OrderView get(@PathVariable long id) {
    return orders.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public OrderView create(@Valid @RequestBody OrderInput input) {
    return orders.create(input);
  }
}
