package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.UserManager;
import com.cakwei.self.defence.academy.ms.managers.NavigationManager;
import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AWTEvent;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.io.IOException;
import java.util.List;


// Singleton class session
public class Session {
    public static final int INACTIVITY_TIMEOUT_MS = 15 * 60 * 1000;
    private static Session instance;
    
    private String userId, username;
    private Role role;
    private Timer inactivityTimer;
    private AWTEventListener activityListener;
    
    
    private final UserManager userManager = new UserManager();
    
    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }
    
    public boolean logIn(String username, String password) throws IOException, IllegalArgumentException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }

        List<User> users = userManager.getAllUsers();
        for (User u : users) {
            boolean isUsernameEqual = u.getUsername().equalsIgnoreCase(username.trim());
            boolean isPasswordEqual = PasswordUtils.verifyPassword(password, u.getPassword());
            if (isUsernameEqual && isPasswordEqual) {
                setCurrentUser(u.getUserId(), u.getUsername(), u.getRole());
                // u.logIn(); // Calls the template method on the polymorphic User subclass
                NavigationManager.getInstance().showView(u.getDashboardRoute());
                return true;
            }
        }
        return false;
    }
    
    public void logOut() {
        stopInactivityMonitor();
        this.userId = null;
        this.username = null;
        this.role = null;
        
        NavigationManager.getInstance().showView(NavigationPage.LOGIN_PAGE);
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public boolean isLoggedIn() {
        return userId != null && username != null;
    }

    public void setCurrentUser(String userId, String username, Role role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        startInactivityMonitor();
    }

    private void startInactivityMonitor() {
        if (GraphicsEnvironment.isHeadless() || !isLoggedIn()) {
            return;
        }
        stopInactivityMonitor();
        inactivityTimer = new Timer(INACTIVITY_TIMEOUT_MS, e -> {
            if (isLoggedIn()) {
                logOut();
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        null,
                        "You have been logged out due to inactivity.",
                        "Session Expired",
                        JOptionPane.WARNING_MESSAGE
                ));
            }
        });
        inactivityTimer.setRepeats(false);
        inactivityTimer.start();

        activityListener = event -> {
            if (inactivityTimer != null && isLoggedIn()) {
                inactivityTimer.restart();
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(
                activityListener,
                AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK
        );
    }

    private void stopInactivityMonitor() {
        if (inactivityTimer != null) {
            inactivityTimer.stop();
            inactivityTimer = null;
        }
        if (activityListener != null && !GraphicsEnvironment.isHeadless()) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(activityListener);
            activityListener = null;
        }
    }
}