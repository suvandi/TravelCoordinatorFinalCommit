package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;

public class Dashboard extends JFrame {
    //add tables to view records 
    public JTable tableTrips;
    public DefaultTableModel tableModel;
    public JButton btnSendToTransactions;
    public JButton btnBack; 
    public JButton btnGenerateReport;
    public JButton btnDeleteTrip;

    public Dashboard() {
        //set properties
        setTitle("TrailMix: Active Group Tracking");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //close only this UI 
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //setup data table grid
        String[] columns = {"Trip ID", "Trip Name", "Destination", "Total Budget"};
        tableModel = new DefaultTableModel(columns, 0);
        tableTrips = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(tableTrips);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); 
        
        btnBack = new JButton("Back to Main Menu");
        btnBack.setFont(new Font("Arial", Font.BOLD, 13));
        btnBack.setBackground(new Color(189, 195, 199));// gray
        bottomPanel.add(btnBack);
        
        btnGenerateReport = new JButton("Print Trip Summary");
        btnGenerateReport.setFont(new Font("Arial", Font.BOLD, 13));
        btnGenerateReport.setBackground(new Color(52, 152, 219)); // blue
        btnGenerateReport.setForeground(Color.BLACK);
        bottomPanel.add(btnGenerateReport);
        
        btnDeleteTrip = new JButton("Delete Selected Trip");
        btnDeleteTrip.setFont(new Font("Arial", Font.BOLD, 13));
        btnDeleteTrip.setBackground(new Color(231, 76, 60)); // Red
        btnDeleteTrip.setForeground(Color.WHITE);
        bottomPanel.add(btnDeleteTrip);
        
        btnSendToTransactions = new JButton("Manage Transactions");
        btnSendToTransactions.setFont(new Font("Arial", Font.BOLD, 13));
        btnSendToTransactions.setBackground(new Color(241, 196, 15)); //yellow
        bottomPanel.add(btnSendToTransactions); 
        
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void registerActionListeners(ActionListener listener) {
        btnSendToTransactions.addActionListener(listener);
        btnBack.addActionListener(listener); 
        btnGenerateReport.addActionListener(listener);
        btnDeleteTrip.addActionListener(listener);
    }
}