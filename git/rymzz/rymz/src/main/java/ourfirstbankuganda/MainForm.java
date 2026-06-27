package ourfirstbankuganda;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainForm extends javax.swing.JFrame {

    public MainForm() {
        initComponents();
        populateDateCombos();
        setLocationRelativeTo(null);
    }

    private void populateDateCombos() {
        // Populate day combo (1-31)
        jComboBox3.removeAllItems();
        jComboBox3.addItem("Day");
        for (int d = 1; d <= 31; d++) {
            jComboBox3.addItem(String.valueOf(d));
        }

        // Populate year combo (1940-2007 covers ages 18-85)
        jComboBox1.removeAllItems();
        jComboBox1.addItem("Year");
        for (int y = 2007; y >= 1940; y--) {
            jComboBox1.addItem(String.valueOf(y));
        }

        // Ensure account type combo includes Joint
        jComboBox5.removeAllItems();
        jComboBox5.addItem("Select Account Type");
        jComboBox5.addItem("Savings");
        jComboBox5.addItem("Current");
        jComboBox5.addItem("Fixed Deposit");
        jComboBox5.addItem("Student");
        jComboBox5.addItem("Joint");
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        // Collect field values
        String firstName  = jTextField1.getText().trim();
        String lastName   = jTextField2.getText().trim();
        String nin        = jTextField3.getText().trim();
        String email      = jTextField4.getText().trim();
        String confirmEmail = jTextField5.getText().trim();
        String phone      = jTextField6.getText().trim();
        String depositStr = jTextField7.getText().trim();
        String pin        = new String(jPasswordField1.getPassword()).trim();
        String confirmPin = new String(jPasswordField2.getPassword()).trim();
        String accountType = (String) jComboBox5.getSelectedItem();
        String branch      = (String) jComboBox4.getSelectedItem();

        String dayStr  = (String) jComboBox3.getSelectedItem();
        String month   = (String) jComboBox2.getSelectedItem();
        String yearStr = (String) jComboBox1.getSelectedItem();

        StringBuilder errors = new StringBuilder();

        // Validation
        if (!Validator.validateName(firstName))
            errors.append("* First name: letters only, 2-30 characters.\n");

        if (!Validator.validateName(lastName))
            errors.append("* Last name: letters only, 2-30 characters.\n");

        if (!Validator.validateNIN(nin))
            errors.append("* NIN: must be 14 uppercase alphanumeric characters.\n");

        if (!Validator.validateEmail(email))
            errors.append("* Email address format is invalid.\n");

        if (!Validator.emailsMatch(email, confirmEmail))
            errors.append("* Email addresses do not match.\n");

        if (!Validator.validatePhone(phone))
            errors.append("* Phone must be in format +256XXXXXXXXX.\n");

        if (!Validator.validatePIN(pin))
            errors.append("* PIN: 4-6 digits, not all the same digit.\n");

        if (!Validator.pinsMatch(pin, confirmPin))
            errors.append("* PINs do not match.\n");

        // Date of birth validation
        int age = 0;
        try {
            int day = Integer.parseInt(dayStr);
            int yr  = Integer.parseInt(yearStr);
            int mo  = java.util.Arrays.asList(
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
            ).indexOf(month) + 1;
            age = Validator.calculateAge(yr, mo, day);

            if ("Student".equals(accountType)) {
                if (!Validator.validateStudentAge(age))
                    errors.append("* Student accounts require age 18-25 (your age: " + age + ").\n");
            } else {
                if (!Validator.validateAge(age))
                    errors.append("* Age must be between 18 and 75 (your age: " + age + ").\n");
            }
        } catch (Exception ex) {
            errors.append("* Please select a valid date of birth.\n");
        }

        // Deposit validation
        double deposit = 0;
        Account account = null;
        try {
            deposit = Double.parseDouble(depositStr);
            account = createAccount(accountType, firstName, lastName, branch, deposit);
            if (account == null) {
                errors.append("* Please select a valid account type.\n");
            } else if (!Validator.validateDeposit(deposit, account)) {
                errors.append(String.format(
                    "* Minimum opening deposit for %s account is UGX %,.0f.\n",
                    accountType, account.minimumDeposit()
                ));
            }
        } catch (NumberFormatException ex) {
            errors.append("* Deposit amount must be a valid number.\n");
        }

        // Show errors or save
        if (errors.length() > 0) {
            textArea1.setText("Please correct the following:\n\n" + errors);
            return;
        }

        // Generate account number
        String accountNumber = "FBU" + System.currentTimeMillis() % 1000000;

        // Build summary
        String summary = String.format(
            "ACCOUNT CREATED SUCCESSFULLY\n\n" +
            "Account Number : %s\n" +
            "Account Type   : %s\n" +
            "Name           : %s %s\n" +
            "NIN            : %s\n" +
            "Date of Birth  : %s %s %s (Age: %d)\n" +
            "Email          : %s\n" +
            "Phone          : %s\n" +
            "Branch         : %s\n" +
            "Opening Deposit: UGX %,.2f\n",
            accountNumber, accountType, firstName, lastName,
            nin, dayStr, month, yearStr, age,
            email, phone, branch, deposit
        );

        textArea1.setText(summary);

        // Save to database
        try {
            Customer customer = new Customer(
                firstName, lastName, nin, email, phone, pin,
                dayStr + " " + month + " " + yearStr
            );
            if (account != null) {
                account.setAccountNumber(accountNumber);
            }
            DatabaseManager.insertRecord(customer, account, accountType, branch, deposit);
        } catch (Exception ex) {
            textArea1.append("\n\nDatabase save failed: " + ex.getMessage());
        }
    }

    private Account createAccount(String type, String first, String last,
                                   String branch, double deposit) {
        return switch (type) {
            case "Savings"       -> new SavingsAccount(first, last, branch, deposit);
            case "Current"       -> new CurrentAccount(first, last, branch, deposit);
            case "Fixed Deposit" -> new FixedDepositAccount(first, last, branch, deposit);
            case "Student"       -> new StudentAccount(first, last, branch, deposit);
            case "Joint"         -> new JointAccount(first, last, branch, deposit);
            default              -> null;
        };
    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField7.setText("");
        jPasswordField1.setText("");
        jPasswordField2.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jComboBox3.setSelectedIndex(0);
        jComboBox4.setSelectedIndex(0);
        jComboBox5.setSelectedIndex(0);
        textArea1.setText("");
    }

    private void jComboBox4ActionPerformed(java.awt.event.ActionEvent evt) { }
    private void jComboBox5ActionPerformed(java.awt.event.ActionEvent evt) { }
    private void formComponentAdded(java.awt.event.ContainerEvent evt) { }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jLabel1         = new javax.swing.JLabel();
        jLabel2         = new javax.swing.JLabel();
        jLabel3         = new javax.swing.JLabel();
        jLabel4         = new javax.swing.JLabel();
        jLabel5         = new javax.swing.JLabel();
        jLabel6         = new javax.swing.JLabel();
        jLabel7         = new javax.swing.JLabel();
        jLabel8         = new javax.swing.JLabel();
        jLabel9         = new javax.swing.JLabel();
        jLabel10        = new javax.swing.JLabel();
        jLabel11        = new javax.swing.JLabel();
        jLabel12        = new javax.swing.JLabel();
        jLabel13        = new javax.swing.JLabel();
        jLabel14        = new javax.swing.JLabel();
        jLabel15        = new javax.swing.JLabel();
        jTextField1     = new javax.swing.JTextField();
        jTextField2     = new javax.swing.JTextField();
        jTextField3     = new javax.swing.JTextField();
        jTextField4     = new javax.swing.JTextField();
        jTextField5     = new javax.swing.JTextField();
        jTextField6     = new javax.swing.JTextField();
        jTextField7     = new javax.swing.JTextField();
        jPasswordField1 = new javax.swing.JPasswordField();
        jPasswordField2 = new javax.swing.JPasswordField();
        jComboBox1      = new javax.swing.JComboBox<>();
        jComboBox2      = new javax.swing.JComboBox<>();
        jComboBox3      = new javax.swing.JComboBox<>();
        jComboBox4      = new javax.swing.JComboBox<>();
        jComboBox5      = new javax.swing.JComboBox<>();
        jButton1        = new javax.swing.JButton();
        jButton2        = new javax.swing.JButton();
        jScrollPane1    = new javax.swing.JScrollPane();
        textArea1       = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FIRST BANK UGANDA");
        getContentPane().setBackground(new java.awt.Color(245, 245, 240));
        addContainerListener(new java.awt.event.ContainerAdapter() {
            public void componentAdded(java.awt.event.ContainerEvent evt) {
                formComponentAdded(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Times New Roman", java.awt.Font.BOLD, 36));
        jLabel14.setForeground(new java.awt.Color(0, 102, 51));
        jLabel14.setText("FIRST BANK UGANDA");

        jLabel15.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        jLabel15.setForeground(new java.awt.Color(102, 102, 0));
        jLabel15.setText("ACCOUNT OPENING");

        Font labelFont   = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14);
        Color labelColor = new java.awt.Color(153, 0, 0);

        String[] labelTexts = {
            "First Name", "Last Name", "NIN", "Email", "Confirm Email",
            "Phone", "PIN", "Confirm PIN", "Deposit", "Account Type", "DOB", "Branch"
        };
        javax.swing.JLabel[] labels = {
            jLabel1, jLabel2, jLabel3, jLabel4, jLabel5,
            jLabel6, jLabel7, jLabel8, jLabel9, jLabel10, jLabel12, jLabel13
        };
        for (int i = 0; i < labels.length; i++) {
            labels[i].setFont(labelFont);
            labels[i].setForeground(labelColor);
            labels[i].setText(labelTexts[i]);
        }

        jLabel11.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        jLabel11.setForeground(new java.awt.Color(0, 102, 102));
        jLabel11.setText("Account Summary");

        javax.swing.JTextField[] fields = {
            jTextField1, jTextField2, jTextField3, jTextField4,
            jTextField5, jTextField6, jTextField7
        };
        for (javax.swing.JTextField f : fields) {
            f.setPreferredSize(new java.awt.Dimension(286, 30));
        }

        jPasswordField1.setPreferredSize(new java.awt.Dimension(286, 30));
        jPasswordField2.setPreferredSize(new java.awt.Dimension(286, 30));

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"
        }));

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Kampala","Mbarara","Jinja","Mbale","Gulu","Lira","Masaka"
        }));
        jComboBox4.addActionListener(evt -> jComboBox4ActionPerformed(evt));
        jComboBox5.addActionListener(evt -> jComboBox5ActionPerformed(evt));

        jButton1.setBackground(new java.awt.Color(0, 153, 204));
        jButton1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        jButton1.setForeground(java.awt.Color.WHITE);
        jButton1.setText("Submit");
        jButton1.addActionListener(evt -> jButton1ActionPerformed(evt));

        jButton2.setBackground(new java.awt.Color(204, 153, 0));
        jButton2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        jButton2.setForeground(java.awt.Color.WHITE);
        jButton2.setText("Reset");
        jButton2.addActionListener(evt -> jButton2ActionPerformed(evt));

        textArea1.setEditable(false);
        textArea1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        textArea1.setBackground(new java.awt.Color(245, 245, 240));
        textArea1.setLineWrap(true);
        textArea1.setWrapStyleWord(true);
        jScrollPane1.setViewportView(textArea1);
        jScrollPane1.setPreferredSize(new java.awt.Dimension(280, 300));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup()
                    .addComponent(jLabel14)
                    .addComponent(jLabel15)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup()
                            .addComponent(jLabel1).addComponent(jLabel2)
                            .addComponent(jLabel3).addComponent(jLabel4)
                            .addComponent(jLabel5).addComponent(jLabel6)
                            .addComponent(jLabel7).addComponent(jLabel8)
                            .addComponent(jLabel9).addComponent(jLabel10)
                            .addComponent(jLabel12).addComponent(jLabel13)
                        )
                        .addGap(20)
                        .addGroup(layout.createParallelGroup()
                            .addComponent(jTextField1, 286, 286, 286)
                            .addComponent(jTextField2, 286, 286, 286)
                            .addComponent(jTextField3, 286, 286, 286)
                            .addComponent(jTextField4, 286, 286, 286)
                            .addComponent(jTextField5, 286, 286, 286)
                            .addComponent(jTextField6, 286, 286, 286)
                            .addComponent(jPasswordField1, 286, 286, 286)
                            .addComponent(jPasswordField2, 286, 286, 286)
                            .addComponent(jTextField7, 286, 286, 286)
                            .addComponent(jComboBox5,
                                javax.swing.GroupLayout.PREFERRED_SIZE, 286,
                                javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jComboBox1)
                                .addComponent(jComboBox2)
                                .addComponent(jComboBox3)
                            )
                            .addComponent(jComboBox4,
                                javax.swing.GroupLayout.PREFERRED_SIZE, 286,
                                javax.swing.GroupLayout.PREFERRED_SIZE)
                        )
                    )
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton2)
                        .addGap(80)
                        .addComponent(jButton1)
                    )
                )
                .addGap(20)
                .addGroup(layout.createParallelGroup()
                    .addComponent(jLabel11)
                    .addComponent(jScrollPane1, 280, 280, 280)
                )
            )
        );

        layout.setVerticalGroup(layout.createSequentialGroup()
            .addComponent(jLabel14)
            .addComponent(jLabel15)
            .addGap(20)
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel1).addComponent(jTextField1)
                .addComponent(jLabel11))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel2).addComponent(jTextField2)
                .addComponent(jScrollPane1, 30, 300, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel3).addComponent(jTextField3))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel4).addComponent(jTextField4))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel5).addComponent(jTextField5))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel6).addComponent(jTextField6))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel7).addComponent(jPasswordField1))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel8).addComponent(jPasswordField2))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel9).addComponent(jTextField7))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel10).addComponent(jComboBox5))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel12)
                .addComponent(jComboBox1)
                .addComponent(jComboBox2)
                .addComponent(jComboBox3))
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel13).addComponent(jComboBox4))
            .addGap(20)
            .addGroup(layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jButton2).addComponent(jButton1))
        );

        pack();
    }

    private javax.swing.JLabel jLabel1, jLabel2, jLabel3, jLabel4, jLabel5, jLabel6;
    private javax.swing.JLabel jLabel7, jLabel8, jLabel9, jLabel10, jLabel11;
    private javax.swing.JLabel jLabel12, jLabel13, jLabel14, jLabel15;
    private javax.swing.JTextField jTextField1, jTextField2, jTextField3;
    private javax.swing.JTextField jTextField4, jTextField5, jTextField6, jTextField7;
    private javax.swing.JPasswordField jPasswordField1, jPasswordField2;
    private javax.swing.JComboBox<String> jComboBox1, jComboBox2, jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4, jComboBox5;
    private javax.swing.JButton jButton1, jButton2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea textHtml1; // wait, textHtml1 or textArea1? The prompt uses textArea1. Let's make sure it matches.
    private javax.swing.JTextArea textArea1;
}
