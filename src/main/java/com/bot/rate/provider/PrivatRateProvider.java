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

public class PrivatRateProvider {
    private static final String URL = "https://api.privatbank.ua/p24api/pubinfo?json&exchange&coursid=5";
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();

    private static class PrivatDto {
        String ccy;
        String base_ccy;
        String buy;
        String sale;
    }

    public Map<CurrencyCode, BigDecimal> fetch() {
        try {
            var req = HttpRequest.newBuilder(URI.create(URL)).header("User-Agent", "CurrencyRatesBot/1.0").timeout(Duration.ofSeconds(20)).GET().build();
            var res = http.send(req, HttpResponse.BodyHandlers.ofString());
            PrivatDto[] arr = gson.fromJson(res.body(), PrivatDto[].class);
            Map<CurrencyCode, BigDecimal> out = new EnumMap<>(CurrencyCode.class);
            for (var d : arr) {
                if (!"UAH".equalsIgnoreCase(d.base_ccy)) continue;
                if ("USD".equalsIgnoreCase(d.ccy)) out.put(CurrencyCode.USD, new BigDecimal(d.sale));
                else if ("EUR".equalsIgnoreCase(d.ccy)) out.put(CurrencyCode.EUR, new BigDecimal(d.sale));
            }
            return out;
        } catch (Exception e) {
            throw new RuntimeException("Privat fetch failed", e);
        }
    }
}
