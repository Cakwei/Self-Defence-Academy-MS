package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.ui.AdminDashboard;
import com.cakwei.self.defence.academy.ms.ui.FacilitiesOfficerDashboard;
import com.cakwei.self.defence.academy.ms.ui.InstructorDashboard;
import com.cakwei.self.defence.academy.ms.ui.LoginPage;
import com.cakwei.self.defence.academy.ms.ui.ManagerDashboard;
import com.cakwei.self.defence.academy.ms.managers.NavigationManager;
import com.cakwei.self.defence.academy.ms.ui.RegisterPage;
import com.cakwei.self.defence.academy.ms.ui.StudentDashboard;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.JFrame;

public class Main {
    void main(String[] args) {
        System.out.println("Starting Application");
        FlatMacLightLaf.setup(); 
        
        JFrame frame = new JFrame("Self Defence Academy Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Setup CardLayout navigation inside Jframe
        NavigationManager nav = NavigationManager.getInstance();
        nav.init(frame);

        LoginPage LoginPage = new LoginPage();
        LoginPage.setSize(200, 350);
        
        RegisterPage RegisterPage = new RegisterPage();
        RegisterPage.setSize(200, 350);
        
        // Register all available panels
        nav.registerView(NavigationPage.LOGIN_PAGE, LoginPage);
        // Temporary Addition Only
        // nav.registerView(NavigationPage.REGISTER_PAGE, RegisterPage);
        nav.registerView(NavigationPage.ADMIN_DASHBOARD, new AdminDashboard());
        nav.registerView(NavigationPage.MANAGER_DASHBOARD, new ManagerDashboard());
        nav.registerView(NavigationPage.INSTRUCTOR_DASHBOARD, new InstructorDashboard());
        // nav.registerView(NavigationPage.FINANCE_OFFICER_DASHBOARD, new FinanceOfficerPanel());
        nav.registerView(NavigationPage.FACILITIES_OFFICER_DASHBOARD, new FacilitiesOfficerDashboard());
        nav.registerView(NavigationPage.STUDENT_DASHBOARD, new StudentDashboard());

        // Set initial page on app first load
        // nav.showView(NavigationPage.REGISTER_PAGE);

        // App settings
        frame.pack();
        frame.setLocationRelativeTo(null);
        // frame.setExtendedState(JFrame.MAXIMIZED_BOTH); 
        frame.setVisible(true); 
     }
}
