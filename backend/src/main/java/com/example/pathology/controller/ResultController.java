package com.example.pathology.controller;

import com.example.pathology.dto.Models.*;
import com.example.pathology.service.*;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResultController {
  private final ResultService results;
  private final ReportService reports;

  @GetMapping("/results")
  public List<ResultView> list() {
    return results.list();
  }

  @GetMapping("/orders/{id}/result")
  public ResultView get(@PathVariable long id) {
    return results.get(id);
  }

  @PostMapping("/orders/{id}/result")
  @ResponseStatus(HttpStatus.CREATED)
  public ResultView complete(@PathVariable long id, @Valid @RequestBody ResultInput input) {
    return results.complete(id, input);
  }

  @GetMapping(value = "/orders/{id}/report.pdf", produces = "application/pdf")
  public ResponseEntity<byte[]> report(@PathVariable long id) {
    var result = results.get(id);
    return ResponseEntity.ok()
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=" + result.order().orderNo() + ".pdf")
        .body(reports.render(result));
  }
}
