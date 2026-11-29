package coderanger.model;

import coderanger.util.GameConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Objects;

/**
 * Boss của Kì 8 (Bảo vệ Đồ Án).
 * Có 4 sắc thái biểu cảm tăng dần: Vui vẻ (ban đầu) -> Neutral (khi bị bắn) -> Tức giận -> Nổi điên.
 * Tốc độ quái do Boss triệu hồi tăng dần theo cả sắc thái lẫn thời gian chiến đấu;
 * ở chế độ Khó, nếu người chơi để lọt quái chạm vạch thì Boss sẽ được hồi phục máu.
 */
public class BossMonster extends Monster {

    public enum Mood {
        HAPPY(1, "VUI VẺ"),
        NEUTRAL(2, "NEUTRAL"),
        ANGRY(3, "TỨC GIẬN"),
        BERSERK(4, "NỔI ĐIÊN!");

        private final int spriteIndex;
        private final String label;

        Mood(int spriteIndex, String label) {
            this.spriteIndex = spriteIndex;
            this.label = label;
        }

        public int getSpriteIndex() {
            return spriteIndex;
        }

        public String getLabel() {
            return label;
        }
    }

    public static final int DEFAULT_MAX_HP = 230; // Cần diệt ~30 quái nhỏ (trung bình ~7.6 ký tự/quái)
    public static final int BOSS_WIDTH = 174;
    public static final int BOSS_HEIGHT = 156;

    private static final double[] DEFAULT_SUMMON_INTERVALS = {2.10, 1.85, 1.60, 1.38};

    private final String bossName;
    private final int maxHp;
    private final double[] summonIntervals; // 4 mức tương ứng 4 Mood

    private int hp;
    private Mood mood;
    private boolean hasTakenDamage;
    private double bossElapsedSeconds;
    private double summonElapsed;
    private boolean summonPending;
    private double hitFlashRemaining;

    public BossMonster(double elapsed, long seq) {
        this(DEFAULT_MAX_HP, DEFAULT_SUMMON_INTERVALS, GameConstants.BOSS_NAME, elapsed, seq);
    }

