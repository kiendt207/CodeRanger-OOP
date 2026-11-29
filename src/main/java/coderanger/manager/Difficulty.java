package coderanger.manager;

import coderanger.util.GameConstants;
import java.util.Objects;

public class Difficulty {

    public enum Mode {
        EASY(
                "DỄ",
                "Quái ít & rơi chậm, từ ngắn, tắt phạt tăng tốc khi giữ Combo, +2 Khiên đầu trận"),
        MEDIUM(
                "TRUNG BÌNH",
                "Giảm lượng quái mỗi kì vừa sức sinh viên, nhịp độ cân bằng kịch tính"),
        HARD(
                "KHÓ",
                "Mật độ quái dày đặc như bản gốc, Overdrive dồn dập cho cao thủ gõ phím");

        private final String displayName;
        private final String description;

        Mode(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }
    }

    private Mode mode;

    public Difficulty() {
        this(Mode.HARD);
    }

    public Difficulty(Mode mode) {
        this.mode = Objects.requireNonNull(mode, "mode");
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = Objects.requireNonNull(mode, "mode");
    }

    public int level(double survivalSeconds) {
        if (survivalSeconds < 0) {
            survivalSeconds = 0;
        }
        int tier = (int) Math.floor(survivalSeconds / GameConstants.WAVE_DURATION);
        return Math.min(GameConstants.NORMAL_WAVES, tier); // 0..7 (7 = Kì 8 Boss)
    }

    public int wordLevel(int tier) {
        int clamped = Math.max(0, Math.min(6, tier));
        return switch (mode) {
            case EASY -> switch (clamped) {
                case 0, 1, 2 -> 0;
                case 3, 4 -> 1;
                default -> 2;
            };
            case MEDIUM -> switch (clamped) {
                case 0, 1 -> 0;
                case 2, 3 -> 1;
                case 4, 5 -> 2;
                default -> 3;
            };
            case HARD -> switch (clamped) {
                case 0, 1 -> 0;
                case 2, 3 -> 1;
                case 4 -> 2;
                default -> 3;
            };
        };
    }

    public double normalInterval(double now) {
        int tier = level(now);
        if (tier >= GameConstants.NORMAL_WAVES) {
            return Double.MAX_VALUE;
        }
        return switch (mode) {
            case EASY -> switch (tier) {
                case 0 -> 3.50;
                case 1 -> 3.25;
                case 2 -> 3.00;
                case 3 -> 2.80;
                case 4 -> 2.65;
                case 5 -> 2.50;
                default -> 2.35;
            };
            case MEDIUM -> switch (tier) {
                case 0 -> 2.90;
                case 1 -> 2.65;
                case 2 -> 2.40;
                case 3 -> 2.20;
                case 4 -> 2.05;
                case 5 -> 1.90;
                default -> 1.75;
            };
            case HARD -> switch (tier) {
                case 0 -> 2.40;
                case 1 -> 2.10;
                case 2 -> 1.85;
                case 3 -> 1.65;
                case 4 -> 1.45;
                case 5 -> 1.30;
                default -> 1.15;
            };
        };
    }

    public double normalSpeed(double now) {
        int tier = level(now);
        return switch (mode) {
            case EASY -> switch (tier) {
                case 0 -> 44.0;
                case 1 -> 48.0;
                case 2 -> 52.0;
                case 3 -> 56.0;
                case 4 -> 60.0;
                case 5 -> 64.0;
                case 6 -> 68.0;
                default -> 50.0; // Boss minions
            };
            case MEDIUM -> switch (tier) {
                case 0 -> 55.0;
                case 1 -> 62.0;
                case 2 -> 69.0;
                case 3 -> 76.0;
                case 4 -> 82.0;
                case 5 -> 88.0;
                case 6 -> 94.0;
                default -> 64.0; // Boss minions
            };
            case HARD -> switch (tier) {
                case 0 -> 68.0;
                case 1 -> 78.0;
                case 2 -> 88.0;
                case 3 -> 98.0;
                case 4 -> 108.0;
                case 5 -> 118.0;
                case 6 -> 128.0;
                default -> 78.0; // Boss minions
            };
        };
    }

    public double bonusInterval(double now) {
        int tier = level(now);
        if (tier >= GameConstants.NORMAL_WAVES) {
            return Double.MAX_VALUE;
        }
        return switch (mode) {
            case EASY -> switch (tier) {
                case 0 -> 13.5;
                case 1 -> 13.0;
                case 2 -> 12.5;
                case 3 -> 12.0;
                case 4 -> 12.0;
                case 5 -> 11.5;
                default -> 11.0;
            };
            case MEDIUM -> switch (tier) {
                case 0 -> 16.0;
                case 1 -> 15.5;
                case 2 -> 15.0;
                case 3 -> 14.5;
                case 4 -> 14.0;
                case 5 -> 13.5;
                default -> 13.0;
            };
            case HARD -> switch (tier) {
                case 0 -> 18.0;
                case 1 -> 17.0;
                case 2 -> 16.0;
                case 3 -> 15.5;
                case 4 -> 15.0;
                case 5 -> 14.5;
                default -> 14.0;
            };
        };
    }

