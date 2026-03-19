package kpi;
import kpi.Services.CsvDataService;
import kpi.Services.Fleet;
import kpi.UI.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        Fleet fleet = new Fleet();
        CsvDataService csvService = new CsvDataService("src/main/resources/fleet.csv");

        ConsoleMenu menu = new ConsoleMenu(fleet, csvService);
        menu.start();
    }
}