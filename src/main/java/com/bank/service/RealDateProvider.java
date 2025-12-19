package com.bank.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RealDateProvider implements DateProvider {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public String today() {
        return LocalDate.now().format(FORMATTER);
    }
}
