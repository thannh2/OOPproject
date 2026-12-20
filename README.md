# Dragon Smash Ball Z

Game đối kháng 2D một chọi một lấy cảm hứng từ Dragon Ball, viết bằng Java Swing. Có 11 võ sĩ, mỗi người hai chiêu riêng, đấu với bạn trên cùng một bàn phím hoặc đấu với máy.

![Trong trận](screenshots/battle.jpg)

## Cài đặt

Vào mục **Releases** của repo và tải bản hợp với máy bạn:

| Bản | Dành cho | Cách mở |
|---|---|---|
| `.dmg` | macOS | Mở file, kéo **DragonSmashBallZ** vào Applications. Lần đầu mở, macOS có thể chặn vì app chưa ký: chuột phải vào app, chọn **Open**, rồi bấm **Open** lần nữa. |
| `.exe` | Windows | Chạy file cài, làm theo các bước. Sau đó mở game từ Start Menu hoặc biểu tượng ngoài Desktop. |
| `.deb` | Linux (Ubuntu, Debian…) | `sudo apt install ./dragonsmashballz_*.deb`, rồi mở từ menu ứng dụng. |
| `.zip` | Mọi hệ điều hành | Cần cài Java 21 trở lên. Giải nén, rồi chạy `run.sh` (macOS/Linux) hoặc `run.bat` (Windows). |

Ba bản `.dmg`, `.exe`, `.deb` đã có sẵn Java bên trong nên không cần cài gì thêm.

### Chạy từ mã nguồn

Cần JDK 21 trở lên.

```bash
git clone <địa chỉ repo>
cd OOPproject
./run.sh          # Windows: run.bat
```

Lần đầu chạy, Gradle sẽ tải thư viện về nên hơi lâu một chút.

## Cách chơi

Ở menu chính có các chế độ:

- **Đấu hai người**: hai người cùng chơi trên một bàn phím.
- **Đấu máy**: bạn đấu với máy, chọn độ khó Dễ hoặc Thường.
- **Luyện tập**: tập chiêu với hình nộm, không lo thua.
- **Đấu mở rộng · Đảo Kame**: trận đấu trên đảo Kame.
- **Chiêu thức**: xem chỉ số, chiêu và mẹo chơi của từng võ sĩ.

Vào **Cài đặt** để đặt tên cho mình. Tên sẽ hiện trên thanh máu, màn VS và màn kết quả. Không đặt thì game gọi là Player 1 và Player 2.

### Phím điều khiển

| Hành động | Người chơi 1 | Người chơi 2 |
|---|---|---|
| Đi trái / phải | A / D | ← / → |
| Nhảy | W | ↑ |
| Đỡ | S | ↓ |
| Đấm | J | 7 hoặc Num 1 |
| Đá | K | 8 hoặc Num 2 |
| Bắn đạn Ki | L | 9 hoặc Num 3 |
| Chiêu 50 Ki | U | 6 hoặc Num 4 |
| Chiêu 100 Ki | I | 0 hoặc Num 5 |

Có thể đổi phím trong **Cài đặt**. Esc để tạm dừng.

### Máu, thể lực và Ki

- **Máu (HP)** về 0 là thua.
- **Thể lực** tụt khi đấm, đá, đỡ và tự hồi khi bạn nghỉ tay. Hết thể lực thì đánh yếu và đỡ kém, nên đừng bấm loạn.
- **Ki** tăng khi bạn đánh trúng hoặc bị đánh. Đủ 50 Ki thì dùng được chiêu thứ nhất, đủ 100 Ki thì dùng được chiêu mạnh nhất.
- Chiêu nào phải tụ lực thì có thể bị đánh ngắt. Bị ngắt chỉ được hoàn lại một ít Ki, nên hãy chọn lúc đối thủ không với tới bạn.
- Đỡ đúng lúc đòn vừa chạm (phản đòn) thì không mất máu.

## Võ sĩ

Ở màn chọn võ sĩ, bấm **F4** hoặc nút **Thông tin** để xem nhanh chỉ số hai bên trước khi vào trận.

![Chọn võ sĩ](screenshots/select.jpg)

Số liệu dưới đây lấy từ chính game. 60 tick bằng 1 giây.

### Goku
100 HP · cân bằng công và thủ.
- **Super Saiyan** (50 Ki): trong 6 giây, lực đánh ×1.3 và tốc độ ×1.4.
- **Kamehameha** (100 Ki): tia 6 HP mỗi nhịp, làm đối thủ chậm 2 giây. Đỡ vẫn mất 50% sát thương.
- Điểm yếu: hết biến hình là hụt thể lực. Áp sát khi đang Super Saiyan, rồi lùi ra trước khi hết hiệu lực.

### Vegeta
100 HP · đá vào người đang đỡ làm hao thể lực ×1.25.
- **Niềm kiêu hãnh Saiyan** (50 Ki): bào thủ ×2, mỗi đòn trúng hồi 2 HP, nhưng nhận sát thương ×1.2.
- **Final Flash** (100 Ki): tia 5 HP mỗi nhịp, phá thủ, nhịp đầu làm choáng 45 tick.
- Điểm yếu: dễ bị phản công khi đang tăng lực. Dùng đạn Ki ép đối thủ đỡ rồi áp sát đá.

### Gohan
100 HP · bị đánh nhận 6 Ki, nhiều hơn người khác.
- **Masenko** (50 Ki): tia dài 500 px, 5 HP mỗi nhịp, làm chậm 2 giây.
- **Bộc phát tiềm năng** (100 Ki): hóa Super Saiyan, miễn choáng 8 giây, càng mất máu càng mạnh.
- Điểm yếu: Masenko tầm ngắn. Dùng nó để giữ đối thủ trong tầm đá.

