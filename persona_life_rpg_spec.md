# Persona Life RPG — Tài liệu Mục tiêu & Kiến trúc Dự án

> **Hướng dẫn khởi động dành cho AI (AI Kickoff Directive)**
> Khi nhận được tài liệu này để bắt đầu dự án, hãy đóng vai trò kiến trúc sư phần mềm kiêm kỹ sư triển khai và thực hiện ngay các bước sau:
> 1. **Bắt đầu từ Phase 1 (Core RPG MVP)** trong mục Lộ trình phát triển — không xây dựng toàn bộ hệ thống cùng lúc.
> 2. **Đề xuất tech stack cụ thể** (ưu tiên local-first, dễ chạy và dễ mở rộng theo kiến trúc 4 tầng bên dưới) và xác nhận với người dùng trước khi sinh code nền tảng.
> 3. **Tuân thủ tuyệt đối các bất biến kiến trúc (Architectural Invariants)**:
>    - LLM chỉ đề xuất, giải thích và chấm nháp; **không bao giờ** trực tiếp ghi đè Stat hoặc Rank trong database.
>    - Mọi thay đổi điểm số phải đi qua **Deterministic Backend Engine** và được lưu **Audit Log**.
>    - Mỗi **Time Slot** chỉ chứa duy nhất **1 Objective** với **Pass Criteria** công bố trước; kết quả hoàn thành là nhị phân (**PASS / FAIL**).
>    - Tuyệt đối không dùng giám sát màn hình xâm phạm quyền riêng tư để ép tập trung.

---

## 1. Tầm nhìn & Mục tiêu dự án

### 1.1. Tầm nhìn cốt lõi
Xây dựng một **Hệ điều hành phát triển bản thân mang cấu trúc JRPG (Personal Development OS)** lấy cảm hứng từ cấu trúc gameplay của *Persona 5* — không phải một ứng dụng to-do list thông thường phủ giao diện game, mà là hệ thống kết hợp ba trụ cột thường bị tách rời:

1. **Life Simulation:** Biến các hành vi phát triển bản thân ngoài đời thực thành hệ thống chỉ số (Life Stats) có thể theo dõi, tích lũy không giới hạn và phản ánh mức độ duy trì.
2. **AI Companion:** Một nhân vật đồng hành (như hình mẫu Morgana hoặc nhân vật dẫn đường tùy chỉnh) hiểu mục tiêu dài hạn, điều phối nhiệm vụ theo lịch và năng lượng thực tế, đồng thời đánh giá chất lượng hoàn thành theo tiêu chí minh bạch.
3. **Social RPG (Confidant System):** Cấu trúc hóa mạng lưới quan hệ thành các **Arcana** có chiều sâu (Rank 1–10), nhấn mạnh sự chuẩn bị trước tương tác và giá trị trao đổi hai chiều.

### 1.2. Mục tiêu sản phẩm
- **Tạo vòng lặp hành động thực chất:** Thưởng cho kết quả thật và năng lực hình thành dài hạn, thay vì chỉ đếm thời gian ngồi vào bàn hay số lượng task đánh dấu xong.
- **Kỷ luật linh hoạt nhưng có trọng lượng:** Bảo vệ sự tập trung đơn nhiệm (single-tasking) qua cơ chế khóa Time Slot, nhưng vẫn có lối thoát thực tế khi cuộc sống phát sinh sự cố (Renegotiate, Rest Mode).
- **Bảo vệ sức khỏe tinh thần và quyền riêng tư:** Mô hình hóa hành vi thay vì phán xét giá trị con người; bảo mật dữ liệu lịch trình, mục tiêu và quan hệ cá nhân.

---

## 2. Cơ chế cốt lõi (Core Systems)

### 2.1. Hệ thống Life Stats (Chỉ số phát triển)

Ứng dụng khởi đầu với 5 chỉ số cốt lõi được định nghĩa theo hướng phát triển con người:

