package model;
public class InvalidInputException extends Exception{
    //constructor that accepts a custom error message
    public InvalidInputException(String message){
        super(message);
    }
}
