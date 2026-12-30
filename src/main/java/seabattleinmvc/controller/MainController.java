package seabattleinmvc.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import seabattleinmvc.models.Map;
import seabattleinmvc.service.FleetPlacer;

import java.util.Random;

@Controller
public class MainController {
    private static final String ENEMY_MAP = "enemyMap";

    private final FleetPlacer fleetPlacer = new FleetPlacer(new Random());

    @GetMapping("/")
    public String mainScreen(HttpSession session, Model model) {
        Map enemyMap = enemyMap(session);
        model.addAttribute("board", enemyMap.getVisibleCells());
        model.addAttribute("won", enemyMap.isDefeated());
        return "mainScreen";
    }

    @PostMapping("/shoot")
    public String shoot(@RequestParam("row") int row, @RequestParam("col") int col, HttpSession session) {
        enemyMap(session).shoot(row, col);
        return "redirect:/";
    }

    @PostMapping("/new-game")
    public String newGame(HttpSession session) {
        session.removeAttribute(ENEMY_MAP);
        return "redirect:/";
    }

    private Map enemyMap(HttpSession session) {
        Map map = (Map) session.getAttribute(ENEMY_MAP);
        if (map == null) {
            map = fleetPlacer.createMap();
            session.setAttribute(ENEMY_MAP, map);
        }
        return map;
    }
}
