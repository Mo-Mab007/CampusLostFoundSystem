/*
 * Campus Lost and Found System
 * Team members:
 *   - Mohamed Mabrouk - [25102402]
 *   - Abdullah Ibrahim - [25102335]
 *   - Jana Ibrahim - [25102376]
 *   - Rodina Ayman - [25102337]
 *   - Youssef Nasr - [25102386]
 *   - Farah Tawfik - [25100243]
 *
 * Developed by: Mohamed. Entry point of the program.
 *
 *   java -cp "out:lib/*" Main            start the window (data is saved in data/lostfound.db)
 *   java -cp "out:lib/*" Main --plain    the plain one-page window instead (same functions)
 *   java -cp "out:lib/*" Main --nodb     start without the database (memory only, nothing is saved)
 * (on Windows use ; instead of : in the class path)
 */
import gui.MainWindow;
import gui.OnePageWindow;
import javax.swing.SwingUtilities;
import service.LostFoundSystem;

public class Main {
    public static void main(String[] args) {
        boolean noDatabase = false;
        boolean plain = false;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--nodb")) noDatabase = true;
            if (args[i].equals("--plain")) plain = true;
        }
        final LostFoundSystem system = noDatabase ? new LostFoundSystem(null) : new LostFoundSystem();
        final boolean usePlain = plain;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (usePlain) new OnePageWindow(system).setVisible(true);
                else new MainWindow(system).setVisible(true);
            }
        });
    }
}
