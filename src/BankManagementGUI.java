import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

public class BankManagementGUI extends JFrame {
    private JTabbedPane tabbedPane;
    private AccountDAO accountDAO;
    private DecimalFormat df = new DecimalFormat("#,##0.00");

    // Create Account Tab components
    private JTextField txtAccountNumber, txtHolderName, txtEmail, txtPhone, txtInitialDeposit;
    private JComboBox<String> cmbAccountType;
    private JTextArea txtAddress;

    // Deposit/Withdraw Tab components
    private JTextField txtAccountNo, txtAmount;
    private JLabel lblCurrentBalance, lblAccountHolder;

    // Transfer Tab components
    private JTextField txtFromAccount, txtToAccount, txtTransferAmount;
    private JLabel lblFromBalance, lblToBalance;

    // View Accounts Tab components
    private JTable accountsTable;
    private DefaultTableModel accountsTableModel;

    // Transaction History Tab components
    private JTextField txtTransAccountNo;
    private JTable transactionTable;
    private DefaultTableModel transactionTableModel;

    public BankManagementGUI() {
        accountDAO = new AccountDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("Bank Account Management System");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(33, 128, 141));
        titlePanel.setPreferredSize(new Dimension(0, 60));
        JLabel lblTitle = new JLabel("🏦 Bank Account Management System");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        tabbedPane.addTab("Create Account", createAccountPanel());
        tabbedPane.addTab("Deposit", createDepositPanel());
        tabbedPane.addTab("Withdraw", createWithdrawPanel());
        tabbedPane.addTab("Transfer Money", createTransferPanel());
        tabbedPane.addTab("View Accounts", createViewAccountsPanel());
        tabbedPane.addTab("Transaction History", createTransactionHistoryPanel());
        tabbedPane.addTab("Update Account", createUpdateAccountPanel());

        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createAccountPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Title
        JLabel title = new JLabel("Create New Bank Account");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        // Account Number
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        txtAccountNumber = new JTextField(20);
        txtAccountNumber.setEditable(false);
        JPanel accNoPanel = new JPanel(new BorderLayout(5, 0));
        accNoPanel.add(txtAccountNumber, BorderLayout.CENTER);
        JButton btnGenerate = new JButton("Generate");
        btnGenerate.addActionListener(e -> generateAccountNumber());
        accNoPanel.add(btnGenerate, BorderLayout.EAST);
        panel.add(accNoPanel, gbc);

        // Account Holder Name
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Account Holder Name:"), gbc);
        gbc.gridx = 1;
        txtHolderName = new JTextField(20);
        panel.add(txtHolderName, gbc);

