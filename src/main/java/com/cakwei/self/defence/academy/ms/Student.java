package com.cakwei.self.defence.academy.ms;

public class Student extends User {

    public Student(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.STUDENT, createdAt);
    }

    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.STUDENT_DASHBOARD;
    }
}
