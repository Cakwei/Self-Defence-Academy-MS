package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.NavigationPage;
import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;

public class NavigationManager {
    private static NavigationManager instance;
    private JFrame mainFrame;
    private final JPanel containerPanel;
    private final CardLayout cardLayout;

    private NavigationManager() {
        this.cardLayout = new CardLayout();
        this.containerPanel = new JPanel(cardLayout);
    }
    
    public static NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    // Connects the NavigationManager to the application main window
    public void init(JFrame frame) {
        this.mainFrame = frame;
        this.mainFrame.setContentPane(containerPanel);
    }
    
    // Registers a view to the container
    public void registerView(NavigationPage name, Component component) {
        if (component instanceof RootPaneContainer rpc) {
            containerPanel.add(rpc.getContentPane(), name);
        } else {
            containerPanel.add(component, name.toString());
        }
    }

    // Switches the visible view to the specified card name
    public void showView(NavigationPage name) {
        cardLayout.show(containerPanel, name.toString());
    }

    public JFrame getMainFrame() {
        return mainFrame;
    }
}

