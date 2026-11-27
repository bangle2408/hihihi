# Meo bính phê siếu

Hiện tại trong `tmp/` đang chứa code hoàn chỉnh của toàn bộ repo, bao gồm cả Animation lẫn Graphics để làm cho tất cả mọi thứ đẹp lên

Còn trong `tmp2/` là chứa code đủ để hoàn thiện toàn bộ repo, không có Animation và Graphics, bấm lượt nào là chạy 1 phát hết luôn lượt đấy

Detailed Class sẽ được vẽ trước theo folder `tmp2/`

# Hướng dẫn cách cài

1. Cài **Git**, **JDK 21** và **VS Code**. Trong VS Code, mở **Extensions** (`Ctrl+Shift+X`) và cài **Extension Pack for Java**. [Hướng dẫn Java cho VS Code](https://code.visualstudio.com/docs/java/java-tutorial)
2. Chạy `git clone <URL-repo>` rồi dùng **File → Open Folder** trong VS Code để mở thư mục vừa clone.
3. Trong thư mục gốc của repo, tạo tệp `.vscode/settings.json` với nội dung sau. Nếu tệp đã có, thêm hoặc cập nhật riêng mục `java.project.sourcePaths`.

   ```json
   {
     "java.project.sourcePaths": ["tmp2"]
   }
   ```

4. Chờ VS Code tải xong dự án Java. Trong **Explorer**, nhấp chuột phải vào `tmp2/app/OAnQuanApp.java` rồi chọn **Run Java**. Cửa sổ trò chơi sẽ mở.

Để chạy bản có hoạt ảnh, đổi `["tmp2"]` thành `["tmp"]` ở bước 3 rồi nhấp chuột phải vào `tmp/app/OAnQuanApp.java` → **Run Java**.
