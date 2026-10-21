package com.cakwei.self.defence.academy.ms;

public class AttendanceOfficer extends User {

    public AttendanceOfficer(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.ATTENDANCE_OFFICER, createdAt);
    }

    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.ATTENDANCE_OFFICER_DASHBOARD;
    }
}
