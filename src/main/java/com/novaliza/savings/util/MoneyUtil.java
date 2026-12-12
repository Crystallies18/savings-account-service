package com.novaliza.savings.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtil {

    private static final RoundingMode MODE = RoundingMode.HALF_EVEN;

    private MoneyUtil() {
    }

    public static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, MODE);
    }

    public static BigDecimal shareOf(long part, long total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(2, MODE);
        }
        return BigDecimal.valueOf(part)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, MODE);
    }
}