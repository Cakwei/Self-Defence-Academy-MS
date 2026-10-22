package com.cakwei.self.defence.academy.ms;

public class Manager extends User {

    public Manager(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.MANAGER, createdAt);
    }

  
    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.MANAGER_DASHBOARD;
    }
}