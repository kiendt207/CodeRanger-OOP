package coderanger.view;

import coderanger.audio.SoundEffect;
import coderanger.audio.SoundEngine;
import coderanger.resource.ResourceManager;
import coderanger.util.GameConstants;
import coderanger.view.pixel.PixelButton;
import coderanger.view.pixel.PixelTheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Standalone Pixel-Art Guide & Skill Mechanics Screen ("HƯỚNG DẪN & KỸ NĂNG"),
 * accessed from MenuScreen just like LeaderboardScreen.
 */
@SuppressWarnings("serial")
public class GuideScreen extends JPanel {
    private final ResourceManager resources;
    private final SoundEngine soundEngine;

    public GuideScreen(Runnable onBack) {
        this(onBack, new ResourceManager(), new SoundEngine(true));
    }

    public GuideScreen(Runnable onBack, ResourceManager resources, SoundEngine soundEngine) {
        this.resources = resources != null ? resources : new ResourceManager();
        this.soundEngine = soundEngine;

        Runnable backWithSfx = () -> {
            if (this.soundEngine != null) {
                this.soundEngine.play(SoundEffect.UI_CLICK);
            }
            if (onBack != null) {
                onBack.run();
            }
        };

        JButton back = new PixelButton("QUAY LẠI MENU [ESC]", this.resources.getPixelFont(15f), true);
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.addActionListener(e -> backWithSfx.run());

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBackFromGuide");
        getActionMap().put("goBackFromGuide", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing()) {
                    backWithSfx.run();
                }
            }
        });

        setOpaque(false);
        setPreferredSize(new Dimension(GameConstants.WIDTH, GameConstants.HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 28, 26));

        add(Box.createVerticalGlue());
        add(back);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            PixelTheme.enableCrispPixel(g);
            PixelTheme.drawCrimsonHalftoneBackground(g, getWidth(), getHeight());

            int cx = getWidth() / 2;

            PixelTheme.drawChunkyPixelBanner(
                    g,
                    resources.getPixelFont(13f),
                    "HƯỚNG DẪN THI",
                    cx,
                    26,
                    3,
                    PixelTheme.HUST_GOLD,
                    PixelTheme.PIXEL_INK
            );

            g.setFont(resources.getPixelFont(12f));
            FontMetrics fm = g.getFontMetrics();
            BufferedImage hyakka = resources.getImage("badge_hyakka").orElse(null);
            String sub = " • CẨM NANG CHIẾN ĐẤU & KỸ NĂNG SANBAKA";
            int pillW = hyakka != null ? hyakka.getWidth() : 82;
            int subX = cx - (pillW + fm.stringWidth(sub)) / 2;
            if (hyakka != null) {
                g.drawImage(hyakka, subX, 82, null);
            }
            PixelTheme.drawShadowString(g, sub, subX + pillW, 99, Color.WHITE, PixelTheme.PIXEL_INK);

            int cardW = Math.min(496, getWidth() - 28);
            int cardX = cx - cardW / 2;
            int cardY = 116;
            int cardH = 696;
            PixelTheme.drawExamDialogCard(g, cardX, cardY, cardW, cardH);

            int boxX = cardX + 22;
            int boxW = cardW - 44;

            // Block 1: Gõ Phím & Combo
            drawGuideBlock(
                    g,
                    boxX,
                    cardY + 22,
                    boxW,
                    118,
                    resources.getImage("sanbaka_cast_0").orElse(null),
                    new Color(180, 28, 42),
                    "1. CƠ CHẾ GÕ CODE & COMBO ĐRL [A–Z]",
                    new String[] {
                        "► Gõ phím [a–z] tự khóa quái gần vạch đỏ nhất.",
                        "► Đừng để quái vượt vạch đỏ (mất 1 Tín chỉ HP).",
                        "► Gõ đúng liên tiếp tích Combo nhân ĐRL tới x2.0!"
                    }
            );

            // Block 2: Shockwave [ENTER]
            drawGuideBlock(
                    g,
                    boxX,
                    cardY + 150,
                    boxW,
                    118,
                    resources.getImage("icon_shockwave").orElse(null),
                    new Color(161, 98, 7),
                    "2. ĐẠI CHIÊU SHOCKWAVE — PHÍM [ENTER]",
                    new String[] {
                        "► Nhấn phím [ENTER] (hoặc click nút SHOCKWAVE).",
                        "► Nổ sóng tiêu diệt TẤT CẢ quái đang hiện trên màn!",
                        "► Giới hạn tối đa 2 lần sử dụng trong cả trận đấu."
                    }
            );

            // Block 3: Active 4s Shield [SPACE] & Bonus Tea
            drawGuideBlock(
                    g,
                    boxX,
                    cardY + 278,
                    boxW,
                    132,
                    resources.getImage("icon_shield").orElse(null),
                    new Color(14, 116, 144),
                    "3. KHIÊN CHỦ ĐỘNG 4 GIÂY [SPACE] & TRÀ ĐÁ",
                    new String[] {
                        "► Nhấn [SPACE] (hoặc click nút BẬT KHIÊN bên phải).",
                        "► Bật vòm lá chắn bất tử chặn sát thương trong 4 giây!",
                        "► Gõ hạ Trà Đá vàng để cộng lượt Khiên (tối đa 3)",
                        "  hoặc hồi +1 HP khi Khiên dự trữ đã đầy."
                    }
            );

            // Block 4: Boss Kì 8 Mechanics & 4 Moods
            drawGuideBlock(
                    g,
                    boxX,
                    cardY + 420,
                    boxW,
                    152,
                    resources.getImage("boss_m3_0").orElse(null),
                    new Color(126, 34, 206),
                    "4. ĐẠI CHIẾN BOSS SOICT (HỌC KÌ 8)",
                    new String[] {
                        "► Diệt đệ từ khó trừ máu Boss theo độ dài từ",
                        "  (cần hạ khoảng ~30 quái nhỏ để đánh bại Boss).",
                        "► 4 sắc thái: Vui vẻ > Neutral > Tức giận > Nổi điên;",
                        "  tốc độ quái tăng dần theo sắc thái & thời gian!",
                        "► Mức KHÓ: Để lọt đệ chạm vạch làm Boss HỒI MÁU!"
                    }
            );

            // Block 5: Pause & Controls summary bar
            int footY = cardY + 580;
            g.setColor(PixelTheme.PIXEL_INK);
            g.fillRect(boxX, footY, boxW, 88);
            g.setColor(new Color(44, 20, 32));
            g.fillRect(boxX + 2, footY + 2, boxW - 4, 84);
            g.setColor(PixelTheme.HUST_GOLD);
            g.drawRect(boxX + 2, footY + 2, boxW - 5, 83);

            g.setFont(resources.getPixelFont(12f));
            g.drawString("♦ TÓM TẮT PHÍM TẮT TRONG PHÒNG THI:", boxX + 12, footY + 22);
            g.setFont(resources.getPixelFont(11f));
            g.setColor(PixelTheme.EXAM_CREAM);
            g.drawString("• [A–Z]: Gõ diệt quái     • [ENTER]: Nổ Shockwave (2 lần)", boxX + 12, footY + 46);
            g.drawString("• [SPACE]: Bật Khiên 4s   • [ESC]: Tạm dừng / Về trang chủ", boxX + 12, footY + 68);
        } finally {
            g.dispose();
        }
        super.paintComponent(graphics);
    }

    private void drawGuideBlock(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            BufferedImage icon,
            Color headerColor,
            String title,
            String[] lines) {
        g.setColor(PixelTheme.EXAM_CREAM_SHADE);
        g.fillRect(x, y, w, h);
        g.setColor(PixelTheme.PIXEL_INK);
        g.drawRect(x, y, w - 1, h - 1);

        g.setColor(headerColor);
        g.fillRect(x + 1, y + 1, w - 2, 24);
        g.setColor(PixelTheme.PIXEL_INK);
        g.fillRect(x, y + 25, w, 2);

        g.setFont(resources.getPixelFont(12f));
        g.setColor(Color.WHITE);
        g.drawString(title, x + 10, y + 18);

        int textX = x + 12;
        if (icon != null) {
            int iconBox = 44;
            int ix = x + 12;
            int iy = y + 34 + (h - 42 - iconBox) / 2;
            g.setColor(PixelTheme.PIXEL_INK);
            g.fillRect(ix, iy, iconBox, iconBox);
            g.setColor(new Color(38, 20, 32));
            g.fillRect(ix + 2, iy + 2, iconBox - 4, iconBox - 4);
            g.drawImage(icon, ix + 6, iy + 6, iconBox - 12, iconBox - 12, null);
            textX = ix + iconBox + 12;
        }

        g.setFont(resources.getPixelFont(10.5f));
        g.setColor(PixelTheme.PIXEL_INK);
        for (int i = 0; i < lines.length; i++) {
            g.drawString(lines[i], textX, y + 46 + i * 20);
        }
    }
}
