package com.bank;

import com.bank.service.MockConsole;
import com.bank.service.MockDateProvider;

public class AccountTest {

    public static void main(String[] args) {
        new AccountTest().runAll();
    }

    public void runAll() {
        testDeposit();
        testWithdraw();
        testNegativeDeposit();
        testNegativeWithdrawal();
        System.out.println("Unit Tests Completed.");
    }

    void testDeposit() {
        MockDateProvider dateProvider = new MockDateProvider();
        MockConsole console = new MockConsole();
        Account account = new Account(dateProvider, console);
        
        dateProvider.addDate("10/01/2012");
        account.deposit(500);
        
        account.printStatement();
        String line = console.getOutput().get(1); // Index 0 is header
        if (line.contains("500") && line.contains("10/01/2012")) {
            System.out.println("[PASS] testDeposit");
        } else {
            System.out.println("[FAIL] testDeposit: " + line);
        }
    }

    void testWithdraw() {
        MockDateProvider dateProvider = new MockDateProvider();
        MockConsole console = new MockConsole();
        Account account = new Account(dateProvider, console);
        
        dateProvider.addDate("10/01/2012");
        account.withdraw(100);
        
        account.printStatement();
        String line = console.getOutput().get(1);
        // Withdraw adds negative amount
        if (line.contains("-100") && line.contains("-100")) { // Amount and Balance
            System.out.println("[PASS] testWithdraw");
        } else {
            System.out.println("[FAIL] testWithdraw: " + line);
        }
    }

    void testNegativeDeposit() {
        Account account = new Account(new MockDateProvider(), new MockConsole());
        try {
            account.deposit(-100);
            System.out.println("[FAIL] testNegativeDeposit (No exception thrown)");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] testNegativeDeposit");
        }
    }

    void testNegativeWithdrawal() {
        Account account = new Account(new MockDateProvider(), new MockConsole());
        try {
            account.withdraw(-100);
            System.out.println("[FAIL] testNegativeWithdrawal (No exception thrown)");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] testNegativeWithdrawal");
        }
    }
}
