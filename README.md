<div align="center">

# Sanbaka CodeRanger — Bách Khoa OOP Survival

**Trò chơi phòng thủ gõ phím 2D phong cách Pixel Art × Sanbaka (`百科ちゃん`) dành cho sinh viên Bách Khoa**

![Java 25](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![UI](https://img.shields.io/badge/GUI-Swing%20%2B%20Graphics2D-8B1E24?style=for-the-badge)
![Audio](https://img.shields.io/badge/Audio-8--bit%20Chiptune%20PCM-1E3A5F?style=for-the-badge)
![Tests](https://img.shields.io/badge/JUnit%205-150%2F150%20Passing-16A34A?style=for-the-badge)
![Offline](https://img.shields.io/badge/Runtime-100%25%20Offline-0F766E?style=for-the-badge)

*Hóa thân cùng cô bé **Sanbaka**, gõ code thần tốc để tiêu diệt Bug & Deadline qua **8 Học Kì Bách Khoa**, đánh bại **Boss SOICT** tại lễ Bảo vệ Đồ Án và bước qua **Cổng Parabol** với tấm bằng Xuất sắc!*

</div>

---

## Dự án này là gì?

**Sanbaka CodeRanger** là bài tập lớn học phần **Lập trình Hướng đối tượng (IT3100 — SOICT, Đại học Bách khoa Hà Nội)**.
Nếu đây là lần đầu bạn nghe tới dự án, hãy hình dung cực kỳ đơn giản:

- Bạn sẽ điều khiển nhân vật **Sanbaka** đứng phòng thủ ở chân **Cổng Parabol**.
- Từ trên bầu trời đêm Bách Khoa, hàng loạt quái vật mang các từ vựng tiếng Anh về **CNTT, Bách Khoa & OOP** (*Bug, Deadline, Giáo trình...*) sẽ lao xuống vạch đỏ.
- **Cách chơi duy nhất và gây nghiện nhất:** Gõ thật nhanh và chính xác các chữ cái để Sanbaka bắn tia năng lượng tiêu diệt chúng trước khi chạm vạch, kết hợp kích hoạt **Shockwave** & **Khiên 4 giây** đúng thời điểm để sống sót qua 7 Học Kì và đối đầu **Boss SOICT** ở Học Kì 8!
- Chạy **100% độc lập trên máy cá nhân (offline)**, không cần cài thêm thư viện ngoài hay cơ sở dữ liệu — toàn bộ đồ họa Pixel Art (49 sprite), font tiếng Việt và **14 hiệu ứng âm thanh 8-bit chiptune** đều được đóng gói/tổng hợp thuần Java.

---

## Hình ảnh thực tế trong game

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/01_menu.png" alt="Trang chủ Sanbaka CodeRanger" width="240" /><br/>
      <b>Trang chủ & Chọn chế độ chơi</b><br/>
      <sub>Cốt truyện, chọn Dễ / Trung bình / Khó & nhập tên SV</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/02_guide.png" alt="Trang Hướng dẫn & Kỹ năng" width="240" /><br/>
      <b>Cẩm nang Hướng dẫn & Kỹ năng</b><br/>
      <sub>Giải thích luật chơi, phím tắt & cơ chế Boss trực quan</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/03_gameplay_shield.png" alt="Chiến đấu & Khiên 4 giây" width="240" /><br/>
      <b>Chiến đấu & Khiên bất tử 4 giây</b><br/>
      <sub>Vòm khiên cyan, Combo Overdrive & 2 nút kỹ năng chủ động</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/04_boss_neutral.png" alt="Boss Kì 8 sắc thái Neutral" width="240" /><br/>
      <b>Màn Boss Kì 8 — Sắc thái Neutral</b><br/>
      <sub>Thanh máu % trên cùng & đệ mang từ khó trừ máu Boss</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/05_boss_berserk.png" alt="Boss Kì 8 sắc thái Nổi điên" width="240" /><br/>
      <b>Màn Boss Kì 8 — Nổi điên! (≤ 25%)</b><br/>
      <sub>Biểu cảm cuồng nộ & tốc độ đệ tăng mạnh theo thời gian</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/06_results.png" alt="Màn hình Tổng kết & Bảng điểm" width="240" /><br/>
      <b>Tổng kết 8 Học Kì & Xếp hạng GPA</b><br/>
      <sub>Thống kê WPM, độ chính xác, câu thoại OOP & chơi lại tức thì</sub>
    </td>
  </tr>
</table>

<div align="center">
  <img src="docs/screenshots/boss_4moods.png" alt="4 sắc thái khuôn mặt pixel của Boss SOICT" width="680" /><br/>
  <sub><b>4 sắc thái biểu cảm của Boss Kì 8:</b> Vui vẻ (ban đầu) → Neutral (ngay khi bị bắn) → Tức giận (≤ 55% máu) → Nổi điên! (≤ 25% máu)</sub>
</div>

---

## Tính năng nổi bật

- **Lộ trình 8 Học Kì Bách Khoa chuẩn chỉnh:**
  - **Kì 1 → Kì 7** (`35 giây / kì`): Tăng dần tốc độ, mật độ quái và độ dài từ vựng từ kho **1.520 từ tiếng Anh** (có bộ từ quen thuộc với sinh viên IT & môn OOP như `class`, `override`, `polymorphic`, `encapsulate`, `deadlock`, `quicksort`...).
  - **Kì 8 — Bảo vệ Đồ Án (Màn Boss):** Boss đứng đầu sân đấu kèm **thanh máu `%` toàn chiều ngang**, liên tục thả đệ mang từ khó. Tiêu diệt mỗi đệ sẽ bắn tia phản đòn làm **Boss mất lượng máu đúng bằng độ dài chữ cái của đệ đó** (cần hạ khoảng ~30 đệ để chiến thắng).
- **3 Chế độ chơi linh hoạt:**

| Chế độ | Phù hợp với | Điểm khác biệt chính |
| :---: | :--- | :--- |
| **DỄ** | Người mới làm quen | Quái ít (`2–5` con), rơi chậm, từ ngắn, tặng sẵn **2 lượt Khiên**, tắt phạt tăng tốc khi giữ Combo cao. |
| **TRUNG BÌNH** *(Mặc định)* | Trải nghiệm cân bằng | Mật độ quái vừa sức (`3–7` con), Combo Overdrive nhẹ nhàng, Boss `230 HP`. |
| **KHÓ** | Cao thủ gõ phím | Mật độ dày (`6–12` con), Overdrive dồn dập, Boss `250 HP` và **tự hồi máu mỗi khi bạn để lọt đệ chạm vạch đỏ!** |

- **Kỹ năng chủ động dễ dùng (Chuột hoặc Phím tắt):**
  - **`SHOCKWAVE [ENTER]`:** Nổ sóng xung kích **diệt sạch toàn bộ quái** đang có trên màn hình (**giới hạn 2 lần/trận**).
  - **`BẬT KHIÊN [SPACE]`:** Chủ động dựng vòm lá chắn bất tử chặn mọi sát thương trong **4 giây** (gõ hạ **Trà Đá Bonus** để tích thêm lượt Khiên tối đa `3`, hoặc hồi `+1 HP` khi Khiên đã đầy).
- **Âm thanh 8-bit Chiptune thuần Java (`SoundEngine`):**
  - Tự tổng hợp sóng âm PCM 8-bit cho từng hành động: tung đòn tăng dần cao độ theo Combo, nổ kết liễu, đại chiêu Shockwave, bật Khiên, uống Trà Đá, còi báo Boss, thắng/thua... Có nút Bật/Tắt tiếng ngay trên Menu và HUD.
- **Bảng Vàng ĐRL & Lưu lịch sử an toàn:**
  - Tự động lưu Top 10 điểm cao nhất & 20 lượt chơi gần nhất tại `${user.home}/.coderanger/history.tsv` (UTF-8, cơ chế ghi file tạm + *atomic move* chống hỏng dữ liệu).

---

## Hướng dẫn điều khiển nhanh

| Phím / Thao tác | Tác dụng trong màn chơi |
| :---: | :--- |
| **`a` – `z`** | Tự khóa mục tiêu gần vạch đỏ nhất khớp chữ cái đầu và bắn tia năng lượng |
| **`ENTER`** *(hoặc click nút trái)* | Kích hoạt **SHOCKWAVE** — tiêu diệt toàn bộ quái đang hiện (**tối đa 2 lần/trận**) |
| **`SPACE`** *(hoặc click nút phải)* | Chủ động **BẬT KHIÊN** bất tử trong **4 giây** (tiêu 1 lượt Khiên dự trữ) |
| **`ESC`** | Tạm nghỉ uống trà đá (Pause) — có nút **Tiếp tục** và **Quay về Trang chủ** |
| **Click biểu tượng loa** | Bật / Tắt hiệu ứng âm thanh 8-bit bất cứ lúc nào |

---

## Cài đặt & Chạy thử trong 3 bước

### Yêu cầu môi trường
- **JDK 25** trở lên
- **Apache Maven 3.8+**

### Lệnh chạy
```bash
# 1. Tải mã nguồn về máy
git clone https://github.com/kiendt207/CodeRanger-OOP.git
cd CodeRanger-OOP

# 2. Chạy toàn bộ 150 bài kiểm thử tự động (JUnit 5)
mvn clean test

# 3. Khởi chạy trò chơi
mvn exec:java
```

> **Mẹo tùy chỉnh nhanh:** Bạn có thể đổi tên hiển thị của Boss màn Kì 8 tại hằng số `BOSS_NAME` (dòng 19) trong [`GameConstants.java`](src/main/java/coderanger/util/GameConstants.java).

---

## Kiến trúc Hướng đối tượng (OOP) & Sơ đồ UML

Dự án áp dụng bài bản 4 trụ cột OOP (**Đóng gói, Trừu tượng hóa, Kế thừa, Đa hình**), phân tách hoàn toàn tầng **Domain/Logic** khỏi tầng **UI (Read-only Rendering trên Swing EDT)** để dễ bảo trì và kiểm thử không cần mở giao diện.

```text
src/main/java/coderanger/
├── Main.java                 # Điểm khởi chạy, tiêm phụ thuộc (DI) trên Swing EDT
├── model/                    # Thực thể: GameObject, Monster, Normal/Bonus/BossMonster, Player, Effects
├── manager/                  # Điều phối: GameManager, WaveManager, TargetManager, Difficulty, Factory, Stats, HistoryStore
├── view/                     # 5 màn hình CardLayout: GameFrame, Menu, Guide, Playing, Results, Leaderboard + GamePanel
│   └── pixel/                # Bộ vẽ Pixel Art: PixelSpriteRenderer, PixelParticleSystem, PixelTheme, PixelButton, SanbakaQuotes
├── input/                    # InputHandler (KeyAdapter chống lặp phím & phím tắt kỹ năng)
├── audio/                    # SoundEngine & SoundEffect (tổng hợp sóng âm 8-bit thuần Java)
├── resource/                 # ResourceManager (cache sprite PNG & font pixel) + 8 bộ từ vựng .txt
└── util/                     # GameConstants (hằng số logic 540×900 & cấu hình game)
```

<details>
<summary><b>Xem bộ 3 Sơ đồ lớp UML chi tiết (Model • Manager • View/Input/Audio)</b></summary>

<br/>

#### 1. Biểu đồ lớp Tầng Thực thể (`coderanger.model`)
![Sơ đồ UML Tầng Model](docs/uml/01_uml_model_hierarchy.png)

#### 2. Biểu đồ lớp Tầng Điều phối nghiệp vụ (`coderanger.manager`)
![Sơ đồ UML Tầng Manager](docs/uml/02_uml_manager_architecture.png)

#### 3. Biểu đồ lớp Tầng Giao diện, Sự kiện & Đa phương tiện (`view`, `input`, `audio`, `resource`)
![Sơ đồ UML Tầng View & System](docs/uml/03_uml_view_input_system.png)

</details>

---

## Kiểm thử & Nhóm phát triển

- **Kiểm thử tự động:** **150/150 ca kiểm thử JUnit 5** (`src/test/java`) phủ kín Unit Test tầng Model, Integration Test (Boss, Shockwave, Khiên 4s, Độ khó, Nhập liệu), UI Render Smoke Test và Soak Test 15 phút không rò rỉ bộ nhớ.
- **Thực hiện bởi:** Nhóm 5 sinh viên học phần **IT3100 — Lập trình Hướng đối tượng**, Trường Công nghệ Thông tin & Truyền thông (**SOICT**), Đại học Bách khoa Hà Nội (**HUST**).
