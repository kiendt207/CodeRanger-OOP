package coderanger.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import coderanger.model.BonusMonster;
import coderanger.model.NormalMonster;
import org.junit.jupiter.api.Test;

class BonusBuffIntegrationTest {
    @Test
    void bonusKillAddsShieldChargeBeforeHealing() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester", Difficulty.Mode.MEDIUM);
        BonusMonster bonus = new BonusMonster(249, 100, "b", 0, 1, 0);
        manager.addMonster(bonus);

        manager.handleCharacter('b');

        assertEquals(2, manager.getPlayer().getShieldLayers());
        assertEquals(5, manager.getPlayer().getHp());
        assertEquals(1, manager.getStats().getBonusKills());
    }

    @Test
    void bonusKillHealsWhenShieldChargeCapacityIsFull() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester", Difficulty.Mode.MEDIUM);
        manager.getPlayer().takeDamage(2); // HP còn 3, khiên dự trữ vẫn còn 1
        manager.getPlayer().addShield();
        manager.getPlayer().addShield();
        assertEquals(3, manager.getPlayer().getShieldLayers());
        assertEquals(3, manager.getPlayer().getHp());

        manager.addMonster(new BonusMonster(249, 100, "b", 0, 1, 0));
        manager.handleCharacter('b');

        assertEquals(3, manager.getPlayer().getShieldLayers());
        assertEquals(4, manager.getPlayer().getHp());
    }

    @Test
    void activeFourSecondShieldBlocksDangerLineCrossingsThenExpires() {
        GameManager manager = new GameManager(new HistoryStore(), new MonsterFactory());
        manager.start("Tester", Difficulty.Mode.MEDIUM);

        assertTrue(manager.activateShield());
        assertEquals(0, manager.getPlayer().getShieldLayers());
        assertTrue(manager.getPlayer().isShieldActive());

        // Quái vượt vạch đỏ trong lúc Khiên 4s đang bật -> không mất HP!
        manager.addMonster(new NormalMonster(249, 759, "bug", 0, 1, 100, false));
        manager.update(0.02);
        assertEquals(5, manager.getPlayer().getHp());
        assertTrue(manager.getPlayer().isShieldActive());

        // Sau 4 giây -> khiên hết hiệu lực -> quái tiếp theo vượt vạch sẽ trừ HP
        manager.update(4.0);
        assertFalse(manager.getPlayer().isShieldActive());
        manager.addMonster(new NormalMonster(249, 759, "late", 4.1, 2, 100, false));
        manager.update(0.02);
        assertEquals(4, manager.getPlayer().getHp());
    }
}
