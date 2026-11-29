# AstraXRace – Hệ thống Chủng tộc (chỉ số + nội tại + buff)

Plugin Paper **1.21.x** · Java **21** · Maven · layout phẳng (mọi file ở thư mục gốc, 1 package `me.astrax.race`) để upload thẳng lên GitHub.

> **Phiên bản này không còn skill chủ động** (không cooldown, không năng lượng, không Gậy Chủng Tộc). Mọi sức mạnh của tộc là **buff tự động**: chỉ số nền + nội tại + buff theo điều kiện, mở khóa dần theo cấp.

## Tính năng

- **6 chủng tộc:** Human, Cyborg, Angel, Golem, Beastkin, Dragon – mỗi tộc có chỉ số phần trăm cố định (buff + điểm yếu), không phụ thuộc điều kiện. Mọi tộc có chỉ số gốc và tỉ lệ roll ngang nhau.
- **Buff tự động theo điều kiện**: dưới nước, dưới lòng đất, ban ngày/đêm, trong Nether/The End, trời mưa, máu thấp/đầy, đang cháy, ngồi xuống, chạy nước rút, độ cao lớn… Có thể tăng sát thương, giảm sát thương nhận, hồi máu, cấp hiệu ứng potion, hoặc kích hoạt khi hạ gục / khi bị đánh.
- **Cấp độ**: Race Level, EXP, điểm nâng cấp; lên cấp tăng chỉ số và **mở khóa buff mới**.
- **GUI `/race`**: danh sách tộc → chi tiết (chỉ số, buff, điểm mạnh/yếu) → xác nhận. Số lần đổi tộc cấu hình được.
- **GUI `/race upgrade`**: Strength, Defense, Speed, Health, Critical, Regen.
- **Vé Roll Tộc**: quay ngẫu nhiên tộc (tỉ lệ ngang nhau), hoạt ảnh vòng quay hoành tráng.
- **Cosmetic nhận dạng**: cánh / vật phẩm / đuôi đi theo sau lưng (cánh rồng Ender, đàn cá, đuôi rắn…).
- Lưu **SQLite** (mặc định) hoặc **YAML**; ghi bất đồng bộ; `/race reload` không mất dữ liệu.
- **PlaceholderAPI** (tùy chọn). Dependency bắt buộc duy nhất: Paper.

## Cấu trúc project (flat)

```
AstraXRace-flat/
├─ pom.xml
├─ plugin.yml  config.yml  races.yml  messages.yml
├─ AstraXRace.java         # Main
├─ ConfigManager.java      # nạp YAML, tin nhắn, tạo item
├─ StorageManager.java     # SQLite / YAML
├─ PlayerRaceData.java     # dữ liệu người chơi
├─ Race.java               # định nghĩa tộc (đọc từ races.yml)
├─ BuffDef.java            # định nghĩa một buff
├─ BuffManager.java        # đánh giá điều kiện, áp buff mỗi giây, hệ số sát thương
├─ EffectSpec.java         # hiệu ứng potion cấu hình bằng YAML
├─ RaceManager.java        # tộc, level, nâng cấp, attribute, công thức sát thương
├─ RollManager.java        # Vé Roll Tộc: hoạt ảnh quay
├─ GUIManager.java  RaceGuiHolder.java
├─ CosmeticDef.java  CosmeticManager.java   # cánh/vật phẩm đi theo (ItemDisplay)
├─ CommandManager.java  RaceListener.java  RacePlaceholders.java
```

## Build ra file .jar

Yêu cầu **JDK 21** + **Maven 3.8+**:

```bash
mvn clean package
```

Jar: `target/AstraXRace-1.0.0.jar`. Dependency: `paper-api` (provided) và `placeholderapi` (provided, chỉ cần lúc build).

## Cài đặt

1. Dùng **Paper 1.21.x** chạy Java 21; bỏ jar vào `plugins/`, khởi động lại.
2. Plugin tạo `config.yml`, `races.yml`, `messages.yml` và `players.db` trong `plugins/AstraXRace/`.
3. Chỉnh YAML xong dùng `/race reload` (đổi `storage.type` cần restart).
4. Nâng cấp từ bản có skill: dữ liệu level/EXP/tộc giữ nguyên. Nâng cấp "Skill Power" cũ không còn (thay bằng "Regen"); điểm đã dùng cho Skill Power không được hoàn lại. Gậy Chủng Tộc cũ chỉ còn là vật phẩm thường.

## Lệnh & quyền

