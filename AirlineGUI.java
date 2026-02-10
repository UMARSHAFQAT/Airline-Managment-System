package airlinemanagmentsystem;

import models.User;
import ui.screens.*;
import services.AirlineService;
import models.*;
import javax.swing.*;
import java.awt.*;

/**
 * SkyVoyage Airlines — Flagship GUI Application
 * Main entry point and screen navigation controller
 */
public class AirlineGUI extends JFrame {
    private AirlineService service;
    private CardLayout mainLayout;
    private JPanel mainPanel;
    private LoginScreen loginScreen;
    private PassengerDashboard passengerDash;
    private AdminDashboard adminDash;

    public AirlineGUI() {
        service = new AirlineService();

        setTitle("SkyVoyage Airlines");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Anti-aliased text globally
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        mainLayout = new CardLayout();
        mainPanel = new JPanel(mainLayout);

        // Initialize screens
        loginScreen = new LoginScreen(service,
            () -> showPassengerDashboard(),
            () -> showAdminDashboard()
        );

        passengerDash = new PassengerDashboard(service, () -> showLogin());
        adminDash = new AdminDashboard(service, () -> showLogin());

        mainPanel.add(loginScreen, "login");
        mainPanel.add(passengerDash, "passenger");
        mainPanel.add(adminDash, "admin");

        add(mainPanel);
        mainLayout.show(mainPanel, "login");
        setVisible(true);
    }

    private void showLogin() {
        mainLayout.show(mainPanel, "login");
    }

    private void showPassengerDashboard() {
        User user = loginScreen.getLoggedInUser();
        if (user instanceof Passenger p) {
            passengerDash.setPassenger(p);
            mainLayout.show(mainPanel, "passenger");
        }
    }

    private void showAdminDashboard() {
        adminDash.refresh();
        mainLayout.show(mainPanel, "admin");
    }

    public static void main(String[] args) {
        // Set look and feel to system for better rendering
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.track", new Color(10, 14, 39));
            UIManager.put("ScrollBar.thumb", new Color(60, 70, 100));
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(AirlineGUI::new);
    }
}
