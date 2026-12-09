package com.example.pathology.config;

import com.example.pathology.dto.Models.*;
import com.example.pathology.repository.LabTestRepository;
import com.example.pathology.service.*;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
  private final LabTestRepository catalog;
  private final LabTestService tests;
  private final OrderService orders;
  private final ResultService results;

  @Transactional
  public void run(String... args) {
    if (catalog.count() != 0) return;
    String[][] rows = {
      {"Complete Blood Count", "CBC", "EDTA blood", "WBC 4.0 - 11.0 x10^9/L; platelets 150 - 450 x10^9/L", "350"},
      {"Blood Glucose Fasting", "FBS", "Fluoride plasma", "70 - 99 mg/dL", "100"},
      {"Lipid Profile", "LIPID", "Serum", "Total cholesterol < 200 mg/dL; triglycerides < 150 mg/dL", "650"},
      {"Hemoglobin", "HGB", "EDTA blood", "12 - 16 g/dL", "150"},
      {"Thyroid Stimulating Hormone", "TSH", "Serum", "0.4 - 4.0 mIU/L", "400"},
      {"Creatinine", "CREA", "Serum", "0.6 - 1.3 mg/dL", "180"},
      {"Vitamin D", "VITD", "Serum", "30 - 100 ng/mL", "900"},
      {"Hemoglobin A1c", "HBA1C", "EDTA blood", "4.0 - 5.6 %", "450"}
    };
    var ids = new java.util.ArrayList<Long>();
    for (var row : rows)
      ids.add(
          tests.create(new TestInput(row[0], row[1], row[2], row[3], new BigDecimal(row[4]))).id());
    var first = orders.create(new OrderInput("Mira Shah", "9000000001", ids.get(1), null));
    results.complete(first.id(), new ResultInput("92", "Fasting specimen received."));
    orders.create(new OrderInput("Arun Roy", "9000000002", ids.get(3), null));
    orders.create(new OrderInput("Leena Patel", "9000000003", ids.get(4), null));
  }
}
