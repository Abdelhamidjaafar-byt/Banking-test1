package com.bank.service;

import java.util.ArrayList;
import java.util.List;

public class MockConsole implements Console {
    private final List<String> output = new ArrayList<>();

    @Override
    public void printLine(String text) {
        output.add(text);
    }

    public List<String> getOutput() {
        return output;
    }
}
