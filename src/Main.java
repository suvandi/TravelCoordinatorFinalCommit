import model.TripModel;
import view.MainMenu;
import  controller.TravelController;

public class Main {
    public static void main(String[] args){
        //model
        TripModel model = new TripModel();
        //view
        MainMenu mainmenu= new MainMenu();
        //controller constructor
        new TravelController (mainmenu, model);
        //show main menu to user
        mainmenu.setVisible(true);
    }
}
