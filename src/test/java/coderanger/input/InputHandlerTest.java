package coderanger.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import coderanger.manager.GameManager;
import coderanger.manager.GameRecord;
import coderanger.manager.HistoryStore;
import coderanger.manager.MonsterFactory;
import coderanger.model.NormalMonster;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class InputHandlerTest {
    @Test
    void normalizesUppercaseLettersAndIgnoresNonAlphabeticInput() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester");
        InputHandler handler = new InputHandler(manager);
        JPanel source = new JPanel();

        handler.keyTyped(new KeyEvent(source, KeyEvent.KEY_TYPED, 0, 0,
                KeyEvent.VK_UNDEFINED, 'A'));
        handler.keyTyped(new KeyEvent(source, KeyEvent.KEY_TYPED, 0, 0,
                KeyEvent.VK_UNDEFINED, '!'));

        GameRecord snapshot = manager.getStats().snapshot(
                "Tester", 0, "PLAYING", 1, manager.getPlayer());
        assertEquals(1, snapshot.wrongChars());
    }

    @Test
    void hotkeysActivateShockwaveAndFourSecondShieldWithoutAffectingTypingAccuracy() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester");
        manager.update(1.0); // Cho phép quái đầu tiên xuất hiện
        assertFalse(manager.getMonsters().isEmpty());

        InputHandler handler = new InputHandler(manager);
        JPanel source = new JPanel();

        // Phím SPACE kích hoạt Khiên 4s
        handler.keyPressed(new KeyEvent(source, KeyEvent.KEY_PRESSED, 0, 0,
                KeyEvent.VK_SPACE, ' '));
        assertTrue(manager.getPlayer().isShieldActive());

        // Phím ENTER kích hoạt Shockwave dọn sạch màn hình
        handler.keyPressed(new KeyEvent(source, KeyEvent.KEY_PRESSED, 1, 0,
                KeyEvent.VK_ENTER, '\n'));
        assertEquals(1, manager.getShockwaveUsesRemaining());
        assertTrue(manager.getMonsters().isEmpty());
        assertEquals(0, manager.getStats().getWrongChars());
    }

    @Test
    void escapePausesAndResumesWithoutAcceptingPausedTyping() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester");
        InputHandler handler = new InputHandler(manager);
        JPanel source = new JPanel();
        KeyEvent escape = new KeyEvent(source, KeyEvent.KEY_PRESSED, 0, 0,
                KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED);

        handler.keyPressed(escape);
        handler.keyTyped(new KeyEvent(source, KeyEvent.KEY_TYPED, 0, 0,
                KeyEvent.VK_UNDEFINED, 'a'));
        assertEquals(GameManager.GameState.PAUSED, manager.getState());
        assertEquals(0, manager.getStats().getStreak());

        handler.keyPressed(escape);
        assertEquals(GameManager.GameState.PAUSED, manager.getState());
        handler.keyReleased(new KeyEvent(source, KeyEvent.KEY_RELEASED, 0, 0,
                KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED));
        handler.keyPressed(escape);
        assertEquals(GameManager.GameState.PLAYING, manager.getState());
    }

    @Test
    void ignoresRepeatedTypedEventsWhileAKeyIsHeld() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester");
        InputHandler handler = new InputHandler(manager);
        JPanel source = new JPanel();

        handler.keyPressed(new KeyEvent(source, KeyEvent.KEY_PRESSED, 0, 0,
                KeyEvent.VK_A, 'a'));
        handler.keyTyped(new KeyEvent(source, KeyEvent.KEY_TYPED, 0, 0,
                KeyEvent.VK_UNDEFINED, 'a'));
        handler.keyTyped(new KeyEvent(source, KeyEvent.KEY_TYPED, 1, 0,
                KeyEvent.VK_UNDEFINED, 'a'));

        assertEquals(1, manager.getStats().snapshot(
                "Tester", 0, "PLAYING", 1, manager.getPlayer()).wrongChars());
    }
}