        // Account Type
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 1;
        cmbAccountType = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit"});
        panel.add(cmbAccountType, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        panel.add(txtEmail, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        txtPhone = new JTextField(20);
        panel.add(txtPhone, gbc);

        // Initial Deposit
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Initial Deposit:"), gbc);
        gbc.gridx = 1;
        txtInitialDeposit = new JTextField(20);
        panel.add(txtInitialDeposit, gbc);

        // Address
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        txtAddress = new JTextArea(3, 20);
        txtAddress.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(txtAddress);
        panel.add(scrollPane, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnCreate = new JButton("Create Account");
        btnCreate.setBackground(new Color(33, 128, 141));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Arial", Font.BOLD, 14));
        btnCreate.addActionListener(e -> createAccount());

        JButton btnClear = new JButton("Clear");
        btnClear.addActionListener(e -> clearCreateAccountForm());

        btnPanel.add(btnCreate);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 8;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        return panel;
    }

    private JPanel createDepositPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel title = new JLabel("Deposit Money");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        // Account Number
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        txtAccountNo = new JTextField(20);
        panel.add(txtAccountNo, gbc);

        // Load Account Button
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton btnLoadAccount = new JButton("Load Account Details");
        btnLoadAccount.addActionListener(e -> loadAccountForDeposit());
        panel.add(btnLoadAccount, gbc);

        gbc.gridwidth = 1;

        // Account Holder
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Account Holder:"), gbc);
        gbc.gridx = 1;
        lblAccountHolder = new JLabel("---");
        lblAccountHolder.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(lblAccountHolder, gbc);

        // Current Balance
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Current Balance:"), gbc);
        gbc.gridx = 1;
        lblCurrentBalance = new JLabel("₹ 0.00");
        lblCurrentBalance.setFont(new Font("Arial", Font.BOLD, 16));
        lblCurrentBalance.setForeground(new Color(33, 128, 141));
        panel.add(lblCurrentBalance, gbc);

        // Amount
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Deposit Amount:"), gbc);
        gbc.gridx = 1;
        txtAmount = new JTextField(20);
        panel.add(txtAmount, gbc);

        // Deposit Button
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        JButton btnDeposit = new JButton("Deposit Money");
        btnDeposit.setBackground(new Color(33, 128, 141));
        btnDeposit.setForeground(Color.WHITE);
        btnDeposit.setFont(new Font("Arial", Font.BOLD, 14));
        btnDeposit.addActionListener(e -> depositMoney());
        panel.add(btnDeposit, gbc);

        return panel;
    }

    private JPanel createWithdrawPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel title = new JLabel("Withdraw Money");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        // Similar structure to deposit panel
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        JTextField txtWithdrawAccountNo = new JTextField(20);
        panel.add(txtWithdrawAccountNo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel lblWithdrawHolder = new JLabel("Account Holder: ---");
        JLabel lblWithdrawBalance = new JLabel("Current Balance: ₹ 0.00");
        lblWithdrawBalance.setFont(new Font("Arial", Font.BOLD, 16));
        lblWithdrawBalance.setForeground(new Color(33, 128, 141));

        JButton btnLoadWithdraw = new JButton("Load Account Details");
        btnLoadWithdraw.addActionListener(e -> {
            String accNo = txtWithdrawAccountNo.getText().trim();
            if (accNo.isEmpty()) {
                showError("Please enter account number!");
                return;
            }
            BankAccount account = accountDAO.getAccount(accNo);
            if (account != null && account.getStatus().equals("Active")) {
                lblWithdrawHolder.setText("Account Holder: " + account.getAccountHolderName());
                lblWithdrawBalance.setText("Current Balance: ₹ " + df.format(account.getBalance()));
            } else {
                showError("Account not found or inactive!");
            }
        });
        panel.add(btnLoadWithdraw, gbc);

        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(lblWithdrawHolder, gbc);

        gbc.gridy = 4;
        panel.add(lblWithdrawBalance, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Withdraw Amount:"), gbc);
        gbc.gridx = 1;
        JTextField txtWithdrawAmount = new JTextField(20);
        panel.add(txtWithdrawAmount, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        JButton btnWithdraw = new JButton("Withdraw Money");
        btnWithdraw.setBackground(new Color(192, 21, 47));
        btnWithdraw.setForeground(Color.WHITE);
        btnWithdraw.setFont(new Font("Arial", Font.BOLD, 14));
        btnWithdraw.addActionListener(e -> {
            String accNo = txtWithdrawAccountNo.getText().trim();
            String amountStr = txtWithdrawAmount.getText().trim();

            if (accNo.isEmpty() || amountStr.isEmpty()) {
                showError("Please fill all fields!");
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showError("Amount must be positive!");
                    return;
                }

                BankAccount account = accountDAO.getAccount(accNo);
                if (account == null) {
                    showError("Account not found!");
                    return;
                }

                if (account.withdraw(amount)) {
                    accountDAO.updateBalance(accNo, account.getBalance());

                    Transaction transaction = new Transaction(accNo, "WITHDRAWAL",
                            amount, account.getBalance(), "Cash withdrawal");
                    accountDAO.addTransaction(transaction);

                    showSuccess("₹ " + df.format(amount) + " withdrawn successfully!\nNew Balance: ₹ "
                            + df.format(account.getBalance()));
                    lblWithdrawBalance.setText("Current Balance: ₹ " + df.format(account.getBalance()));
                    txtWithdrawAmount.setText("");
                } else {
                    showError("Insufficient balance!");
                }

            } catch (NumberFormatException ex) {
                showError("Invalid amount!");
            }
        });
        panel.add(btnWithdraw, gbc);

        return panel;
    }

    private JPanel createTransferPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel title = new JLabel("Transfer Money Between Accounts");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        // From Account
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("From Account:"), gbc);
        gbc.gridx = 1;
        txtFromAccount = new JTextField(20);
        panel.add(txtFromAccount, gbc);

        // To Account
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("To Account:"), gbc);
        gbc.gridx = 1;
        txtToAccount = new JTextField(20);
        panel.add(txtToAccount, gbc);