### Piccolo
100 HP · tay dài, tầm đấm xa hơn 15 px.
- **Tái sinh Namek** (50 Ki): hồi 1 HP mỗi 6 tick trong 2 giây, đi chậm còn một nửa.
- **Makankosappo** (100 Ki): tụ 1 giây, 9 HP mỗi nhịp, xuyên thủ hoàn toàn.
- Điểm yếu: bị đánh là ngắt hồi máu. Đẩy đối thủ ra xa trước khi hồi hoặc tụ tia.

### Frieza
90 HP · đạn Ki bay nhanh nhất game.
- **Death Beam** (50 Ki): tia tức thời dài 900 px, 6 HP, choáng 18 tick, ngắt mọi chiêu đang tụ hoặc đang hồi máu.
- **Death Ball** (100 Ki): quả cầu 20 HP, choáng 1 giây. Đỡ vẫn mất 50%.
- Điểm yếu: cầu bay chậm nên nhảy là né được. Giữ khoảng cách, chờ đối thủ tụ chiêu rồi bắn tia.

### Cell
83 HP · mỗi đòn trúng được thêm 2 Ki.
- **Hấp thụ** (50 Ki): trong 6 giây, 40% sát thương gây ra biến thành máu của Cell.
- **Vụ nổ hoàn hảo** (100 Ki): nổ bán kính 220 px, 25 HP, không đỡ được. Cell tự mất 10 HP nhưng không chết vì chiêu này.
- Điểm yếu: đối thủ nhảy hoặc chạy khỏi vùng nổ là thoát. Dồn họ vào góc trước khi nổ.

### Buu
120 HP · trâu nhất game nhưng đi chậm (×0.8).
- **Tái tạo** (50 Ki): hồi ngay 15 HP, sau đó đứng khựng nửa giây.
- **Biến thành kẹo** (100 Ki): tia dài 450 px, trúng thì đối thủ thành kẹo 1,5 giây, không cử động được. Buu chạm vào kẹo thì hồi 15 HP.
- Điểm yếu: chậm, dễ bị ép ngay sau khi hồi máu. Tiến sát trước khi bắn kẹo để kịp chạm.

### Kame Sennin
90 HP · cửa sổ phản đòn rộng nhất (11 tick).
- **Đậu thần** (50 Ki): tụ 1 giây, hồi 25 HP và 50 thể lực. Bị đánh trúng lúc đang ăn là mất đậu.
- **Mafuba** (100 Ki): tầm 260 px, xóa sạch Ki đối thủ và cấm họ dùng chiêu 8 giây.
- Điểm yếu: dễ bị ngắt khi ăn đậu. Để dành Mafuba cho lúc đối thủ sắp đầy Ki.

### Nappa
115 HP · đấm thường không ngắt được đòn đấm, đá của Nappa.
- **Giant Storm** (50 Ki): sau 40 tick, một cột nổ trồi lên đúng chỗ đối thủ đứng lúc bấm, 14 HP.
- **Break Cannon** (100 Ki): tia 3 nhịp, mỗi nhịp 9 HP, đẩy người đang đỡ lùi 120 px.
- Điểm yếu: đứng thở 45 tick sau tia. Bắn cột nổ khi đối thủ đứng yên tụ chiêu.

### Android 18
100 HP · hồi thể lực nhanh gấp 1,5 lần.
- **Liên hoàn đạn Ki** (50 Ki): 5 viên, mỗi viên 3 HP, cách nhau 6 tick.
- **Accel Dance** (100 Ki): lao tới 400 px, trúng thì liên hoàn 5 đòn tổng 24 HP. Bị đỡ là dừng.
- Điểm yếu: lao hụt thì hở 40 tick. Bắn loạt đạn ép đỡ, chờ đối thủ buông thủ rồi mới lao.

### Beerus
95 HP · phản đòn trong 9 tick, phản thành công hồi thêm thể lực.
- **Quả cầu hủy diệt** (50 Ki): cầu bay chậm, 12 HP, làm chậm 90 tick. Đỡ được.
- **Hakai** (100 Ki): tụ nửa giây, tầm 90 px, 18 HP, không đỡ được. Trúng thì đối thủ không hồi thể lực trong 5 giây.
- Điểm yếu: Hakai tầm ngắn và có thể bị phản đòn. Làm chậm bằng cầu rồi áp sát dùng Hakai.

## Ảnh giao diện

| | |
|---|---|
| ![Menu](screenshots/menu.jpg) | ![VS](screenshots/versus.jpg) |
| Menu chính | Màn đối đầu trước trận |
| ![Chiêu thức](screenshots/moves.jpg) | ![Trong trận](screenshots/battle.jpg) |
| Xem chiêu thức từng võ sĩ | Trong trận ở sân Biển xanh |

## Dành cho người phát triển

```bash
./gradlew check     # chạy toàn bộ test
./gradlew jar       # tạo build/libs/dragon-smash-ball.jar
sh package.sh       # đóng gói vào dist/: .zip và bản cài của máy đang dùng
```

`package.sh` chỉ tạo được bản cài của hệ điều hành đang chạy: macOS ra `.dmg`, Linux ra `.deb`, Windows (Git Bash) ra `.exe`. Muốn có đủ cả bốn bản, đẩy một tag lên GitHub:

```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions sẽ build trên cả ba hệ điều hành và tự gắn bốn file vào trang Release.

Cấu trúc thư mục:

```
src/main/java/src/   mã nguồn game
  combat/            luật đánh, võ sĩ, chiêu, số liệu cân bằng
  ai/                máy đấu
  render/            vẽ võ sĩ, sân, hiệu ứng, thanh máu
  ui/                các màn hình menu, chọn võ sĩ, chiêu thức
res/                 hình ảnh, âm thanh, nhạc
test/                test JUnit
```
