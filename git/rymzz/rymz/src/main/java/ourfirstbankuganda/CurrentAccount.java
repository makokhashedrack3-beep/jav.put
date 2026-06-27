package ourfirstbankuganda;

public class CurrentAccount extends Account {
    public CurrentAccount(String firstName, String lastName,
                          String branch, double openingDeposit) {
        super(firstName, lastName, branch, openingDeposit);
    }
    @Override
    public double minimumDeposit() { return 200000; }
}