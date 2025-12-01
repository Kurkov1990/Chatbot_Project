package com.bot.rate;

import com.bot.model.CurrencyCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.Map;

public class RateFormatter {
    public static String format(Map<CurrencyCode, BigDecimal> rates, int scale) {
        StringBuilder sb = new StringBuilder();
        for (var e : new EnumMap<>(rates).entrySet()) {
            sb.append(e.getKey()).append(": ");
            if (e.getValue() == null) sb.append("—");
            else sb.append(e.getValue().setScale(scale, RoundingMode.HALF_UP));
            sb.append('\n');
        }
        return sb.toString().trim();
    }
}
