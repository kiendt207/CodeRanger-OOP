package coderanger.model;

import static org.junit.jupiter.api.Assertions.*;

import coderanger.util.GameConstants;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class BossMonsterTest {

    private BossMonster createBoss() {
        return new BossMonster(
                BossMonster.DEFAULT_MAX_HP,
                new double[] {2.10, 1.85, 1.60, 1.38},
                GameConstants.BOSS_NAME,
                0.0,
                1L
        );
    }

    @Test
    void constructorInitializesHappyMoodAndThirtyMinionScaleHp() {
        BossMonster boss = createBoss();

        assertEquals(270.0, boss.getCenterX());
        assertEquals(220.0, boss.getCenterY());
        assertEquals(174, boss.getWidth());
        assertEquals(156, boss.getHeight());

        assertEquals(GameConstants.BOSS_NAME, boss.getBossName());
        assertEquals(230, boss.getHp());
        assertEquals(230, boss.getMaxHp());
        assertEquals(100, boss.getHpPercentage());
        assertEquals(BossMonster.Mood.HAPPY, boss.getMood());
        assertTrue(boss.isAlive());
        assertTrue(boss.isBoss());
    }

    @Test
    void bossTransitionsFromHappyToNeutralOnFirstHitThenAngryAndBerserk() {
        BossMonster boss = new BossMonster(
                200,
                new double[] {2.2, 1.9, 1.6, 1.3},
                GameConstants.BOSS_NAME,
                0.0,
                1L
        );
        assertEquals(BossMonster.Mood.HAPPY, boss.getMood());
        double happySpeedMult = boss.getMinionSpeedMultiplier();

        // Ngay khi trúng phát bắn đầu tiên (mất 8 máu -> 192/200 = 96%) -> chuyển sang NEUTRAL!
        assertFalse(boss.takeMinionDamage(8));
        assertEquals(BossMonster.Mood.NEUTRAL, boss.getMood());
        assertEquals(96, boss.getHpPercentage());
        assertTrue(boss.getMinionSpeedMultiplier() > happySpeedMult);

        // Giảm xuống <= 55% (còn 105/200 = 52.5%) -> chuyển sang TỨC GIẬN (ANGRY)!
        double neutralSpeedMult = boss.getMinionSpeedMultiplier();
        assertFalse(boss.takeMinionDamage(87));
        assertEquals(BossMonster.Mood.ANGRY, boss.getMood());
        assertEquals(53, boss.getHpPercentage());
        assertTrue(boss.getMinionSpeedMultiplier() > neutralSpeedMult);

        // Giảm xuống <= 25% (còn 45/200 = 22.5%) -> chuyển sang NỔI ĐIÊN (BERSERK)!
        double angrySpeedMult = boss.getMinionSpeedMultiplier();
        assertFalse(boss.takeMinionDamage(60));
        assertEquals(BossMonster.Mood.BERSERK, boss.getMood());
        assertEquals(23, boss.getHpPercentage());
        assertTrue(boss.getMinionSpeedMultiplier() > angrySpeedMult);

        // Kể cả khi Boss hồi máu trên mức Khó, sắc thái giận dữ vẫn không giảm lùi
        assertEquals(10, boss.healFromEscapedMinion(10));
        assertEquals(55, boss.getHp());
        assertEquals(BossMonster.Mood.BERSERK, boss.getMood());

        // Hạ gục hoàn toàn Boss
        assertTrue(boss.takeMinionDamage(55));
        assertEquals(0, boss.getHp());
        assertEquals(0, boss.getHpPercentage());
        assertFalse(boss.isAlive());
    }

    @Test
    void bossRequiresApproximatelyThirtyAverageMinionsToDefeat() {
        BossMonster boss = createBoss(); // 230 HP
        int kills = 0;
        while (boss.isAlive()) {
            kills++;
            // Trung bình từ của đệ dài ~7-8 ký tự
            int wordLen = (kills % 2 == 0) ? 8 : 7;
            boss.takeMinionDamage(wordLen);
        }
        assertTrue(kills >= 28 && kills <= 33, "Expected ~30 minions to defeat Boss, got " + kills);
    }

    @Test
    void minionSpeedMultiplierAlsoIncreasesOverElapsedBattleTime() {
        BossMonster boss = createBoss();
        double t0 = boss.getMinionSpeedMultiplier();
        boss.update(20.0);
        double t20 = boss.getMinionSpeedMultiplier();
        assertTrue(t20 > t0, "Expected minion speed multiplier to ramp up with Boss battle time");
    }

    @Test
    void renderShouldNotThrowAcrossAllMoods() {
        BossMonster boss = new BossMonster(100, new double[] {2.0, 1.8, 1.5, 1.2}, "Boss", 0, 1);
        BufferedImage image = new BufferedImage(600, 900, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            assertDoesNotThrow(() -> boss.render(g));
            boss.takeMinionDamage(10); // NEUTRAL
            assertDoesNotThrow(() -> boss.render(g));
            boss.takeMinionDamage(40); // ANGRY
            assertDoesNotThrow(() -> boss.render(g));
            boss.takeMinionDamage(30); // BERSERK
            assertDoesNotThrow(() -> boss.render(g));
        } finally {
            g.dispose();
        }
    }
}
