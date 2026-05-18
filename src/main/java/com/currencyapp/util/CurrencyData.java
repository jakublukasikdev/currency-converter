package com.currencyapp.util;

import com.currencyapp.model.Currency;
import java.util.List;

public class CurrencyData {

    public static final List<Currency> CURRENCIES = List.of(
        new Currency("PLN", "Polski złoty",      "🇵🇱"),
        new Currency("EUR", "Euro",               "🇪🇺"),
        new Currency("USD", "US Dollar",          "🇺🇸"),
        new Currency("GBP", "British Pound",      "🇬🇧"),
        new Currency("CHF", "Swiss Franc",        "🇨🇭"),
        new Currency("JPY", "Japanese Yen",       "🇯🇵"),
        new Currency("CZK", "Czech Koruna",       "🇨🇿"),
        new Currency("NOK", "Norwegian Krone",    "🇳🇴"),
        new Currency("SEK", "Swedish Krona",      "🇸🇪"),
        new Currency("DKK", "Danish Krone",       "🇩🇰"),
        new Currency("HUF", "Hungarian Forint",   "🇭🇺"),
        new Currency("RON", "Romanian Leu",       "🇷🇴"),
        new Currency("CAD", "Canadian Dollar",    "🇨🇦"),
        new Currency("AUD", "Australian Dollar",  "🇦🇺"),
        new Currency("CNY", "Chinese Yuan",       "🇨🇳"),
        new Currency("TRY", "Turkish Lira",       "🇹🇷"),
        new Currency("UAH", "Ukrainian Hryvnia",  "🇺🇦")
    );

    public static Currency findByCode(String code) {
        return CURRENCIES.stream()
            .filter(c -> c.getCode().equals(code))
            .findFirst()
            .orElse(new Currency(code, code, "🌐"));
    }
}
