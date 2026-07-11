package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    //single instance of databse connection
    private static Connection connection= null; 
    
    //private constructor to stop other classes from creating a new instance of the db connection
    private DatabaseConnection(){}
    
    //public methods to activate the database connection
    public static Connection getConnection(){
        if(connection== null){
            try{
                //config details 
                String url = "jdbc:mysql://localhost:3306/traveldb";
                String user= "root";
                String password= "";
                
                //load driver class
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection= DriverManager.getConnection(url, user, password);
                System.out.println("Database connected successfully!");
            } catch (ClassNotFoundException e){
                System.out.println("MySQL driver not found!");  
            } catch (SQLException e){
                System.out.println("Database connection failed!");
            }
        }
        return connection;
    }
}
