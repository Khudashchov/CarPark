package kpi.Models;
import java.util.Objects;

public class Car implements Comparable<Car> {
    private int id;
    private Manufacturer manufacturer;
    private String model;
    private double engineVolume;
    private double fuelCapacity;
    private double currentFuel;
    private double mileage;

    public Car(int id, Manufacturer manufacturer, String model, double engineVolume, double fuelCapacity) {
        if (engineVolume <= 0 || fuelCapacity <= 0)
            throw new IllegalArgumentException("Engine volume and tank capacity must be positive");
        this.id = id;
        this.manufacturer = manufacturer;
        this.model = model;
        this.engineVolume = engineVolume;
        this.fuelCapacity = fuelCapacity;
        this.currentFuel = 0;
        this.mileage = 0;
    }

    public double getConsumptionPer100Km() {
        return (engineVolume * 2.5) + 3.0;
    }

    public double drive(double distance) {
        if (distance <= 0) throw new IllegalArgumentException("Distance must be positive");

        double consumptionRate = getConsumptionPer100Km() / 100.0;
        double fuelNeeded = distance * consumptionRate;

        if (currentFuel >= fuelNeeded) {
            currentFuel -= fuelNeeded;
            mileage += distance;
            System.out.printf("Successfully traveled %.1f km.\n", distance);
            return distance;
        } else {
            double possibleDistance = currentFuel / consumptionRate;
            mileage += possibleDistance;
            currentFuel = 0;
            System.out.printf("Out of fuel! Only managed to travel %.1f km out of requested %.1f km.\n",
                    possibleDistance, distance);
            return possibleDistance;
        }
    }

    public double refuel(double liters) {
        if (liters <= 0) throw new IllegalArgumentException("Amount must be positive");
        double spaceLeft = fuelCapacity - currentFuel;
        double added = Math.min(liters, spaceLeft);
        currentFuel += added;
        return added;
    }

    public double refuelToFull() {
        double added = fuelCapacity - currentFuel;
        currentFuel = fuelCapacity;
        return added;
    }

    public void setMileage(double mileage) { this.mileage = mileage; }
    public void setCurrentFuel(double currentFuel) { this.currentFuel = currentFuel; }

    public int getId() { return id; }
    public String getModel() { return model; }
    public double getEngineVolume() { return engineVolume; }
    public double getFuelCapacity() { return fuelCapacity; }
    public double getCurrentFuel() { return currentFuel; }
    public double getMileage() { return mileage; }

    @Override
    public int compareTo(Car other) {
        return Double.compare(this.mileage, other.mileage);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car car)) return false;
        return id == car.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}