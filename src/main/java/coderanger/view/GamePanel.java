package coderanger.view;

import coderanger.audio.SoundEffect;
import coderanger.audio.SoundEngine;
import coderanger.manager.GameManager;
import coderanger.model.LaserEffect;
import coderanger.model.Monster;
import coderanger.model.ShockwaveEffect;
import coderanger.resource.ResourceManager;
import coderanger.util.GameConstants;
import coderanger.view.pixel.PixelParticleSystem;
import coderanger.view.pixel.PixelSpriteRenderer;
import coderanger.view.pixel.PixelTheme;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.List;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class GamePanel extends JPanel {
    private final GameManager manager;
    private final ResourceManager resources;
    private final SoundEngine soundEngine;
    private final PixelSpriteRenderer renderer;
    private final PixelParticleSystem particles;
    private final Runnable onReturnToMenu;
    private final Runnable onRefocusGame;

    private double victoryAnimTime = 0.0;
    private double animClock = 0.0;
    private double castFlashRemaining = 0.0;
    private double hurtFlashRemaining = 0.0;
    private Point hoverLogical = null;

    // Observed read-only counters for non-intrusive visual/audio triggers
    private long seenStrikes;
    private long seenMisses;
    private long seenKills;
    private long seenShockwaves;
    private long seenShieldActivates;
    private long seenShieldBlocks;
    private long seenBonusBuffs;
    private long seenHpLosses;
    private long seenBossBreaks;
    private long seenBossHeals;
    private long seenBossAppears;
    private long seenSkillDenied;
    private int seenWave = 1;
    private int seenStreakTier = 0;

    public GamePanel(GameManager manager, ResourceManager resources) {
        this(manager, resources, new SoundEngine(true), () -> { }, () -> { });
    }

    public GamePanel(GameManager manager, ResourceManager resources, SoundEngine soundEngine) {
        this(manager, resources, soundEngine, () -> { }, () -> { });
    }

    public GamePanel(
            GameManager manager,
            ResourceManager resources,
            SoundEngine soundEngine,
            Runnable onReturnToMenu,
            Runnable onRefocusGame) {
        this.manager = manager;
        this.resources = resources != null ? resources : new ResourceManager();
        this.soundEngine = soundEngine;
        this.onReturnToMenu = onReturnToMenu != null ? onReturnToMenu : () -> { };
        this.onRefocusGame = onRefocusGame != null ? onRefocusGame : () -> { };
        this.renderer = new PixelSpriteRenderer(this.resources, this.soundEngine);
        this.particles = new PixelParticleSystem();
        setBackground(PixelTheme.PIXEL_INK);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleLogicalClick(e.getX(), e.getY());
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                updateHoverState(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverLogical = null;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private Point toLogicalPoint(int rawX, int rawY) {
        int panelW = Math.max(1, getWidth());
        int panelH = Math.max(1, getHeight());
        double scale = Math.min(
                (double) panelW / GameConstants.WIDTH,
                (double) panelH / GameConstants.HEIGHT);
        int xOffset = (int) ((panelW - GameConstants.WIDTH * scale) / 2);
        int yOffset = (int) ((panelH - GameConstants.HEIGHT * scale) / 2);

        int lx = (int) Math.round((rawX - xOffset) / scale);
        int ly = (int) Math.round((rawY - yOffset) / scale);
        return new Point(lx, ly);
    }

    private void updateHoverState(int rawX, int rawY) {
        Point p = toLogicalPoint(rawX, rawY);
        hoverLogical = p;
        boolean interactive = PixelSpriteRenderer.MUTE_BUTTON_BOUNDS.contains(p);
        if (manager.getState() == GameManager.GameState.PAUSED) {
            interactive |= PixelSpriteRenderer.PAUSE_RESUME_BOUNDS.contains(p)
                    || PixelSpriteRenderer.PAUSE_HOME_BOUNDS.contains(p);
        } else if (manager.getState() == GameManager.GameState.PLAYING) {
            interactive |= PixelSpriteRenderer.SHOCKWAVE_BUTTON_BOUNDS.contains(p)
                    || PixelSpriteRenderer.SHIELD_BUTTON_BOUNDS.contains(p);
        }
        setCursor(interactive
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        repaint();
    }

    private void handleLogicalClick(int rawX, int rawY) {
        Point p = toLogicalPoint(rawX, rawY);
        if (PixelSpriteRenderer.MUTE_BUTTON_BOUNDS.contains(p) && soundEngine != null) {
            soundEngine.toggleMute();
            if (!soundEngine.isMuted()) {
                soundEngine.play(SoundEffect.UI_CLICK);
            }
            onRefocusGame.run();
            repaint();
            return;
        }

        if (manager.getState() == GameManager.GameState.PAUSED) {
            if (PixelSpriteRenderer.PAUSE_RESUME_BOUNDS.contains(p)) {
                if (soundEngine != null) {
                    soundEngine.play(SoundEffect.UI_CLICK);
                }
                manager.togglePause();
                onRefocusGame.run();
                repaint();
                return;
            }
            if (PixelSpriteRenderer.PAUSE_HOME_BOUNDS.contains(p)) {
                if (soundEngine != null) {
                    soundEngine.play(SoundEffect.UI_CLICK);
                }
                manager.abandonToMenu();
                onReturnToMenu.run();
                return;
            }
        }

        if (manager.getState() == GameManager.GameState.PLAYING) {
            if (PixelSpriteRenderer.SHOCKWAVE_BUTTON_BOUNDS.contains(p)) {
                manager.activateShockwave();
                onRefocusGame.run();
                repaint();
                return;
            }
            if (PixelSpriteRenderer.SHIELD_BUTTON_BOUNDS.contains(p)) {
                manager.activateShield();
                onRefocusGame.run();
                repaint();
                return;
            }
        }
        onRefocusGame.run();
    }

    public void resetVisualTracking() {
        particles.clear();
        animClock = 0.0;
        castFlashRemaining = 0.0;
        hurtFlashRemaining = 0.0;
        seenStrikes = manager.getStrikeEvents();
        seenMisses = manager.getMissEvents();
        seenKills = manager.getKillEvents();
        seenShockwaves = manager.getShockwaveEvents();
        seenShieldActivates = manager.getShieldActivateEvents();
        seenShieldBlocks = manager.getShieldBlockEvents();
        seenBonusBuffs = manager.getBonusBuffEvents();
        seenHpLosses = manager.getHpLostEvents();
        seenBossBreaks = manager.getBossWordBreakEvents();
        seenBossHeals = manager.getBossHealEvents();
        seenBossAppears = manager.getBossAppearEvents();
        seenSkillDenied = manager.getSkillDeniedEvents();
        seenWave = manager.getCurrentWave();
        seenStreakTier = 0;
    }

    public void tickVisuals(double dt) {
        if (!Double.isFinite(dt) || dt < 0.0) {
            return;
        }
        animClock += dt;
        castFlashRemaining = Math.max(0.0, castFlashRemaining - dt);
        hurtFlashRemaining = Math.max(0.0, hurtFlashRemaining - dt);
        particles.update(dt);

        if (manager.getState() == GameManager.GameState.VICTORY_ANIMATION) {
            particles.spawnVictoryConfetti();
        }

        int streak = manager.getStats().getStreak();
        boolean fever = streak >= 10;

        if (manager.getStrikeEvents() > seenStrikes) {
            seenStrikes = manager.getStrikeEvents();
            castFlashRemaining = 0.22;
            if (soundEngine != null) {
                soundEngine.playStrike(streak);
            }
            List<LaserEffect> lasers = manager.getEffects();
            if (!lasers.isEmpty()) {
                LaserEffect latest = lasers.get(lasers.size() - 1);
                particles.spawnStrikeSparks(latest.getEndX(), latest.getEndY(), fever);
            }
        }

        if (manager.getMissEvents() > seenMisses) {
            seenMisses = manager.getMissEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.MISS);
            }
            particles.spawnFloatingText(
                    GameConstants.PLAYER_X, GameConstants.PLAYER_Y - 54,
                    "TRƯỢT PHÍM!", PixelTheme.ALERT_RED);
        }

        if (manager.getShockwaveEvents() > seenShockwaves) {
            seenShockwaves = manager.getShockwaveEvents();
            seenKills = manager.getKillEvents();
            castFlashRemaining = 0.35;
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.SHOCKWAVE_ULT);
            }
            particles.triggerShake(0.30, 7.0);
            for (ShockwaveEffect sw : manager.getShockwaves()) {
                particles.spawnKillBurst(
                        sw.getTargetX(), sw.getTargetY(),
                        PixelTheme.CYAN_BRIGHT, PixelTheme.HUST_GOLD);
            }
            particles.spawnFloatingText(
                    GameConstants.WIDTH / 2.0, 420,
                    "► SHOCKWAVE DIỆT SẠCH TOÀN MÀN! ◄", PixelTheme.HUST_GOLD);
        } else if (manager.getKillEvents() > seenKills) {
            seenKills = manager.getKillEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.ENEMY_KILL);
            }
            List<LaserEffect> lasers = manager.getEffects();
            if (!lasers.isEmpty()) {
                LaserEffect latest = lasers.get(lasers.size() - 1);
                particles.spawnKillBurst(
                        latest.getEndX(), latest.getEndY(),
                        PixelTheme.HUST_GOLD, PixelTheme.ALERT_RED);
            }
        }

        if (manager.getShieldActivateEvents() > seenShieldActivates) {
            seenShieldActivates = manager.getShieldActivateEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.SHIELD_ACTIVATE);
            }
            particles.spawnFloatingText(
                    GameConstants.PLAYER_X, GameConstants.PLAYER_Y - 60,
                    "♦ BẬT KHIÊN BẢO VỆ 4 GIÂY! ♦", PixelTheme.CYAN_BRIGHT);
        }

        if (manager.getShieldBlockEvents() > seenShieldBlocks) {
            seenShieldBlocks = manager.getShieldBlockEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.SHIELD_BREAK);
            }
            particles.triggerShake(0.12, 3.0);
            particles.spawnFloatingText(
                    GameConstants.PLAYER_X, GameConstants.PLAYER_Y - 56,
                    "KHIÊN CHẶN SÁT THƯƠNG!", PixelTheme.CYAN_BRIGHT);
        }

        if (manager.getBonusBuffEvents() > seenBonusBuffs) {
            seenBonusBuffs = manager.getBonusBuffEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.BONUS_BUFF);
            }
            particles.spawnFloatingText(
                    GameConstants.PLAYER_X, GameConstants.PLAYER_Y - 56,
                    "♦ TRÀ ĐÁ BÁCH KHOA! +BUFF", PixelTheme.TEA_GREEN);
        }

        if (manager.getBossWordBreakEvents() > seenBossBreaks) {
            seenBossBreaks = manager.getBossWordBreakEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.BOSS_BREAK);
            }
            particles.triggerShake(0.18, 5.0);
            particles.spawnKillBurst(
                    GameConstants.BOSS_CENTER_X, GameConstants.BOSS_CENTER_Y,
                    PixelTheme.HUST_GOLD, PixelTheme.ALERT_RED);
            particles.spawnFloatingText(
                    GameConstants.BOSS_CENTER_X, GameConstants.BOSS_CENTER_Y + 86,
                    "-" + manager.getLastBossDamageAmount() + " HP BOSS! (+100 ĐRL)",
                    PixelTheme.HUST_GOLD);
        }

        if (manager.getBossHealEvents() > seenBossHeals) {
            seenBossHeals = manager.getBossHealEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.BOSS_SKILL);
            }
            particles.spawnFloatingText(
                    GameConstants.BOSS_CENTER_X, GameConstants.BOSS_CENTER_Y + 92,
                    "+" + manager.getLastBossHealAmount() + " HP! BOSS HỒI MÁU!",
                    PixelTheme.TEA_GREEN);
        }

        if (manager.getBossAppearEvents() > seenBossAppears) {
            seenBossAppears = manager.getBossAppearEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.BOSS_WARNING);
            }
            particles.triggerShake(0.30, 6.0);
            particles.spawnFloatingText(
                    GameConstants.WIDTH / 2.0, 355,
                    "« KÌ 8: " + GameConstants.BOSS_NAME + " XUẤT HIỆN! »",
                    PixelTheme.HUST_GOLD);
        }

        if (manager.getHpLostEvents() > seenHpLosses) {
            seenHpLosses = manager.getHpLostEvents();
            hurtFlashRemaining = 0.32;
            particles.triggerShake(0.24, 6.0);
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.PLAYER_HURT);
            }
            particles.spawnFloatingText(
                    GameConstants.PLAYER_X, GameConstants.PLAYER_Y - 54,
                    "-1 HP!", PixelTheme.ALERT_RED);
        }

        if (manager.getSkillDeniedEvents() > seenSkillDenied) {
            seenSkillDenied = manager.getSkillDeniedEvents();
            if (soundEngine != null) {
                soundEngine.play(SoundEffect.MISS);
            }
            particles.spawnFloatingText(
                    GameConstants.PLAYER_X, GameConstants.PLAYER_Y - 58,
                    "CHƯA DÙNG ĐƯỢC KỸ NĂNG!", PixelTheme.TEXT_MUTED);
        }

        int currentWave = manager.getCurrentWave();
        if (currentWave > seenWave && currentWave < GameConstants.BOSS_WAVE) {
            seenWave = currentWave;
            particles.spawnFloatingText(
                    GameConstants.WIDTH / 2.0, 160,
                    "♦ BƯỚC SANG HỌC KÌ " + currentWave + "/8 ♦", PixelTheme.HUST_GOLD);
        }

        int currentTier = manager.getDifficulty().streakTier(streak);
        String sLabel = manager.getDifficulty().streakLabel(streak);
        if (currentTier > seenStreakTier && !sLabel.isEmpty()) {
            particles.spawnFloatingText(
                    GameConstants.WIDTH / 2.0, 195,
                    "► " + sLabel + "!",
                    PixelTheme.HUST_GOLD);
        }
        seenStreakTier = currentTier;
    }

    public void setVictoryAnimTime(double time) {
        this.victoryAnimTime = time;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            PixelTheme.enableCrispPixel(g2d);

            int panelW = getWidth();
            int panelH = getHeight();
            g2d.setColor(PixelTheme.PIXEL_INK);
            g2d.fillRect(0, 0, panelW, panelH);

            double scale = Math.min(
                    (double) panelW / GameConstants.WIDTH,
                    (double) panelH / GameConstants.HEIGHT);
            int xOffset = (int) ((panelW - GameConstants.WIDTH * scale) / 2);
            int yOffset = (int) ((panelH - GameConstants.HEIGHT * scale) / 2);

            g2d.translate(xOffset, yOffset);
            g2d.scale(scale, scale);
            g2d.clipRect(0, 0, GameConstants.WIDTH, GameConstants.HEIGHT);

            GameManager.GameState state = manager.getState();
            if (state == GameManager.GameState.VICTORY_ANIMATION) {
                renderer.renderVictoryPortal(g2d, victoryAnimTime);
                particles.render(g2d, resources.getPixelFont(13f));
                return;
            }

            List<Monster> monsters = manager.getMonsters();
            int streak = manager.getStats().getStreak();
            Monster locked = manager.getTargetManager().getLockedTarget();

            AffineTransform preShake = g2d.getTransform();
            g2d.translate(particles.currentShakeX(), particles.currentShakeY());

            renderer.renderArenaBackground(g2d, animClock, streak, monsters);
            renderer.renderSanbakaPlayer(
                    g2d,
                    manager.getPlayer(),
                    animClock,
                    castFlashRemaining,
                    hurtFlashRemaining,
                    streak
            );

            for (Monster m : monsters) {
                if (m != locked) {
                    renderer.renderMonster(g2d, m, false, animClock);
                }
            }
            if (locked != null && locked.isAlive()) {
                renderer.renderMonster(g2d, locked, true, animClock);
            }

            boolean fever = streak >= 10;
            for (LaserEffect effect : manager.getEffects()) {
                renderer.renderPixelLaser(g2d, effect, fever);
            }
            for (ShockwaveEffect sw : manager.getShockwaves()) {
                renderer.renderShockwave(g2d, sw);
            }

            particles.render(g2d, resources.getPixelFont(13f));
            g2d.setTransform(preShake);

            renderer.renderSkillButtons(g2d, manager, hoverLogical, animClock);
            renderer.renderHud(g2d, manager, animClock);

            if (state == GameManager.GameState.PAUSED) {
                renderer.renderPauseOverlay(g2d, hoverLogical);
            }
        } finally {
            g2d.dispose();
        }
    }
}
