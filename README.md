# Bài tập: thông báo đăng ký môn

### **1. Đăng ký 1 môn: Email, Học phí, Thời khóa biểu có đều nhận được thông báo không?**

Cả ba chương trình (Email, Học phí, Thời khóa biểu) đều nhận được thông báo đăng ký cho cùng một môn .

<div style="display: flex; gap: 12px; align-items: flex-end;">
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau1-registration.png" alt="Đăng ký môn" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Đăng ký môn</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau1-email.png" alt="Email" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Email</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau1-tuition.png" alt="Học phí" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Học phí</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau1-timetable.png" alt="Thời khóa biểu" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Thời khóa biểu</em></figcaption>
  </figure>
</div>

---

### **2. Nếu cả 3 chương trình cùng đọc một hàng đợi thì chuyện gì xảy ra? Vì sao?**

Khi ba chương trình cùng đọc một queue, RabbitMQ phân phối các thông báo giữa những consumer đang sẵn sàng theo cơ chế Competing Consumers. Trong điều kiện xử lý bình thường, mỗi thông báo chỉ được một consumer nhận và xử lý. Ví dụ, khi đăng ký ba môn khác nhau (`IT101`, `IT102`, `IT103`), ba thông báo được chia lần lượt cho 3 chương trình: Email, Học phí và Thời khóa biểu.

<div style="display: flex; gap: 12px; align-items: flex-end;">
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau2-email.png" alt="Email nhận IT101" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Email - IT101</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau2-tuition.png" alt="Học phí nhận IT102" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Học phí - IT102</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau2-timetable.png" alt="Thời khóa biểu nhận IT103" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Thời khóa biểu - IT103</em></figcaption>
  </figure>
</div>

---

### **3. Tắt Học phí, đăng ký 5 môn rồi bật lại: Học phí có nhận đủ 5 không? Nếu mất thì sửa thế nào?**

Học phí nhận đủ năm thông báo sau khi bật lại vì queue Học phí vẫn tồn tại trên RabbitMQ khi chương trình Học phí tắt; năm thông báo đăng ký được giữ trong queue để chờ xử lý.

Để không mất thông báo, cần tạo và bind sẵn queue Học phí vào exchange, đồng thời cấu hình `autoDelete = false` và `exclusive = false`để queue không bị tự xóa khi chương trình Học phí tắt. Khi bật lại, RabbitMQ giao đủ các thông báo còn tồn trong queue cho Học phí xử lý.

<div style="display: flex; gap: 12px; align-items: flex-end;">
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau3-rabbitmq.png" alt="Hàng đợi RabbitMQ" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Hàng đợi RabbitMQ</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau3-tuition.png" alt="Học phí nhận đủ 5 môn" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Học phí sau khi bật lại</em></figcaption>
  </figure>
</div>

---

### **4. Muốn thêm chương trình Thống kê sĩ số từng môn, có phải sửa chương trình Đăng ký không?**

Không cần sửa chương trình Đăng ký. Chương trình Thống kê chỉ cần tạo một queue riêng, bind vào exchange hiện có của Đăng ký và lắng nghe xử lý các thông báo nhận được để cập nhật sĩ số từng môn.

---

### **5. Một thông báo bị gửi 2 lần: học phí có bị cộng 2 lần không? Sửa thế nào?**

Học phí không bị cộng hai lần khi nhận lại cùng mã thông báo. Chương trình dùng `Set<UUID>` lưu mã thông báo đã xử lý; nếu mã đã tồn tại thì bỏ qua việc cộng tiền.

<div style="display: flex; gap: 12px; align-items: flex-end;">
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau5-resend.png" alt="Gửi lại thông báo" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Gửi lại thông báo</em></figcaption>
  </figure>
  <figure style="flex: 1; min-width: 0; margin: 0; text-align: center;">
    <img src="images/cau5-tuition.png" alt="Học phí bỏ qua thông báo trùng" width="100%" style="display: block; height: auto;">
    <figcaption style="height: 3em; margin-top: 8px; line-height: 1.5;"><em>Học phí chống trùng</em></figcaption>
  </figure>
</div>
