package coderanger.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import coderanger.model.BonusMonster;
import coderanger.model.BossMonster;
import coderanger.model.Monster;
import coderanger.model.NormalMonster;
import coderanger.util.GameConstants;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShockwaveIntegrationTest {
    @Test
    void activeShockwaveWipesAllScreenMonstersAndIsLimitedToTwoUsesPerGame() {
        GameManager manager = new GameManager(new HistoryStore(), noSpawnFactory());
        manager.start("Tester", Difficulty.Mode.MEDIUM);

        assertEquals(2, manager.getShockwaveUsesRemaining());
        // Không tốn lượt nếu màn hình đang trống chưa có quái
        assertFalse(manager.activateShockwave());
        assertEquals(2, manager.getShockwaveUsesRemaining());

        // Lần kích hoạt 1: tiêu diệt toàn bộ quái đang hiện trên màn hình (gồm cả Bonus)
        NormalMonster m1 = monster("alpha", 120, 200, 1, 0);
        NormalMonster m2 = monster("bravo", 260, 450, 2, 0);
        BonusMonster b1 = new BonusMonster(380, 300, "tea", 0, 3, 0);
        manager.addMonster(m1);
        manager.addMonster(m2);
        manager.addMonster(b1);

        assertTrue(manager.activateShockwave());
        assertEquals(1, manager.getShockwaveUsesRemaining());
        assertFalse(m1.isAlive());
        assertFalse(m2.isAlive());
        assertFalse(b1.isAlive());
        assertEquals(3, manager.getStats().getMonstersKilled());
        assertEquals(2, manager.getPlayer().getShieldLayers()); // Bonus Trà Đá được kích hoạt luôn!

        // Lần kích hoạt 2: dọn sạch đợt quái tiếp theo
        NormalMonster m3 = monster("charlie", 200, 350, 4, 2.0);
        manager.addMonster(m3);
        assertTrue(manager.activateShockwave());
        assertEquals(0, manager.getShockwaveUsesRemaining());
        assertFalse(m3.isAlive());

        // Lần kích hoạt 3: bị từ chối do đã hết 2 lượt sử dụng trong trò chơi
        NormalMonster m4 = monster("delta", 200, 350, 5, 4.0);
        manager.addMonster(m4);
        assertFalse(manager.activateShockwave());
        assertTrue(m4.isAlive());
    }

    @Test
    void activeShockwaveOnBossWaveWipesMinionsAndDamagesBossByTheirWordLengths() {
        GameManager manager = new GameManager(new HistoryStore(), noSpawnFactory());
        manager.start("Tester", Difficulty.Mode.MEDIUM);

        BossMonster boss = new BossMonster(30, new double[] {3.0, 2.5, 2.0}, GameConstants.BOSS_NAME, 0, 1);
        NormalMonster min1 = new NormalMonster(160, 320, "cipher", 0, 2, 0, true);  // 6 ký tự
        NormalMonster min2 = new NormalMonster(340, 380, "quantum", 0, 3, 0, true); // 7 ký tự
        manager.addMonster(boss);
        manager.addMonster(min1);
        manager.addMonster(min2);

        assertTrue(manager.activateShockwave());
        assertTrue(boss.isAlive()); // Boss không bị diệt trực tiếp mà mất 6 + 7 = 13 máu!
        assertEquals(17, boss.getHp());
        assertFalse(min1.isAlive());
        assertFalse(min2.isAlive());
    }

    @Test
    void targetManagerLocksTheMonsterWithLeastTimeToDangerLine() {
        TargetManager targetManager = new TargetManager();
        Monster slower = new NormalMonster(252, 700, "a", 0, 1, 10, false);
        Monster faster = new NormalMonster(252, 650, "a", 0, 2, 100, false);

        assertEquals(faster, targetManager.findAndLockTarget('a', List.of(slower, faster)));
    }

    private static NormalMonster monster(String word, double x, double y, long sequence, double spawnedAt) {
        return new NormalMonster(x, y, word, spawnedAt, sequence, 0, false);
    }

    private static MonsterFactory noSpawnFactory() {
        return new MonsterFactory() {
            @Override
            public Monster createNormal(int level, double now, boolean minion) {
                return null;
            }

            @Override
            public Monster createBonus(int level, double now) {
                return null;
            }
        };
    }
}
