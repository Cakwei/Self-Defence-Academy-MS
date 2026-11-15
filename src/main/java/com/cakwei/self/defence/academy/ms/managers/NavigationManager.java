package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.NavigationPage;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;

public class NavigationManager {
    private static NavigationManager instance;
    private JFrame mainFrame;
    private final JPanel containerPanel;
    private final CardLayout cardLayout;
    private final Map<NavigationPage, Component> views = new EnumMap<>(NavigationPage.class);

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
        Component target = (component instanceof RootPaneContainer rpc) ? rpc.getContentPane() : component;
        views.put(name, target);
        containerPanel.add(target, name.toString());
    }

    // Switches the visible view to the specified card name
    public void showView(NavigationPage name) {
        cardLayout.show(containerPanel, name.toString());
        if (mainFrame != null) {
            if (name == NavigationPage.LOGIN_PAGE || name == NavigationPage.REGISTER_PAGE) {
                mainFrame.setExtendedState(JFrame.NORMAL);
                Component view = views.get(name);
                Dimension pref = (view != null) ? view.getPreferredSize() : null;
                int w = (pref != null && pref.width > 100) ? pref.width + 24 : 460;
                int h = (pref != null && pref.height > 100) ? pref.height + 40 : 560;
                mainFrame.setSize(w, h);
                mainFrame.setLocationRelativeTo(null);
            } else {
                mainFrame.setResizable(false);
                mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        }
    }

    public JFrame getMainFrame() {
        return mainFrame;
    }
}