| Chỉ số (Stat) | Ý nghĩa cốt lõi | Ví dụ hoạt động đời thực |
| :--- | :--- | :--- |
| **Knowledge** (Tri thức) | Năng lực học hỏi, phân tích và giải quyết vấn đề | Đọc sách, học ngoại ngữ, nghiên cứu tài liệu, tóm tắt kiến thức |
| **Guts** (Bản lĩnh) | Khả năng đối mặt việc khó và sự bất định | Chủ động thử nghiệm, xử lý tình huống áp lực, làm việc mình hay né tránh |
| **Proficiency** (Kỹ năng thực hành) | Năng lực tạo ra sản phẩm và làm chủ công cụ | Viết code, xây dựng dự án, luyện tập tay nghề, hoàn thiện sản phẩm |
| **Kindness** (Sự thấu cảm) | Khả năng lắng nghe, hỗ trợ và giữ cam kết | Giúp đỡ người khác, lắng nghe sâu, thấu hiểu góc nhìn khác biệt, giữ lời hứa |
| **Charm** (Sức hút xã hội) | Khả năng giao tiếp, thuyết phục và xây dựng tin cậy | Trình bày ý tưởng, giao tiếp rõ ràng, tạo dựng phong thái và sự tin cậy |

**Nguyên tắc tăng trưởng & Công thức khởi đầu:**
- **Không có trần tối đa (No Hard Cap):** Thay vì dừng ở cấp 5, mỗi stat hiển thị dưới dạng hệ số tăng trưởng (**Growth Multiplier**):
  - `M_s = 1 + (X_s / 100)` (với `X_s` là lượng điểm tích lũy của stat `s`; ví dụ `X_s = 68` tương ứng hệ số `1.68×`).
- **Công thức điểm nhiệm vụ:**
  - `ΔX_s = B × D × Q`
  - `B` (Base): Điểm cơ bản của nhiệm vụ.
  - `D` (Difficulty): Hệ số độ khó, bị giới hạn trong một khoảng hợp lý.
  - `Q` (Quality): Hệ số chất lượng dựa trên rubric đánh giá.
- **Chống lạm phát & Farm điểm:** Áp dụng **diminishing returns** (giảm dần lợi ích) cho các hành động quá dễ lặp đi lặp lại; kiểm soát thang điểm để hệ số luôn có ý nghĩa thực tế.
- **Mốc danh hiệu (Titles/Ranks):** Không khóa tăng trưởng, nhưng các mốc hệ số (ví dụ Knowledge đạt `2.0×`) sẽ mở khóa danh hiệu (như *Scholar*).
- **Phân tầng giá trị hành vi (Đa chỉ số):** Đọc một chương sách tăng *Knowledge*; tự tóm tắt tăng *Knowledge* nhiều hơn; áp dụng vào dự án thực tế tăng *Knowledge* + *Proficiency*; trình bày lại cho người khác cộng thêm *Charm*.
- **Tách biệt Hoàn thành và Chất lượng:** Người dùng hoàn thành đúng kế hoạch nhưng chất lượng chưa cao vẫn nhận được phần tiến bộ tương xứng kèm phản hồi cụ thể để cải thiện.

### 2.2. Vòng lặp nhiệm vụ & Adaptive Quest Director

Hệ thống vận hành theo chu trình 5 bước mỗi ngày:
1. **Morning Briefing:** AI hỏi về quỹ thời gian rảnh, mức năng lượng, deadline và ưu tiên trong ngày.
2. **Quest Generation:** Đề xuất nhiệm vụ gắn với Life Stats, lịch thực tế và Campaign dài hạn.
3. **Time Slot Lock:** Khóa từng khung giờ với đúng 1 mục tiêu chính và tiêu chí đạt.
4. **Completion Review:** Người dùng nộp kết quả/bằng chứng; AI đối chiếu theo rubric đã công bố.
5. **Stat Update & Reflection:** Backend cập nhật điểm, ghi nhận bài học và thực hiện **Cognitive Debrief** cuối ngày.

**Adaptive Quest Director (3 chế độ ngày):**
- **Normal Day:** Lịch trình và độ khó tiêu chuẩn.
- **Low Energy Day:** Giảm số lượng nhiệm vụ khi người dùng thiếu ngủ, có deadline gấp hoặc kiệt sức, nhưng vẫn bảo vệ các mục tiêu trọng yếu.
- **Challenge Day:** Chủ động chọn một nhiệm vụ khó để đẩy giới hạn.
- *Ràng buộc:* AI không tự động biến mọi nhiệm vụ khó thành dễ chỉ vì người dùng nói mình thiếu hứng thú.

