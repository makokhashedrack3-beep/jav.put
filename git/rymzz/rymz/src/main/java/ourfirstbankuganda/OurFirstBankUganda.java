package ourfirstbankuganda;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class OurFirstBankUganda {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall through to default look-and-feel
        }

        SwingUtilities.invokeLater(() -> {
            new MainForm().setVisible(true);
        });
    }
}
