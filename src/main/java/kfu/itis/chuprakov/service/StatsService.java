package kfu.itis.chuprakov.service;

import kfu.itis.chuprakov.binchecker.BinData;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class StatsService {
    private static StatsService instance;
    private Map<String, Integer> bankStats = new ConcurrentHashMap<>();
    private Map<String, Integer> countryStats = new ConcurrentHashMap<>();
    private Map<String, Integer> cardTypeStats = new ConcurrentHashMap<>();
    private int totalChecks = 0;

    private StatsService() {}

    public static synchronized StatsService getInstance() {
        if (instance == null) {
            instance = new StatsService();
        }
        return instance;
    }

    public synchronized void recordCheck(BinData binData) {
        totalChecks++;

        bankStats.merge(binData.getBankName(), 1, Integer::sum);
        countryStats.merge(binData.getCountry(), 1, Integer::sum);
        cardTypeStats.merge(binData.getCardType(), 1, Integer::sum);
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("topBanks", getTopEntries(bankStats, 10));
        stats.put("topCountries", getTopEntries(countryStats, 5));
        stats.put("cardTypes", new HashMap<>(cardTypeStats));
        stats.put("totalChecks", totalChecks);

        Map<String, Double> cardTypeRatios = new HashMap<>();
        for (Map.Entry<String, Integer> entry : cardTypeStats.entrySet()) {
            if (totalChecks > 0) {
                double ratio = (entry.getValue() * 100.0) / totalChecks;
                cardTypeRatios.put(entry.getKey(), Math.round(ratio * 100.0) / 100.0);
            }
        }
        stats.put("cardTypeRatios", cardTypeRatios);

        return stats;
    }

    private List<Map<String, Object>> getTopEntries(Map<String, Integer> map, int limit) {
        return map.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", entry.getKey());
                    item.put("count", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }
}