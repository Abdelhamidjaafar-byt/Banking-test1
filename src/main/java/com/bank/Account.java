package com.bank;

import com.bank.service.Console;
import com.bank.service.DateProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Account implements AccountService {
    private final DateProvider dateProvider;
    private final Console console;
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(DateProvider dateProvider, Console console) {
        this.dateProvider = dateProvider;
        this.console = console;
    }

    @Override
    public void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        transactions.add(new Transaction(amount, dateProvider.today()));
    }

    @Override
    public void withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        // Withdrawal is recorded as a negative amount for balance calculation simplicity, 
        // or we can store it as positive and handle it in calculation.
        // Prompt says "Amount || Balance", and shows:
        // -500       ||  2500
        // So storing as negative makes sense for the print output.
        transactions.add(new Transaction(-amount, dateProvider.today()));
    }

    @Override
    public void printStatement() {
        console.printLine("Date || Amount || Balance");
        
        // We need to calculate balances in chronological order first
        // But print in reverse chronological order.
        // Let's create lines with computed balance.
        
        int runningBalance = 0;
        List<String> lines = new ArrayList<>();
        
        for (Transaction t : transactions) {
            runningBalance += t.getAmount();
            lines.add(t.getDate() + " || " + t.getAmount() + " || " + runningBalance);
        }
        
        // Reverse to print newest first
        Collections.reverse(lines);
        
        for (String line : lines) {
            console.printLine(line);
        }
    }
}
