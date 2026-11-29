package coderanger.model;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class PlayerTest {

    private Player createPlayer() {
        return new Player();
    }

    @Test
    void constructorShouldInitializeValuesWithInactiveShield() {
        Player player = createPlayer();

        assertEquals(5, player.getHp());
        assertEquals(1, player.getShieldLayers());
        assertFalse(player.isShieldActive());
        assertEquals(0.0, player.getActiveShieldRemaining());
        assertTrue(player.isAlive());

        assertEquals(238, player.getX());
        assertEquals(792, player.getY());
        assertEquals(64, player.getWidth());
        assertEquals(56, player.getHeight());
    }

    @Test
    void takeDamageWithoutActivatingShieldReducesHpDirectly() {
        Player player = createPlayer();

        int hpLost = player.takeDamage(1);

        assertEquals(1, hpLost);
        assertEquals(4, player.getHp());
        // Khiên dự trữ vẫn còn vì người chơi chưa bấm kích hoạt chủ động
        assertEquals(1, player.getShieldLayers());
    }

    @Test
    void activateShieldConsumesOneChargeAndBlocksAllDamageForFourSeconds() {
        Player player = createPlayer();

        assertTrue(player.activateShield());
        assertEquals(0, player.getShieldLayers());
        assertTrue(player.isShieldActive());
        assertEquals(4.0, player.getActiveShieldRemaining(), 1e-6);

        // Không thể kích hoạt chồng khi đang bật
        player.addShield();
        assertFalse(player.activateShield());
        assertEquals(1, player.getShieldLayers());

        // Chặn hoàn toàn sát thương trong suốt 4 giây kích hoạt
        assertEquals(0, player.takeDamage(3));
        assertEquals(5, player.getHp());

        player.update(3.9);
        assertTrue(player.isShieldActive());
        assertEquals(0, player.takeDamage(2));
        assertEquals(5, player.getHp());

        // Hết 4.0s -> khiên tắt, nhận sát thương trở lại
        player.update(0.2);
        assertFalse(player.isShieldActive());
        assertEquals(1, player.takeDamage(1));
        assertEquals(4, player.getHp());
    }

    @Test
    void activateShieldFailsWhenNoStoredChargesRemain() {
        Player player = createPlayer();
        assertTrue(player.activateShield());
        player.update(4.0);

        assertEquals(0, player.getShieldLayers());
        assertFalse(player.activateShield());
    }

    @Test
    void takeDamageShouldNotReduceHpBelowZeroAndMarksPlayerDead() {
        Player player = createPlayer();

        int hpLost = player.takeDamage(100);

        assertEquals(5, hpLost);
        assertEquals(0, player.getHp());
        assertFalse(player.isAlive());
        assertTrue(player.isDead());
    }

    @Test
    void takeDamageShouldRejectNegativeDamage() {
        Player player = createPlayer();
        assertThrows(IllegalArgumentException.class, () -> player.takeDamage(-1));
    }

    @Test
    void takeZeroDamageShouldNotChangePlayer() {
        Player player = createPlayer();

        int hpLost = player.takeDamage(0);

        assertEquals(0, hpLost);
        assertEquals(5, player.getHp());
        assertEquals(1, player.getShieldLayers());
        assertTrue(player.isAlive());
    }

    @Test
    void addShieldShouldAllowMaximumThreeStoredCharges() {
        Player player = createPlayer();

        assertTrue(player.addShield());
        assertTrue(player.addShield());
        assertEquals(3, player.getShieldLayers());

        assertFalse(player.addShield());
        assertEquals(3, player.getShieldLayers());
    }

    @Test
    void healShouldIncreaseHpWithoutExceedingMaximum() {
        Player player = createPlayer();
        player.takeDamage(3); // HP còn 2

        assertTrue(player.heal(1));
        assertEquals(3, player.getHp());

        assertTrue(player.heal(100));
        assertEquals(5, player.getHp());
        assertFalse(player.heal(1));
    }

    @Test
    void healShouldReturnFalseWhenPlayerIsDead() {
        Player player = createPlayer();
        player.takeDamage(5);

        assertFalse(player.isAlive());
        assertFalse(player.heal(1));
        assertEquals(0, player.getHp());
    }

    @Test
    void resetWithCustomChargesSetsStatsAndClearsActiveShield() {
        Player player = createPlayer();
        player.activateShield();
        player.reset(2);

        assertEquals(5, player.getHp());
        assertEquals(2, player.getShieldLayers());
        assertFalse(player.isShieldActive());
        assertTrue(player.isAlive());
    }

    @Test
    void renderShouldNotThrowInActiveShieldOrDeadState() {
        Player player = createPlayer();
        player.activateShield();

        BufferedImage image = new BufferedImage(600, 900, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            assertDoesNotThrow(() -> player.render(g));
            player.reset(0);
            player.takeDamage(5);
            assertDoesNotThrow(() -> player.render(g));
        } finally {
            g.dispose();
        }
    }
}
