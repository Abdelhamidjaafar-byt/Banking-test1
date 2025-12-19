package com.bank;

import com.bank.service.MockConsole;
import com.bank.service.MockDateProvider;
import java.util.List;

public class AcceptanceTest {

    public static void main(String[] args) {
        new AcceptanceTest().run();
    }

    public void run() {
        MockDateProvider dateProvider = new MockDateProvider();
        MockConsole console = new MockConsole();
        AccountService account = new Account(dateProvider, console);

        // Given
        dateProvider.addDate("10/01/2012"); // Deposit 1 
        // Note: Prompt said 10-01-2012, but output format is DD/MM/YYYY.
        // Also prompt output showed 12/01/2012 for the first transaction. 
        // We assume 10/01 is correct based on the 'Given' clause, and 12/01 was a typo in the 'Then' clause or vice versa.
        // We will assert on 10/01/2012.
        
        dateProvider.addDate("13/01/2012"); // Deposit 2
        dateProvider.addDate("14/01/2012"); // Withdraw 1

        account.deposit(1000);
        account.deposit(2000);
        account.withdraw(500);

        // When
        account.printStatement();

        // Then
        List<String> output = console.getOutput();
        printTestResult("Header", "Date || Amount || Balance", output.get(0));
        printTestResult("Line 1", "14/01/2012 || -500 || 2500", output.get(1));
        printTestResult("Line 2", "13/01/2012 || 2000 || 3000", output.get(2));
        printTestResult("Line 3", "10/01/2012 || 1000 || 1000", output.get(3));
    }

    private void printTestResult(String label, String expected, String actual) {
        // Normalizing spaces for comparison as per prompt suggestions
        String normExpected = expected.replaceAll("\\s+", " ").trim();
        String normActual = actual.replaceAll("\\s+", " ").trim();
        
        if (normExpected.equals(normActual)) {
            System.out.println("[PASS] " + label);
        } else {
            System.out.println("[FAIL] " + label);
            System.out.println("  Expected: " + expected);
            System.out.println("  Actual:   " + actual);
        }
    }
}
