package kpi.Models;
import java.util.Objects;

public class Manufacturer {
    private int id;
    private String name;
    private String country;

    public Manufacturer(int id, String name, String country) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        this.id = id;
        this.name = name;
        this.country = country;
    }

    public boolean isEuropean() {
        String[] euCountries = {"Ukraine", "Germany", "France", "Italy", "Poland"};
        for (String c : euCountries) {
            if (c.equalsIgnoreCase(country)) return true;
        }
        return false;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Manufacturer that = (Manufacturer) o;
        return id == that.id && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}