### 2.3. Time Slot System & Đánh giá nhị phân minh bạch

Mỗi Time Slot tách bạch 3 thành phần:

| Thành phần | Mô tả | Ví dụ |
| :--- | :--- | :--- |
| **Slot** | Khung thời gian cố định, không chồng chéo | `14:00–15:30` |
| **Objective** | Duy nhất 1 mục tiêu chính trong slot | Hoàn thành chức năng đăng nhập bằng JWT |
| **Pass Criteria** | Tiêu chí bắt buộc công bố trước khi bắt đầu | Đăng nhập thành công, xác thực được token, các test chính đạt |

**Quy tắc vận hành Time Slot:**
- Chọn **Begin Quest** khi bắt đầu; không thể xen lẫn mục tiêu thứ hai không liên quan (ví dụ chọn đọc tài liệu thì không tính lướt tin tức vào slot đó).
- Cho phép các bước con (sub-steps) miễn là phục vụ cùng một Objective.
- Muốn đổi mục tiêu phải kết thúc hoặc hủy nhiệm vụ hiện tại trước. Hủy vì lý do chính đáng không đồng nghĩa thất bại.
- Nút **Renegotiate:** Cho phép thương lượng lại nhiệm vụ với AI khi có sự cố khẩn cấp, nhưng mọi lịch sử thay đổi đều được lưu lại.
- **Không giám sát xâm phạm:** Tuyệt đối không chụp màn hình bí mật hoặc theo dõi ứng dụng xâm phạm quyền riêng tư.

**Mô hình đánh giá nhị phân minh bạch:**
- Trạng thái hoàn thành chỉ có 2 giá trị: **PASS** (đạt đủ tiêu chí bắt buộc đã công bố) và **FAIL** (chưa đạt).
- Trạng thái quy trình trung gian: **NEEDS_REVIEW** (không phải trạng thái hoàn thành thứ ba) dùng khi AI chưa đủ bằng chứng để kết luận (ví dụ bài tập thể chất không có dữ liệu đầu vào); người dùng bổ sung bằng chứng hoặc tự xác nhận theo quy tắc đã thiết lập.

### 2.4. Hệ thống Stat Decay & Cơ chế bảo vệ

- **Decay theo sự bỏ bê, không phạt nghỉ ngơi:** Stat chỉ bắt đầu suy giảm sau một khoảng thời gian ân hạn (grace period) đủ dài không có hoạt động liên quan.
- **Chu kỳ riêng cho từng stat:**
  - *Proficiency* gắn với tần suất thực hành kỹ năng.
  - *Knowledge* phân biệt giữa quên kiến thức và tạm ngừng đọc sách.
  - *Kindness* không bị trừ chỉ vì vài ngày không có dịp giúp đỡ người khác.
  - *Charm* không bị trừ chỉ vì người dùng cần thời gian ở một mình.
- **Rest Mode:** Người dùng có thể bật chế độ nghỉ (ốm, kỳ thi, kỳ nghỉ) để tạm dừng hoặc giảm decay theo quy tắc định sẵn.
- **Tách lịch sử khỏi decay:** Lưu riêng *Lifetime Growth* (tổng thành quả lịch sử) và *Active Multiplier* (hệ số duy trì hiện tại) để không xóa sạch nỗ lực quá khứ khi người dùng nghỉ ngơi.

### 2.5. Social Link / Confidant System (Mạng lưới quan hệ theo Arcana)

Mỗi mối quan hệ là một tiến trình từ **Rank 1 đến Rank 10** mang lại giá trị cho cả hai phía, không xem con người là NPC để khai thác lợi ích. Không bắt buộc người dùng phải có đủ mọi Arcana.

