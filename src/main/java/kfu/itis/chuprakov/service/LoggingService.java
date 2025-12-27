package kfu.itis.chuprakov.service;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class LoggingService {
    private static LoggingService instance;
    private static final String LOG_FILE = "bin_checks.log";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private LoggingService() {
        try {
            new File(LOG_FILE).createNewFile();
        } catch (IOException e) {
            System.err.println("Не удалось создать лог файл: " + e.getMessage());
        }
    }

    public static synchronized LoggingService getInstance() {
        if (instance == null) {
            instance = new LoggingService();
        }
        return instance;
    }

    public void logCheck(String bin, boolean success, String bank, String country, String error) {
        String timestamp = dateFormat.format(new Date());
        String status = success ? "SUCCESS" : "FAILED";
        String logMessage = String.format("[%s] BIN: %s, Status: %s, Bank: %s, Country: %s, Error: %s",
                timestamp, bin, status, bank != null ? bank : "N/A",
                country != null ? country : "N/A", error != null ? error : "N/A");

        System.out.println(logMessage);

        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(logMessage);
        } catch (IOException e) {
            System.err.println("Ошибка записи в лог файл: " + e.getMessage());
        }
    }

    public void logStatistics(int totalChecks, Map<String, Object> stats) {
        String timestamp = dateFormat.format(new Date());
        System.out.printf("[%s] === STATISTICS === Total checks: %d%n", timestamp, totalChecks);

        if (stats.containsKey("topBanks")) {
            System.out.println("Top 10 banks:");
            ((java.util.List<Map<String, Object>>) stats.get("topBanks")).forEach(bank ->
                    System.out.printf("  %s: %d checks%n", bank.get("name"), bank.get("count")));
        }

        if (stats.containsKey("topCountries")) {
            System.out.println("Top 5 countries:");
            ((java.util.List<Map<String, Object>>) stats.get("topCountries")).forEach(country ->
                    System.out.printf("  %s: %d checks%n", country.get("name"), country.get("count")));
        }

        if (stats.containsKey("cardTypeRatios")) {
            System.out.println("Card type ratios:");
            ((Map<String, Double>) stats.get("cardTypeRatios")).forEach((type, ratio) ->
                    System.out.printf("  %s: %.2f%%%n", type, ratio));
        }
    }
}