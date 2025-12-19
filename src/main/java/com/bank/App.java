package com.bank;

import com.bank.service.RealConsole;
import com.bank.service.RealDateProvider;

public class App {
    public static void main(String[] args) {
        System.out.println("Running Banking Demo...");
        
        // 1. Setup dependencies
        RealDateProvider dateProvider = new RealDateProvider();
        RealConsole console = new RealConsole();
        AccountService account = new Account(dateProvider, console);
        
        // 2. Perform some transactions
        System.out.println("Depositing 1000...");
        account.deposit(1000);
        
        System.out.println("Depositing 2000...");
        account.deposit(2000);
        
        System.out.println("Withdrawing 500...");
        account.withdraw(500);
        
        // 3. Print statement
        System.out.println("\n--- Bank Statement ---");
        account.printStatement();
        System.out.println("----------------------");
    }
}