    public double bonusSpeed(double now) {
        int tier = level(now);
        if (tier >= GameConstants.NORMAL_WAVES) {
            return 0.0;
        }
        double scale = switch (mode) {
            case EASY -> 0.72;
            case MEDIUM -> 0.85;
            case HARD -> 1.00;
        };
        double base = switch (tier) {
            case 0 -> 92.0;
            case 1 -> 105.0;
            case 2 -> 121.0;
            case 3 -> 135.0;
            case 4 -> 151.0;
            case 5 -> 168.0;
            default -> 185.0;
        };
        return base * scale;
    }

    public int maxNormals(double now) {
        int tier = level(now);
        return switch (mode) {
            case EASY -> switch (tier) {
                case 0, 1 -> 2;
                case 2, 3 -> 3;
                case 4, 5 -> 4;
                case 6 -> 5;
                default -> 3;
            };
            case MEDIUM -> switch (tier) {
                case 0 -> 3;
                case 1, 2 -> 4;
                case 3, 4 -> 5;
                case 5 -> 6;
                case 6 -> 7;
                default -> 4;
            };
            case HARD -> switch (tier) {
                case 0 -> 6;
                case 1 -> 7;
                case 2 -> 8;
                case 3 -> 9;
                case 4 -> 10;
                case 5 -> 11;
                case 6 -> 12;
                default -> 5;
            };
        };
    }

    public int initialShieldCharges() {
        return mode == Mode.EASY ? 2 : 1;
    }

    public int bossMaxHp() {
        return switch (mode) {
            case EASY -> 210;   // ~28 quái nhỏ
            case MEDIUM -> 230; // ~30 quái nhỏ
            case HARD -> 250;   // ~32 quái nhỏ (+ hồi máu nếu lọt quái)
        };
    }

    public int bossMaxMinions() {
        return switch (mode) {
            case EASY -> 4;
            case MEDIUM -> 5;
            case HARD -> 6;
        };
    }

    public double[] bossSummonIntervals() {
        return switch (mode) {
            case EASY -> new double[] {2.50, 2.25, 2.00, 1.80};
            case MEDIUM -> new double[] {2.10, 1.85, 1.60, 1.38};
            case HARD -> new double[] {1.80, 1.55, 1.32, 1.12};
        };
    }

    // ================ Streak Escalation (Overdrive) ================

    public int streakTier(int streak) {
        if (streak >= 45) return 4;
        if (streak >= 30) return 3;
        if (streak >= 20) return 2;
        if (streak >= 10) return 1;
        return 0;
    }

    public double streakIntervalMultiplier(int streak) {
        int tier = streakTier(streak);
        return switch (mode) {
            case EASY -> 1.00; // Không phạt tăng tốc ở chế độ Dễ
            case MEDIUM -> switch (tier) {
                case 1 -> 0.94;
                case 2 -> 0.90;
                case 3 -> 0.86;
                case 4 -> 0.82;
                default -> 1.00;
            };
            case HARD -> switch (tier) {
                case 1 -> 0.88;
                case 2 -> 0.78;
                case 3 -> 0.68;
                case 4 -> 0.58;
                default -> 1.00;
            };
        };
    }

    public int streakExtraMaxNormals(int streak) {
        int tier = streakTier(streak);
        return switch (mode) {
            case EASY -> 0;
            case MEDIUM -> switch (tier) {
                case 2, 3 -> 1;
                case 4 -> 2;
                default -> 0;
            };
            case HARD -> tier;
        };
    }

    public double streakSpeedMultiplier(int streak) {
        int tier = streakTier(streak);
        return switch (mode) {
            case EASY -> 1.00;
            case MEDIUM -> switch (tier) {
                case 1 -> 1.02;
                case 2 -> 1.04;
                case 3 -> 1.06;
                case 4 -> 1.08;
                default -> 1.00;
            };
            case HARD -> switch (tier) {
                case 1 -> 1.05;
                case 2 -> 1.10;
                case 3 -> 1.14;
                case 4 -> 1.18;
                default -> 1.00;
            };
        };
    }

    public double effectiveNormalInterval(double now, int streak) {
        double base = normalInterval(now);
        if (base == Double.MAX_VALUE) {
            return Double.MAX_VALUE;
        }
        return base * streakIntervalMultiplier(streak);
    }

    public int effectiveMaxNormals(double now, int streak) {
        if (level(now) >= GameConstants.NORMAL_WAVES) {
            return maxNormals(now);
        }
        return maxNormals(now) + streakExtraMaxNormals(streak);
    }

    public double effectiveNormalSpeed(double now, int streak) {
        if (level(now) >= GameConstants.NORMAL_WAVES) {
            return normalSpeed(now);
        }
        return normalSpeed(now) * streakSpeedMultiplier(streak);
    }

    public String streakLabel(int streak) {
        if (mode == Mode.EASY) {
            return streak >= 10 ? "COMBO BONUS" : "";
        }
        return switch (streakTier(streak)) {
            case 1 -> "OVERDRIVE I";
            case 2 -> "OVERDRIVE II";
            case 3 -> "OVERDRIVE III";
            case 4 -> "FEVER MAX!";
            default -> "";
        };
    }
}
