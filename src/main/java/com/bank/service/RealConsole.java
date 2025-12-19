package com.bank.service;

public class RealConsole implements Console {
    @Override
    public void printLine(String text) {
        System.out.println(text);
    }
}
