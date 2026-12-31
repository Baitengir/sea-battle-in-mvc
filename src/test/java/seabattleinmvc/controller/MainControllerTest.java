package seabattleinmvc.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import seabattleinmvc.models.Map;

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
    void sinkingTheFleetWinsAndNewGameStartsOver() throws Exception {
        for (int row = 0; row < Map.SIZE; row++) {
            for (int col = 0; col < Map.SIZE; col++) {
                shoot(row, col);
            }
        }

        String wonPage = openPage();
        assertTrue(wonPage.contains(WIN_MESSAGE));
        assertEquals(20, count(wonPage, "class=\"sunk\""));
        assertEquals(CELLS - 20, count(wonPage, "class=\"miss\""));

        mockMvc.perform(post("/new-game").session(session)).andExpect(redirectedUrl("/"));

        assertEquals(CELLS, count(openPage(), "class=\"unknown\""));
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
