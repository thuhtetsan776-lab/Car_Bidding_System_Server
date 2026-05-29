package controllers;

import models.Car;
import services.CarService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CarController {
    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    // Create a new car entry
    public String addCar(String carId, String sellerId, String make, String model,
                         int year, String description, String imageUrl) {
        Car car = new Car(
                carId,
                sellerId,
                make,
                model,
                year,
                description,
                imageUrl,
                "AVAILABLE", // default status
                LocalDateTime.now() // create_at timestamp
        );
        boolean success = carService.addCar(car);
        return success ? "SUCCESS: Car added." : "ERROR: Failed to add car.";
    }

    public String updateCar(String carId, String make, String model, int year,
            String description, String imageUrl, String status) {
		Optional<Car> carOpt = carService.getCarById(carId);
		if (carOpt.isEmpty()) return "ERROR: Car not found.";
		Car car = carOpt.get();
		car.setMake(make);
		car.setModel(model);
		car.setYear(year);
		car.setDescription(description);
		car.setImageUrl(imageUrl);
		car.setStatus(status);
		boolean success = carService.updateCar(car);
		return success ? "SUCCESS: Car updated." : "ERROR: Failed to update car.";
		}


    // Delete car
    public String deleteCar(String carId) {
        boolean success = carService.deleteCar(carId);
        return success ? "SUCCESS: Car deleted." : "ERROR: Car not found.";
    }

    // Get car by ID
    public String getCarById(String carId) {
        Optional<Car> carOpt = carService.getCarById(carId);
        return carOpt.map(car -> String.format(
                        "CarID=%s Seller=%s Make=%s Model=%s Year=%d Status=%s Image=%s",
                        car.getCarId(), car.getSellerId(), car.getMake(),
                        car.getModel(), car.getYear(), car.getStatus(), car.getImageUrl()))
                     .orElse("ERROR: Car not found.");
    }

    // Get all cars for a seller
    public String getCarsBySeller(String sellerId) {
        List<Car> cars = carService.getCarsBySeller(sellerId);
        if (cars.isEmpty()) {
            return "No cars found for seller " + sellerId;
        }
        return cars.stream()
                   .map(c -> String.format(
                           "CarID=%s Make=%s Model=%s Year=%d Status=%s Image=%s",
                           c.getCarId(), c.getMake(), c.getModel(),
                           c.getYear(), c.getStatus(), c.getImageUrl()))
                   .collect(Collectors.joining("\n"));
    }

    // Get all available cars
    public String getAllCars() {
        List<Car> cars = carService.getAllCars();
        if (cars.isEmpty()) {
            return "No cars available.";
        }
        return cars.stream()
                   .map(c -> String.format(
                           "CarID=%s Make=%s Model=%s Year=%d Status=%s Image=%s",
                           c.getCarId(), c.getMake(), c.getModel(),
                           c.getYear(), c.getStatus(), c.getImageUrl()))
                   .collect(Collectors.joining("\n"));
    }

    // Update car status (e.g., AVAILABLE, SOLD, PENDING)
    public String updateCarStatus(String carId, String status) {
        boolean success = carService.updateCarStatus(carId, status);
        return success ? "SUCCESS: Car status updated to " + status
                       : "ERROR: Failed to update car status.";
    }
}
