package coderanger.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import coderanger.model.Monster;
import coderanger.model.NormalMonster;
import coderanger.model.Player;
import coderanger.util.GameConstants;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CoreManagerTest {
    @Test
    void difficultyUsesEightSemesterTiersAndDisablesNormalsAtBossSemester() {
        Difficulty difficulty = new Difficulty();

        assertEquals(0, difficulty.level(-1));
        assertEquals(0, difficulty.level(34.99));
        assertEquals(1, difficulty.level(35.0));
        assertEquals(6, difficulty.level(210.0));
        assertEquals(7, difficulty.level(GameConstants.BOSS_START));
        assertEquals(Double.MAX_VALUE, difficulty.normalInterval(GameConstants.BOSS_START));
    }

    @Test
    void threeDifficultyModesScaleMonsterCountsSpeedsAndOverdriveAppropriately() {
        Difficulty easy = new Difficulty(Difficulty.Mode.EASY);
        Difficulty medium = new Difficulty(Difficulty.Mode.MEDIUM);
        Difficulty hard = new Difficulty(Difficulty.Mode.HARD);

        // Tại Kì 6 (now = 175.0s, tier = 5): Dễ < Trung bình < Khó
        double wave6Time = 175.0;
        assertTrue(easy.maxNormals(wave6Time) < medium.maxNormals(wave6Time));
        assertTrue(medium.maxNormals(wave6Time) < hard.maxNormals(wave6Time));
        assertEquals(4, easy.maxNormals(wave6Time));
        assertEquals(6, medium.maxNormals(wave6Time));
        assertEquals(11, hard.maxNormals(wave6Time));

        assertTrue(easy.normalInterval(wave6Time) > medium.normalInterval(wave6Time));
        assertTrue(medium.normalInterval(wave6Time) > hard.normalInterval(wave6Time));

        // Mức Dễ không phạt tăng tốc/số lượng quái khi đạt chuỗi Combo cao
        assertEquals(easy.normalInterval(10.0), easy.effectiveNormalInterval(10.0, 35));
        assertEquals(easy.maxNormals(10.0), easy.effectiveMaxNormals(10.0, 35));
        assertEquals(2, easy.initialShieldCharges());
        assertEquals(1, medium.initialShieldCharges());

        assertTrue(easy.bossMaxHp() < medium.bossMaxHp());
        assertTrue(medium.bossMaxHp() < hard.bossMaxHp());
    }

    @Test
    void bonusBuffAddsShieldBeforeHealingAndHealingCanRestoreMultipleHp() {
        Player player = new Player();
        player.activateShield(); // Dùng hết 1 khiên dự trữ
        player.update(4.0);
        player.takeDamage(4);    // HP còn 1, khiên dự trữ = 0
        BuffManager buffs = new BuffManager();

        buffs.applyBonus(player);
        assertEquals(1, player.getShieldLayers());
        assertEquals(1, player.getHp());

        player.addShield();
        player.addShield();
        buffs.applyBonus(player);
        assertEquals(3, player.getShieldLayers());
        assertEquals(2, player.getHp());
        assertTrue(player.heal(99));
        assertEquals(5, player.getHp());
    }

    @Test
    void waveSpawnerClampsBacklogAndSpawnsAtMostOneNormalPerUpdate() {
        CountingFactory factory = new CountingFactory();
        WaveManager waves = new WaveManager(new Difficulty(Difficulty.Mode.HARD), factory);

        waves.update(2.4, 2.4, List.of());
        assertEquals(1, factory.normalCount);

        List<Monster> capped = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            capped.add(new NormalMonster(100, 100, "word", 0, i, 0, false));
        }
        waves.update(30.0, 30.0, capped);
        assertEquals(1, factory.normalCount);

        waves.update(0.0, 30.0, List.of());
        assertEquals(2, factory.normalCount);
    }

    @Test
    void streakEscalationIncreasesSpawnRateMaxCapAndMonsterSpeedInHardMode() {
        Difficulty difficulty = new Difficulty(Difficulty.Mode.HARD);
        assertTrue(difficulty.effectiveNormalInterval(10.0, 25) < difficulty.normalInterval(10.0));
        assertTrue(difficulty.effectiveMaxNormals(10.0, 25) > difficulty.maxNormals(10.0));
        assertTrue(difficulty.effectiveNormalSpeed(10.0, 25) > difficulty.normalSpeed(10.0));
        assertEquals("OVERDRIVE II", difficulty.streakLabel(25));
        assertEquals("FEVER MAX!", difficulty.streakLabel(45));
    }

    @Test
    void seededFactoriesProduceTheSameInitialMonster() {
        Monster first = new MonsterFactory().createNormal(0, 0, false);
        Monster second = new MonsterFactory().createNormal(0, 0, false);

        assertEquals(first.getFullWord(), second.getFullWord());
        assertEquals(first.getX(), second.getX());
        assertEquals(first.getSpawnSequence(), second.getSpawnSequence());
    }

    @Test
    void bossFactoryCreatesNamedBossAndDifficultPhaseMinions() {
        MonsterFactory factory = new MonsterFactory(2026L);
        var boss = factory.createBoss(GameConstants.BOSS_START);
        assertTrue(boss.isBoss());
        assertEquals(GameConstants.BOSS_NAME, boss.getBossName());
        assertEquals(100, boss.getHpPercentage());

        Monster p3Minion = factory.createBossMinion(3, GameConstants.BOSS_START + 1.0);
        assertTrue(p3Minion.isMinion());
        assertTrue(p3Minion.getFullWord().length() >= 8);
    }

    @Test
    void gameStatsApplyStreakMultiplierAndResetAfterMistypedKey() {
        GameStats stats = new GameStats();
        Monster normal = new NormalMonster(100, 100, "word", 0, 1, 0, false);
        for (int i = 0; i < 5; i++) {
            stats.recordKey(true);
        }
        stats.recordKill(normal, false, false);
        assertEquals(110, stats.getScore());

        stats.recordKey(false);
        stats.recordKill(normal, false, false);
        assertEquals(210, stats.getScore());
        assertEquals(0, stats.getStreak());
    }

    private static final class CountingFactory extends MonsterFactory {
        private int normalCount;

        @Override
        public Monster createNormal(int level, double now, boolean minion) {
            normalCount++;
            return null;
        }

        @Override
        public Monster createBonus(int level, double now) {
            return null;
        }
    }
}
