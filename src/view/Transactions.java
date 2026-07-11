package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class Transactions extends JFrame {
    //UI input components
    public JTextField txtExpDescription, txtExpAmount, txtActivityName, txtTargetTripID;
    public JButton btnAddExpense, btnAddActivity, btnVoteActivity, btnGenerateReport;
    public JButton btnBack;
    public JLabel lblActiveTripName;

    public Transactions() {
        setTitle("TrailMix: Trip Management");
        setSize(500, 530);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //closes only transactions UI
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel centerContainer = new JPanel(new GridLayout(3, 1, 10, 10));
        centerContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        //data from dashboard gets displayed
        JPanel panelContext = new JPanel(new GridLayout(2, 1));
        panelContext.setBorder(BorderFactory.createTitledBorder("Current Trip Selection"));
        lblActiveTripName = new JLabel("Select a trip from the dashboard to get started!", SwingConstants.CENTER);
        lblActiveTripName.setForeground(new Color(155, 89, 182)); //purple
        
        JPanel panelFields = new JPanel(new FlowLayout());
        panelFields.add(new JLabel("Selected Trip ID:"));
        txtTargetTripID = new JTextField(8);
        txtTargetTripID.setEditable(false); //forces user to pass data from Dashboard making it read only.
        panelFields.add(txtTargetTripID);
        panelContext.add(lblActiveTripName);
        panelContext.add(panelFields);
        
        //sub-form to enter cost details
        JPanel panelExpense = new JPanel(new GridLayout(3, 1, 5, 5));
        panelExpense.setBorder(BorderFactory.createTitledBorder("Record Group Expenses"));
        txtExpDescription = new JTextField("Item Description (e.g., Hotel)");
        txtExpAmount = new JTextField("Cost Amount ($)");
        btnAddExpense = new JButton("Add Expense");
        panelExpense.add(txtExpDescription);
        panelExpense.add(txtExpAmount);
        panelExpense.add(btnAddExpense);
        
        //trip activities and jasper reports
        JPanel panelActions = new JPanel(new GridLayout(1, 1, 5, 5));
        panelActions.setBorder(BorderFactory.createTitledBorder("Trip Activities & Voting"));
        
        txtActivityName = new JTextField();
        btnVoteActivity = new JButton();
        btnGenerateReport = new JButton();
        
        btnAddActivity = new JButton("Open Activities & Voting Dashboard");
        btnAddActivity.setFont(new Font("Arial", Font.BOLD, 14));
        btnAddActivity.setBackground(new Color(155, 89, 182)); //purple
        btnAddActivity.setForeground(Color.WHITE);
       
        panelActions.add(btnAddActivity);
        centerContainer.add(panelContext);
        centerContainer.add(panelExpense);
        centerContainer.add(panelActions);
        add(centerContainer, BorderLayout.CENTER);

        //back button
        JPanel panelNavigation = new JPanel(new GridLayout(1, 1));
        panelNavigation.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        btnBack = new JButton("Back to Dashboard");
        btnBack.setFont(new Font("Arial", Font.BOLD, 13));
        btnBack.setBackground(new Color(189, 195, 199)); //gray
        panelNavigation.add(btnBack);
        add(panelNavigation, BorderLayout.SOUTH);
    }

    public void registerActionListeners(ActionListener listener) {
        btnAddExpense.addActionListener(listener);
        btnAddActivity.addActionListener(listener);
        btnVoteActivity.addActionListener(listener);
        btnGenerateReport.addActionListener(listener);
        btnBack.addActionListener(listener);
    }
}