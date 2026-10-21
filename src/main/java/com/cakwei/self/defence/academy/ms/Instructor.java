package com.cakwei.self.defence.academy.ms;

public class Instructor extends User {

    public Instructor(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.INSTRUCTOR, createdAt);
    }

    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.INSTRUCTOR_DASHBOARD;
    }
}
