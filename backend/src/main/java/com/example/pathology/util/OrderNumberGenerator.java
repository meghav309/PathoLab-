package com.example.pathology.util;

import com.example.pathology.exception.ConflictException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.*;

@Component
@RequiredArgsConstructor
public class OrderNumberGenerator {
  private final JdbcTemplate jdbc;

  /**
   * InnoDB holds the daily counter's exclusive lock until the enclosing order transaction commits.
   */
  @Transactional(propagation = Propagation.MANDATORY)
  public String next(LocalDate date) {
    jdbc.update(
        "INSERT INTO daily_sequence(sequence_date,last_number) VALUES (?,1) ON DUPLICATE KEY UPDATE"
            + " last_number=last_number+1",
        date);
    int number =
        jdbc.queryForObject(
            "SELECT last_number FROM daily_sequence WHERE sequence_date=?", Integer.class, date);
    if (number > 9999) throw new ConflictException("Daily order capacity reached.");
    return String.format(
        Locale.ROOT, "ORD-%s-%04d", date.format(DateTimeFormatter.BASIC_ISO_DATE), number);
  }
}