| Lệnh | Mô tả | Quyền |
|---|---|---|
| `/race` | Mở GUI chọn chủng tộc | `astraxrace.use` |
| `/race choose <race>` | Chọn chủng tộc | `astraxrace.use` |
| `/race info` | Thông tin tộc/level | `astraxrace.use` |
| `/race buffs` | Xem buff: ● đang hoạt động / ○ chưa đủ điều kiện / 🔒 chưa mở khóa | `astraxrace.use` |
| `/race upgrade` | GUI nâng cấp | `astraxrace.use` |
| `/race level [người]` | Xem cấp (xem người khác cần admin) | `astraxrace.use` / `astraxrace.admin` |
| `/race roll` · `/race pity` | Dùng Vé Roll Tộc / xem số vé | `astraxrace.use` |
| `/race ticket give <người> [số]` | Phát Vé Roll Tộc | `astraxrace.admin` |
| `/race reload` | Nạp lại cấu hình | `astraxrace.admin` |
| `/race set <người> <race>` · `/race reset <người>` · `/race giveexp <người> <số>` | Quản trị | `astraxrace.admin` |

Quyền: `astraxrace.use` (mặc định true), `astraxrace.admin` (op), `astraxrace.bypass` (op – bỏ giới hạn đổi tộc và bước xác nhận roll). Alias lệnh: `/chungtoc`.

## Tùy chỉnh `races.yml`

```yaml
races:
  fish:
    display-name: '&b&lFish'
    stats: {health: 20.0, speed: 1.0, strength: 1.0, jump: 0.0, knockback-resistance: 0.0, critical-chance: 0.05}
    growth: {health: 0.2, speed: 0.0004, strength: 0.005}      # cộng thêm mỗi cấp tộc
    passives:
      damage-taken: {DROWNING: 0.0}
      damage-tags: [WATER]
      weak-to: {VENOM: 1.25}
    buffs:
      sea-blessing:
        name: '&bPhước lành đại dương'
        description: ['Dưới nước: thở được, bơi nhanh, +20% sát thương.']
        condition: IN_WATER
        unlock-level: 1
        effects:
          - {type: WATER_BREATHING, duration: 40, amplifier: 0}
        damage-multiplier: 1.2
        regen: 0.3
```

### Buff

| Khóa | Ý nghĩa |
|---|---|
| `condition` | Điều kiện kích hoạt (bảng dưới). Mặc định `ALWAYS` |
| `threshold` | Ngưỡng cho điều kiện: `LOW_HEALTH`/`FULL_HEALTH` = tỉ lệ máu (0.3 = 30%); `UNDERGROUND` = Y tối đa; `HIGH_ALTITUDE` = Y tối thiểu |
| `unlock-level` | Cấp tộc cần đạt để buff hoạt động (khi lên đúng cấp sẽ có thông báo mở khóa) |
| `effects` | Danh sách potion áp liên tục khi điều kiện đúng. Để `duration: 40` (tự gia hạn mỗi giây); `NIGHT_VISION` dùng `260` để không nhấp nháy |
| `damage-multiplier` | Nhân sát thương **gây ra** (1.2 = +20%) |
| `defense-multiplier` | Nhân sát thương **nhận vào** (0.9 = giảm 10%; lớn hơn 1 = điểm yếu) |
| `regen` | HP hồi mỗi giây khi buff hoạt động |
| `on-kill: {heal, effects}` | Khi hạ gục kẻ địch (mob hostile/boss/người chơi): hồi `heal` HP và nhận `effects` |
| `on-hurt: {chance, effects}` | Khi bị sát thương: xác suất `chance` nhận `effects` |

| Điều kiện | Khi nào đúng |
|---|---|
| `ALWAYS` | luôn luôn |
| `IN_WATER` / `IN_RAIN` | đang ở trong nước / đang bị mưa |
| `UNDERGROUND` | thế giới thường, Y ≤ `threshold` (mặc định 50) |
| `NIGHT` / `DAY` | ban đêm / ban ngày ngoài trời (thế giới thường) |
| `LOW_HEALTH` / `FULL_HEALTH` | máu ≤ / ≥ `threshold` (mặc định 35% / 90%) |
| `IN_NETHER` / `IN_END` | đang ở Nether / The End |
| `SNEAKING` / `SPRINTING` / `ON_FIRE` | ngồi xuống / chạy nước rút / đang cháy |
| `HIGH_ALTITUDE` | Y ≥ `threshold` (mặc định 120) |

Nhiều buff cùng hoạt động thì hệ số **nhân với nhau**, hồi máu **cộng dồn**.

### Nội tại (`passives`) – luôn bật

