package com.aadarsh.library.service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;
@Component
public class DailyFinePolicy implements FinePolicy {
  public BigDecimal fine(LocalDate due, LocalDate returned) {
    return BigDecimal.valueOf(5 * Math.max(0, ChronoUnit.DAYS.between(due, returned)));
  }
}
