package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;

public class Activities extends JFrame {
    //UI components for activities control
    public JTextField txtActivityName, txtTargetTripID, txtActivityCost;
    public JComboBox<String> comboActivities;
    public JButton btnAddActivity, btnVoteActivity, btnDeleteActivity, btnBack;
    public JLabel lblActiveTripName, lblTotalBudget;
    public JTable tableActivities;
    public DefaultTableModel tableModel;

    public Activities() {
        setTitle("TrailMix: Trip Activities and Voting");
        setSize(550, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //isplays selected trip, ID, total budget
        JPanel panelContext = new JPanel(new GridLayout(3, 1));
        panelContext.setBorder(BorderFactory.createTitledBorder("Current Trip Context"));
        
        lblActiveTripName = new JLabel("Active Trip: ", SwingConstants.CENTER);
        lblActiveTripName.setFont(new Font("Arial", Font.BOLD, 14));
        lblActiveTripName.setForeground(new Color(155, 89, 182)); // Purple
        
        lblTotalBudget = new JLabel("Total Trip Budget: $ 0.00", SwingConstants.CENTER);
        lblTotalBudget.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotalBudget.setForeground(new Color(39, 174, 96)); // Green

        JPanel panelFields = new JPanel(new FlowLayout());
        panelFields.add(new JLabel("Trip ID:"));
        txtTargetTripID = new JTextField(5);
        txtTargetTripID.setEditable(false);
        panelFields.add(txtTargetTripID);

        panelContext.add(lblActiveTripName);
        panelContext.add(lblTotalBudget);
        panelContext.add(panelFields);

        //live activity table to see descriptions and vote counts
        String[] columns = {"Activity ID", "Activity Name", "Cost ($)", "Current Votes"};
        tableModel = new DefaultTableModel(columns, 0);
        tableActivities = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableActivities);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Suggested Activities & Live Vote Standings"));

        //interaction Panels container
        JPanel panelControls = new JPanel(new GridLayout(2, 1, 5, 5));

        //suggest a new activity
        JPanel panelAdd = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAdd.setBorder(BorderFactory.createTitledBorder("Suggest a New Group Activity"));
        txtActivityName = new JTextField(15);
        txtActivityCost= new JTextField(8);
        btnAddActivity = new JButton("Add Activity");
        panelAdd.add(new JLabel("Name:"));
        panelAdd.add(txtActivityName);
        panelAdd.add(new JLabel("Cost ($):"));
        panelAdd.add(txtActivityCost);
        panelAdd.add(btnAddActivity);
        
        //cast a vote through dropdown menu
        JPanel panelVote = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelVote.setBorder(BorderFactory.createTitledBorder("Cast Your Vote (Dropdown Selection)"));
        comboActivities = new JComboBox<>();
        comboActivities.setPreferredSize(new Dimension(220, 25));
        btnVoteActivity = new JButton("Upvote Activity");
        
        btnDeleteActivity = new JButton("Delete Activity");
        btnDeleteActivity.setBackground(new Color(231, 76, 60)); // Red
        btnDeleteActivity.setForeground(Color.WHITE);
        
        panelVote.add(comboActivities);
        panelVote.add(btnVoteActivity);
        panelVote.add(btnDeleteActivity);

        panelControls.add(panelAdd);
        panelControls.add(panelVote);

        //assemble central components
        JPanel panelCenterContainer = new JPanel(new BorderLayout());
        panelCenterContainer.add(scrollPane, BorderLayout.CENTER);
        panelCenterContainer.add(panelControls, BorderLayout.SOUTH);

        add(panelContext, BorderLayout.NORTH);
        add(panelCenterContainer, BorderLayout.CENTER);

        //bottom navigation bar
        JPanel panelNavigation = new JPanel(new GridLayout(1, 1));
        panelNavigation.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btnBack = new JButton("Back to Transactions");
        btnBack.setFont(new Font("Arial", Font.BOLD, 13));
        btnBack.setBackground(new Color(189, 195, 199)); // Gray
        panelNavigation.add(btnBack);
        
        add(panelNavigation, BorderLayout.SOUTH);
    }

    public void registerActionListeners(ActionListener listener) {
        btnAddActivity.addActionListener(listener);
        btnVoteActivity.addActionListener(listener);
        btnDeleteActivity.addActionListener(listener);
        btnBack.addActionListener(listener);
    }
}

