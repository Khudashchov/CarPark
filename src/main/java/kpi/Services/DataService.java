package kpi.Services;
import kpi.Models.Car;
import kpi.Models.Manufacturer;
import java.io.IOException;
import java.util.List;

public interface DataService {
    void exportData(List<Car> cars) throws IOException;
    List<Car> importData(Manufacturer defaultManufacturer) throws IOException;
}