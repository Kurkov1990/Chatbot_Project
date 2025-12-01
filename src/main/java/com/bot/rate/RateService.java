package com.bot.rate;

import com.bot.model.Bank;
import com.bot.model.CurrencyCode;

import java.math.BigDecimal;
import java.util.Map;

public interface RateService {
    Map<CurrencyCode, BigDecimal> getRates(Bank bank);
}
