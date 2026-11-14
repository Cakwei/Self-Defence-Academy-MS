package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.ui.AdminDashboard;
import com.cakwei.self.defence.academy.ms.ui.AttendanceOfficerDashboard;
import com.cakwei.self.defence.academy.ms.ui.FacilitiesOfficerDashboard;
import com.cakwei.self.defence.academy.ms.ui.InstructorDashboard;
import com.cakwei.self.defence.academy.ms.ui.LoginPage;
import com.cakwei.self.defence.academy.ms.ui.ManagerDashboard;
import com.cakwei.self.defence.academy.ms.managers.NavigationManager;
import com.cakwei.self.defence.academy.ms.ui.StudentDashboard;
import com.cakwei.self.defence.academy.ms.utils.DatabaseSeeder;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.JFrame;

public class Main {
    void main(String[] args) {
        System.out.println("Starting Application");
        DatabaseSeeder.seedAllIfMissing();
        FlatMacLightLaf.setup(); 
        
        JFrame frame = new JFrame("Self Defence Academy Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Setup CardLayout navigation inside Jframe
        NavigationManager nav = NavigationManager.getInstance();
        nav.init(frame);

        LoginPage LoginPage = new LoginPage();
        
        // Register all available panels
        nav.registerView(NavigationPage.LOGIN_PAGE, LoginPage);
        nav.registerView(NavigationPage.ADMIN_DASHBOARD, new AdminDashboard());
        nav.registerView(NavigationPage.MANAGER_DASHBOARD, new ManagerDashboard());
        nav.registerView(NavigationPage.INSTRUCTOR_DASHBOARD, new InstructorDashboard());
        nav.registerView(NavigationPage.FACILITIES_OFFICER_DASHBOARD, new FacilitiesOfficerDashboard());
        nav.registerView(NavigationPage.ATTENDANCE_OFFICER_DASHBOARD, new AttendanceOfficerDashboard());
        nav.registerView(NavigationPage.STUDENT_DASHBOARD, new StudentDashboard());

        // Set initial page on app first load (windowed for Login/Register)
        nav.showView(NavigationPage.LOGIN_PAGE);
        frame.setVisible(true); 
     }
}
