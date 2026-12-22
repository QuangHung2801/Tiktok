# TikTask Assistant (Android 12+)

Ứng dụng Android mẫu quản lý tối đa 50 hồ sơ tài khoản TikTok theo cách thủ công.

## Chức năng
- Tạo sẵn 50 hồ sơ gợi nhớ (TikTok 01–50).
- Chọn hồ sơ đang làm việc, sửa tên và ghi chú.
- Mở ứng dụng TikTok đã cài trên máy.
- Checklist thủ công cho hai mục: xem quảng cáo và tìm kiếm.
- Lưu trạng thái cục bộ bằng SharedPreferences.

## Giới hạn và an toàn
- Không lưu tên đăng nhập/mật khẩu, cookie hoặc mã OTP.
- Không tự động đăng nhập/chuyển tài khoản.
- Không tự xem quảng cáo, tạo lượt xem, tìm kiếm hoặc nhận thưởng.
- Người dùng tự thao tác trong TikTok và chỉ đánh dấu sau khi tự kiểm tra.
- Dữ liệu lưu trên thiết bị; gỡ ứng dụng có thể làm mất dữ liệu nếu chưa sao lưu.

## Build APK
1. Mở thư mục này bằng Android Studio (Giraffe trở lên).
2. Chờ Gradle Sync hoàn tất (cần internet lần đầu để tải Android Gradle Plugin).
3. Chọn Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

## Thông số
- Kotlin
- Android Gradle Plugin 8.7.3
- Kotlin Gradle Plugin 2.0.21
- compileSdk 35, targetSdk 32, minSdk 23
- Thiết kế giao diện bằng Android Views, không cần thư viện UI ngoài.
