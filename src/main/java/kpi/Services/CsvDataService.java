package kpi.Services;
import kpi.Models.Car;
import kpi.Models.Manufacturer;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CsvDataService implements DataService {
    private String filePath;

    public CsvDataService(String filePath) { this.filePath = filePath; }

    @Override
    public void exportData(List<Car> newCars) throws IOException {
        Manufacturer tempM = new Manufacturer(0, "Temp", "None");
        List<Car> allCars = importData(tempM);

        for (Car newCar : newCars) {
            allCars.removeIf(existingCar -> existingCar.getId() == newCar.getId());
            allCars.add(newCar);
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
            for (Car c : allCars) {
                writer.printf("%d,%s,%.2f,%.2f,%.2f,%.2f\n",
                        c.getId(),
                        c.getModel(),
                        c.getEngineVolume(),
                        c.getFuelCapacity(),
                        c.getMileage(),
                        c.getCurrentFuel());
            }
        }
    }

    @Override
    public List<Car> importData(Manufacturer m) throws IOException {
        List<Car> imported = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return imported;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                Car car = new Car(Integer.parseInt(p[0]), m, p[1], Double.parseDouble(p[2]), Double.parseDouble(p[3]));
                car.setMileage(Double.parseDouble(p[4]));
                car.setCurrentFuel(Double.parseDouble(p[5]));
                imported.add(car);
            }
        }
        return imported;
    }
}