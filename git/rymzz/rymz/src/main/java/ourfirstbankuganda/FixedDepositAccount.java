package ourfirstbankuganda;

public class FixedDepositAccount extends Account {
    public FixedDepositAccount(String firstName, String lastName,
                               String branch, double openingDeposit) {
        super(firstName, lastName, branch, openingDeposit);
    }
    @Override
    public double minimumDeposit() { return 1000000; }
}