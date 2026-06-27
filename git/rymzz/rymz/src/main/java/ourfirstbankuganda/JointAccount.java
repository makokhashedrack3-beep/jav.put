package ourfirstbankuganda;

public class JointAccount extends Account {
    public JointAccount(String firstName, String lastName,
                        String branch, double openingDeposit) {
        super(firstName, lastName, branch, openingDeposit);
    }
    @Override
    public double minimumDeposit() { return 100000; }
}