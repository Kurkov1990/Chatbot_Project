package com.bot.rate;

import com.bot.model.Bank;
import com.bot.model.CurrencyCode;
import com.bot.rate.provider.MonoRateProvider;
import com.bot.rate.provider.NbuRateProvider;
import com.bot.rate.provider.PrivatRateProvider;

import java.math.BigDecimal;
import java.util.Map;

public class RateServiceImpl implements RateService {
    private final NbuRateProvider nbu;
    private final PrivatRateProvider privat;
    private final MonoRateProvider mono;

    public RateServiceImpl(NbuRateProvider nbu,
                           PrivatRateProvider privat,
                           MonoRateProvider mono) {
        this.nbu = nbu;
        this.privat = privat;
        this.mono = mono;
    }

    @Override
    public Map<CurrencyCode, BigDecimal> getRates(Bank bank) {
        return switch (bank) {
            case NBU -> nbu.fetch();
            case PRIVAT -> privat.fetch();
            case MONO -> mono.fetch();
        };
    }
}