    public BossMonster(
            int maxHp,
            double[] summonIntervals,
            String bossName,
            double elapsed,
            long seq) {
        super(
            GameConstants.BOSS_CENTER_X - BOSS_WIDTH / 2.0,
            GameConstants.BOSS_CENTER_Y - BOSS_HEIGHT / 2.0,
            BOSS_WIDTH,
            BOSS_HEIGHT,
            "boss",
            elapsed,
            seq,
            100
        );
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp must be positive");
        }
        Objects.requireNonNull(summonIntervals, "summonIntervals must not be null");
        if (summonIntervals.length < 3 || summonIntervals.length > 4) {
            throw new IllegalArgumentException("summonIntervals must have 3 or 4 stages");
        }
        for (double interval : summonIntervals) {
            if (interval <= 0.0 || !Double.isFinite(interval)) {
                throw new IllegalArgumentException("summonIntervals must be finite and positive");
            }
        }
        this.bossName = (bossName == null || bossName.isBlank())
                ? GameConstants.BOSS_NAME
                : bossName.trim();
        this.maxHp = maxHp;
        if (summonIntervals.length == 4) {
            this.summonIntervals = summonIntervals.clone();
        } else {
            this.summonIntervals = new double[] {
                summonIntervals[0],
                summonIntervals[1],
                summonIntervals[2],
                Math.max(0.8, summonIntervals[2] * 0.85)
            };
        }
        this.hp = maxHp;
        this.mood = Mood.HAPPY;
        this.hasTakenDamage = false;
        this.bossElapsedSeconds = 0.0;
        this.summonElapsed = Math.max(0.0, this.summonIntervals[0] - 0.50);
        this.summonPending = false;
        this.hitFlashRemaining = 0.0;
    }

    public BossMonster(List<List<String>> legacyPhaseWords, double elapsed, long seq) {
        this(DEFAULT_MAX_HP, DEFAULT_SUMMON_INTERVALS, GameConstants.BOSS_NAME, elapsed, seq);
    }

    @Override
    public void update(double dt) {
        if (!isAlive() || dt <= 0.0) {
            return;
        }
        bossElapsedSeconds += dt;
        if (hitFlashRemaining > 0.0) {
            hitFlashRemaining = Math.max(0.0, hitFlashRemaining - dt);
        }

        summonElapsed += dt;
        double interval = currentSummonInterval();
        if (summonElapsed >= interval) {
            summonElapsed -= interval;
            if (summonElapsed > interval) {
                summonElapsed = 0.0;
            }
            summonPending = true;
        }
    }

    private double currentSummonInterval() {
        double base = summonIntervals[mood.ordinal()];
        // Nhịp thả quái cũng nhanh dần nhẹ theo thời gian chiến đấu (tối đa giảm 20%)
        double timeScale = Math.max(0.80, 1.0 - bossElapsedSeconds * 0.0025);
        return base * timeScale;
    }

    /**
     * Hệ số tăng tốc độ rơi của quái con dựa trên cả sắc thái của Boss và thời gian chiến đấu.
     */
    public double getMinionSpeedMultiplier() {
        double moodMult = switch (mood) {
            case HAPPY -> 1.00;
            case NEUTRAL -> 1.12;
            case ANGRY -> 1.26;
            case BERSERK -> 1.44;
        };
        double timeMult = 1.0 + Math.min(0.45, bossElapsedSeconds * 0.006);
        return moodMult * timeMult;
    }

    /**
     * Cấp độ kho từ khó (1..3) tương ứng sắc thái hiện tại của Boss.
     */
    public int getWordPoolPhase() {
        return switch (mood) {
            case HAPPY -> 1;
            case NEUTRAL -> (getHpRatio() > 0.72) ? 1 : 2;
            case ANGRY -> 2;
            case BERSERK -> 3;
        };
    }

    /**
     * Trừ máu Boss bằng độ dài từ của quái nhỏ vừa bị tiêu diệt.
     */
    public boolean takeMinionDamage(int wordLength) {
        if (wordLength <= 0) {
            throw new IllegalArgumentException("wordLength must be positive");
        }
        if (!isAlive()) {
            return false;
        }

        hasTakenDamage = true;
        hp = Math.max(0, hp - wordLength);
        hitFlashRemaining = 0.25;
        escalateMoodFromHp();

        if (hp == 0) {
            onDeath();
            return true;
        }
        return false;
    }

    /**
     * Hồi máu cho Boss (dùng ở chế độ Khó khi người chơi để lọt đệ chạm vạch nguy hiểm).
     *
     * @param healAmount lượng máu hồi (> 0)
     * @return lượng máu thực tế đã hồi phục
     */
    public int healFromEscapedMinion(int healAmount) {
        if (healAmount <= 0 || !isAlive() || hp >= maxHp) {
            return 0;
        }
        int before = hp;
        hp = Math.min(maxHp, hp + healAmount);
        return hp - before;
    }

    private void escalateMoodFromHp() {
        if (!hasTakenDamage) {
            return;
        }
        double ratio = getHpRatio();
        Mood target;
        if (ratio <= 0.25) {
            target = Mood.BERSERK;
        } else if (ratio <= 0.55) {
            target = Mood.ANGRY;
        } else {
            target = Mood.NEUTRAL;
        }
        // Sắc thái chỉ leo thang dần (Vui vẻ -> Neutral -> Tức giận -> Nổi điên), không tụt lùi
        if (target.ordinal() > mood.ordinal()) {
            mood = target;
        }
    }

    public boolean summonMinions() {
        boolean result = summonPending;
        summonPending = false;
        return result;
    }

    @Override
    public boolean checkNextChar(char input) {
        return false;
    }

    @Override
    public boolean isCompleted() {
        return !isAlive();
    }

    @Override
    public String getRemainingWord() {
        return "";
    }

    @Override
    public void onDeath() {
        if (isAlive()) {
            setAlive(false);
        }
    }

    public String getBossName() {
        return bossName;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public double getHpRatio() {
        return Math.max(0.0, Math.min(1.0, hp / (double) maxHp));
    }

    public int getHpPercentage() {
        if (hp <= 0) {
            return 0;
        }
        if (hp >= maxHp) {
            return 100;
        }
        return Math.max(1, (int) Math.round((hp * 100.0) / maxHp));
    }

    public Mood getMood() {
        return mood;
    }

    public int getPhase() {
        return mood.getSpriteIndex(); // 1..4
    }

    public double getBossElapsedSeconds() {
        return bossElapsedSeconds;
    }

    public double getHitFlashRemaining() {
        return hitFlashRemaining;
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public void render(Graphics2D g) {
        if (!isAlive()) {
            return;
        }

        Color oldColor = g.getColor();
        Font oldFont = g.getFont();

        int x = (int) getX();
        int y = (int) getY();

        g.setColor(new Color(120, 35, 160));
        g.fillRoundRect(x, y, BOSS_WIDTH, BOSS_HEIGHT, 24, 24);
        g.setColor(Color.MAGENTA);
        g.drawRoundRect(x, y, BOSS_WIDTH, BOSS_HEIGHT, 24, 24);

        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g.drawString(bossName + " [" + mood.getLabel() + "] " + getHpPercentage() + "%", x + 8, y + 26);

        g.setColor(oldColor);
        g.setFont(oldFont);
    }

    @Override
    public Rectangle2D getBounds() {
        return new Rectangle2D.Double(getX(), getY(), BOSS_WIDTH, BOSS_HEIGHT);
    }
}
