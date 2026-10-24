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
    
    public void logIn(String username, String password) throws IOException {
        List<User> users = userManager.getAllUsers();
        if (username.isBlank() || username == null || password.isBlank() || password == null)
            throw new IllegalArgumentException("One or more input(s) is empty");

        for (User u : users) {
            boolean isUsernameEqual = u.getUsername().equalsIgnoreCase(username);
            boolean isPasswordEqual = PasswordUtils.verifyPassword(password, u.getPassword());
           if (isUsernameEqual && isPasswordEqual) {
                this.userId = u.getUserId();
                this.username = u.getUsername(); 
                this.role = u.getRole();
                // u.logIn(); // Calls the template method on the polymorphic User subclass
                NavigationManager.getInstance().showView(u.getDashboardRoute());
            }
        }
    }
    
    public void logOut() {
        this.userId = null;
        this.username = null;
        this.role = null;
        
        NavigationManager.getInstance().showView(NavigationPage.LOGIN_PAGE);
    }
}