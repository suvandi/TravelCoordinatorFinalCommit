package controller;

import model.TripModel; //data model
import model.InvalidInputException; //user-defined exception handling
import model.DatabaseConnection; //database connection

//import UIs
import view.MainMenu;
import view.AddTrip;
import view.Dashboard;
import view.Transactions;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class TravelController implements ActionListener {
    private final MainMenu mainMenu;
    private final AddTrip addTripFrame;
    private final Dashboard dashboardFrame;
    private final Transactions transactionsFrame;
    private final view.Activities activitiesFrame;
    private final TripModel model;

    public TravelController(MainMenu mainMenu, TripModel model) {
        this.mainMenu = mainMenu;
        this.model = model;

        //instantiate frames
        this.addTripFrame = new AddTrip();
        this.dashboardFrame = new Dashboard();
        this.transactionsFrame = new Transactions();
        this.activitiesFrame = new view.Activities();
        
        //connect listeners up to the controller action loop
        this.mainMenu.registerActionListeners(this);
        this.addTripFrame.registerActionListeners(this);
        this.dashboardFrame.registerActionListeners(this); //listens to dashboard table selections
        this.transactionsFrame.registerActionListeners(this);
        this.activitiesFrame.registerActionListeners(this);
        
        refreshDashboardTable();
        
        //add window listeners to catch native window close 'X' clicks smoothly
        this.addTripFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e){
                mainMenu.setVisible(true);
            }
        });
        this.dashboardFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e){
                mainMenu.setVisible(true);
            }
        });
        this.transactionsFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                refreshDashboardTable();
                dashboardFrame.setVisible(true);
            }
        }); 
        this.activitiesFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                transactionsFrame.setVisible(true);
            }
        });
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            //Main menu navigation
            if (e.getSource() == mainMenu.btnInputUI) {
                mainMenu.setVisible(false); //hide main menu
                addTripFrame.setVisible(true); //open add trip UI
            } 
            else if (e.getSource() == mainMenu.btnDashboardUI) {
                refreshDashboardTable(); //refresh the table grid data first
                mainMenu.setVisible(false); //hide main menu
                dashboardFrame.setVisible(true); //open dashboard UI
            } 
            else if (e.getSource() == mainMenu.btnTransactionsUI) {
                JOptionPane.showMessageDialog(mainMenu, 
                    "Please open the Dashboard and select a trip first.",
                    "Select a Trip", JOptionPane.INFORMATION_MESSAGE);
            }

            //Dashboard View Navigation Triggers
            else if (e.getSource() == dashboardFrame.btnSendToTransactions) {
                int selectedRow = dashboardFrame.tableTrips.getSelectedRow();
                if (selectedRow == -1) {
                    throw new InvalidInputException("Select a trip to manage transactions.");
                }
                String tripIDStr = dashboardFrame.tableModel.getValueAt(selectedRow, 0).toString();
                String tripNameStr = dashboardFrame.tableModel.getValueAt(selectedRow, 1).toString();
                
                transactionsFrame.txtTargetTripID.setText(tripIDStr);
                transactionsFrame.lblActiveTripName.setText(tripNameStr);
                
                dashboardFrame.setVisible(false);
                transactionsFrame.setVisible(true);
            }
            
            else if (e.getSource() == dashboardFrame.btnGenerateReport) {
                int selectedRow = dashboardFrame.tableTrips.getSelectedRow(); 
                if (selectedRow == -1) {
                    throw new InvalidInputException("Select a trip to get summary.");
                }
                //get selected trip ID
                int selectedTripID = Integer.parseInt(dashboardFrame.tableModel.getValueAt(selectedRow, 0).toString());
    
                //pass the ID into the report generator
                generateJasperReport(selectedTripID);
            }

            //delete trips
            else if (e.getSource() == dashboardFrame.btnDeleteTrip) {
                int selectedRow = dashboardFrame.tableTrips.getSelectedRow();
                if (selectedRow == -1) {
                    throw new InvalidInputException("Please select a trip to delete it.");
                }
                
                int selectedTripID = Integer.parseInt(dashboardFrame.tableModel.getValueAt(selectedRow, 0).toString());
                String tripName = dashboardFrame.tableModel.getValueAt(selectedRow, 1).toString();
                
                int confirm = JOptionPane.showConfirmDialog(dashboardFrame, 
                    "Are you sure you want to permanently delete '" + tripName + "' (ID: " + selectedTripID + ") from the database?\nThis will clear all expenses and activities logs connected to it!", 
                    "Confirm Database Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    model.deleteTrip(selectedTripID);
                    JOptionPane.showMessageDialog(dashboardFrame, "Trip deleted successfully!");
                    refreshDashboardTable();
                }
            }

            //back buttons
            else if (e.getSource() == addTripFrame.btnBack) {
                addTripFrame.setVisible(false);
                mainMenu.setVisible(true); //brings user to main menu
            }
            else if (e.getSource() == dashboardFrame.btnBack) {
                dashboardFrame.setVisible(false);
                mainMenu.setVisible(true); //brings user to main menu
            }
            else if (e.getSource() == transactionsFrame.btnBack) {
                transactionsFrame.setVisible(false);
                refreshDashboardTable(); //modified updates
                dashboardFrame.setVisible(true); //send user back to the dashboard list view
            }

            //form for adding a new trip (CREATE)
            
            else if (e.getSource() == addTripFrame.btnSaveTrip) {
                String name = addTripFrame.txtTripName.getText().trim();
                String destination = addTripFrame.txtDestination.getText().trim();
                String budgetStr = addTripFrame.txtBudget.getText().trim();
                String participantStr = addTripFrame.txtParticipantCount.getText().trim();
                
                if (name.isEmpty() || destination.isEmpty() || budgetStr.isEmpty() || participantStr.isEmpty()) {
                    throw new InvalidInputException("Please fill in all fields before saving.");
                }
                
                //destination field cannot have numbers
                if(destination.matches(".*\\d.*")){
                    addTripFrame.txtDestination.setText("");
                    addTripFrame.txtDestination.requestFocus();
                    throw new InvalidInputException("Destination cannot have numbers.");
                }
                
                int participantCount;
                try {
                    participantCount = Integer.parseInt(participantStr);
                } catch (NumberFormatException ex) {
                    addTripFrame.txtParticipantCount.setText(""); 
                    addTripFrame.txtParticipantCount.requestFocus(); 
                    throw new InvalidInputException("Participant tracking requires a whole number.");
                }
                
                if (participantCount < 2) {
                    addTripFrame.txtParticipantCount.setText(""); 
                    addTripFrame.txtParticipantCount.requestFocus(); 
                    throw new InvalidInputException("A trip registration requires a minimum of 2 participants.");
                }
                
                double budget = Double.parseDouble(budgetStr);
                
                model.addTrip(name, destination, budget, participantCount);
                
                JOptionPane.showMessageDialog(addTripFrame, "New trip saved successfully!");
                
                //clear input fields
                addTripFrame.txtTripName.setText("");
                addTripFrame.txtDestination.setText("");
                addTripFrame.txtBudget.setText("");
                addTripFrame.txtParticipantCount.setText("");
                
                //back to main dashboard list after saving
                addTripFrame.setVisible(false);
                refreshDashboardTable();
                dashboardFrame.setVisible(true);
            }

            //trip expense recording
            else if (e.getSource() == transactionsFrame.btnAddExpense) {
                String idStr = transactionsFrame.txtTargetTripID.getText().trim();
                String desc = transactionsFrame.txtExpDescription.getText().trim();
                String amtStr = transactionsFrame.txtExpAmount.getText().trim();
                
                if (idStr.isEmpty() || desc.isEmpty() || amtStr.isEmpty()) {
                    throw new InvalidInputException("Please fill out all details.");
                }
                
                int tripID = Integer.parseInt(idStr);
                double newExpenseAmount = Double.parseDouble(amtStr);
                
                if (newExpenseAmount <= 0) {
                    throw new InvalidInputException("Expense amount must be greater than zero.");
                }
                
                //check whether item breaks the overall trip limit
                double totalBudget = model.getTripBudget(tripID);
                double existingExpenses = model.getExpensesTotal(tripID); //current spent total
                double confirmedActivitiesCost = model.getConfirmedActivitiesTotalCost(tripID);
                
                if ((existingExpenses + confirmedActivitiesCost + newExpenseAmount) > totalBudget) {
                    transactionsFrame.txtExpAmount.setText("");
                    transactionsFrame.txtExpAmount.requestFocus();
                    throw new InvalidInputException("Warning: Budget has been exceeded for this trip.");
                }
                
                model.addExpense(tripID, desc, newExpenseAmount);
                JOptionPane.showMessageDialog(transactionsFrame, "Expense recorded successfully!");
                
                transactionsFrame.txtExpDescription.setText("");
                transactionsFrame.txtExpAmount.setText("");
            }
            
            //View activities and voting
            else if (e.getSource() == transactionsFrame.btnAddActivity) {
                String idStr = transactionsFrame.txtTargetTripID.getText().trim();
                if (idStr.isEmpty()) {
                    throw new InvalidInputException("No active trip found. Please select a trip from the dashboard first.");
                }
                
                int tripID = Integer.parseInt(idStr);
                double currentBudget = model.getTripBudget(tripID);
                String tripName = transactionsFrame.lblActiveTripName.getText();
                
                activitiesFrame.txtTargetTripID.setText(String.valueOf(tripID));
                activitiesFrame.lblActiveTripName.setText(tripName);
                activitiesFrame.lblTotalBudget.setText(String.format("Total Trip Budget: LKR %.2f", currentBudget));
                
                refreshActivitiesView(tripID);
                transactionsFrame.setVisible(false);
                activitiesFrame.setVisible(true);
            }
            
            else if (e.getSource() == activitiesFrame.btnBack) {
                activitiesFrame.setVisible(false);
                transactionsFrame.setVisible(true);
            }
            
            else if (e.getSource() == activitiesFrame.btnAddActivity) {
                String targetTripIDStr = activitiesFrame.txtTargetTripID.getText().trim();
                String activityName = activitiesFrame.txtActivityName.getText().trim();
                String activityCostStr = activitiesFrame.txtActivityCost.getText().trim();

                if (targetTripIDStr.isEmpty() || activityName.isEmpty() || activityCostStr.isEmpty()) {
                    throw new InvalidInputException("Please provide both an activity name and a cost.");
                }
                
                int tripID = Integer.parseInt(targetTripIDStr);
                double activityCost;
                
                try {
                    activityCost = Double.parseDouble(activityCostStr);
                } catch (NumberFormatException ex) {
                    activitiesFrame.txtActivityCost.setText("");
                    activitiesFrame.txtActivityCost.requestFocus();
                    throw new InvalidInputException("Activity cost must be a numerical value (e.g., 2500 or 1500.50).");
                }
                
                if (activityCost < 0) {
                    activitiesFrame.txtActivityCost.setText("");
                    activitiesFrame.txtActivityCost.requestFocus();
                    throw new InvalidInputException("Activity cost cannot be a negative value.");
                }
                
                //activity name should be under 50 characters
                if (activityName.length() > 50) {
                    throw new InvalidInputException("Activity name is too long! Please keep it under 50 characters.");
                }
                
                model.addActivity(tripID, activityName, activityCost);
                JOptionPane.showMessageDialog(activitiesFrame, "Activity suggestion added to the pool!");
                
                activitiesFrame.txtActivityName.setText("");
                activitiesFrame.txtActivityCost.setText("");
                refreshActivitiesView(tripID);
            }
            
            else if (e.getSource() == activitiesFrame.btnVoteActivity) {
                String selectedItem = (String) activitiesFrame.comboActivities.getSelectedItem();
                if (selectedItem == null) {
                    throw new InvalidInputException("There are no activities available to vote for yet.");
                }
                
                int activityID = Integer.parseInt(selectedItem.split("\\|")[0].replace("ID:", "").trim());
                int tripID = Integer.parseInt(activitiesFrame.txtTargetTripID.getText().trim());
                
                int maxParticipants = model.getTripParticipants(tripID);
                ResultSet rs = model.getActivityDetails(activityID);
                
                if (rs.next()) {
                    int currentVotes = rs.getInt("votes");
                    double activityCost = rs.getDouble("activityCost");
                    
                    if (currentVotes >= maxParticipants) {
                        throw new InvalidInputException("This activity has already been locked and fully confirmed by all members.");
                    }
                    
                    if (currentVotes + 1 == maxParticipants) {
                        double currentConfirmedTotal = model.getConfirmedActivitiesTotalCost(tripID);
                        double totalBudget = model.getTripBudget(tripID);
                        
                        if (currentConfirmedTotal + activityCost > totalBudget) {
                            throw new InvalidInputException("Vote rejected! Confirming this activity pushes the group past the total LKR " + totalBudget + " budget ceiling.");
                        }
                    }
                    
                    model.voteForActivity(activityID);
                    JOptionPane.showMessageDialog(activitiesFrame, "Vote cast successfully!");
                    refreshActivitiesView(tripID);
                }
                rs.close();
            }

            //delete activities
            else if (e.getSource() == activitiesFrame.btnDeleteActivity) {
                String selectedItem = (String) activitiesFrame.comboActivities.getSelectedItem();
                if (selectedItem == null) {
                    throw new InvalidInputException("There are no custom activities selected to delete.");
                }
                
                int activityID = Integer.parseInt(selectedItem.split("\\|")[0].replace("ID:", "").trim());
                int tripID = Integer.parseInt(activitiesFrame.txtTargetTripID.getText().trim());
                
                int confirm = JOptionPane.showConfirmDialog(activitiesFrame, 
                    "Are you sure you want to drop this activity suggestion from the pool?", 
                    "Confirm Activity Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    model.deleteActivity(activityID);
                    JOptionPane.showMessageDialog(activitiesFrame, "Activity deleted successfully!");
                    refreshActivitiesView(tripID);
                }
            }
            
        //error handling  
        } catch (InvalidInputException ex) { 
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Notice", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) { 
            JOptionPane.showMessageDialog(null, "Prices and budgets should not contain letters.", "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) { 
            JOptionPane.showMessageDialog(null, "A system error occurred while updating data. Please try again. " + ex.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //sync the live table rows and the voting dropdown select element
    private void refreshActivitiesView(int tripID) {
        try {
            activitiesFrame.tableModel.setRowCount(0);
            activitiesFrame.comboActivities.removeAllItems();

            ResultSet rs = model.getActivitiesForTrip(tripID);
            while (rs.next()) {
                int id = rs.getInt("activityID");
                String name = rs.getString("activityName");
                double cost = rs.getDouble("activityCost");
                int votes = rs.getInt("votes");

                //ID, Name, Cost, Votes
                activitiesFrame.tableModel.addRow(new Object[]{id, name, cost, votes});
                activitiesFrame.comboActivities.addItem("ID: " + id + " | " + name + " (LKR " + cost + ")");
            }
            rs.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(activitiesFrame, "Error loading activities data grid: " + ex.getMessage());
        }
    }

    //read and synchronize table views (READ)
    private void refreshDashboardTable() {
        try {
            dashboardFrame.tableModel.setRowCount(0);
            ResultSet rs = model.getAllTrips();
            while (rs.next()) {
                dashboardFrame.tableModel.addRow(new Object[]{
                    rs.getInt("tripID"),
                    rs.getString("tripName"),
                    rs.getString("destination"),
                    rs.getDouble("budget")
                });
            }
            rs.close();
        } catch (SQLException ex) {
            ex.printStackTrace(); 
        }
    }

    //jasper report generation 
    private void generateJasperReport(int tripID) {
    try {
        java.sql.Connection conn = DatabaseConnection.getConnection();
        
        // 1. Load the pre-compiled .jasper file
        // Ensure TravelReport.jasper is in your project resources/ folder
        java.io.File reportFile = new java.io.File("reports/TravelReport.jasper");
        
        if (!reportFile.exists()) {
            throw new Exception("Report file not found! Ensure TravelReport.jasper is in the resources folder.");
        }
        java.io.InputStream reportStream = new java.io.FileInputStream(reportFile);
        // 2. Load the report object directly
        net.sf.jasperreports.engine.JasperReport jasperReport = 
            (net.sf.jasperreports.engine.JasperReport) net.sf.jasperreports.engine.util.JRLoader.loadObject(reportStream);
        
        // 3. Create parameters
        java.util.Map<String, Object> parameters = new java.util.HashMap<>();
        parameters.put("tripID", tripID);
        
        // 4. Fill the report using the pre-compiled layout
        net.sf.jasperreports.engine.JasperPrint print = 
            net.sf.jasperreports.engine.JasperFillManager.fillReport(jasperReport, parameters, conn);
        
        // 5. Display the viewer
        net.sf.jasperreports.view.JasperViewer.viewReport(print, false);
            
    } catch (Exception ex) {
        // Print the full stack trace to the NetBeans output console for debugging
        ex.printStackTrace(); 
        JOptionPane.showMessageDialog(null, "Could not open the report engine: " + ex.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
    }
}
}