import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    // Create new account
    public boolean createAccount(BankAccount account) {
        String query = "INSERT INTO accounts (account_number, account_holder_name, " +
                "account_type, balance, email, phone, address) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, account.getAccountNumber());
            pstmt.setString(2, account.getAccountHolderName());
            pstmt.setString(3, account.getAccountType());
            pstmt.setDouble(4, account.getBalance());
            pstmt.setString(5, account.getEmail());
            pstmt.setString(6, account.getPhone());
            pstmt.setString(7, account.getAddress());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get account by account number
    public BankAccount getAccount(String accountNumber) {
        String query = "SELECT * FROM accounts WHERE account_number = ?";
        BankAccount account = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                account = new BankAccount();
                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountHolderName(rs.getString("account_holder_name"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalance(rs.getDouble("balance"));
                account.setEmail(rs.getString("email"));
                account.setPhone(rs.getString("phone"));
                account.setAddress(rs.getString("address"));
                account.setStatus(rs.getString("status"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return account;
    }

    // Get all accounts
    public List<BankAccount> getAllAccounts() {
        List<BankAccount> accounts = new ArrayList<>();
        String query = "SELECT * FROM accounts ORDER BY created_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                BankAccount account = new BankAccount();
                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountHolderName(rs.getString("account_holder_name"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalance(rs.getDouble("balance"));
                account.setEmail(rs.getString("email"));
                account.setPhone(rs.getString("phone"));
                account.setAddress(rs.getString("address"));
                account.setStatus(rs.getString("status"));
                accounts.add(account);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return accounts;
    }

    // Update account balance
    public boolean updateBalance(String accountNumber, double newBalance) {
        String query = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update account information
    public boolean updateAccount(BankAccount account) {
        String query = "UPDATE accounts SET account_holder_name=?, email=?, phone=?, " +
                "address=? WHERE account_number=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, account.getAccountHolderName());
            pstmt.setString(2, account.getEmail());
            pstmt.setString(3, account.getPhone());
            pstmt.setString(4, account.getAddress());
            pstmt.setString(5, account.getAccountNumber());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Close account (soft delete)
    public boolean closeAccount(String accountNumber) {
        String query = "UPDATE accounts SET status = 'Closed' WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, accountNumber);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Add transaction
    public boolean addTransaction(Transaction transaction) {
        String query = "INSERT INTO transactions (account_number, transaction_type, " +
                "amount, balance_after, description) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, transaction.getAccountNumber());
            pstmt.setString(2, transaction.getTransactionType());
            pstmt.setDouble(3, transaction.getAmount());
            pstmt.setDouble(4, transaction.getBalanceAfter());
            pstmt.setString(5, transaction.getDescription());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get transaction history
    public List<Transaction> getTransactionHistory(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM transactions WHERE account_number = ? " +
                "ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = new Transaction();
                transaction.setTransactionId(rs.getInt("transaction_id"));
                transaction.setAccountNumber(rs.getString("account_number"));
                transaction.setTransactionType(rs.getString("transaction_type"));
                transaction.setAmount(rs.getDouble("amount"));
                transaction.setBalanceAfter(rs.getDouble("balance_after"));
                transaction.setTransactionDate(rs.getTimestamp("transaction_date"));
                transaction.setDescription(rs.getString("description"));
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }

    // Transfer money between accounts
    public boolean transferMoney(String fromAccount, String toAccount, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Get both accounts
            BankAccount from = getAccount(fromAccount);
            BankAccount to = getAccount(toAccount);

            if (from == null || to == null) {
                conn.rollback();
                return false;
            }

            // Check if from account has sufficient balance
            if (from.getBalance() < amount) {
                conn.rollback();
                return false;
            }

            // Deduct from sender
            double newFromBalance = from.getBalance() - amount;
            updateBalance(fromAccount, newFromBalance);

            // Add to receiver
            double newToBalance = to.getBalance() + amount;
            updateBalance(toAccount, newToBalance);

            // Record transactions
            Transaction debitTrans = new Transaction(fromAccount, "TRANSFER_OUT",
                    amount, newFromBalance, "Transfer to " + toAccount);
            addTransaction(debitTrans);

            Transaction creditTrans = new Transaction(toAccount, "TRANSFER_IN",
                    amount, newToBalance, "Transfer from " + fromAccount);
            addTransaction(creditTrans);

            conn.commit(); // Commit transaction
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}