package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class AddTrip extends JFrame {
    // Text fields to add trip details
    public JTextField txtTripName, txtDestination, txtBudget, txtParticipantCount;
    public JButton btnSaveTrip, btnBack;

    public AddTrip() {
        setTitle("TrailMix: Register Group Trip");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(new JLabel("Trip Name:"));
        txtTripName = new JTextField();
        mainPanel.add(txtTripName);

        mainPanel.add(new JLabel("Destination:"));
        txtDestination = new JTextField();
        mainPanel.add(txtDestination);

        mainPanel.add(new JLabel("Allocated Budget ($):"));
        txtBudget = new JTextField();
        mainPanel.add(txtBudget);

        mainPanel.add(new JLabel("No. of Participants:"));
        txtParticipantCount = new JTextField();
        mainPanel.add(txtParticipantCount);

        //back button
        btnBack = new JButton("Back to Menu");
        btnBack.setBackground(new Color(189, 195, 199)); // gray
        mainPanel.add(btnBack);

        //save button
        btnSaveTrip = new JButton("Save Trip");
        btnSaveTrip.setBackground(new Color(46, 204, 113)); // green
        btnSaveTrip.setForeground(Color.WHITE);
        mainPanel.add(btnSaveTrip);

        add(mainPanel);
    }

    public void registerActionListeners(ActionListener listener) {
        btnSaveTrip.addActionListener(listener);
        btnBack.addActionListener(listener);
    }
}