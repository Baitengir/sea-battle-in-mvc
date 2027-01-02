package seabattleinmvc.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import seabattleinmvc.models.Game;
import seabattleinmvc.service.FleetPlacer;

import java.util.Random;

@Controller
public class MainController {
    static final String GAME = "game";

    private final Random random = new Random();
    private final FleetPlacer fleetPlacer = new FleetPlacer(random);

    @GetMapping("/")
    public String mainScreen(HttpSession session, Model model) {
        Game game = currentGame(session);
        model.addAttribute("enemyCells", game.getComputerMap().getVisibleCells());
        model.addAttribute("ownCells", game.getPlayerMap().getVisibleCells());
        model.addAttribute("ownShips", game.getPlayerMap().getShipCells());
        model.addAttribute("won", game.isWon());
        model.addAttribute("lost", game.isLost());
        return "mainScreen";
    }

    @PostMapping("/shoot")
    public String shoot(@RequestParam("row") int row, @RequestParam("col") int col, HttpSession session) {
        currentGame(session).shoot(row, col);
        return "redirect:/";
    }

    @PostMapping("/new-game")
    public String newGame(HttpSession session) {
        session.removeAttribute(GAME);
        return "redirect:/";
    }

    private Game currentGame(HttpSession session) {
        Game game = (Game) session.getAttribute(GAME);
        if (game == null) {
            game = new Game(fleetPlacer.createMap(), fleetPlacer.createMap(), random);
            session.setAttribute(GAME, game);
        }
        return game;
    }
}
