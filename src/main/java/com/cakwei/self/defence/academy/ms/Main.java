package com.cakwei.self.defence.academy.ms;
import com.cakwei.self.defence.academy.ms.ui.LoginPage;
import com.cakwei.self.defence.academy.ms.ui.ManagerDashboard;
import com.google.gson.Gson;
import javax.swing.JFrame;

public class Main {
     void main(String[] args) {
        System.out.println("Starting Application");
          JFrame frame = new JFrame("Application Title");
                ManagerDashboard lp = new ManagerDashboard();
                // 3. Attach your designed panel to the window
                frame.setContentPane(lp.getContentPane()); 
                
                // 4. Configure window behavior
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
                frame.pack(); // Sizes the window to fit the components
                frame.setLocationRelativeTo(null); // Centers the window
                frame.setTitle("Self Defence Academy Management System");
                // 5. Reveal the window
                frame.setVisible(true); 



         // System.out.println(gson.toJson(a));
     }
}