        // Load Balance Button
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        lblFromBalance = new JLabel("From Account Balance: ---");
        lblFromBalance.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(lblFromBalance, gbc);

        gbc.gridy = 4;
        lblToBalance = new JLabel("To Account Balance: ---");
        lblToBalance.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(lblToBalance, gbc);

        gbc.gridy = 5;
        JButton btnLoadBalances = new JButton("Load Account Balances");
        btnLoadBalances.addActionListener(e -> loadTransferAccounts());
        panel.add(btnLoadBalances, gbc);

        gbc.gridwidth = 1;

        // Transfer Amount
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Transfer Amount:"), gbc);
        gbc.gridx = 1;
        txtTransferAmount = new JTextField(20);
        panel.add(txtTransferAmount, gbc);

        // Transfer Button
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        JButton btnTransfer = new JButton("Transfer Money");
        btnTransfer.setBackground(new Color(245, 158, 11));
        btnTransfer.setForeground(Color.WHITE);
        btnTransfer.setFont(new Font("Arial", Font.BOLD, 14));
        btnTransfer.addActionListener(e -> transferMoney());
        panel.add(btnTransfer, gbc);

        return panel;
    }

    private JPanel createViewAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("All Bank Accounts");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Account No", "Holder Name", "Type", "Balance", "Phone", "Status"};
        accountsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        accountsTable = new JTable(accountsTableModel);
        accountsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        accountsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(accountsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadAllAccounts());
        panel.add(btnRefresh, BorderLayout.SOUTH);

        loadAllAccounts();

        return panel;
    }

    private JPanel createTransactionHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Account Number:"));
        txtTransAccountNo = new JTextField(15);
        topPanel.add(txtTransAccountNo);
        JButton btnLoadHistory = new JButton("Load History");
        btnLoadHistory.addActionListener(e -> loadTransactionHistory());
        topPanel.add(btnLoadHistory);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Transaction ID", "Type", "Amount", "Balance After", "Date", "Description"};
        transactionTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(transactionTableModel);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 12));
        transactionTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createUpdateAccountPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel title = new JLabel("Update Account Information");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        JTextField txtUpdateAccNo = new JTextField(20);
        JTextField txtUpdateName = new JTextField(20);
        JTextField txtUpdateEmail = new JTextField(20);
        JTextField txtUpdatePhone = new JTextField(20);
        JTextArea txtUpdateAddress = new JTextArea(3, 20);
        txtUpdateAddress.setLineWrap(true);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUpdateAccNo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton btnLoadUpdate = new JButton("Load Account");
        btnLoadUpdate.addActionListener(e -> {
            String accNo = txtUpdateAccNo.getText().trim();
            if (accNo.isEmpty()) {
                showError("Please enter account number!");
                return;
            }
            BankAccount account = accountDAO.getAccount(accNo);
            if (account != null) {
                txtUpdateName.setText(account.getAccountHolderName());
                txtUpdateEmail.setText(account.getEmail());
                txtUpdatePhone.setText(account.getPhone());
                txtUpdateAddress.setText(account.getAddress());
            } else {
                showError("Account not found!");
            }
        });
        panel.add(btnLoadUpdate, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Holder Name:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUpdateName, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUpdateEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUpdatePhone, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(txtUpdateAddress), gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout());

        JButton btnUpdate = new JButton("Update Account");
        btnUpdate.setBackground(new Color(33, 128, 141));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.addActionListener(e -> {
            if (validateUpdateInputs(txtUpdateAccNo, txtUpdateName, txtUpdateEmail,
                    txtUpdatePhone, txtUpdateAddress)) {
                BankAccount account = new BankAccount();
                account.setAccountNumber(txtUpdateAccNo.getText().trim());
                account.setAccountHolderName(txtUpdateName.getText().trim());
                account.setEmail(txtUpdateEmail.getText().trim());
                account.setPhone(txtUpdatePhone.getText().trim());
                account.setAddress(txtUpdateAddress.getText().trim());

                if (accountDAO.updateAccount(account)) {
                    showSuccess("Account updated successfully!");
                    loadAllAccounts();
                } else {
                    showError("Failed to update account!");
                }
            }
        });

        JButton btnCloseAccount = new JButton("Close Account");
        btnCloseAccount.setBackground(new Color(192, 21, 47));
        btnCloseAccount.setForeground(Color.WHITE);
        btnCloseAccount.addActionListener(e -> {
            String accNo = txtUpdateAccNo.getText().trim();
            if (accNo.isEmpty()) {
                showError("Please load an account first!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to close this account?",
                    "Confirm Close Account", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (accountDAO.closeAccount(accNo)) {
                    showSuccess("Account closed successfully!");
                    loadAllAccounts();
                    txtUpdateAccNo.setText("");
                    txtUpdateName.setText("");
                    txtUpdateEmail.setText("");
                    txtUpdatePhone.setText("");
                    txtUpdateAddress.setText("");
                } else {
                    showError("Failed to close account!");
                }
            }
        });

        btnPanel.add(btnUpdate);
        btnPanel.add(btnCloseAccount);
        panel.add(btnPanel, gbc);

        return panel;
    }

    // Helper Methods
    private void generateAccountNumber() {
        Random random = new Random();
        String accNo = "ACC" + (1000 + random.nextInt(9000));
        txtAccountNumber.setText(accNo);
    }

    private void createAccount() {
        if (!validateAccountInputs()) return;

        try {
            double initialDeposit = Double.parseDouble(txtInitialDeposit.getText().trim());
            if (initialDeposit < 0) {
                showError("Initial deposit cannot be negative!");
                return;
            }

            BankAccount account = new BankAccount(
                    txtAccountNumber.getText().trim(),
                    txtHolderName.getText().trim(),
                    cmbAccountType.getSelectedItem().toString(),
                    initialDeposit,
                    txtEmail.getText().trim(),
                    txtPhone.getText().trim(),
                    txtAddress.getText().trim()
            );

            if (accountDAO.createAccount(account)) {
                if (initialDeposit > 0) {
                    Transaction transaction = new Transaction(
                            account.getAccountNumber(),
                            "DEPOSIT",
                            initialDeposit,
                            initialDeposit,
                            "Initial deposit"
                    );
                    accountDAO.addTransaction(transaction);
                }

                showSuccess("Account created successfully!\nAccount Number: " +
                        account.getAccountNumber());
                clearCreateAccountForm();
                loadAllAccounts();
            } else {
                showError("Failed to create account!");
            }

        } catch (NumberFormatException e) {
            showError("Invalid initial deposit amount!");
        }
    }

    private void loadAccountForDeposit() {
        String accNo = txtAccountNo.getText().trim();
        if (accNo.isEmpty()) {
            showError("Please enter account number!");
            return;
        }

        BankAccount account = accountDAO.getAccount(accNo);
        if (account != null && account.getStatus().equals("Active")) {
            lblAccountHolder.setText(account.getAccountHolderName());
            lblCurrentBalance.setText("₹ " + df.format(account.getBalance()));
        } else {
            showError("Account not found or inactive!");
        }
    }

    private void depositMoney() {
        String accNo = txtAccountNo.getText().trim();
        String amountStr = txtAmount.getText().trim();

        if (accNo.isEmpty() || amountStr.isEmpty()) {
            showError("Please fill all fields!");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showError("Amount must be positive!");
                return;
            }

            BankAccount account = accountDAO.getAccount(accNo);
            if (account == null) {
                showError("Account not found!");
                return;
            }

            account.deposit(amount);
            accountDAO.updateBalance(accNo, account.getBalance());

            Transaction transaction = new Transaction(accNo, "DEPOSIT",
                    amount, account.getBalance(), "Cash deposit");
            accountDAO.addTransaction(transaction);

            showSuccess("₹ " + df.format(amount) + " deposited successfully!\nNew Balance: ₹ "
                    + df.format(account.getBalance()));
            lblCurrentBalance.setText("₹ " + df.format(account.getBalance()));
            txtAmount.setText("");
            loadAllAccounts();

        } catch (NumberFormatException e) {
            showError("Invalid amount!");
        }
    }

    private void loadTransferAccounts() {
        String fromAcc = txtFromAccount.getText().trim();
        String toAcc = txtToAccount.getText().trim();

        if (fromAcc.isEmpty() || toAcc.isEmpty()) {
            showError("Please enter both account numbers!");
            return;
        }

        BankAccount from = accountDAO.getAccount(fromAcc);
        BankAccount to = accountDAO.getAccount(toAcc);

        if (from != null && from.getStatus().equals("Active")) {
            lblFromBalance.setText("From Account Balance: ₹ " + df.format(from.getBalance()) +
                    " (" + from.getAccountHolderName() + ")");
        } else {
            showError("From account not found or inactive!");
            return;
        }

        if (to != null && to.getStatus().equals("Active")) {
            lblToBalance.setText("To Account Balance: ₹ " + df.format(to.getBalance()) +
                    " (" + to.getAccountHolderName() + ")");
        } else {
            showError("To account not found or inactive!");
        }
    }

    private void transferMoney() {
        String fromAcc = txtFromAccount.getText().trim();
        String toAcc = txtToAccount.getText().trim();
        String amountStr = txtTransferAmount.getText().trim();

        if (fromAcc.isEmpty() || toAcc.isEmpty() || amountStr.isEmpty()) {
            showError("Please fill all fields!");
            return;
        }

        if (fromAcc.equals(toAcc)) {
            showError("Cannot transfer to the same account!");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showError("Amount must be positive!");
                return;
            }

            if (accountDAO.transferMoney(fromAcc, toAcc, amount)) {
                showSuccess("₹ " + df.format(amount) + " transferred successfully from " +
                        fromAcc + " to " + toAcc);
                txtTransferAmount.setText("");
                loadTransferAccounts();
                loadAllAccounts();
            } else {
                showError("Transfer failed! Check balance and account details.");
            }

        } catch (NumberFormatException e) {
            showError("Invalid amount!");
        }
    }

    private void loadAllAccounts() {
        accountsTableModel.setRowCount(0);
        List<BankAccount> accounts = accountDAO.getAllAccounts();

        for (BankAccount account : accounts) {
            Object[] row = {
                    account.getAccountNumber(),
                    account.getAccountHolderName(),
                    account.getAccountType(),
                    "₹ " + df.format(account.getBalance()),
                    account.getPhone(),
                    account.getStatus()
            };
            accountsTableModel.addRow(row);
        }
    }

    private void loadTransactionHistory() {
        String accNo = txtTransAccountNo.getText().trim();
        if (accNo.isEmpty()) {
            showError("Please enter account number!");
            return;
        }

        transactionTableModel.setRowCount(0);
        List<Transaction> transactions = accountDAO.getTransactionHistory(accNo);

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        for (Transaction trans : transactions) {
            Object[] row = {
                    trans.getTransactionId(),
                    trans.getTransactionType(),
                    "₹ " + df.format(trans.getAmount()),
                    "₹ " + df.format(trans.getBalanceAfter()),
                    sdf.format(trans.getTransactionDate()),
                    trans.getDescription()
            };
            transactionTableModel.addRow(row);
        }

        if (transactions.isEmpty()) {
            showInfo("No transactions found for this account.");
        }
    }

    private boolean validateAccountInputs() {
        if (txtAccountNumber.getText().trim().isEmpty()) {
            showError("Please generate account number!");
            return false;
        }

        if (txtHolderName.getText().trim().isEmpty()) {
            showError("Holder name cannot be empty!");
            return false;
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!Pattern.matches(emailRegex, txtEmail.getText().trim())) {
            showError("Invalid email format!");
            return false;
        }

        String phoneRegex = "^[0-9]{10}$";
        if (!Pattern.matches(phoneRegex, txtPhone.getText().trim())) {
            showError("Phone number must be 10 digits!");
            return false;
        }

        if (txtAddress.getText().trim().isEmpty()) {
            showError("Address cannot be empty!");
            return false;
        }

        return true;
    }

    private boolean validateUpdateInputs(JTextField accNo, JTextField name,
                                         JTextField email, JTextField phone, JTextArea address) {
        if (name.getText().trim().isEmpty()) {
            showError("Name cannot be empty!");
            return false;
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!Pattern.matches(emailRegex, email.getText().trim())) {
            showError("Invalid email format!");
            return false;
        }

        String phoneRegex = "^[0-9]{10}$";
        if (!Pattern.matches(phoneRegex, phone.getText().trim())) {
            showError("Phone number must be 10 digits!");
            return false;
        }

        return true;
    }

    private void clearCreateAccountForm() {
        txtAccountNumber.setText("");
        txtHolderName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtInitialDeposit.setText("");
        txtAddress.setText("");
        cmbAccountType.setSelectedIndex(0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankManagementGUI());
    }
}