| Arcana | Nhóm | Vai trò / Kiểu quan hệ | Giá trị & Perk có thể mở khóa |
| :--- | :--- | :--- | :--- |
| **Hierophant** | Nòng cốt | Mentor, tiền bối, phụ huynh | Kinh nghiệm sống, lời khuyên, sự ổn định và định hướng |
| **Chariot** | Nòng cốt | Bạn tập luyện, đồng đội | Kỷ luật, tính cam kết (accountability), cùng đẩy giới hạn |
| **Tower** | Nòng cốt | Người đồng hành qua khủng hoảng | Góc nhìn khi gặp thất bại, hỗ trợ vượt qua biến cố |
| **Hermit** | Nòng cốt | Chuyên gia kỹ thuật ẩn dật | Kiến thức chuyên sâu, giải pháp kỹ thuật, phản hồi sản phẩm |
| **Emperor** | Nòng cốt | Người kỷ luật, tư duy hệ thống | Cấu trúc công việc, phương pháp quản lý và thiết lập mục tiêu |
| **Lovers** | Mở rộng | Bạn đời hoặc quan hệ tình cảm | Thấu hiểu, giao tiếp sâu, xây dựng sự thân mật |
| **Star** | Mở rộng | Hình mẫu truyền cảm hứng | Động lực, tầm nhìn dài hạn và chuẩn mực mới |
| **Sun** | Mở rộng | Bạn bè tích cực, cộng đồng | Niềm vui, cảm giác thuộc về và hoạt động chung |

**Cơ chế Matching Persona (Interaction Brief):**
- Trước mỗi cuộc gặp, AI hỏi 3 câu: *(1) Người này đang quan tâm điều gì? (2) Bạn muốn hiểu thêm gì từ họ? (3) Bạn có thể đóng góp giá trị gì cho cuộc trò chuyện?*
- AI tạo một **Interaction Brief** gồm: *Mục tiêu*, *Chuẩn bị*, *Giá trị trao đổi*, và *Phản tư sau cuộc gặp* (học được gì, điều chưa rõ, bước tiếp theo).
- Điểm tiến triển dựa trên chất lượng tương tác, sự thấu hiểu và tính liên tục — không đếm số tin nhắn hay số lần đi cà phê.

**Perks & Ý nghĩa Rank 10:**
- Mỗi lần lên Rank ghi nhận cụ thể giá trị thực tế mở khóa (góc nhìn mới, hỗ trợ công việc, đồng hành tinh thần) và có thể liên kết với mục tiêu cá nhân.
- **Rank 10** đánh dấu trạng thái **liên minh trưởng thành, bền vững và hai chiều** (nhưng hệ thống vẫn tôn trọng thực tế rằng mối quan hệ ngoài đời có thể thay đổi theo thời gian).

### 2.6. Life Campaign & Cognitive Debrief

- **Life Campaign (30–90 ngày):** Phân cấp 3 tầng mục tiêu để tránh hoàn thành nhiều task nhỏ nhưng không tạo ra thành quả lớn:
  - **Campaign:** Mục tiêu dài hạn (ví dụ: *The Path of the Engineer — xây dựng và deploy một ứng dụng portfolio hoàn chỉnh*).
  - **Milestone:** Các cột mốc kéo dài vài ngày đến vài tuần (ví dụ: *Foundation → Implementation → Release*).
  - **Daily Quest:** Nhiệm vụ cụ thể trong ngày gắn trực tiếp vào Milestone đang hoạt động.
- **Cognitive Debrief (Phản tư cuối ngày):**
  - AI hỏi 4 câu cốt lõi: *Hôm nay học được gì? Việc nào tạo giá trị lớn nhất? Việc nào tốn thời gian nhưng ít hiệu quả? Ngày mai nên đổi gì?*
  - Hệ thống phân tích mẫu hành vi qua nhiều tuần (như thói quen ước lượng thiếu thời gian hoặc trì hoãn việc cần tập trung cao) để chủ động cải thiện cách lập kế hoạch.

---

## 3. Kiến trúc hệ thống (System Architecture)

### 3.1. Kiến trúc phân tầng (4-Layer Local-First Architecture)

Các thành phần có thể chạy hoàn toàn trên máy cá nhân (local-first) ở giai đoạn đầu và tách dịch vụ sau khi cần đồng bộ đa thiết bị:

