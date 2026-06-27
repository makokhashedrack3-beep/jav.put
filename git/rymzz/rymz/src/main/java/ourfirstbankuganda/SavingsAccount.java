package ourfirstbankuganda;

public class SavingsAccount extends Account {

    public SavingsAccount(String firstName, String lastName,
                          String branch, double openingDeposit) {
        super(firstName, lastName, branch, openingDeposit);
    }

    @Override
    public double minimumDeposit() { return 50000; }
}
