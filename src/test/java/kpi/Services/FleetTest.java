package kpi.Services;
import kpi.Models.Car;
import kpi.Models.Manufacturer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FleetTest {
    private Manufacturer testManufacturer;
    private Car testCar;
    private Fleet fleet;

    @BeforeEach
    void setUp() {
        testManufacturer = new Manufacturer(1, "Toyota", "Japan");
        // Engine: 2.0L -> Consumption: (2.0 * 2.5) + 3 = 8.0 L/100km
        testCar = new Car(101, testManufacturer, "Corolla", 2.0, 50.0);
        fleet = new Fleet();
    }

    @Test
    void testConsumptionFormula() {
        assertEquals(8.0, testCar.getConsumptionPer100Km(), 0.001);
    }

    @Test
    void testDrive_Success() {
        testCar.refuel(8.0);
        double distance = testCar.drive(100); // Тепер знову double, помилки не буде
        assertEquals(100.0, distance);
        assertEquals(100.0, testCar.getMileage());
        assertEquals(0.0, testCar.getCurrentFuel(), 0.001);
    }

    @Test
    void testDrive_InsufficientFuel() {
        testCar.refuel(4.0); // Вистачить на 50 км
        double distance = testCar.drive(100);
        assertEquals(50.0, distance); // Перевірка поверненого значення
        assertEquals(50.0, testCar.getMileage()); // Перевірка стану об'єкта
    }

    @Test
    void testRefuelToFull() {
        testCar.refuel(10.0);
        double added = testCar.refuelToFull();
        assertEquals(40.0, added);
        assertEquals(50.0, testCar.getCurrentFuel());
    }

    @Test
    void testDrive_NegativeDistance_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> testCar.drive(-10));
    }

    @Test
    void testFleet_DuplicateId_ThrowsException() {
        fleet.addCar(testCar);
        // Перевірка на дублікат ID (має бути реалізована у методі addCar)
        assertThrows(IllegalStateException.class, () -> fleet.addCar(testCar));
    }

    @Test
    void testFleet_SortByMileage() {
        Car car1 = new Car(1, testManufacturer, "A", 2.0, 50);
        Car car2 = new Car(2, testManufacturer, "B", 2.0, 50);
        car1.refuel(40); car1.drive(200);
        car2.refuel(40); car2.drive(50);

        fleet.addCar(car1);
        fleet.addCar(car2);
        fleet.sortByMileage();

        assertEquals(car2, fleet.getCars().get(0)); // Менший пробіг перший
    }

    @Test
    void testExport_AppendsData() throws IOException {
        DataService mockService = mock(DataService.class);
        fleet.addCar(testCar);

        mockService.exportData(fleet.getCars());

        verify(mockService, times(1)).exportData(anyList());
    }

    @Test
    void testImportData_UsingMock() throws IOException {
        DataService mockService = mock(DataService.class);
        List<Car> mockCars = List.of(testCar);

        when(mockService.importData(any(Manufacturer.class))).thenReturn(mockCars);

        List<Car> result = mockService.importData(testManufacturer);
        assertEquals(1, result.size());
        assertEquals(101, result.get(0).getId());
    }

    @Test
    void testManufacturer_Equality() {
        Manufacturer m1 = new Manufacturer(1, "BMW", "Germany");
        Manufacturer m2 = new Manufacturer(1, "BMW", "Germany");
        assertEquals(m1, m2);
    }
}