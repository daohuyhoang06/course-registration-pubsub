# Bài tập: thông báo đăng ký môn

### **1. Đăng ký 1 môn: Email, Học phí, Thời khóa biểu có đều nhận được thông báo không?**

Cả ba chương trình (Email, Học phí, Thời khóa biểu) đều nhận được thông báo đăng ký cho cùng một môn .

![Đăng ký môn, Email, Học phí và Thời khóa biểu](images/cau1-gallery.svg)

---

### **2. Nếu cả 3 chương trình cùng đọc một hàng đợi thì chuyện gì xảy ra? Vì sao?**

Khi ba chương trình cùng đọc một queue, RabbitMQ phân phối các thông báo giữa những consumer đang sẵn sàng theo cơ chế Competing Consumers. Trong điều kiện xử lý bình thường, mỗi thông báo chỉ được một consumer nhận và xử lý. Ví dụ, khi đăng ký ba môn khác nhau (`IT101`, `IT102`, `IT103`), ba thông báo được chia lần lượt cho 3 chương trình: Email, Học phí và Thời khóa biểu.

![Email, Học phí và Thời khóa biểu đọc chung hàng đợi](images/cau2-gallery.svg)

---

### **3. Tắt Học phí, đăng ký 5 môn rồi bật lại: Học phí có nhận đủ 5 không? Nếu mất thì sửa thế nào?**

Học phí nhận đủ năm thông báo sau khi bật lại vì queue Học phí vẫn tồn tại trên RabbitMQ khi chương trình Học phí tắt; năm thông báo đăng ký được giữ trong queue để chờ xử lý.

Để không mất thông báo, cần tạo và bind sẵn queue Học phí vào exchange, đồng thời cấu hình `autoDelete = false` và `exclusive = false`để queue không bị tự xóa khi chương trình Học phí tắt. Khi bật lại, RabbitMQ giao đủ các thông báo còn tồn trong queue cho Học phí xử lý.

![Thông báo chờ và Học phí nhận lại sau khi bật](images/cau3-gallery.svg)

---

### **4. Muốn thêm chương trình Thống kê sĩ số từng môn, có phải sửa chương trình Đăng ký không?**

Không cần sửa chương trình Đăng ký. Chương trình Thống kê chỉ cần tạo một queue riêng, bind vào exchange hiện có của Đăng ký và lắng nghe xử lý các thông báo nhận được để cập nhật sĩ số từng môn.

---

### **5. Một thông báo bị gửi 2 lần: học phí có bị cộng 2 lần không? Sửa thế nào?**

Học phí không bị cộng hai lần khi nhận lại cùng mã thông báo. Chương trình dùng `Set<UUID>` lưu mã thông báo đã xử lý; nếu mã đã tồn tại thì bỏ qua việc cộng tiền.

![Gửi lại thông báo và Học phí bỏ qua thông báo trùng](images/cau5-gallery.svg)
