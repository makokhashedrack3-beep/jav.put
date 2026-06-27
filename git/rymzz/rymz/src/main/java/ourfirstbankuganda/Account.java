package ourfirstbankuganda;

public abstract class Account {

    protected String accountNumber;
    protected String firstName;
    protected String lastName;
    protected String branch;
    protected double openingDeposit;

    public Account(String firstName, String lastName,
                   String branch, double openingDeposit) {
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.branch         = branch;
        this.openingDeposit = openingDeposit;
        this.accountNumber  = "";
    }

    public abstract double minimumDeposit();

    public String getAccountNumber()  { return accountNumber; }
    public String getFirstName()      { return firstName; }
    public String getLastName()       { return lastName; }
    public String getBranch()         { return branch; }
    public double getOpeningDeposit() { return openingDeposit; }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}
