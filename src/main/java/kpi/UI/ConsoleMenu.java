package kpi.UI;
import kpi.Models.Car;
import kpi.Models.Manufacturer;
import kpi.Services.DataService;
import kpi.Services.Fleet;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final Fleet fleet;
    private final DataService dataService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(Fleet fleet, DataService dataService) {
        this.fleet = fleet;
        this.dataService = dataService;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n========= Fleet Management System =========");
            System.out.println("1. Create New Car");
            System.out.println("2. Show Fleet Info");
            System.out.println("3. Drive a Car");
            System.out.println("4. Refuel Options");
            System.out.println("5. Export to CSV");
            System.out.println("6. Import from CSV");
            System.out.println("0. Exit");
            System.out.print("Selection: ");

            try {
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1" -> createCar();
                    case "2" -> listCars();
                    case "3" -> driveCar();
                    case "4" -> refuelMenu();
                    case "5" -> exportMenu();
                    case "6" -> loadData();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Critical Error: " + e.getMessage());
            }
        }
    }

    private void createCar() {
        try {
            System.out.print("Enter Car ID (Integer): ");
            int id = Integer.parseInt(scanner.nextLine());

            if (fleet.findById(id) != null) {
                System.out.println("Error: Car with ID " + id + " already exists in the current session!");
                return;
            }

            System.out.print("Enter Model: ");
            String model = scanner.nextLine();
            System.out.print("Enter Engine Volume (e.g., 2.0): ");
            double volume = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Tank Capacity (Liters): ");
            double tank = Double.parseDouble(scanner.nextLine());

            Manufacturer m = new Manufacturer(1, "UserDefined", "Ukraine");
            fleet.addCar(new Car(id, m, model, volume, tank));
            System.out.println("Car successfully added to fleet!");
        } catch (NumberFormatException e) {
            System.out.println("Input error: Please enter valid numbers for ID, volume, and tank.");
        }
    }

    private void listCars() {
        List<Car> cars = fleet.getCars();
        if (cars.isEmpty()) {
            System.out.println("The fleet is currently empty.");
            return;
        }

        fleet.sortByMileage();
        System.out.println("\n--- Current Fleet List ---");
        for (Car c : cars) {
            System.out.printf("ID: %d | Model: %-10s | Consumpt: %.1f L/100km | Fuel: %.1f/%.1f L | Mileage: %.1f km\n",
                    c.getId(), c.getModel(), c.getConsumptionPer100Km(),
                    c.getCurrentFuel(), c.getFuelCapacity(), c.getMileage());
        }
    }

    private void driveCar() {
        System.out.print("Enter Car ID to drive: ");
        int id = Integer.parseInt(scanner.nextLine());
        Car car = fleet.findById(id);

        if (car == null) {
            System.out.println("Car not found.");
            return;
        }

        System.out.print("Enter distance to travel (km): ");
        double distance = Double.parseDouble(scanner.nextLine());
        car.drive(distance); // Логіка повідомлень вже всередині методу drive
    }

    private void refuelMenu() {
        System.out.print("Enter Car ID to refuel: ");
        int id = Integer.parseInt(scanner.nextLine());
        Car car = fleet.findById(id);

        if (car == null) {
            System.out.println("Car not found.");
            return;
        }

        System.out.println("1. Refuel specific amount\n2. Refuel to full tank");
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            System.out.print("Enter liters: ");
            double liters = Double.parseDouble(scanner.nextLine());
            double added = car.refuel(liters);
            System.out.printf("Successfully added %.1f liters.\n", added);
        } else if (choice.equals("2")) {
            double added = car.refuelToFull();
            System.out.printf("Filled to full. Added %.1f liters.\n", added);
        } else {
            System.out.println("Invalid refueling option.");
        }
    }

    private void exportMenu() {
        try {
            List<Car> currentFleet = fleet.getCars();
            if (currentFleet.isEmpty()) {
                System.out.println("Nothing to export. Fleet is empty.");
                return;
            }

            Manufacturer tempM = new Manufacturer(0, "Temp", "None");
            List<Car> existingInFile = dataService.importData(tempM);

            for (Car newCar : currentFleet) {
                boolean alreadyExists = existingInFile.stream()
                        .anyMatch(c -> c.getId() == newCar.getId());

                if (alreadyExists) {
                    System.out.println("!!! Warning: Car ID " + newCar.getId() + " is already present in fleet.csv.");
                    System.out.println("It will be appended as a duplicate entry.");
                }
            }

            dataService.exportData(currentFleet);
            System.out.println("Data successfully appended to fleet.csv!");
        } catch (IOException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            Manufacturer importM = new Manufacturer(2, "Imported", "Unknown");
            List<Car> imported = dataService.importData(importM);

            if (imported.isEmpty()) {
                System.out.println("No data found in file or file does not exist.");
                return;
            }

            int count = 0;
            for (Car c : imported) {
                try {
                    fleet.addCar(c);
                    count++;
                } catch (IllegalStateException e) {
                    System.out.println("Skipping Car ID " + c.getId() + ": Already exists in memory.");
                }
            }
            System.out.println("Imported " + count + " cars successfully.");
        } catch (IOException e) {
            System.out.println("Import failed: " + e.getMessage());
        }
    }
}