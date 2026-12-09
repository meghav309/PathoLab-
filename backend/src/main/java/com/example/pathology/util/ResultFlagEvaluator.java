package com.example.pathology.util;

import com.example.pathology.entity.ResultFlag;
import java.math.BigDecimal;
import java.util.regex.*;

public final class ResultFlagEvaluator {
  private ResultFlagEvaluator() {}

  private static final String NUMBER = "[+-]?(?:\\d+(?:\\.\\d+)?|\\.\\d+)";
  private static final Pattern RANGE =
      Pattern.compile("^\\s*(" + NUMBER + ")\\s*-\\s*(" + NUMBER + ")(?:\\s+[^\\d\\s].*)?\\s*$");

  /** Only a single numeric interval can be interpreted. Both endpoints are inclusive. */
  public static ResultFlag evaluate(String range, String value) {
    if (range == null || value == null || !value.trim().matches(NUMBER)) return ResultFlag.UNKNOWN;
    Matcher match = RANGE.matcher(range);
    if (!match.matches()) return ResultFlag.UNKNOWN;
    BigDecimal low = new BigDecimal(match.group(1)), high = new BigDecimal(match.group(2));
    if (low.compareTo(high) > 0) return ResultFlag.UNKNOWN;
    BigDecimal result = new BigDecimal(value.trim());
    return result.compareTo(low) < 0 || result.compareTo(high) > 0
        ? ResultFlag.ABNORMAL
        : ResultFlag.NORMAL;
  }
}
