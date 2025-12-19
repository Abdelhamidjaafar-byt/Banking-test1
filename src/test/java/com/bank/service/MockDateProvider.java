package com.bank.service;

import java.util.LinkedList;
import java.util.Queue;

public class MockDateProvider implements DateProvider {
    private final Queue<String> dates = new LinkedList<>();

    public void addDate(String date) {
        dates.add(date);
    }

    @Override
    public String today() {
        if (dates.isEmpty()) {
            throw new IllegalStateException("No more dates in MockDateProvider");
        }
        return dates.poll();
    }
}
