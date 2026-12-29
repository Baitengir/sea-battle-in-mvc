package seabattleinmvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import seabattleinmvc.service.FleetPlacer;

import java.util.Random;

@Controller
public class MainController {
    private final FleetPlacer fleetPlacer = new FleetPlacer(new Random());

    @GetMapping("/")
    public String mainScreen(Model model) {
        model.addAttribute("board", fleetPlacer.createMap().getShipCells());
        return "mainScreen";
    }
}
