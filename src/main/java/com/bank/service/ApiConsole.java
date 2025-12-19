package com.bank.service;

public class ApiConsole implements Console {
    private final StringBuilder buffer = new StringBuilder();

    @Override
    public void printLine(String text) {
        buffer.append(text).append("\n");
        // Also print to system out for server logs
        System.out.println("[API-Console] " + text);
    }

    public synchronized String readAndClear() {
        String result = buffer.toString();
        buffer.setLength(0); // Clear buffer
        return result;
    }
}