| Khóa | Ý nghĩa |
|---|---|
| `exp-bonus` / `vanilla-exp-bonus` | % EXP thêm (Race EXP / EXP thường) |
| `melee-damage-multiplier` / `bow-damage-multiplier` | nhân sát thương cận chiến / cung-nỏ |
| `on-hit` | hiệu ứng khi đánh trúng (`type`, `duration`, `amplifier`, `chance`; `type: FIRE` = đốt) |
| `damage-taken` | hệ số sát thương nhận theo `DamageCause` (`FIRE: 0.0` = miễn nhiễm) |
| `immune-effects` | danh sách hiệu ứng potion bị chặn |
| `damage-tags` / `weak-to` | thẻ sát thương gây ra (vd `WATER`) / hệ số sát thương nhận từ thẻ đó |

Bộ 6 tộc hiện tại **không dùng khắc chế `weak-to` / `damage-tags`** để không chồng với bảng khắc nguyên tố của NguyenTo. Cơ chế vẫn còn trong code, muốn dùng chỉ cần thêm lại vào tộc (nên để mức +10%).

## Vé Roll Tộc

- Phát vé: `/race ticket give <người> [số lượng]`. Người chơi **chuột phải vé** (hoặc `/race roll`) để quay.
- Mọi tộc có tỉ lệ roll **ngang nhau** (đã bỏ Hiếm / Sử thi / Huyền thoại và bảo hiểm pity). Nếu muốn phân hạng lại, thêm `rarity` cho từng tộc trong `races.yml` và khai báo thêm nhóm ở `roll.rarities`.
- `/race pity` chỉ còn hiển thị số vé đang có.
- Đã có tộc: phải **dùng vé lần 2 trong `confirm-seconds` giây** để xác nhận. Roll không tính vào số lần đổi tộc nhưng vẫn reset level/nâng cấp theo `race.reset-progress-on-change`.
- Kết quả áp dụng ngay khi dùng vé (không né được bằng cách thoát game); hoạt ảnh chỉ để trình diễn.
- **Hiệu ứng:** GUI vòng quay chạy chậm dần, viền đổi màu; vòng ma pháp 2 lớp + ngôi sao 6 cánh xoay quanh người, hạt hút vào, nhịp tim hồi hộp trước khi lộ kết quả; rồi cầu nổ, sóng xung kích, cột sáng, pháo hoa particle. Chỉnh ở `roll.rarities` (`pane`, `rgb`, `fireworks`, `lightning`) và `roll.effects` (`enabled`, `density`, `suspense-ticks`).

## PlaceholderAPI (tùy chọn)

`%astraxrace_race%` · `_race_id` · `_rarity` · `_level` · `_exp` · `_required` · `_points` · `_tickets` · `_changes_left` · `_pity_epic` · `_pity_legend`

## Cosmetic (cánh, vật phẩm đi theo, đuôi)

Mỗi tộc có mục `cosmetic` trong `races.yml`. Cosmetic là các entity **ItemDisplay** bám theo người chơi (không lưu xuống đĩa, tự dọn khi thoát/đổi tộc/tắt plugin/chết; ẩn khi tàng hình, spectator hoặc đang lướt Elytra).

```yaml
cosmetic:
  parts:
    wings:
      type: FIXED            # FIXED = gắn sau lưng | FOLLOWER = bay lơ lửng đi theo | TAIL = chuỗi đốt (đuôi rắn)
      item: ELYTRA
      mirror: true           # tạo thêm bản đối xứng (cánh trái/phải)
      scale: 2.4
      side: 0.1  up: 1.35  back: 0.9     # vị trí so với người chơi (bên cạnh / chiều cao / lùi sau)
      tilt: 20  spread: 30  pivot: 1.0   # nghiêng, góc mở cánh, xoay quanh mép trong
      flap: {amplitude: 22, speed: 0.22, air-multiplier: 2.0}
  particles:
    ender: {type: PORTAL, count: 6, spread: 0.5, speed: 0.4, interval: 6, at: BACK}
```

| Khóa | Áp dụng | Ý nghĩa |
|---|---|---|
| `type` | tất cả | `FIXED`, `FOLLOWER`, `TAIL` |
| `span`, `fingers`, `angle`, `flap`, `bone`, `membrane`, `tip` | WINGS | **Cánh vẽ bằng particle** (xương cánh + các ngón + màng, vỗ nhẹ): `span` = sải cánh mỗi bên (block, mặc định 1.3), `fingers` = số ngón (2-6), `angle` = góc nâng cánh (độ), `bone`/`membrane`/`tip` = particle (`DUST` có `color`/`size`, hoặc `END_ROD`...) |
| `item`, `item-model`, `custom-model-data` | tất cả | Vật phẩm hiển thị; 2 khóa sau dùng cho resource pack |
| `scale`, `end-scale` | tất cả | Kích thước (`end-scale` = đốt cuối của TAIL) |
| `side`, `up`, `back` | tất cả | Vị trí tương đối; `back` = khoảng cách lùi ra sau lưng |
| `tilt`, `spread`, `pitch`, `pivot`, `mirror`, `flap` | FIXED | Dáng cánh/vật phẩm gắn lưng |
| `follow-speed`, `bob: {amplitude, speed}` | FOLLOWER | Độ "trễ" khi bay theo và nhấp nhô |
| `segments`, `spacing`, `wiggle`, `end-item` | TAIL | Số đốt, khoảng cách, độ uốn lượn, vật phẩm đốt cuối |
| `billboard`, `owner-visible` | tất cả | Hướng mặt; `false` = chính chủ không nhìn thấy |

