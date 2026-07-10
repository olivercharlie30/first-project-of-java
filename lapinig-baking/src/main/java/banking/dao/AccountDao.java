package banking.dao;
import java.math.BigDecimal;

import banking.model.Account;

public interface AccountDao {

    void deposit(Account account);

    BigDecimal checkBalance(String accountNumber);

    void withdraw(String accountNumber, BigDecimal amount);

    void transferMoney(String fromAccountNumber, String toAccountNumber, BigDecimal amount);

}
