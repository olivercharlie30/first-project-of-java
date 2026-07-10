package banking.dao;

import banking.model.Account;
import banking.dao.AccountDao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import banking.config.DatabaseConfig;
// Implementation of the AccountDao interface to handle database operations related to accounts
public class AccountDaoImpl implements AccountDao {

 // Database configuration for connecting to the database
    private final DatabaseConfig databaseConfig;

// Constructor to initialize the database configuration
    public AccountDaoImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = new DatabaseConfig();
    }
 // Method to establish a connection to the database
    private Connection connection() throws SQLException{
        return DriverManager.getConnection(databaseConfig.getJDBC_URL(), databaseConfig.getUSERNAME(), databaseConfig.getPASSWORD());
    }


// Implement the deposit method to handle money deposits into an account
    @Override
    public void deposit(Account account) {
        // Implementation for depositing money into an account
        String query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        // Code to execute the query using JDBC or an ORM framework would go here
        try (Connection connection = connection(); PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            
                preparedStatement.setBigDecimal(1, account.getBalance());
                preparedStatement.setString(2, account.getAccountNumber());
              int rowInsesrted = preparedStatement.executeUpdate();
           
                if (rowInsesrted > 0) {
                    System.out.println("Deposit successful!");  
                } else {
                    System.out.println("Deposit failed!");  
                }

        } catch (SQLException error) {
            // TODO: handle exception
            error.printStackTrace();
        }

      }


// Implement the checkBalance method to retrieve the current balance of an account
    @Override
    public BigDecimal checkBalance(String accountNumber) {
        // Implementation for checking the balance of an account
        String query = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection connection = connection(); PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, accountNumber);
            preparedStatement.executeQuery();
            preparedStatement.getResultSet().next();
            return preparedStatement.getResultSet().getBigDecimal("balance");

                
        } catch (SQLException error) {
            error.printStackTrace();
        }
        return null;
    }

// Implement the withdraw method to handle money withdrawals from an account
    @Override
    public void withdraw(String accountNumber, BigDecimal amount) {
        // Implementation for withdrawing money from an account
        String query = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        try (Connection connection = connection(); PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setBigDecimal(1, amount);
            preparedStatement.setString(2, accountNumber);
            int rowUpdated = preparedStatement.executeUpdate();
            if (rowUpdated > 0) {
                System.out.println("Withdrawal successful!");
            } else {
                System.out.println("Withdrawal failed!");
            }

        } catch (SQLException error) {
            error.printStackTrace();
        }
    }


///// Implement the transferMoney method to handle money transfers between accounts
    @Override
    public void transferMoney(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        // Implementation for transferring money between accounts
        String withdrawQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String depositQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        try (Connection connection = connection()) {
            connection.setAutoCommit(false); // Start transaction

            try (PreparedStatement withdrawStatement = connection.prepareStatement(withdrawQuery);
                 PreparedStatement depositStatement = connection.prepareStatement(depositQuery)) {

                // Withdraw from the source account
                withdrawStatement.setBigDecimal(1, amount);
                withdrawStatement.setString(2, fromAccountNumber);
                int rowsWithdrawn = withdrawStatement.executeUpdate();

                if (rowsWithdrawn > 0) {
                    // Deposit into the destination account
                    depositStatement.setBigDecimal(1, amount);
                    depositStatement.setString(2, toAccountNumber);
                    int rowsDeposited = depositStatement.executeUpdate();

                    if (rowsDeposited > 0) {
                        connection.commit(); // Commit transaction
                        System.out.println("Transfer successful!");
                    } else {
                        connection.rollback(); // Rollback transaction
                        System.out.println("Transfer failed during deposit!");
                    }
                } else {
                    connection.rollback(); // Rollback transaction
                    System.out.println("Transfer failed during withdrawal!");
                }
            } catch (SQLException error) {
                connection.rollback(); // Rollback transaction on error
                error.printStackTrace();
            } finally {
                connection.setAutoCommit(true); // Reset auto-commit mode
            }
        } catch (SQLException error) {
            error.printStackTrace();
        }
    }

}