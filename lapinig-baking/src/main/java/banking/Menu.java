package banking;

import java.math.BigDecimal;
import java.util.Scanner;

import banking.model.Account;
import banking.dao.AccountDao;
import banking.dao.AccountDaoImpl;

public class Menu {

    private Scanner scanner;
    private AccountDao accountDao;

    public Menu() {
        this.scanner = new Scanner(System.in);
        this.accountDao = new AccountDaoImpl(new banking.config.DatabaseConfig());
    }

    public void displayMenu() {
        System.out.println("");
        System.out.println("Welcome to the Online Banking System!");
        System.out.println("");
        System.out.println("Please select an option:");
        System.out.println("1. Deposit");
        System.out.println("2. Check Balance");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer Money");
        System.out.println("5. Exit");
    }
    public void handleUserInput(int option) { 

        displayMenu();
        System.out.print("Enter your choice: ");
        option = scanner.nextInt();

        switch (option) {
            case 1:
                // Code to create an account
                System.out.println("Depositing");
                System.out.print("Enter account number: ");
                String accountNumber = scanner.next();
                System.out.print("Enter amount to deposit: ");
                BigDecimal amount = scanner.nextBigDecimal();
                Account account = new Account();
                account.setAccountNumber(accountNumber);
                account.setBalance(amount);
                accountDao.deposit(account);
                break;
            case 2:
                // Code to deposit money
                System.out.println("Check Balance");
                // accountDao.checkBalance();
                System.out.print("Enter account number: ");
                String inputBalance = scanner.next();
                BigDecimal balance = accountDao.checkBalance(inputBalance);
                System.out.println("Account balance: " + balance);
                break;
            case 3:
                // Code to withdraw money
                System.out.println("Withdrawing");
                System.out.print("Enter account number: ");
                String inputWithdraw = scanner.next();
                System.out.print("Enter amount to withdraw: ");
                BigDecimal amountWithdraw = scanner.nextBigDecimal();
                accountDao.withdraw(inputWithdraw, amountWithdraw);
                break;
            case 4:
                // Code to check balance
                System.out.println("Transfer");
                System.out.println("Enter source account number: ");
                String fromAccountNumber = scanner.next();
                System.out.println("Enter destination account number: ");
                String toAccountNumber = scanner.next();
                System.out.println("Enter amount to transfer: ");
                BigDecimal amountTransfer = scanner.nextBigDecimal();
                accountDao.transferMoney(fromAccountNumber, toAccountNumber, amountTransfer);
                break;
            case 5:
                // Code to exit the application
                System.out.println("Exiting application. Goodbye!");
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

}
