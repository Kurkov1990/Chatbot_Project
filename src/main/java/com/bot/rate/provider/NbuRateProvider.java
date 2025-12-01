package com.bot.rate.provider;

import com.bot.model.CurrencyCode;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

public class NbuRateProvider {
    private static final String URL = "https://bank.gov.ua/NBUStatService/v1/statdirectory/exchange?json";
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();

    private static class NbuDto {
        String cc;
        BigDecimal rate;
    }

    public Map<CurrencyCode, BigDecimal> fetch() {
        try {
            var req = HttpRequest.newBuilder(URI.create(URL)).header("User-Agent", "CurrencyRatesBot/1.0").timeout(Duration.ofSeconds(20)).GET().build();
            var res = http.send(req, HttpResponse.BodyHandlers.ofString());
            NbuDto[] arr = gson.fromJson(res.body(), NbuDto[].class);
            Map<CurrencyCode, BigDecimal> out = new EnumMap<>(CurrencyCode.class);
            for (var d : arr) {
                if ("USD".equalsIgnoreCase(d.cc)) out.put(CurrencyCode.USD, d.rate);
                else if ("EUR".equalsIgnoreCase(d.cc)) out.put(CurrencyCode.EUR, d.rate);
            }
            return out;
        } catch (Exception e) {
            throw new RuntimeException("NBU fetch failed", e);
        }
    }
}
