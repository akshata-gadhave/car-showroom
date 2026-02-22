package com.showroom.car_showroom.controller;

import java.util.*;
import java.io.File;

import com.showroom.car_showroom.entity.Car;
import com.showroom.car_showroom.entity.Showroom;
import com.showroom.car_showroom.repository.CarRepository;
import com.showroom.car_showroom.repository.ShowroomRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Controller
public class CarController {

    private final CarRepository repo;
    private final String uploadDir = System.getProperty("user.dir") + "/uploads/";

    private final ShowroomRepository showroomRepo;

    // constructor injection
    public CarController(CarRepository repo, ShowroomRepository showroomRepo) {
        this.repo = repo;
        this.showroomRepo = showroomRepo;
        File folder = new File(System.getProperty("user.dir") + "/uploads/");
        if (!folder.exists()) {
            folder.mkdirs();
        }


    }

    // 🏠 HOME PAGE
    @GetMapping("/")
    public String home(Model model) {

        // all cars
        model.addAttribute("cars", repo.findAll());

        // showroom details auto create if first run
        Showroom showroom;
        if (showroomRepo.count() == 0) {
            showroom = new Showroom();
            showroom.setName("Akshata Car Showroom");
            showroom.setOwner("Akshata");
            showroom.setAddress("Pune, Maharashtra");
            showroom.setPhone("9876543210");
            showroom.setEmail("showroom@gmail.com");
            showroomRepo.save(showroom);
        } else {
            showroom = showroomRepo.findAll().get(0);
        }

        model.addAttribute("showroom", showroom);

        return "index";
    }

    // ➕ ADD CAR
    @PostMapping("/add")
    public String addCar(@RequestParam String brand,
                         @RequestParam String model,
                         @RequestParam double price,
                         @RequestParam("photoFile") MultipartFile file) {

        try {
            // file name create
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir + fileName);
            Files.write(path, file.getBytes());

            // save car in DB
            Car c = new Car();
            c.setBrand(brand);
            c.setModel(model);
            c.setPrice(price);
            c.setSold(false);
            c.setPhoto(fileName);

            repo.save(c);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/";
    }

    // 💰 SELL CAR
    @GetMapping("/sell/{id}")
    public String sellCar(@PathVariable Long id) {
        Car c = repo.findById(id).get();
        c.setSold(true);
        repo.save(c);
        return "redirect:/";
    }
    // DELETE CAR
    @GetMapping("/delete/{id}")
    public String deleteCar(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/";
    }
    // 🔍 SEARCH CAR
    @GetMapping("/search")
    public String searchCars(@RequestParam(required = false) String keyword, Model model) {

        List<Car> cars;

        if (keyword == null || keyword.trim().isEmpty()) {
            cars = repo.findAll();   // काही search नसेल तर सगळे cars
        } else {
            cars = repo.findByBrandContainingIgnoreCaseOrModelContainingIgnoreCase(keyword, keyword);
        }

        model.addAttribute("cars", cars);
        return "index";
    }




    // 📊 DASHBOARD STATS API (JS वापरतो)
    @ResponseBody
    @GetMapping("/cars/stats")
    public Map<String, Object> getStats() {

        List<Car> cars = repo.findAll();

        int totalStock = cars.size();

        long soldCars = cars.stream()
                .filter(Car::isSold)
                .count();

        double totalProfit = cars.stream()
                .filter(Car::isSold)
                .mapToDouble(car -> car.getPrice() * 0.10) // 10% profit
                .sum();

        double totalLoss = cars.stream()
                .filter(car -> !car.isSold())
                .mapToDouble(car -> car.getPrice() * 0.02) // holding loss
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStock", totalStock);
        stats.put("soldCars", soldCars);
        stats.put("profit", totalProfit);
        stats.put("loss", totalLoss);

        return stats;
    }
}