Cánh rồng dùng `type: WINGS` (nhỏ gọn, mảnh, không bị phóng to như icon vật phẩm); muốn đổi cho tộc khác chỉ cần thay part `wings` tương tự. Bật/tắt toàn cục và chỉnh hiệu năng ở mục `cosmetic` trong `config.yml` (`wing-density` giảm mật độ hạt cánh). Mặc định dùng icon vật phẩm 2D; muốn cánh 3D dùng resource pack (`item-model` hoặc `custom-model-data`).

## Ghi chú vận hành

- Modifier attribute của plugin được gỡ khi người chơi thoát và khi tắt plugin → không để lại chỉ số "kẹt".
- Nếu tải dữ liệu từ DB lỗi, plugin không ghi đè bản ghi của người chơi đó.
- Buff được xét mỗi giây (một task duy nhất); trạng thái tạm được dọn khi người chơi thoát.

## Cân bằng chủng tộc

Mỗi tộc là các chỉ số % cố định (không buff theo điều kiện), mỗi tộc có ưu điểm và nhược điểm riêng:

| Tộc | Buff | Điểm yếu |
|---|---|---|
| Human | +5% tốc độ di chuyển, +5% EXP | Không kháng đặc biệt, không chỉ số vượt trội |
| Cyborg | +5% tốc độ đánh, +8% kháng hiệu ứng xấu, +5% sát thương tầm xa | -5% máu tối đa, -5% hồi máu tự nhiên |
| Angel | +8% hiệu quả hồi máu, -5% sát thương nhận, -10% sát thương rơi | -5% sát thương gây ra, phần thưởng hồi máu có thời gian chờ |
| Golem | +10% máu, +8% kháng sát thương, miễn nhiễm Slowness | -10% tốc độ di chuyển, -5% tốc độ đánh |
| Beastkin | +8% tốc độ di chuyển, +7% sát thương cận chiến, +5% tốc độ đánh | -5% máu tối đa, -5% kháng sát thương |
| Dragon | +5% sát thương cận chiến, +10% kháng lửa, +5% máu | -5% tốc độ di chuyển, -5% hiệu quả hồi máu |

- Chỉ số gốc cộng growth theo cấp giống nhau cho mọi tộc; các chỉ số nâng cấp đều có giới hạn cấp (`upgrades.*.max-level`) và `leveling.max-level`, nên không cộng dồn vô hạn.
- Passive mới trong `races.yml`: `damage-multiplier`, `defense-multiplier`, `heal-multiplier`, `natural-regen-multiplier`, `heal-bonus-cooldown-ticks`, `debuff-resistance` (tối đa 0.9), và `stats.attack-speed`.
- Hệ thống skill/hồi chiêu không tồn tại trong bản này nên "+5% tốc độ hồi chiêu" của Human chưa có tác dụng.

## Cập nhật cấu hình (config update)

- Mỗi file mặc định (`config.yml`, `races.yml`, `messages.yml`) có khóa `config-version`. Khi nâng cấp plugin, file trên server có version thấp hơn (hoặc chưa có) sẽ được cập nhật **tự động** lúc khởi động / `/race reload` nếu `config-update.auto: true`.
- `config.yml` và `messages.yml`: chỉ bổ sung các khóa còn thiếu, giữ nguyên giá trị bạn đã chỉnh (nhóm `config-update.keep-sections` như `exp.mobs`, `roll.rarities` không bị thêm khóa mặc định).
- `races.yml`: ghi đè bằng bản mới (`config-update.races: replace`) hoặc giữ nguyên (`keep`). Người chơi đang giữ race không còn tồn tại trong bản mới cần chọn lại race.
- Mọi lần cập nhật đều sao lưu bản cũ vào `plugins/AstraXRace/backups/` (tên có version và thời gian).
- Lệnh admin: `/race updateconfig` (hoặc `check`) xem file nào cũ; `/race updateconfig apply` cập nhật và tải lại plugin.
- Nhà phát triển: tăng `config-version` trong file mặc định mỗi khi đổi cấu trúc cấu hình.
