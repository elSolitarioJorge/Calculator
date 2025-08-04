package com.example.calculator;

import java.util.LinkedList;

public class HistoryManager {
    private static final int MAX_HISTORY = 3;
    private final LinkedList<String> historyRecords = new LinkedList<>();

    public void addRecord(String historyEntry) {
        historyRecords.addLast(historyEntry);
        if (historyRecords.size() > MAX_HISTORY) {
            historyRecords.removeFirst();
        }
    }

    public LinkedList<String> getHistoryRecords() {
        return historyRecords;
    }

    public void clearHistory() {
        historyRecords.clear();
    }
}
