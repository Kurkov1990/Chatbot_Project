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

public class MonoRateProvider {
    private static final String URL = "https://api.monobank.ua/bank/currency";
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();

    private static class MonoDto {
        int currencyCodeA;
        int currencyCodeB;
        BigDecimal rateBuy;
        BigDecimal rateSell;
    }

    private static final int USD = 840, EUR = 978, UAH = 980;

    public Map<CurrencyCode, BigDecimal> fetch() {
        try {
            var req = HttpRequest.newBuilder(URI.create(URL)).header("User-Agent", "CurrencyRatesBot/1.0").timeout(Duration.ofSeconds(20)).GET().build();
            var res = http.send(req, HttpResponse.BodyHandlers.ofString());
            MonoDto[] arr = gson.fromJson(res.body(), MonoDto[].class);
            Map<CurrencyCode, BigDecimal> out = new EnumMap<>(CurrencyCode.class);
            for (var d : arr) {
                if (d.currencyCodeA == USD && d.currencyCodeB == UAH && d.rateSell != null)
                    out.put(CurrencyCode.USD, d.rateSell);
                if (d.currencyCodeA == EUR && d.currencyCodeB == UAH && d.rateSell != null)
                    out.put(CurrencyCode.EUR, d.rateSell);
            }
            return out;
        } catch (Exception e) {
            throw new RuntimeException("Mono fetch failed", e);
        }
    }
}
