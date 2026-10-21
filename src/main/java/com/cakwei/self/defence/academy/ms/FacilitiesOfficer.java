package com.cakwei.self.defence.academy.ms;

public class FacilitiesOfficer extends User {

    public FacilitiesOfficer(String userId, String username, String email, String password, String createdAt) {
        super(userId, username, email, password, Role.FACILITIES_OFFICER, createdAt);
    }
    
    @Override
    public NavigationPage getDashboardRoute() {
        return NavigationPage.FACILITIES_OFFICER_DASHBOARD;
    }
}
