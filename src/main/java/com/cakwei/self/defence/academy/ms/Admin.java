package com.cakwei.self.defence.academy.ms;

public class Admin extends User {

    public Admin(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.ADMIN, createdAt);
    }

    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.ADMIN_DASHBOARD;
    }
}
