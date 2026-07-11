package model;
import java.sql.*;

public class TripModel {
    
    //add a new trip (CREATE)
    public void addTrip(String name, String destination, double budget, int participantCount) throws SQLException {
        String query = "INSERT INTO trips (tripName, destination, budget, participantCount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setString(1, name);
            pst.setString(2, destination);
            pst.setDouble(3, budget);
            pst.setInt(4, participantCount);
            pst.executeUpdate();
        }
    }
    
    //displays all trips on the dashboard table (READ)
    public ResultSet getAllTrips() throws SQLException {
        String query = "SELECT * FROM trips";
        Statement st = DatabaseConnection.getConnection().createStatement();
        return st.executeQuery(query); 
    }
    
    //insert an expense under a specific trip (CREATE)
    public void addExpense(int tripID, String description, double amount) throws SQLException {
        String query = "INSERT INTO expenses (tripID, description, amount) VALUES(?, ?, ?)";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, tripID);
            pst.setString(2, description);
            pst.setDouble(3, amount);
            pst.executeUpdate();
        }
    }
    
    //suggest a new group activity for voting (CREATE)
    public void addActivity(int tripID, String activityName, double activityCost) throws SQLException {
        String query = "INSERT INTO activities (tripID, activityName, activityCost, votes) VALUES (?, ?, ?, 0)";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, tripID);
            pst.setString(2, activityName);
            pst.setDouble(3, activityCost);
            pst.executeUpdate();
        }
    }
    
    //increase vote counts for an activity (UPDATE)
    public void voteForActivity(int activityID) throws SQLException {
        String query = "UPDATE activities SET votes = votes + 1 WHERE activityID = ?";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, activityID);
            pst.executeUpdate();
        }
    }
    
    //delete an activity from the database (DELETE)
    public void deleteActivity(int activityID) throws SQLException {
        String query = "DELETE FROM activities WHERE activityID = ?";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, activityID);
            pst.executeUpdate();
        }
    }
    
    //deletes an entire trip using its tripID (DELETE)
    public void deleteTrip(int tripID) throws SQLException {
        String query = "DELETE FROM trips WHERE tripID = ?";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, tripID);
            pst.executeUpdate();
        }
    }
    
    //get total budget limit of a specific trip
    public double getTripBudget(int tripID) throws SQLException {
        String query = "SELECT budget FROM trips WHERE tripID = ?";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, tripID);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("budget");
                }
            }
        }
        return 0.0;
    }
    
    //get total participant count of a single trip
    public int getTripParticipants(int tripID) throws SQLException {
        String query = "SELECT participantCount FROM trips WHERE tripID = ?";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, tripID);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("participantCount");
                }
            }
        }
        return 0;
    }
    
    //get all proposed activities with live votes for a specific trip ID
    public ResultSet getActivitiesForTrip(int tripID) throws SQLException {
        String query = "SELECT activityID, activityName, votes, activityCost FROM activities WHERE tripID = ?";
        PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query);
        pst.setInt(1, tripID);
        return pst.executeQuery();
    }
    
    //get total cost of all confirmed activities
    public double getConfirmedActivitiesTotalCost(int tripID) throws SQLException {
        int maxVotes = getTripParticipants(tripID);
        String query = "SELECT SUM(activityCost) AS totalFromConfirmed FROM activities WHERE tripID = ? AND votes >= ?";
        try (PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query)) {
            pst.setInt(1, tripID);
            pst.setInt(2, maxVotes);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("totalFromConfirmed");
                }
            }
        }
        return 0.0;
    }
    
    //get running total of all standard recorded group expenses for a specific trip
    public double getExpensesTotal(int tripID) throws SQLException {
        String query = "SELECT SUM(amount) AS total_spent FROM expenses WHERE tripID = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, tripID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_spent");
                }
            }
        }
        return 0.0;
    }
    
    //get all details of one activity
    public ResultSet getActivityDetails(int activityID) throws SQLException {
        String query = "SELECT * FROM activities WHERE activityID = ?";
        PreparedStatement pst = DatabaseConnection.getConnection().prepareStatement(query);
        pst.setInt(1, activityID);
        return pst.executeQuery();
    }
}