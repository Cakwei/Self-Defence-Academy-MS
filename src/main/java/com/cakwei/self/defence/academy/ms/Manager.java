package com.cakwei.self.defence.academy.ms;

public class Manager extends User {

    public Manager(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.MANAGER, createdAt);
    }

    @Override
    protected void onLoginSuccess() {
        // TODO: Implement Manager-specific post-login setup
    }

    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.MANAGER_DASHBOARD;
    }

    public void viewStaffReport() {
        // TODO: Implement view staff report
    }

    public void searchStaffReport() {
        // TODO: Implement search staff report
    }

    public void viewRevenueReport() {
        // TODO: Implement view revenue report
    }

    public void searchRevenueReport() {
        // TODO: Implement search revenue report
    }
}
