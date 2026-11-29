package coderanger.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import coderanger.model.BonusMonster;
import coderanger.model.BossMonster;
import coderanger.model.Monster;
import coderanger.model.NormalMonster;
import coderanger.util.GameConstants;
import java.util.List;
import org.junit.jupiter.api.Test;

class BossOrchestrationTest {
    @Test
    void bossWavePurgesOtherMonstersWithoutAwardingKillsAtSemesterEight() {
        GameManager manager = new GameManager(new HistoryStore(), bossFactory());
        manager.start("Tester", Difficulty.Mode.MEDIUM);
        manager.update(GameConstants.BOSS_START - 0.1);
        manager.addMonster(new NormalMonster(100, 100, "normal", 244.9, 1, 0, false));
        manager.addMonster(new BonusMonster(100, 100, "star", 244.9, 2, 0));

        manager.update(0.1);

        assertEquals(GameConstants.BOSS_WAVE, manager.getCurrentWave());
        assertEquals(1, manager.getMonsters().size());
        assertInstanceOf(BossMonster.class, manager.getMonsters().get(0));
        assertEquals(0, manager.getStats().getMonstersKilled());
    }

    @Test
    void killingMinionsChangesBossMoodAndEscapedMinionHealsBossOnlyInHardMode() {
        GameManager manager = new GameManager(new HistoryStore(), bossFactory());
        manager.start("Tester", Difficulty.Mode.HARD);
        BossMonster boss = new BossMonster(100, new double[] {2.0, 1.8, 1.5, 1.2}, GameConstants.BOSS_NAME, 0, 1);
        manager.addMonster(boss);
        assertEquals(BossMonster.Mood.HAPPY, boss.getMood());

        // Tiêu diệt đệ 7 ký tự -> Boss mất 7 máu (còn 93) và đổi sang NEUTRAL
        NormalMonster m1 = new NormalMonster(200, 320, "quantum", 0, 2, 0, true);
        manager.addMonster(m1);
        for (char c : "quantum".toCharArray()) {
            manager.handleCharacter(c);
        }
        assertEquals(93, boss.getHp());
        assertEquals(BossMonster.Mood.NEUTRAL, boss.getMood());

        // Tiêu diệt thêm 10 ký tự -> còn 83 máu
        NormalMonster m2 = new NormalMonster(240, 320, "quicksorts", 0, 3, 0, true);
        manager.addMonster(m2);
        for (char c : "quicksorts".toCharArray()) {
            manager.handleCharacter(c);
        }
        assertEquals(83, boss.getHp());

        // Trên mức KHÓ, để lọt 1 đệ dài 8 ký tự chạm vạch đỏ -> Boss được hồi phục +8 máu (lên 91)!
        NormalMonster escaped = new NormalMonster(250, 759, "deadlock", 1.0, 4, 100, true);
        manager.addMonster(escaped);
        manager.update(0.02);
        assertEquals(91, boss.getHp());
        assertEquals(8, manager.getLastBossHealAmount());
        assertTrue(manager.getBossHealEvents() > 0);

        // Trên mức TRUNG BÌNH, để lọt đệ không hồi máu cho Boss
        manager.start("Tester", Difficulty.Mode.MEDIUM);
        BossMonster medBoss = new BossMonster(100, new double[] {2.0, 1.8, 1.5, 1.2}, GameConstants.BOSS_NAME, 0, 5);
        medBoss.takeMinionDamage(20); // còn 80
        manager.addMonster(medBoss);
        manager.addMonster(new NormalMonster(250, 759, "deadlock", 1.0, 6, 100, true));
        manager.update(0.02);
        assertEquals(80, medBoss.getHp());
    }

    @Test
    void bossMinionSpeedIncreasesAsBossTimeAndMoodEscalate() {
        MonsterFactory factory = new MonsterFactory(2026L);
        factory.setDifficultyMode(Difficulty.Mode.MEDIUM);
        BossMonster boss = factory.createBoss(GameConstants.BOSS_START);

        Monster initialMinion = factory.createBossMinion(
                boss.getWordPoolPhase(), 245.5, boss.getMinionSpeedMultiplier());
        boss.takeMinionDamage(180); // Xuống <= 25% -> BERSERK!
        boss.update(25.0);
        Monster berserkMinion = factory.createBossMinion(
                boss.getWordPoolPhase(), 270.5, boss.getMinionSpeedMultiplier());

        assertTrue(berserkMinion.getVerticalSpeed() > initialMinion.getVerticalSpeed() * 1.4);
    }

    @Test
    void targetManagerIgnoresBossAndLocksDirectlyOntoMinions() {
        BossMonster boss = new BossMonster(230, new double[] {2.1, 1.8, 1.5, 1.3}, GameConstants.BOSS_NAME, 0, 1);
        NormalMonster minion = new NormalMonster(252, 300, "cipher", 0, 2, 60, true);
        TargetManager targets = new TargetManager();

        assertNull(targets.findAndLockTarget('b', List.of(boss, minion)));
        assertSame(minion, targets.findAndLockTarget('c', List.of(boss, minion)));
    }

    private static MonsterFactory bossFactory() {
        return new MonsterFactory() {
            private long sequence = 10;

            @Override
            public Monster createNormal(int level, double now, boolean minion) {
                return null;
            }

            @Override
            public Monster createBossMinion(int phase, double now) {
                return new NormalMonster(252, 300, "quantum", now, sequence++, 0, true);
            }

            @Override
            public Monster createBonus(int level, double now) {
                return null;
            }

            @Override
            public BossMonster createBoss(double now) {
                return new BossMonster(230, new double[] {2.1, 1.8, 1.5, 1.3}, GameConstants.BOSS_NAME, now, 1);
            }
        };
    }
}
