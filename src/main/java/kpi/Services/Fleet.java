package kpi.Services;
import kpi.Models.Car;
import java.util.*;

public class Fleet {
    private List<Car> cars = new ArrayList<>();

    public void addCar(Car car) {
        if (cars.contains(car)) throw new IllegalStateException("Car ID already exists in fleet");
        cars.add(car);
    }

    public List<Car> getCars() {
        return new ArrayList<>(cars);
    }

    public void sortByMileage() {
        Collections.sort(cars);
    }

    public Car findById(int id) {
        return cars.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }
}