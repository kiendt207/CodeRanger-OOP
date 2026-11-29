package coderanger.manager;

import coderanger.model.BossMonster;
import coderanger.model.LaserEffect;
import coderanger.model.Monster;
import coderanger.model.Player;
import coderanger.model.ShockwaveEffect;
import coderanger.util.GameConstants;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class GameManager {
    public enum GameState { MENU, PLAYING, PAUSED, VICTORY_ANIMATION, WIN, LOSS, RESULTS }

    public static final int MAX_SHOCKWAVE_USES = GameConstants.MAX_SHOCKWAVE_USES;

    private GameState state;
    private final HistoryStore historyStore;
    private final MonsterFactory monsterFactory;
    private final Difficulty difficulty;

    private final Player player;
    private final TargetManager targetManager;
    private final WaveManager waveManager;
    private final BuffManager buffManager;
    private final GameStats stats;

    private final List<Monster> monsters;
    private final List<LaserEffect> effects;
    private final List<ShockwaveEffect> shockwaves;

    private double elapsedSeconds;
    private String playerName;
    private boolean resultSaved;
    private GameRecord finalRecord;
    private double victoryAnimationRemaining;
    private String saveErrorMessage;
    private int shockwaveUsesRemaining;

    // Read-only event counters for audio/visual feedback (UI observes deltas without mutating domain)
    private long strikeEvents;
    private long missEvents;
    private long killEvents;
    private long shockwaveEvents;
    private long shieldActivateEvents;
    private long shieldBlockEvents;
    private long bonusBuffEvents;
    private long hpLostEvents;
    private long bossWordBreakEvents;
    private long bossHealEvents;
    private long bossAppearEvents;
    private long skillDeniedEvents;
    private int lastBossHpAtEnd;
    private int lastBossDamageAmount;
    private int lastBossHealAmount;

    public GameManager(HistoryStore historyStore, MonsterFactory monsterFactory) {
        this(historyStore, monsterFactory, new TargetManager());
    }

    GameManager(HistoryStore historyStore, MonsterFactory monsterFactory, TargetManager tm) {
        this.historyStore = Objects.requireNonNull(historyStore, "historyStore");
        this.monsterFactory = Objects.requireNonNull(monsterFactory, "monsterFactory");
        this.difficulty = new Difficulty();

        this.player = new Player();
        this.targetManager = Objects.requireNonNull(tm, "targetManager");
        this.waveManager = new WaveManager(difficulty, monsterFactory);
        this.buffManager = new BuffManager();
        this.stats = new GameStats();

        this.monsters = new ArrayList<>();
        this.effects = new ArrayList<>();
        this.shockwaves = new ArrayList<>();
        this.state = GameState.MENU;
        this.elapsedSeconds = 0.0;
        this.playerName = "Player";
        this.resultSaved = false;
        this.shockwaveUsesRemaining = MAX_SHOCKWAVE_USES;
    }

    public void start(String name) {
        start(name, difficulty.getMode());
    }

    public void start(String name, Difficulty.Mode mode) {
        Difficulty.Mode chosen = mode != null ? mode : Difficulty.Mode.MEDIUM;
        this.difficulty.setMode(chosen);
        this.monsterFactory.setDifficultyMode(chosen);

        this.playerName = (name == null || name.trim().isEmpty()) ? "Player" : name.trim();
        player.reset(difficulty.initialShieldCharges());
        stats.reset();
        monsters.clear();
        effects.clear();
        shockwaves.clear();
        targetManager.unlockTarget();
        waveManager.reset();
        waveManager.primeInitialSpawn();
        monsterFactory.reset();

        this.state = GameState.PLAYING;
        this.elapsedSeconds = 0.0;
        this.resultSaved = false;
        this.finalRecord = null;
        this.saveErrorMessage = null;
        this.shockwaveUsesRemaining = MAX_SHOCKWAVE_USES;
        this.victoryAnimationRemaining = 0.0;
        this.lastBossHpAtEnd = 0;
        this.lastBossDamageAmount = 0;
        this.lastBossHealAmount = 0;

        this.strikeEvents = 0;
        this.missEvents = 0;
        this.killEvents = 0;
        this.shockwaveEvents = 0;
        this.shieldActivateEvents = 0;
        this.shieldBlockEvents = 0;
        this.bonusBuffEvents = 0;
        this.hpLostEvents = 0;
        this.bossWordBreakEvents = 0;
        this.bossHealEvents = 0;
        this.bossAppearEvents = 0;
        this.skillDeniedEvents = 0;
    }

    public void abandonToMenu() {
        targetManager.unlockTarget();
        monsters.clear();
        effects.clear();
        shockwaves.clear();
        state = GameState.MENU;
    }

    public void update(double dt) {
        if (state == GameState.VICTORY_ANIMATION) {
            if (!Double.isFinite(dt) || dt < 0.0) {
                throw new IllegalArgumentException("dt must be finite and non-negative");
            }
            victoryAnimationRemaining = Math.max(0.0, victoryAnimationRemaining - dt);
            if (victoryAnimationRemaining == 0.0) {
                state = GameState.WIN;
                saveAndSnapshot("WIN");
            }
            return;
        }
        if (state != GameState.PLAYING) return;
        if (!Double.isFinite(dt) || dt < 0.0) {
            throw new IllegalArgumentException("dt must be finite and non-negative");
        }

        elapsedSeconds += dt;
        player.update(dt);

        List<Monster> spawned = waveManager.update(dt, elapsedSeconds, monsters, stats.getStreak());
        monsters.addAll(spawned);
        if (waveManager.isBossDue(elapsedSeconds)) {
            monsters.removeIf(monster -> !monster.isBoss());
            targetManager.unlockTarget();
            Monster boss = monsterFactory.createBoss(elapsedSeconds);
            if (boss == null || !boss.isBoss()) {
                throw new IllegalStateException("MonsterFactory must create a boss at the boss wave");
            }
            monsters.add(boss);
            waveManager.markBossSpawned();
            bossAppearEvents++;
        }

        for (Monster m : monsters) {
            if (m.isAlive()) {
                m.update(dt);
            }
        }

        BossMonster boss = findActiveBoss();
        if (boss != null) {
            lastBossHpAtEnd = boss.getHpPercentage();
            long activeMinions = monsters.stream()
                    .filter(Monster::isAlive)
                    .filter(Monster::isMinion)
                    .count();
            if (boss.summonMinions() && activeMinions < difficulty.bossMaxMinions()) {
                Monster minion = monsterFactory.createBossMinion(
                        boss.getWordPoolPhase(),
                        elapsedSeconds,
                        boss.getMinionSpeedMultiplier()
                );
                if (minion == null || !minion.isMinion()) {
                    throw new IllegalStateException("MonsterFactory must create a minion");
                }
                monsters.add(minion);
            }
        }

        List<Monster> crossing = monsters.stream()
                .filter(m -> m.isAlive() && !m.isBoss() && m.getY() >= GameConstants.DANGER_Y)
                .sorted(Comparator.comparingLong(Monster::getSpawnSequence))
                .toList();

        for (Monster m : crossing) {
            m.setAlive(false);
            if (targetManager.getLockedTarget() == m) {
                targetManager.unlockTarget();
            }

            // Ở chế độ KHÓ, nếu người chơi để lọt đệ của Boss thì Boss được hồi phục máu!
            if (m.isMinion() && difficulty.getMode() == Difficulty.Mode.HARD) {
                BossMonster currentBoss = findActiveBoss();
                if (currentBoss != null) {
                    int healAmt = Math.max(5, m.getFullWord().length());
                    int actualHealed = currentBoss.healFromEscapedMinion(healAmt);
                    if (actualHealed > 0) {
                        lastBossHealAmount = actualHealed;
                        bossHealEvents++;
                        lastBossHpAtEnd = currentBoss.getHpPercentage();
                    }
                }
            }

            applyPlayerDamage(1);

            if (player.getHp() == 0) {
                enterLossState();
                return;
            }
        }

        for (LaserEffect effect : effects) {
            effect.update(dt);
        }
        effects.removeIf(e -> !e.isAlive());

        for (ShockwaveEffect sw : shockwaves) {
            sw.update(dt);
        }
        shockwaves.removeIf(sw -> !sw.isAlive());

        monsters.removeIf(m -> !m.isAlive());
    }

    private BossMonster findActiveBoss() {
        return monsters.stream()
                .filter(Monster::isBoss)
                .filter(Monster::isAlive)
                .map(BossMonster.class::cast)
                .findFirst()
                .orElse(null);
    }

    private void applyPlayerDamage(int amount) {
        if (player.isShieldActive()) {
            shieldBlockEvents++;
            return;
        }
        int hpLost = player.takeDamage(amount);
        if (hpLost > 0) {
            hpLostEvents += hpLost;
        }
        stats.resetStreak();
    }

    /**
     * Chủ động kích hoạt kỹ năng Shockwave: tiêu diệt toàn bộ quái thường/bonus/minion
     * đang có trên màn hình. Giới hạn tối đa {@link #MAX_SHOCKWAVE_USES} lần mỗi trận.
     */
    public boolean activateShockwave() {
        if (state != GameState.PLAYING) {
            return false;
        }
        if (shockwaveUsesRemaining <= 0) {
            skillDeniedEvents++;
            return false;
        }

        List<Monster> victims = monsters.stream()
                .filter(Monster::isAlive)
                .filter(m -> !m.isBoss())
                .toList();
        if (victims.isEmpty()) {
            skillDeniedEvents++;
            return false;
        }

        shockwaveUsesRemaining--;
        shockwaveEvents++;

        BossMonster activeBoss = findActiveBoss();
        boolean bossDefeated = false;

        for (Monster victim : victims) {
            shockwaves.add(new ShockwaveEffect(
                    GameConstants.PLAYER_X,
                    GameConstants.PLAYER_Y - 12,
                    victim.getCenterX(),
                    victim.getCenterY()
            ));
            stats.recordKill(victim, false, true);
            killEvents++;
            if (victim.isBonus()) {
                buffManager.applyBonus(player);
                bonusBuffEvents++;
            }
            victim.onDeath();

            if (victim.isMinion() && activeBoss != null && activeBoss.isAlive()) {
                if (damageBossFromMinion(activeBoss, victim)) {
                    bossDefeated = true;
                }
            }
        }

        Monster locked = targetManager.getLockedTarget();
        if (locked != null && !locked.isAlive()) {
            targetManager.unlockTarget();
        }
        monsters.removeIf(m -> !m.isAlive());

        if (bossDefeated) {
            stats.recordBossDeath();
            beginVictoryAnimation();
        }
        return true;
    }

    /**
     * Chủ động kích hoạt Khiên bảo vệ trong 4 giây nếu còn lượt khiên dự trữ
     * và hiện tại khiên chưa bật.
     */
    public boolean activateShield() {
        if (state != GameState.PLAYING) {
            return false;
        }
        if (player.activateShield()) {
            shieldActivateEvents++;
            return true;
        }
        skillDeniedEvents++;
        return false;
    }

    private boolean damageBossFromMinion(BossMonster boss, Monster minion) {
        int wordDamage = Math.max(1, minion.getFullWord().length());
        effects.add(new LaserEffect(
                minion.getCenterX(),
                minion.getCenterY(),
                boss.getCenterX(),
                boss.getCenterY()
        ));
        stats.recordBossWord();
        lastBossDamageAmount = wordDamage;
        bossWordBreakEvents++;
        boolean defeated = boss.takeMinionDamage(wordDamage);
        lastBossHpAtEnd = boss.getHpPercentage();
        return defeated;
    }

    public void handleCharacter(char c) {
        if (state != GameState.PLAYING) return;

        Monster target = targetManager.findAndLockTarget(c, monsters);
        if (target == null) {
            stats.recordKey(false);
            missEvents++;
            return;
        }

        boolean matched = targetManager.processInput(c);
        stats.recordKey(matched);

        if (matched) {
            strikeEvents++;
            effects.add(new LaserEffect(
                    GameConstants.PLAYER_X,
                    GameConstants.PLAYER_Y - 12,
                    target.getCenterX(),
                    target.getCenterY()
            ));

            if (target.isCompleted()) {
                boolean isQuick = target.isQuickKill(elapsedSeconds);
                stats.recordKill(target, isQuick, false);
                killEvents++;
                if (target.isBonus()) {
                    buffManager.applyBonus(player);
                    bonusBuffEvents++;
                }

                target.onDeath();
                targetManager.unlockTarget();

                if (target.isMinion()) {
                    BossMonster boss = findActiveBoss();
                    if (boss != null) {
                        boolean defeated = damageBossFromMinion(boss, target);
                        if (defeated) {
                            stats.recordBossDeath();
                            beginVictoryAnimation();
                        }
                    }
                }
            }
        } else {
            missEvents++;
        }
    }

    void addMonster(Monster monster) {
        monsters.add(Objects.requireNonNull(monster, "monster"));
    }

    public void togglePause() {
        if (state == GameState.PLAYING) state = GameState.PAUSED;
        else if (state == GameState.PAUSED) state = GameState.PLAYING;
    }

    public void pause() {
        if (state == GameState.PLAYING) state = GameState.PAUSED;
    }

    private void saveAndSnapshot(String outcome) {
        if (resultSaved) return;
        finalRecord = stats.snapshot(playerName, elapsedSeconds, outcome, waveManager.getCurrentWave(), player);
        try {
            historyStore.save(finalRecord);
        } catch (java.io.IOException e) {
            saveErrorMessage = e.getMessage();
            System.err.println("Unable to save game history: " + e.getMessage());
        }
        resultSaved = true;
    }

    private void enterLossState() {
        state = GameState.LOSS;
        targetManager.unlockTarget();
        effects.clear();
        shockwaves.clear();
        monsters.removeIf(monster -> !monster.isAlive());
        saveAndSnapshot("LOSS");
    }

    private void beginVictoryAnimation() {
        state = GameState.VICTORY_ANIMATION;
        victoryAnimationRemaining = 2.5;
        targetManager.unlockTarget();
        effects.clear();
        shockwaves.clear();
        monsters.removeIf(Monster::isMinion);
    }

    // Snapshot & read-only getters for UI
    public GameState getState() { return state; }
    public Player getPlayer() { return player; }
    public List<Monster> getMonsters() { return List.copyOf(monsters); }
    public List<LaserEffect> getEffects() { return List.copyOf(effects); }
    public List<ShockwaveEffect> getShockwaves() { return List.copyOf(shockwaves); }
    public GameStats getStats() { return stats; }
    public TargetManager getTargetManager() { return targetManager; }
    public Difficulty getDifficulty() { return difficulty; }
    public GameRecord getResult() { return finalRecord; }
    public double getElapsedSeconds() { return elapsedSeconds; }
    public double getVictoryAnimationRemaining() { return victoryAnimationRemaining; }
    public int getCurrentWave() { return waveManager.getCurrentWave(); }
    public int getShockwaveUsesRemaining() { return shockwaveUsesRemaining; }
    public HistoryStore getHistoryStore() { return historyStore; }
    public String getPlayerName() { return playerName; }
    public String getSaveErrorMessage() { return saveErrorMessage; }
    public int getLastBossHpAtEnd() { return lastBossHpAtEnd; }
    public int getLastBossDamageAmount() { return lastBossDamageAmount; }
    public int getLastBossHealAmount() { return lastBossHealAmount; }

    public long getStrikeEvents() { return strikeEvents; }
    public long getMissEvents() { return missEvents; }
    public long getKillEvents() { return killEvents; }
    public long getShockwaveEvents() { return shockwaveEvents; }
    public long getShieldActivateEvents() { return shieldActivateEvents; }
    public long getShieldBlockEvents() { return shieldBlockEvents; }
    public long getBonusBuffEvents() { return bonusBuffEvents; }
    public long getHpLostEvents() { return hpLostEvents; }
    public long getBossWordBreakEvents() { return bossWordBreakEvents; }
    public long getBossHealEvents() { return bossHealEvents; }
    public long getBossAppearEvents() { return bossAppearEvents; }
    public long getSkillDeniedEvents() { return skillDeniedEvents; }
}
