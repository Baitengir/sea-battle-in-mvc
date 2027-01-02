package seabattleinmvc.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import seabattleinmvc.models.Game;
import seabattleinmvc.models.Map;
import seabattleinmvc.models.Ship;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MainController.class)
class MainControllerTest {
    private static final int CELLS = Map.SIZE * Map.SIZE;
    private static final String WIN_MESSAGE = "You sank the whole fleet!";

    @Autowired
    private MockMvc mockMvc;

    private final MockHttpSession session = new MockHttpSession();

    @Test
    void newBoardHidesAllCells() throws Exception {
        String page = openPage();

        assertEquals(CELLS, count(page, "class=\"unknown\""));
        assertTrue(page.contains("/shoot?row=9&amp;col=9"));
        assertFalse(page.contains(WIN_MESSAGE));
    }

    @Test
    void shotCellIsRevealedAndDisabled() throws Exception {
        shoot(0, 0);

        String page = openPage();

        assertEquals(CELLS - 1, count(page, "class=\"unknown\""));
        assertEquals(1, count(page, "disabled=\"disabled\""));
    }

    @Test
    void ownBoardShowsTheWholeFleet() throws Exception {
        String page = openPage();

        assertEquals(20, count(page, "class=\"own ship\""));
        assertEquals(CELLS - 20, count(page, "class=\"own water\""));
    }

    @Test
    void sinkingTheFleetWinsAndNewGameStartsOver() throws Exception {
        startGame(mapWithShip(5, 5), mapWithShip(0, 0));
        shoot(0, 0);

        String wonPage = openPage();
        assertTrue(wonPage.contains(WIN_MESSAGE));
        assertEquals(1, count(wonPage, "class=\"sunk\""));
        assertEquals(CELLS, count(wonPage, "disabled=\"disabled\""));

        mockMvc.perform(post("/new-game").session(session)).andExpect(redirectedUrl("/"));

        assertEquals(CELLS, count(openPage(), "class=\"unknown\""));
    }

    @Test
    void losingTheFleetEndsTheGame() throws Exception {
        Map playerMap = mapWithShip(5, 5);
        startGame(playerMap, mapWithShip(0, 0));
        playerMap.shoot(5, 5);

        String lostPage = openPage();

        assertTrue(lostPage.contains("The computer sank your fleet!"));
        assertEquals(1, count(lostPage, "class=\"own sunk\""));
        assertEquals(CELLS, count(lostPage, "disabled=\"disabled\""));
    }

    private void startGame(Map playerMap, Map computerMap) {
        session.setAttribute(MainController.GAME, new Game(playerMap, computerMap, new Random(1)));
    }

    private Map mapWithShip(int row, int col) {
        Map map = new Map();
        map.placeShip(new Ship(row, col, 1, true));
        return map;
    }

    private String openPage() throws Exception {
        return mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private void shoot(int row, int col) throws Exception {
        mockMvc.perform(post("/shoot?row={row}&col={col}", row, col).session(session))
                .andExpect(redirectedUrl("/"));
    }

    private int count(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }
}
