package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainMenu extends JFrame{
    //buttons to open different UIs
    public JButton btnInputUI, btnDashboardUI, btnTransactionsUI;

    public MainMenu(){
        //set UI properties
        setTitle("TrailMix: Main Navigation");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 1, 10, 10));

        btnInputUI= new JButton("1. Plan a new trip");
        btnDashboardUI= new JButton("2. View live dashboard");
        btnTransactionsUI= new JButton("3. Add expenses and activities");

        //button font styles
        btnInputUI.setFont(new Font("Arial", Font.BOLD, 14));
        btnDashboardUI.setFont(new Font("Arial", Font.BOLD, 14));
        btnTransactionsUI.setFont(new Font("Arial", Font.BOLD, 14));

        add(btnInputUI);
        add(btnDashboardUI);
        add(btnTransactionsUI);
    }
        //connecting UI components to control layer
        public void registerActionListeners(ActionListener listener){
        btnInputUI.addActionListener(listener);
        btnDashboardUI.addActionListener(listener);
        btnTransactionsUI.addActionListener(listener);
    }
}