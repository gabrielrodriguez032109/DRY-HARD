import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;

public final class Main {
    static final String TITLE = "DRY HARD: Tactical Paint-Watching Simulator";

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            EventQueue.invokeAndWait(() -> {
                GamePanel panel = new GamePanel();
                panel.close();
            });
            System.out.println(TITLE + " initialized and rendered its title screen in headless mode.");
            return;
        }
        EventQueue.invokeLater(Main::openWindow);
    }

    private static void openWindow() {
        GamePanel panel = new GamePanel();
        JFrame frame = new JFrame(TITLE);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(panel);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        WindowAdapter windowEvents = new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                panel.close();
            }

            @Override
            public void windowLostFocus(WindowEvent event) {
                panel.clearInput();
            }
        };
        frame.addWindowListener(windowEvents);
        frame.addWindowFocusListener(windowEvents);
        frame.setVisible(true);
        panel.start();
    }
}
