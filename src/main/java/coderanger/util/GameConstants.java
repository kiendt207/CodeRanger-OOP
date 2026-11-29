package coderanger.util;

public final class GameConstants {
    public static final int WIDTH = 540;
    public static final int HEIGHT = 900;
    public static final int PLAYER_X = 270;
    public static final int PLAYER_Y = 820;
    public static final int DANGER_Y = 760;

    public static final double WAVE_DURATION = 35.0;
    public static final int NORMAL_WAVES = 7;
    public static final int BOSS_WAVE = 8;
    public static final double BOSS_START = WAVE_DURATION * NORMAL_WAVES; // 245.0s (Kì 8)

    public static final int BOSS_CENTER_X = 270;
    public static final int BOSS_CENTER_Y = 220;

    // Tùy chỉnh tên hiển thị của Boss tại dòng dưới đây:
    public static final String BOSS_NAME = "BOSS SOICT THT";

    // Giới hạn kỹ năng chủ động trong mỗi lượt chơi
    public static final int MAX_SHOCKWAVE_USES = 2;
    public static final double ACTIVE_SHIELD_DURATION = 4.0;

    private GameConstants() {}
}
