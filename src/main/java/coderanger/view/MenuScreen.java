package coderanger.view;

import coderanger.audio.SoundEffect;
import coderanger.audio.SoundEngine;
import coderanger.manager.Difficulty;
import coderanger.resource.ResourceManager;
import coderanger.util.GameConstants;
import coderanger.view.pixel.PixelButton;
import coderanger.view.pixel.PixelTheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.PlainDocument;

/**
 * Pixel-Art HUST x Sanbaka Main Menu featuring:
 * - Storyline ("Cốt truyện Hành trình 8 Kì Bách Khoa" with "Boss SOICT")
 * - 3 Difficulty Modes selector (Dễ / Trung bình / Khó) without extra mode descriptions
 * - Student Name input (1-16 chars)
 * - Start, GuideScreen button ("HƯỚNG DẪN & KỸ NĂNG"), Leaderboard ("BẢNG VÀNG ĐRL"), Sound, Quit
 */
@SuppressWarnings("serial")
public class MenuScreen extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ResourceManager resources;
    private final SoundEngine soundEngine;
    private final JTextField nameField;
    private final JButton[] buttons; // [0]=Start, [1]=Leaderboard, [2]=Quit
    private final JButton guideBtn;
    private final PixelButton[] difficultyButtons;
    private final JButton soundToggleBtn;
    private final Timer idleTimer;
    private Difficulty.Mode selectedDifficulty = Difficulty.Mode.MEDIUM;
    private int animFrame;

    public MenuScreen(Consumer<String> onStart, Runnable onLeaderboard) {
        this((name, mode) -> onStart.accept(name), onLeaderboard, () -> { }, new ResourceManager(), new SoundEngine(true));
    }

    public MenuScreen(
            Consumer<String> onStart,
            Runnable onLeaderboard,
            ResourceManager resources,
            SoundEngine soundEngine) {
        this((name, mode) -> onStart.accept(name), onLeaderboard, () -> { }, resources, soundEngine);
    }

    public MenuScreen(
            BiConsumer<String, Difficulty.Mode> onStartWithDifficulty,
            Runnable onLeaderboard,
            ResourceManager resources,
            SoundEngine soundEngine) {
        this(onStartWithDifficulty, onLeaderboard, () -> { }, resources, soundEngine);
    }

    public MenuScreen(
            BiConsumer<String, Difficulty.Mode> onStartWithDifficulty,
            Runnable onLeaderboard,
            Runnable onGuide,
            ResourceManager resources,
            SoundEngine soundEngine) {
        this.resources = resources != null ? resources : new ResourceManager();
        this.soundEngine = soundEngine;

        Font btnFont = this.resources.getPixelFont(14f);
        nameField = new JTextField(16);

        buttons = new JButton[] {
            new PixelButton("VÀO PHÒNG THI (START)", this.resources.getPixelFont(15f), true),
            new PixelButton("BẢNG VÀNG ĐRL", btnFont, false),
            new PixelButton("NGHỈ HỌC (QUIT)", this.resources.getPixelFont(12f), false)
        };
        guideBtn = new PixelButton("HƯỚNG DẪN & KỸ NĂNG", btnFont, false);

        buttons[0].setPreferredSize(new Dimension(310, 46));
        buttons[0].setMaximumSize(new Dimension(320, 46));
        guideBtn.setPreferredSize(new Dimension(310, 42));
        guideBtn.setMaximumSize(new Dimension(320, 42));
        buttons[1].setPreferredSize(new Dimension(310, 42));
        buttons[1].setMaximumSize(new Dimension(320, 42));
        buttons[2].setPreferredSize(new Dimension(148, 36));
        buttons[2].setMaximumSize(new Dimension(152, 36));

        Font diffFont = this.resources.getPixelFont(13f);
        Difficulty.Mode[] modes = Difficulty.Mode.values();
        difficultyButtons = new PixelButton[modes.length];
        for (int i = 0; i < modes.length; i++) {
            Difficulty.Mode m = modes[i];
            PixelButton db = new PixelButton(m.getDisplayName(), diffFont, m == selectedDifficulty);
            int w = m == Difficulty.Mode.MEDIUM ? 142 : 96;
            db.setPreferredSize(new Dimension(w, 38));
            db.setMaximumSize(new Dimension(w, 38));
            db.addActionListener(e -> {
                playClick();
                setSelectedDifficulty(m);
            });
            difficultyButtons[i] = db;
        }

        soundToggleBtn = new PixelButton(soundButtonLabel(), this.resources.getPixelFont(11f), false);
        soundToggleBtn.setPreferredSize(new Dimension(154, 36));
        soundToggleBtn.setMaximumSize(new Dimension(158, 36));

        setupNameField();
        buttons[0].setAlignmentX(Component.CENTER_ALIGNMENT);
        guideBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttons[1].setAlignmentX(Component.CENTER_ALIGNMENT);
        setupLayout();

        Runnable triggerStart = () -> {
            playClick();
            onStartWithDifficulty.accept(getPlayerName(), selectedDifficulty);
        };

        buttons[0].addActionListener(e -> triggerStart.run());
        nameField.addActionListener(e -> triggerStart.run());
        guideBtn.addActionListener(e -> {
            playClick();
            if (onGuide != null) {
                onGuide.run();
            }
        });
        buttons[1].addActionListener(e -> {
            playClick();
            onLeaderboard.run();
        });
        buttons[2].addActionListener(e -> {
            playClick();
            quit();
        });
        soundToggleBtn.addActionListener(e -> {
            if (this.soundEngine != null) {
                boolean nowMuted = this.soundEngine.toggleMute();
                soundToggleBtn.setText(soundButtonLabel());
                if (!nowMuted) {
                    this.soundEngine.play(SoundEffect.UI_CLICK);
                }
            }
        });

        idleTimer = new Timer(320, e -> {
            animFrame = (animFrame + 1) % 2;
            soundToggleBtn.setText(soundButtonLabel());
            repaint();
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    idleTimer.start();
                    SwingUtilities.invokeLater(nameField::requestFocusInWindow);
                } else {
                    idleTimer.stop();
                }
            }
        });
    }

    public Difficulty.Mode getSelectedDifficulty() {
        return selectedDifficulty;
    }

    public void setSelectedDifficulty(Difficulty.Mode mode) {
        if (mode == null) {
            return;
        }
        this.selectedDifficulty = mode;
        Difficulty.Mode[] all = Difficulty.Mode.values();
        for (int i = 0; i < all.length; i++) {
            difficultyButtons[i].setPrimary(all[i] == mode);
        }
        repaint();
    }

    private String soundButtonLabel() {
        boolean muted = soundEngine != null && soundEngine.isMuted();
        return muted ? "♦ ÂM THANH: TẮT" : "► ÂM THANH: BẬT";
    }

    private void playClick() {
        if (soundEngine != null) {
            soundEngine.play(SoundEffect.UI_CLICK);
        }
    }

    public String getPlayerName() {
        String name = nameField.getText().trim();
        return name.isEmpty() ? "Player" : name;
    }

    private void setupNameField() {
        ((PlainDocument) nameField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, text, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attr)
                    throws BadLocationException {
                StringBuilder clean = new StringBuilder();
                if (text != null) {
                    for (char c : text.toCharArray()) {
                        if (Character.isLetterOrDigit(c) || c == ' ') {
                            clean.append(c);
                        }
                    }
                }
                int room = 16 - (fb.getDocument().getLength() - length);
                if (clean.length() > room) {
                    clean.setLength(Math.max(room, 0));
                }
                if (clean.length() > 0 || length > 0) {
                    super.replace(fb, offset, length, clean.toString(), attr);
                }
            }
        });
        nameField.setFont(resources.getPixelFont(17f));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setForeground(PixelTheme.PIXEL_INK);
        nameField.setCaretColor(PixelTheme.HUST_CRIMSON);
        nameField.setBackground(Color.WHITE);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PixelTheme.PIXEL_INK, 3),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        nameField.setMaximumSize(new Dimension(310, 40));
        nameField.setPreferredSize(new Dimension(310, 40));
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void setupLayout() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(GameConstants.WIDTH, GameConstants.HEIGHT));

        // Leave top space (y = 0..338) for Header + Storyline card painted in paintComponent
        add(Box.createVerticalStrut(340));

        JLabel diffTitle = new JLabel("CHỌN CHẾ ĐỘ CHƠI:");
        diffTitle.setFont(resources.getPixelFont(13f));
        diffTitle.setForeground(PixelTheme.PIXEL_INK);
        diffTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(diffTitle);
        add(Box.createVerticalStrut(6));

        JPanel diffRow = new JPanel();
        diffRow.setOpaque(false);
        diffRow.setLayout(new BoxLayout(diffRow, BoxLayout.X_AXIS));
        diffRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        diffRow.setMaximumSize(new Dimension(360, 38));
        for (int i = 0; i < difficultyButtons.length; i++) {
            if (i > 0) {
                diffRow.add(Box.createHorizontalStrut(8));
            }
            diffRow.add(difficultyButtons[i]);
        }
        add(diffRow);
        add(Box.createVerticalStrut(14));

        JLabel prompt = new JLabel("MÃ SỐ / TÊN SINH VIÊN (1–16 KÝ TỰ):");
        prompt.setFont(resources.getPixelFont(13f));
        prompt.setForeground(PixelTheme.HUST_CRIMSON_DARK);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(prompt);
        add(Box.createVerticalStrut(5));
        add(nameField);
        add(Box.createVerticalStrut(14));

        add(buttons[0]);
        add(Box.createVerticalStrut(8));
        add(guideBtn);
        add(Box.createVerticalStrut(8));
        add(buttons[1]);
        add(Box.createVerticalStrut(10));

        JPanel bottomRow = new JPanel();
        bottomRow.setOpaque(false);
        bottomRow.setLayout(new BoxLayout(bottomRow, BoxLayout.X_AXIS));
        bottomRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomRow.setMaximumSize(new Dimension(320, 36));
        bottomRow.add(soundToggleBtn);
        bottomRow.add(Box.createHorizontalStrut(8));
        bottomRow.add(buttons[2]);
        add(bottomRow);

        add(Box.createVerticalGlue());
    }

    private void quit() {
        idleTimer.stop();
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        } else {
            System.exit(0);
        }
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
                    resources.getPixelFont(15f),
                    "SANBAKA CODE",
                    cx,
                    28,
                    3,
                    PixelTheme.HUST_GOLD,
                    PixelTheme.PIXEL_INK
            );

            g.setFont(resources.getPixelFont(13f));
            FontMetrics fm = g.getFontMetrics();
            BufferedImage hyakka = resources.getImage("badge_hyakka").orElse(null);
            String sub = " • BÁCH KHOA OOP SURVIVAL • IT3100!";
            int pillW = hyakka != null ? hyakka.getWidth() : 82;
            int totalSubW = pillW + fm.stringWidth(sub);
            int subX = cx - totalSubW / 2;

            if (hyakka != null) {
                g.drawImage(hyakka, subX, 90, null);
            }
            PixelTheme.drawShadowString(
                    g, sub, subX + pillW, 107, Color.WHITE, PixelTheme.PIXEL_INK);

            int cardW = Math.min(496, getWidth() - 28);
            int cardX = cx - cardW / 2;
            PixelTheme.drawExamDialogCard(g, cardX, 126, cardW, 634);

            // Storyline showcase inside top of card (using "Boss SOICT" without "THT")
            BufferedImage portrait = resources.getImage(
                    animFrame == 0 ? "portrait_happy" : "portrait_focus").orElse(null);
            PixelTheme.drawPortraitBox(
                    g,
                    portrait,
                    resources.getImage("jp_yaruzo").orElse(null),
                    "SANBAKA",
                    resources.getPixelFont(10f),
                    cardX + 24,
                    150,
                    108,
                    162
            );

            int storyX = cardX + 144;
            int storyW = cardW - 168;
            g.setColor(PixelTheme.HUST_CRIMSON);
            g.fillRect(storyX, 150, storyW, 24);
            g.setColor(PixelTheme.PIXEL_INK);
            g.drawRect(storyX, 150, storyW - 1, 23);
            g.setFont(resources.getPixelFont(11f));
            g.setColor(PixelTheme.HUST_GOLD);
            g.drawString("♦ CỐT TRUYỆN: HÀNH TRÌNH 8 KÌ BÁCH KHOA", storyX + 8, 166);

            PixelTheme.drawSpeechBox(g, storyX, 180, storyW, 132, true);
            g.setFont(resources.getPixelFont(11.5f));
            String[] storyLines = {
                "Mùa thi Bách Khoa ập tới! Cô bé Sanbaka",
                "phải dùng tuyệt kỹ gõ code dọn sạch Bug &",
                "Deadline xuyên suốt 7 Học Kì căng thẳng.",
                "Tại Kì 8 (Bảo vệ Đồ Án), Sanbaka phải vượt",
                "qua Boss SOICT để tốt nghiệp Cổng Parabol!"
            };
            for (int i = 0; i < storyLines.length; i++) {
                g.setColor(i >= 3 ? PixelTheme.HUST_CRIMSON_DARK : PixelTheme.PIXEL_INK);
                g.drawString(storyLines[i], storyX + 10, 204 + i * 22);
            }

            // Divider line above Difficulty + Form
            g.setColor(PixelTheme.HUST_GOLD_DARK);
            g.fillRect(cardX + 24, 330, cardW - 48, 2);

            // Animated mini battle Sanbaka at bottom footer!
            BufferedImage chibi = resources.getImage("sanbaka_cast_" + animFrame).orElse(null);
            if (chibi != null) {
                g.drawImage(chibi, cx - 28, 788, 56, 56, null);
            }
        } finally {
            g.dispose();
        }
        super.paintComponent(graphics);
    }
}
