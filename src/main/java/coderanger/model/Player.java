package coderanger.model;

import coderanger.util.GameConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Stroke;

public class Player extends GameObject {
    private static final int WIDTH = 64;
    private static final int HEIGHT = 56;

    public static final int MAX_HP = 5;
    public static final int MAX_SHIELD = 3;
    public static final double SHIELD_DURATION = GameConstants.ACTIVE_SHIELD_DURATION;

    private int hp;
    private int shieldLayers; // Số lượt khiên dự trữ (kích hoạt chủ động)
    private double activeShieldRemaining;

    public Player() {
        this(GameConstants.PLAYER_X, GameConstants.PLAYER_Y);
    }

    public Player(double x, double y) {
        super(x - WIDTH / 2.0, y - HEIGHT / 2.0, WIDTH, HEIGHT);
        this.hp = MAX_HP;
        this.shieldLayers = 1;
        this.activeShieldRemaining = 0.0;
    }

    @Override
    public void update(double dt) {
        if (dt > 0.0 && activeShieldRemaining > 0.0) {
            activeShieldRemaining = Math.max(0.0, activeShieldRemaining - dt);
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!isAlive()) {
            return;
        }

        Color oldColor = g.getColor();
        Stroke oldStroke = g.getStroke();

        double cx = getX() + getWidth() / 2.0;
        double cy = getY() + getHeight() / 2.0;

        if (isShieldActive()) {
            g.setColor(new Color(70, 220, 255, 200));
            g.setStroke(new BasicStroke(3.0f));
            int radius = 40;
            g.drawOval(
                (int) cx - radius,
                (int) cy - radius,
                radius * 2,
                radius * 2
            );
        }

        Polygon ship = new Polygon();
        ship.addPoint((int) cx, (int) getY());
        ship.addPoint((int) (getX() + getWidth()), (int) (cy + 12));
        ship.addPoint((int) (cx + 13), (int) (getY() + getHeight()));
        ship.addPoint((int) cx, (int) (getY() + getHeight() - 8));
        ship.addPoint((int) (cx - 13), (int) (getY() + getHeight()));
        ship.addPoint((int) getX(), (int) (cy + 12));

        g.setColor(new Color(80, 220, 240));
        g.fillPolygon(ship);

        g.setColor(Color.WHITE);
        g.drawPolygon(ship);

        g.setColor(new Color(35, 65, 115));
        g.fillOval((int) cx - 7, (int) cy - 9, 14, 20);

        g.setColor(oldColor);
        g.setStroke(oldStroke);
    }

    public boolean activateShield() {
        if (!isAlive() || isShieldActive() || shieldLayers <= 0) {
            return false;
        }
        shieldLayers--;
        activeShieldRemaining = SHIELD_DURATION;
        return true;
    }

    public boolean isShieldActive() {
        return activeShieldRemaining > 0.0;
    }

    public double getActiveShieldRemaining() {
        return activeShieldRemaining;
    }

    public int takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage must be non-negative");
        }
        if (!isAlive() || damage == 0) {
            return 0;
        }
        if (isShieldActive()) {
            return 0;
        }

        int hpLost = Math.min(hp, damage);
        hp -= hpLost;
        if (hp == 0) {
            setAlive(false);
        }
        return hpLost;
    }

    public boolean addShield() {
        if (shieldLayers >= MAX_SHIELD) {
            return false;
        }
        shieldLayers++;
        return true;
    }

    public boolean heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Healing amount must be non-negative");
        }
        if (amount == 0 || hp == 0 || hp >= MAX_HP) {
            return false;
        }

        hp = (int) Math.min(MAX_HP, (long) hp + amount);
        return true;
    }

    public int getHp() {
        return hp;
    }

    public boolean isDead() {
        return hp == 0;
    }

    public int getShieldLayers() {
        return shieldLayers;
    }

    public void reset() {
        reset(1);
    }

    public void reset(int startingShieldCharges) {
        hp = MAX_HP;
        shieldLayers = Math.max(0, Math.min(MAX_SHIELD, startingShieldCharges));
        activeShieldRemaining = 0.0;
        setAlive(true);
    }
}
