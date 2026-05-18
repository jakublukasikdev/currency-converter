package com.currencyapp.model;

import java.time.LocalDate;
import java.util.Map;

public class ExchangeRateResult {
    private final String base;
    private final LocalDate date;
    private final Map<String, Double> rates;
    private final boolean fromCache;

    public ExchangeRateResult(String base, LocalDate date, Map<String, Double> rates, boolean fromCache) {
        this.base = base;
        this.date = date;
        this.rates = rates;
        this.fromCache = fromCache;
    }

    public String getBase() { return base; }
    public LocalDate getDate() { return date; }
    public Map<String, Double> getRates() { return rates; }
    public boolean isFromCache() { return fromCache; }

    public double getRate(String currency) {
        return rates.getOrDefault(currency, 1.0);
    }

    public double convert(double amount, String from, String to) {
        // Convert via base currency
        double inBase = amount / getRate(from);
        return inBase * getRate(to);
    }
}