| Tầng (Layer) | Thành phần chính | Trách nhiệm |
| :--- | :--- | :--- |
| **1. Presentation (Desktop / Web App)** | Dashboard, Time-Slot Calendar, Life Stats, Quest Board, Campaign Tracker, Confidant Journal | Giao diện người dùng, luồng Morning Briefing / Begin Quest / Renegotiate / Review / Debrief |
| **2. Application Backend** | Quest Engine, Time-Slot Validator, Deterministic Stat Engine, Decay Engine, Rank Engine, Audit Logger | Toàn bộ nghiệp vụ cốt lõi, kiểm tra trùng lịch, áp dụng công thức điểm, kiểm soát trạng thái và lưu vết |
| **3. Data Layer (Database)** | **SQLite** (MVP / local-first) hoặc **PostgreSQL** (mở rộng / sync) | Lưu trữ bền vững toàn bộ stats, lịch sử điểm, quests, campaigns, confidants và audit logs |
| **4. AI Layer** | **Local LLM** hoặc **Cloud API** (tích hợp qua Adapter Interface) | Thực hiện Morning Briefing, đề xuất Quest, chấm nháp theo Rubric, tạo Interaction Brief và phân tích Debrief |

### 3.2. Luồng quyết định bất biến (Deterministic Gatekeeper Pipeline)

Để đảm bảo tính nhất quán, dễ kiểm thử và tránh hiện tượng cùng một kết quả nhưng AI chấm điểm tùy hứng giữa các ngày, mọi thao tác thay đổi điểm số hoặc Rank phải đi qua 4 bước bắt buộc:

1. **AI Proposal:** AI Layer phân tích đầu vào (bằng chứng, phản tư, rubric) và trả về đề xuất có cấu trúc (JSON) gồm trạng thái gợi ý (`PASS` / `FAIL` / `NEEDS_REVIEW`), điểm chất lượng `Q` và giải thích chi tiết.
2. **Backend Validation:** Application Backend kiểm tra tính hợp lệ của Quest, Time Slot, Rubric, bằng chứng đính kèm và giới hạn chống farm điểm (diminishing returns).
3. **Deterministic Rule Engine:** Backend tính toán `ΔX_s`, cập nhật `M_s`, áp dụng luật Decay/Rest Mode hoặc tiến trình Rank theo công thức cố định.
4. **Commit & Audit Log:** Backend ghi kết quả vào Database kèm **Audit Log** (ghi rõ công thức, đầu vào, đề xuất AI, quyết định cuối cùng và lý do nếu có khiếu nại/điều chỉnh).

### 3.3. Khung thực thể dữ liệu cốt lõi (Core Data Model Reference)

Khi khởi tạo schema database ở Phase 1–4, thiết kế xoay quanh các thực thể sau:

| Thực thể | Thuộc tính cốt lõi | Phase triển khai |
| :--- | :--- | :--- |
| `LifeStat` | `id`, `name`, `lifetime_xp`, `active_xp`, `multiplier`, `current_title`, `last_activity_at` | Phase 1 |
| `QuestSlot` | `id`, `date`, `start_time`, `end_time`, `objective`, `pass_criteria`, `difficulty`, `day_mode`, `status` (`PLANNED`, `ACTIVE`, `PASS`, `FAIL`, `NEEDS_REVIEW`, `CANCELLED`), `milestone_id` | Phase 1 |
| `QuestReview` | `id`, `quest_id`, `evidence_text`, `ai_proposal_json`, `quality_score`, `final_status`, `feedback`, `renegotiation_history` | Phase 1–2 |
| `StatAuditLog` | `id`, `stat_id`, `quest_id`, `event_type` (`GAIN`, `DECAY`, `OVERRIDE`), `delta_xp`, `formula_snapshot`, `created_at` | Phase 1 |
| `DailyCheckIn` | `id`, `date`, `energy_level`, `day_mode`, `morning_briefing_notes`, `cognitive_debrief_json` | Phase 2 |
| `Campaign` & `Milestone` | `id`, `title`, `start_date`, `end_date`, `main_quest`, `supporting_quests`, `milestone_status` | Phase 3 |
| `RestModeWindow` | `id`, `reason`, `start_date`, `end_date`, `decay_policy` (`PAUSE` / `REDUCED`) | Phase 3 |
| `Confidant` & `InteractionLog` | `id`, `name`, `arcana`, `rank` (1–10), `perks_json`, `interaction_brief`, `post_reflection`, `date` | Phase 4 |

### 3.4. Đánh giá độ khó kỹ thuật theo thành phần

