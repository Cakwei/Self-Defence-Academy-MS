package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.managers.UserManager;
import com.cakwei.self.defence.academy.ms.managers.NavigationManager;
import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import java.io.IOException;
import java.util.List;


// Singleton class session
public class Session {
    private static Session instance;
    
    private String userId, username;
    private Role role;
    
    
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
                this.userId = u.getUserId();
                this.username = u.getUsername(); 
                this.role = u.getRole();
                // u.logIn(); // Calls the template method on the polymorphic User subclass
                NavigationManager.getInstance().showView(u.getDashboardRoute());
                return true;
            }
        }
        return false;
    }
    
    public void logOut() {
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
    }
}