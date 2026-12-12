# Persona Life RPG — Kế hoạch Triển khai Ứng dụng Android Studio (Master Plan)

> **Mục tiêu tài liệu:** Bản kế hoạch kỹ thuật và sản phẩm hoàn chỉnh để xây dựng **Persona Life RPG** bằng **Android Studio (Kotlin + Jetpack Compose)** theo chuẩn sản phẩm thực tế — tích hợp hệ thống assets phong cách *Persona 5* (font, âm thanh SFX, chân dung Morgana), cơ chế tính toán ẩn dưới nền (Hidden Math), trải nghiệm Onboarding có cốt truyện, hệ thống **Palace** cho công việc lớn và lộ trình chia rõ từng Stage.

---

## 1. Phân tích các ứng dụng tự phát triển thành công & Bài học áp dụng

Để xây dựng một ứng dụng thực sự giữ chân người dùng lâu dài thay vì chỉ đẹp mắt vài ngày đầu, thiết kế của **Persona Life RPG** kế thừa những cơ chế đã được kiểm chứng từ các sản phẩm hàng đầu và khắc phục trực tiếp điểm yếu của chúng:

| Ứng dụng tham chiếu | Cơ chế tạo nên thành công | Điểm yếu cần tránh | Cách áp dụng vào Persona Life RPG |
| :--- | :--- | :--- | :--- |
| **[Habitica](https://habitica.com/)** ([Phân tích từ Trophy](https://trophy.so/blog/habitica-gamification-case-study)) | Biến việc đời thực thành tiến trình RPG trực quan có thưởng – phạt rõ ràng, tạo cảm giác nhân vật lớn lên cùng người dùng | Quá nhiều thao tác nhập liệu rườm rà (*RPG bookkeeping*) và phạt trừ HP/đồ quá nặng khi lỡ một ngày ([Focus Dog](https://focusdog.app/magazine/why-gamification-works-and-most-apps-get-it-wrong/)) | Chọn hoạt động nhanh trong 1–2 chạm theo 3 bậc `♪ / ♪♪ / ♪♪♪`; ẩn toàn bộ công thức tính toán dưới nền; không xóa thành quả lịch sử khi nghỉ ngơi |
| **[Finch](https://focusdog.app/magazine/why-gamification-works-and-most-apps-get-it-wrong/)** ([Design Meets AI](https://designmeetsai.substack.com/p/ritual-warmth-and-identity-what-habit)) | Người bạn đồng hành ấm áp tạo kết nối cảm xúc mỗi ngày; tôn trọng quyền tự chủ bằng **Pause Mode** và không bao giờ phạt người dùng khi cần nghỉ | Dễ sa vào việc trả lời quá nhiều prompt cảm xúc thay vì tập trung hoàn thành việc thực tế | **Morgana** đóng vai trò dẫn đường giàu cá tính (biểu cảm + thoại ngắn gọn) kèm **Rest Mode** tạm dừng Decay khi ốm, thi cử hoặc nghỉ lễ |
| **[Forest](https://focusdog.app/magazine/why-gamification-works-and-most-apps-get-it-wrong/)** | Cơ chế cam kết một phiên tập trung duy nhất có tính ràng buộc rõ ràng (chọn làm một việc cho đến khi hoàn thành) | Thiếu chiều sâu phát triển năng lực dài hạn theo từng kỹ năng cụ thể | **Time Slot Lock** (1 Slot = 1 Objective duy nhất) kết hợp bộ đếm phiên tập trung và đánh giá nhị phân **PASS / FAIL** |
| **[Duolingo](https://www.strivecloud.io/blog/gamification-examples-boost-user-retention-duolingo)** ([BlueThrone](https://bluethrone.io/blog/5-app-gamification-examples-you-must-copy-today)) | Phản hồi tức thì bằng âm thanh (SFX), chuyển động mượt và các nghi thức ngắn (*micro-rituals*) biến kỷ luật hằng ngày thành trải nghiệm giàu cảm xúc | Quá thiên về giữ streak máy móc hơn là chất lượng thực chất | Tích hợp **SFX & Animation phong cách Persona 5** (tiếng lật menu, tiếng nốt nhạc tăng stat, màn ăn mừng Rank Up) nhưng điểm thưởng gắn chặt với chất lượng đầu ra |

---

## 2. Triết lý Trải nghiệm & Thế giới quan (UX & World-Building)

### 2.1. Quy tắc "Hidden Math" (Tính toán ngầm — Giao diện nhập vai hoàn toàn)
Toàn bộ công thức toán học (`ΔX = B × D × Q`, `M_s = 1 + X_s / 100`, hệ số giảm dần *diminishing returns*, thời gian ân hạn *Decay*) **chạy hoàn toàn ngầm trong tầng Domain**, không hiển thị số liệu khô khan hay phương trình ở màn hình chơi chính:
- **Ở màn hình chính & Quest:** Người dùng chỉ nhìn thấy ngôn ngữ nhập vai — cường độ nhiệm vụ hiển thị bằng nốt nhạc **`♪` (Nhẹ)**, **`♪♪` (Chuẩn)**, **`♪♪♪` (Sâu)**; hoàn thành nhiệm vụ sẽ phát SFX, hiện nốt nhạc bay lên và làm cánh sao Social Stats nở mượt; khi một chỉ số sắp bị bỏ bê, Morgana sẽ nhắc khéo thay vì hiện đồng hồ đếm ngược gây áp lực.
- **Mục "How It Works" (trong Cá nhân / Cài đặt):** Dành riêng cho người dùng tò mò muốn hiểu sự minh bạch của hệ thống — giải thích rõ cách hệ số tăng trưởng hoạt động, vì sao lặp lại việc dễ bị giảm hiệu quả, cơ chế đánh giá nhị phân và cách **Rest Mode** bảo vệ thành quả.

### 2.2. Trải nghiệm mở app lần đầu (Morgana Onboarding & Đăng nhập)
Lần đầu mở app không hiện form đăng nhập khô khan mà chạy như một đoạn cutscene mở đầu trong JRPG:
1. **Cảnh chào đón:** Nền đen – đỏ góc nghiêng đặc trưng, hộp thoại Persona xuất hiện kèm **chân dung Morgana** (thay đổi biểu cảm theo từng câu thoại) và **SFX gõ chữ**.
2. **Đăng nhập tài khoản (Auth Flow):** Morgana dẫn dắt người dùng chọn đăng nhập (**Google Sign-In / Email** để sao lưu đám mây, hoặc **Chế độ Local Offline** dùng ngay trên máy không cần mạng).
3. **Khởi tạo hồ sơ (3 câu hỏi nhanh):** Morgana hỏi khung giờ rảnh thường ngày, mục tiêu lớn đang theo đuổi (tạo **Palace** đầu tiên) và 2–3 hoạt động quen thuộc, sau đó mở khóa màn hình 5 chỉ số Social Stats với hiệu ứng ăn mừng.

### 2.3. Hệ thống ẩn dụ Persona 5 cho đời thực
- **Palace (Dự án lớn / Mục tiêu 30–90 ngày / Công việc trọng tâm):** Biến các dự án khó, kỳ thi hoặc deadline công việc thành một **Palace cần chinh phục**:
  - **Deadline (Ngày gửi Calling Card):** Đếm ngược số ngày còn lại kiểu lịch Persona (`XX DAYS LEFT`).
  - **Safe Rooms (Milestones):** Các cột mốc trung gian (ví dụ: *Thiết kế xong Schema*, *Hoàn thiện UI*, *Kiểm thử*).
  - **Infiltration Route (%):** Thanh tiến độ đột nhập tăng lên mỗi khi bạn hoàn thành một Time Slot gắn với Palace đó.
  - **Treasure:** Thành quả cuối cùng nhận được khi chinh phục xong Palace.
- **Mementos (Việc thường ngày & Thói quen duy trì):** Danh mục 20–30 hoạt động bao quát đời sống (đọc sách, tập luyện, học ngoại ngữ, chăm sóc không gian sống, giao tiếp...) chia theo 3 mức `♪ / ♪♪ / ♪♪♪` để người dùng chọn nhanh trong 2 chạm.
- **Time Slot Lock:** Khóa 1 khung giờ cho duy nhất 1 mục tiêu (thuộc Palace hoặc Mementos), chấm nhị phân `PASS` / `FAIL`, có nút `Renegotiate` khi phát sinh việc khẩn cấp.
- **Confidant (Arcana Rank 1–10):** Quản lý các mối quan hệ cốt lõi (Hierophant, Chariot, Tower, Hermit, Emperor, Lovers, Star, Sun) với cơ chế chuẩn bị trước cuộc gặp (*Interaction Brief / Matching Persona*) và ghi nhận *Perk* hai chiều.

---

## 3. Kiến trúc Kỹ thuật Android Studio (Production Stack)

Áp dụng chuẩn kiến trúc hiện đại được khuyến nghị bởi [Android Developers — Guide to App Architecture](https://developer.android.com/topic/architecture) và [Recommendations for Android Architecture](https://developer.android.com/topic/architecture/recommendations) (Single-Activity, Unidirectional Data Flow, Offline-First):

### 3.1. Công nghệ & Thư viện cốt lõi

| Tầng hệ thống | Công nghệ lựa chọn | Vai trò cụ thể |
| :--- | :--- | :--- |
| **Ngôn ngữ & UI** | **Kotlin + [Jetpack Compose](https://developer.android.com/compose)** | Dựng toàn bộ giao diện góc nghiêng Persona 5, chuyển động spring 60fps và vẽ trực tiếp biểu đồ ngôi sao Social Stats bằng **Compose Canvas** |
| **Kiến trúc & DI** | **Clean Architecture (MVVM / MVI) + Hilt** | Tách bạch UI, Domain (luật chơi thuần Kotlin dễ viết Unit Test) và Data Layer |
| **Cơ sở dữ liệu Offline** | **Room Database (SQLite) + Coroutines / Flow** | Lưu trữ 100% cục bộ mọi Stats, Palaces, Time Slots, Confidants và Audit Log với phản hồi tức thì |
| **Cài đặt & Bảo mật** | **Jetpack DataStore + Android Keystore** | Lưu tùy chọn người dùng và mã hóa an toàn **Gemini API Key (BYOK)** trên phần cứng thiết bị |
| **Âm thanh (SFX & BGM)** | **Android `SoundPool` + Media3 (ExoPlayer)** | `SoundPool` nạp sẵn SFX ngắn vào RAM (độ trễ <50ms cho tiếng lật menu, confirm, nốt nhạc); `Media3` phát nhạc nền tùy chọn có fade-in/fade-out |
| **Tác vụ nền & Nhắc lịch** | **WorkManager + Foreground Service** | Chạy job kiểm tra Decay/Rest Mode lúc nửa đêm; giữ đồng hồ đếm phiên Time Slot hoạt động chính xác |
| **Đăng nhập & AI (Tùy chọn)** | **Credential Manager (Google/Email) + Ktor/Retrofit (Gemini API)** | Xác thực tài khoản mượt mà; gọi Gemini API theo mô hình **Hybrid BYOK** cho chấm bằng chứng và tổng kết Cognitive Debrief |

### 3.2. Cấu trúc Module trong Android Studio

| Module / Package | Trách nhiệm chính |
| :--- | :--- |
| `:app` | Single `MainActivity`, Navigation Graph, khởi tạo Hilt và Audio Lifecycle |
| `:core:designsystem` | Bảng màu Persona 5, custom Typography (font P5), Skewed Shapes, Ransom-Note Badge Composable, hộp thoại cắt góc |
| `:core:assets` | Lớp trừu tượng quản lý **Font, SFX, BGM và Morgana Portrait Expressions** (`idle`, `happy`, `smug`, `worried`, `serious`, `surprised`) |
| `:core:database` | Room Entities, DAOs, Migrations và cơ chế Export/Import sao lưu JSON |
| `:domain:engine` | **Deterministic Engines (thuần Kotlin, 0 phụ thuộc Android):** `StatEngine`, `DecayEngine`, `TimeSlotValidator`, `PalaceProgressEngine`, `MorganaScriptEngine` |
| `:domain:ai` | Interface `AiCompanionGateway` + `GeminiByokClient` (chỉ trả về đề xuất JSON có cấu trúc, không trực tiếp ghi DB) |
| `:feature:onboarding` | Cutscene Morgana giới thiệu, đăng nhập tài khoản và thiết lập hồ sơ ban đầu |
| `:feature:stats` | Màn hình ngôi sao Social Stats (Compose Canvas), hoạt ảnh tăng sao, hộp thoại Morgana ngữ cảnh |
| `:feature:palace` | Quản lý Palace (Deadline, Safe Rooms, Infiltration %) và Mementos (danh mục hoạt động 3 bậc) |
| `:feature:timeslot` | Khóa Time Slot, đồng hồ tập trung, hộp thoại nộp kết quả `PASS/FAIL` và `Renegotiate` |
| `:feature:confidant` | Danh sách Arcana, Rank 1–10, Interaction Brief và Relationship Journal |
| `:feature:settings` | Cài đặt tài khoản, BYOK Gemini Key, Rest Mode, Âm lượng SFX/BGM và màn hình **How It Works** |

### 3.3. Tổ chức Assets Persona 5 (Font, Âm thanh, Nhân vật)
- **Tổ chức thư mục tài nguyên:**
  - `res/font/`: Bộ font hiển thị kiểu tiêu đề Persona 5 (cho tiêu đề, nhãn cắt dán, số ngày) + font sans-serif rõ nét cho văn bản tiếng Việt dài.
  - `res/raw/`: Các tệp SFX ngắn định dạng `.ogg` (tối ưu cho Android `SoundPool`: `sfx_cursor.ogg`, `sfx_confirm.ogg`, `sfx_cancel.ogg`, `sfx_note_up.ogg`, `sfx_rank_up.ogg`, `sfx_calling_card.ogg`).
  - `res/drawable-nodpi/`: Bộ ảnh PNG trong suốt (hoặc WebP nén không mất nét) cho **Morgana** theo từng trạng thái biểu cảm để hộp thoại luôn sinh động.
- **Lưu ý thực tế về bản quyền tài sản (Asset Pack Abstraction):** Tách toàn bộ assets vào module `:core:assets` thông qua một interface quản lý theme. Cách này giúp bản cài cá nhân (sideload APK dùng riêng) chạy trọn vẹn assets bạn nạp vào, đồng thời nếu sau này bạn muốn phát hành công khai lên Google Play, bạn chỉ cần hoán đổi bộ asset thay thế do mình tự vẽ/có bản quyền mà không phải sửa một dòng code nghiệp vụ nào.

---

## 4. Lộ trình Triển khai theo từng Stage (Android Studio Roadmap)

Mỗi Stage kết thúc bằng một bản build chạy thật được trên máy Android để kiểm chứng cảm giác sử dụng trước khi sang Stage tiếp theo:

### Stage 0 — Nền tảng Dự án, Design System & Asset Pipeline (1–2 tuần)
- **Mục tiêu:** Dựng khung Android Studio chuẩn Clean Architecture, nạp thành công Font + SFX + ảnh Morgana và tái tạo hoàn chỉnh biểu đồ ngôi sao Social Stats bằng Jetpack Compose Canvas.
- **Hạng mục thực hiện:**
  - Khởi tạo project Kotlin + Compose + Hilt + Room + Version Catalog (`libs.versions.toml`).
  - Xây dựng `:core:designsystem` (hệ thống màu, font tiếng Việt + font P5, nút bấm nghiêng, khung đối thoại Persona, nhãn chữ cắt dán).
  - Xây dựng `SoundManager` (dùng `SoundPool` có preload) và `MorganaPortraitView` (chuyển biểu cảm mượt bằng `Crossfade` + rung nhẹ kiểu comic).
  - Chuyển toàn bộ logic vẽ ngôi sao Social Stats (khối 3D 10 mặt, lõi sáng, 5 vòng đồng tâm, 5 icon chìm có đảo màu âm bản) sang **Compose `Canvas`** với `animateFloatAsState` (spring physics).
- **Tiêu chí hoàn thành (DoD):** Mở app trên điện thoại thấy ngôi sao Social Stats chạy 60fps, bấm nút phát ra đúng SFX không trễ và hộp thoại Morgana đổi biểu cảm mượt.

### Stage 1 — Morgana Onboarding, Tài khoản & Lịch Ngày (1–2 tuần)
- **Mục tiêu:** Tạo ấn tượng đầu tiên đúng chất Persona 5 ngay từ 60 giây đầu mở app.
- **Hạng mục thực hiện:**
  - Dựng **Dialogue Cutscene Engine** (chữ chạy typewriter kèm tiếng gõ nhẹ, chạm để tua nhanh, đổi biểu cảm Morgana theo từng câu kịch bản).
  - Tích hợp màn hình đăng nhập (Google Sign-In qua Credential Manager, Email hoặc Chế độ Local Offline).
  - Luồng thiết lập nhanh 3 bước: chọn khung giờ rảnh, đặt tên mục tiêu lớn đầu tiên và chọn 3 hoạt động quen thuộc.
  - Dựng **Top Calendar Header** hiển thị ngày/thứ/buổi (Morning / Afternoon / Evening) phong cách lịch Persona 5.
- **Tiêu chí hoàn thành (DoD):** Người dùng mới mở app được Morgana dẫn dắt qua toàn bộ luồng đăng nhập, lưu hồ sơ xuống Room DB và vào thẳng màn hình chính.

### Stage 2 — Vòng lặp Lõi Offline, Time Slot Lock & Hidden Math Engine (2–3 tuần)
- **Mục tiêu:** Hoàn thiện hoàn chỉnh vòng lặp sử dụng hằng ngày 100% offline với toàn bộ công thức tính toán chạy ngầm.
- **Hạng mục thực hiện:**
  - Thiết kế Room Database Schema (`LifeStatEntity`, `ActivityArchetypeEntity`, `TimeSlotEntity`, `AuditLogEntity`).
  - Xây dựng danh mục **Mementos (20–30 hoạt động bao quát)** với bộ chọn 3 bậc cường độ hiển thị bằng `♪ / ♪♪ / ♪♪♪` (không lộ công thức điểm).
  - Dựng màn hình **Time Slot Lock**: kiểm tra trùng lịch, khóa 1 mục tiêu duy nhất, chạy Foreground Timer Service, hỗ trợ **PASS / FAIL** và **Renegotiate**.
  - Cài đặt `StatEngine` thuần Kotlin (tính `ΔX = B × D × Q`, `M_s`, *diminishing returns* chống farm việc nhẹ) kèm bộ **Unit Tests** kiểm chứng công thức.
  - Xây dựng màn hình **Cài đặt → "How It Works"** giải thích trực quan, dễ hiểu mọi quy tắc ngầm cho người dùng muốn tra cứu.
- **Tiêu chí hoàn thành (DoD):** Hoàn thành 1 Time Slot sẽ phát hoạt ảnh nốt nhạc + SFX + ngôi sao nở lên; toàn bộ lịch sử được ghi Audit Log mà giao diện chính hoàn toàn sạch sẽ không có số liệu kỹ thuật rối mắt.

### Stage 3 — Hệ thống Palace (Công việc lớn & Deadline) (2 tuần)
- **Mục tiêu:** Biến công việc lớn, dự án và kỳ thi thành các **Palace** có tiến độ đột nhập rõ ràng.
- **Hạng mục thực hiện:**
  - Màn hình tạo & quản lý **Palace**: tên Palace, ngày Deadline (Calling Card), danh sách **Safe Rooms (Milestones)** và phần thưởng **Treasure**.
  - Thanh hiển thị **Infiltration Route (%)** tự động tăng khi hoàn thành các Time Slot gắn với Palace.
  - Màn hình cảnh báo đặc biệt kiểu Calling Card khi Palace còn dưới 3 ngày hoặc sắp hoàn tất 100%.
- **Tiêu chí hoàn thành (DoD):** Người dùng tạo được ít nhất 1 Palace song song với Mementos, khóa Time Slot để đẩy tiến độ Safe Rooms và thấy màn hình ăn mừng khi chinh phục xong Palace.

**Implementation note:** Stage 3 MVP hiện lưu Palace/Treasure/Safe Rooms trong Room schema v3. PASS một Time Slot được gắn với Safe Room sẽ đánh dấu Safe Room hoàn thành và tính lại Infiltration Route; hoàn thành tất cả Safe Rooms sẽ chinh phục Palace. Vòng lặp hằng ngày hiện có Today Briefing, ba chế độ Normal/Low Energy/Challenge, danh mục 20 Mementos có lọc theo Social Stat và luồng đưa Memento vào Time Slot. Low Energy tạo gợi ý mục tiêu 5 phút; XP chỉ được tính qua Time Slot và quality được cố định ở mức trung tính để tránh tự chọn multiplier. Các nút test MAX/reset/replay onboarding chỉ hiện trong debug build. Foreground Timer, Renegotiate và NEEDS_REVIEW UI vẫn còn trong backlog.

### Stage 4 — Stat Decay, Rest Mode, Scripted Morgana & Polish (2 tuần)
- **Mục tiêu:** Tạo nhịp duy trì dài hạn nhân văn và làm Morgana trở nên "sống" ngay cả khi không có internet.
- **Hạng mục thực hiện:**
  - Cài đặt `DecayEngine` + **WorkManager** chạy ngầm hằng đêm theo chu kỳ ân hạn riêng cho từng stat; tự động bỏ qua khi **Rest Mode** bật.
  - Xây dựng **Morgana Scripted Dialogue Engine**: phân tích ngữ cảnh thực tế (giờ trong ngày, Palace sắp trễ hạn, stat đang nguội, chế độ `Normal` / `Low Energy` / `Challenge`) để tạo lời khuyên và gợi ý đúng việc.
  - Bổ sung màn hình ăn mừng **Rank Up / Title Unlock** toàn màn hình với hoạt ảnh sao tỏa sáng, SFX fanfare và phản hồi rung (*haptic feedback*).
- **Tiêu chí hoàn thành (DoD):** Morgana phản hồi đúng tình trạng thực tế của người dùng, Rest Mode khóa Decay chính xác qua Unit Test, trải nghiệm mượt và giàu cảm xúc.

### Stage 5 — Hệ thống Confidant / Social Link (Arcana Rank 1–10) (2–3 tuần)
- **Mục tiêu:** Hoàn thiện trụ cột thứ ba — biến việc chăm sóc các mối quan hệ chất lượng thành tiến trình hai chiều.
- **Hạng mục thực hiện:**
  - Màn hình danh sách **Confidants** phân nhóm theo 8 Arcana (Hierophant, Chariot, Tower, Hermit, Emperor, Lovers, Star, Sun) với thanh tiến trình Rank 1–10.
  - Luồng chuẩn bị trước cuộc gặp **Matching Persona (Interaction Brief)**: 3 câu hỏi ngắn trước gặp → ghi chú phản tư sau gặp → ghi nhận **Perk** mở khóa.
  - Màn hình ăn mừng thăng Rank Confidant và đánh dấu trạng thái **Rank 10 (Liên minh bền vững)**.
- **Tiêu chí hoàn thành (DoD):** Người dùng thêm được Confidant thật, tạo Interaction Brief trước khi gặp và theo dõi lịch sử giá trị trao đổi hai chiều.

### Stage 6 — Tầng AI Hybrid (BYOK Gemini), Cognitive Debrief & Đóng gói (2 tuần)
- **Mục tiêu:** Gắn AI chọn lọc theo cơ chế BYOK (không tốn phí duy trì server) và tối ưu hóa ứng dụng sẵn sàng dùng lâu dài.
- **Hạng mục thực hiện:**
  - Màn hình nhập & kiểm tra **Gemini API Key** lưu mã hóa bằng Android Keystore.
  - Kết nối `GeminiByokClient` cho 3 tác vụ giá trị cao: chấm nháp bằng chứng văn bản (*Evidence Review* — trả về đề xuất để Backend xác thực), thương lượng đổi lịch (*Renegotiate*), và tổng kết mẫu hành vi cuối tuần (*Weekly Cognitive Debrief*).
  - Nút **Export / Import Backup JSON** (và tùy chọn đồng bộ đám mây nếu đăng nhập tài khoản).
  - Kiểm tra hiệu năng (Startup time, Compose recomposition, dung lượng RAM của SFX/ảnh), bật R8/ProGuard và đóng gói bản Release APK/AAB.
- **Tiêu chí hoàn thành (DoD):** App chạy trơn tru 100% khi tắt mạng, và bật thêm năng lực phân tích thông minh ngay khi nhập Gemini API Key.

---

## 5. Bước khởi động ngay hôm nay trong Android Studio

Để bắt đầu **Stage 0** ngay lập tức mà không bị ngợp, hãy chuẩn bị trước 3 thứ sau:
1. **Môi trường:** Cài đặt phiên bản mới nhất của **Android Studio** (JDK 17+, Android SDK 34/35) và tạo project mới chọn template **Empty Activity (Jetpack Compose)**.
2. **Thư mục Assets chuẩn bị sẵn:** Gom bộ file font, các file âm thanh SFX (đổi sang `.ogg` hoặc `.wav` nhẹ) và 4–6 ảnh chân dung Morgana (vui, nghiêm túc, ngạc nhiên, lo lắng) vào một thư mục riêng trên máy để đưa vào `:core:assets`.
3. **Bắt đầu code theo đúng thứ tự Stage 0:** Dựng `Theme` + `SoundManager` + `SocialStatsStarCanvas` trước rồi chạy thử ngay trên điện thoại thật để cảm nhận độ mượt và chất Persona 5 từ ngày đầu tiên.
