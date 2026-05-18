package com.currencyapp.controller;

import com.currencyapp.model.Currency;
import com.currencyapp.model.ExchangeRateResult;
import com.currencyapp.model.FavoritePair;
import com.currencyapp.service.ExchangeRateService;
import com.currencyapp.service.FavoritesService;
import com.currencyapp.util.CurrencyData;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainController implements Initializable {

    // Converter Tab
    @FXML private TextField amountField;
    @FXML private ComboBox<Currency> fromCurrencyBox;
    @FXML private ComboBox<Currency> toCurrencyBox;
    @FXML private Button convertButton;
    @FXML private Label resultLabel;
    @FXML private Label rateLabel;
    @FXML private Label statusLabel;
    @FXML private Button favoriteButton;
    @FXML private TabPane tabPane;

    // Chart Tab
    @FXML private ComboBox<String> chartFromBox;
    @FXML private ComboBox<String> chartToBox;
    @FXML private LineChart<String, Number> historyChart;
    @FXML private CategoryAxis chartXAxis;
    @FXML private NumberAxis chartYAxis;
    @FXML private Label chartStatusLabel;

    // Favorites Tab
    @FXML private ListView<FavoritePair> favoritesListView;

    private ExchangeRateService exchangeRateService;
    private FavoritesService favoritesService;
    private ExchangeRateResult currentRates;

    private static final DecimalFormat AMOUNT_FMT;
    private static final DecimalFormat RATE_FMT;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM");

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        AMOUNT_FMT = new DecimalFormat("#,##0.00", symbols);
        RATE_FMT = new DecimalFormat("0.######", symbols);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        exchangeRateService = new ExchangeRateService();
        favoritesService = new FavoritesService();

        setupCurrencyBoxes();
        setupAmountField();
        setupChartBoxes();
        loadFavorites();
        fetchRatesAsync();
    }

    // ─── Setup ───────────────────────────────────────────────────────────────

    private void setupCurrencyBoxes() {
        ObservableList<Currency> currencies = FXCollections.observableArrayList(CurrencyData.CURRENCIES);
        fromCurrencyBox.setItems(currencies);
        toCurrencyBox.setItems(currencies);

        // Defaults: PLN → EUR
        fromCurrencyBox.setValue(CurrencyData.findByCode("USD"));
        toCurrencyBox.setValue(CurrencyData.findByCode("PLN"));

        // Auto-convert on selection change
        fromCurrencyBox.setOnAction(e -> autoConvert());
        toCurrencyBox.setOnAction(e -> autoConvert());
    }

    private void setupAmountField() {
        // Validate: only digits and one decimal separator
        amountField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*\\.?\\d*")) {
                amountField.setText(oldVal);
            } else {
                autoConvert();
            }
        });
        amountField.setText("100");
    }

    private void setupChartBoxes() {
        ObservableList<String> codes = FXCollections.observableArrayList(
            CurrencyData.CURRENCIES.stream().map(Currency::getCode).toList()
        );
        chartFromBox.setItems(codes);
        chartToBox.setItems(codes);
        chartFromBox.setValue("USD");
        chartToBox.setValue("PLN");
    }

    // ─── Fetch Rates ──────────────────────────────────────────────────────────

    private void fetchRatesAsync() {
        setStatus("Pobieranie kursów...", false);
        Thread thread = new Thread(() -> {
            ExchangeRateResult result = exchangeRateService.fetchRates("EUR");
            Platform.runLater(() -> {
                currentRates = result;
                if (result == null) {
                    setStatus("❌ Brak danych – sprawdź internet", true);
                } else if (result.isFromCache()) {
                    setStatus("📦 Tryb offline – kurs z: " + result.getDate(), true);
                } else {
                    setStatus("✅ Kurs z dnia: " + result.getDate(), false);
                }
                autoConvert();
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    // ─── Conversion ───────────────────────────────────────────────────────────

    @FXML
    private void onConvert() {
        performConversion();
    }

    private void autoConvert() {
        if (currentRates != null && !amountField.getText().isEmpty()) {
            performConversion();
        }
    }

    private void performConversion() {
        if (currentRates == null) {
            resultLabel.setText("Brak kursów. Odśwież połączenie.");
            return;
        }

        String amountText = amountField.getText().trim();
        if (amountText.isEmpty() || amountText.equals(".")) return;

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            resultLabel.setText("Nieprawidłowa kwota");
            return;
        }

        Currency from = fromCurrencyBox.getValue();
        Currency to = toCurrencyBox.getValue();
        if (from == null || to == null) return;

        double result = currentRates.convert(amount, from.getCode(), to.getCode());
        double rate = currentRates.convert(1.0, from.getCode(), to.getCode());

        resultLabel.setText(AMOUNT_FMT.format(amount) + " " + from.getCode() +
                " = " + AMOUNT_FMT.format(result) + " " + to.getCode());
        rateLabel.setText("1 " + from.getCode() + " = " + RATE_FMT.format(rate) + " " + to.getCode());

        updateFavoriteButton();
    }

    // ─── Swap ─────────────────────────────────────────────────────────────────

    @FXML
    private void onSwap() {
        Currency from = fromCurrencyBox.getValue();
        Currency to = toCurrencyBox.getValue();
        fromCurrencyBox.setValue(to);
        toCurrencyBox.setValue(from);
        performConversion();
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    @FXML
    private void onRefresh() {
        fetchRatesAsync();
    }

    // ─── Favorites ────────────────────────────────────────────────────────────

    @FXML
    private void onToggleFavorite() {
        Currency from = fromCurrencyBox.getValue();
        Currency to = toCurrencyBox.getValue();
        if (from == null || to == null) return;

        FavoritePair pair = new FavoritePair(from.getCode(), to.getCode());
        if (favoritesService.isFavorite(from.getCode(), to.getCode())) {
            favoritesService.removeFavorite(pair);
        } else {
            favoritesService.addFavorite(pair);
        }
        updateFavoriteButton();
        loadFavorites();
    }

    @FXML
    private void onFavoriteSelected(MouseEvent event) {
        if (event.getClickCount() == 2) {
            FavoritePair selected = favoritesListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fromCurrencyBox.setValue(CurrencyData.findByCode(selected.getFrom()));
                toCurrencyBox.setValue(CurrencyData.findByCode(selected.getTo()));
                tabPane.getSelectionModel().select(0);
                performConversion();
            }
        }
    }

    @FXML
    private void onRemoveFavorite() {
        FavoritePair selected = favoritesListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            favoritesService.removeFavorite(selected);
            loadFavorites();
        }
    }

    private void loadFavorites() {
        List<FavoritePair> pairs = favoritesService.getFavorites();
        favoritesListView.setItems(FXCollections.observableArrayList(pairs));
    }

    private void updateFavoriteButton() {
        Currency from = fromCurrencyBox.getValue();
        Currency to = toCurrencyBox.getValue();
        if (from == null || to == null) return;

        boolean isFav = favoritesService.isFavorite(from.getCode(), to.getCode());
        favoriteButton.setText(isFav ? "★  Usuń z ulubionych" : "☆  Dodaj do ulubionych");
    }

    // ─── Chart ────────────────────────────────────────────────────────────────

    @FXML
    private void onLoadChart() {
        String from = chartFromBox.getValue();
        String to = chartToBox.getValue();
        if (from == null || to == null) return;

        chartStatusLabel.setText("Wczytywanie danych...");
        historyChart.getData().clear();

        Thread thread = new Thread(() -> {
            Map<LocalDate, Double> history = exchangeRateService.fetchHistoricalRates(from, to, 30);

            Platform.runLater(() -> {
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName(from + " → " + to);

                history.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        String label = entry.getKey().format(DATE_FMT);
                        double val = Math.round(entry.getValue() * 10000.0) / 10000.0;
                        series.getData().add(new XYChart.Data<>(label, val));
                    });

                historyChart.getData().add(series);

                if (currentRates != null && currentRates.isFromCache()) {
                    chartStatusLabel.setText("⚠ Dane szacunkowe – brak połączenia z API historycznym.");
                } else {
                    chartStatusLabel.setText("Ostatnie 30 dni | " + from + " → " + to);
                }
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void setStatus(String text, boolean warn) {
        statusLabel.setText(text);
        statusLabel.setStyle(warn ? "-fx-text-fill: #f0883e;" : "-fx-text-fill: #8b949e;");
    }
}