| Thành phần | Độ khó | Thách thức kỹ thuật chính |
| :--- | :--- | :--- |
| Stat & lịch sử tăng/giảm | Thấp – Trung bình | Quy tắc tính điểm rõ ràng, audit log đầy đủ |
| Task & Time Slot | Trung bình | Xử lý trùng slot, đổi lịch (Renegotiate) và vòng đời trạng thái |
| AI tạo nhiệm vụ | Trung bình | Ràng buộc đầu ra có cấu trúc, kiểm tra tính khả thi theo quỹ thời gian |
| AI đánh giá kết quả | Cao | Bằng chứng đời thực không phải lúc nào cũng đầy đủ; cần rubric nhất quán |
| Arcana & Rank 1–10 | Trung bình – Cao | Tiến triển quan hệ khó lượng hóa và không tuyến tính |
| Decay & Cân bằng game | Cao | Cần tinh chỉnh dựa trên dữ liệu thực tế để tránh snowball hoặc gây stress |
| Đồng bộ & Bảo mật | Trung bình – Cao | Dữ liệu lịch trình, mục tiêu và quan hệ cá nhân có độ nhạy cảm cao |

---

## 4. Lộ trình phát triển MVP (Phased Roadmap)

Không xây dựng toàn bộ ứng dụng ngay từ đầu; kiểm chứng vòng lặp cốt lõi qua 4 giai đoạn:

| Giai đoạn | Thời lượng ước lượng (1 dev) | Phạm vi chức năng cốt lõi |
| :--- | :--- | :--- |
| **Phase 1: Core RPG** | 1–2 tuần | 5 Life Stats; Quest CRUD & Time Slot không chồng chéo; trạng thái PASS/FAIL kèm rubric; Deterministic Stat Engine; Daily Review & Audit Log |
| **Phase 2: AI Companion** | 2–3 tuần | Morning Briefing; Adaptive Quest Director (Normal / Low Energy / Challenge); AI đánh giá bài nộp theo rubric; phát hiện lịch quá tải & hỗ trợ Renegotiate; Cognitive Debrief |
| **Phase 3: Campaign & Decay** | 2–4 tuần | Life Campaign (30–90 ngày) & Milestones; cơ chế Stat Decay có thời gian ân hạn theo từng stat; Rest Mode; cân bằng điểm qua dữ liệu sử dụng thực tế |
| **Phase 4: Confidant System** | 2–4 tuần | Quản lý Arcana & Rank 1–10; Interaction Brief (Matching Persona); Perks & Relationship Journal theo dõi các tương tác có ý nghĩa |

---

## 5. Rủi ro cốt lõi & Nguyên tắc bảo vệ (Guardrails)

1. **Rủi ro Gaming the System (Farm điểm dễ):**
   - *Giải pháp:* Áp dụng diminishing returns cho nhiệm vụ lặp dễ, yêu cầu bằng chứng tương xứng với mục tiêu, ưu tiên sản phẩm/đầu ra thực tế.
2. **Rủi ro Stat trở thành thước đo giá trị bản thân:**
   - *Giải pháp:* Truyền thông rõ stat chỉ là mô hình hóa hành vi; tách thành quả lịch sử khỏi decay; cho phép tùy chỉnh và bật Rest Mode mà không bị phạt.
3. **Rủi ro AI đánh giá thiếu nhất quán:**
   - *Giải pháp:* Công bố rubric trước khi chạy slot; backend giữ quyền quyết định cuối cùng; hỗ trợ trạng thái `NEEDS_REVIEW`, cơ chế khiếu nại và lưu audit log mọi điều chỉnh.
4. **Rủi ro Đạo đức trong Social Link:**
   - *Giải pháp:* AI luôn định hướng sự chân thành, tôn trọng ranh giới cá nhân và giá trị tương hỗ — tuyệt đối không gợi ý hành vi thao túng để tăng Rank.
5. **Rủi ro Quyền riêng tư & Dữ liệu cá nhân:**
   - *Giải pháp:* Ưu tiên lưu trữ cục bộ (local-first) với SQLite và tùy chọn Local LLM; mã hóa khi đồng bộ đám mây; không tích hợp công cụ theo dõi màn hình.
