package ourfirstbankuganda;

public class StudentAccount extends Account {
    public StudentAccount(String firstName, String lastName,
                          String branch, double openingDeposit) {
        super(firstName, lastName, branch, openingDeposit);
    }
    @Override
    public double minimumDeposit() { return 10000; }
}