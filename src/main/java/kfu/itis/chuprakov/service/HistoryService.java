package kfu.itis.chuprakov.service;

import kfu.itis.chuprakov.binchecker.BinData;

import java.util.*;

public class HistoryService {
    private static HistoryService instance;
    private LinkedList<BinData> history = new LinkedList<>();
    private static final int MAX_HISTORY = 10;

    private HistoryService() {}

    public static synchronized HistoryService getInstance() {
        if (instance == null) {
            instance = new HistoryService();
        }
        return instance;
    }

    public synchronized void addToHistory(BinData binData) {
        history.addFirst(binData);
        if (history.size() > MAX_HISTORY) {
            history.removeLast();
        }
    }

    public synchronized List<Map<String, Object>> getHistory() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (BinData data : history) {
            result.add(data.toMap());
        }
        return result;
    }

    public synchronized List<BinData> getHistoryData() {
        return new ArrayList<>(history);
    }
}