# Animation Control – Android

แอป Android สำหรับอ่านและปรับ Animation Scale 3 ค่า:
- `window_animation_scale`
- `transition_animation_scale`
- `animator_duration_scale`

พัฒนาโดย Kotlin + Jetpack Compose สำหรับติดตั้งใช้งานเองบน iQOO 13 / Android

## สิทธิ์ที่ต้องใช้

แอปไม่ต้อง Root แต่ต้องให้สิทธิ์ `WRITE_SECURE_SETTINGS` ผ่าน ADB หนึ่งครั้ง

```bash
adb shell pm grant com.patipan.animationcontrol android.permission.WRITE_SECURE_SETTINGS
```

หลังให้สิทธิ์แล้ว เปิดแอปและกด “ตรวจสอบสิทธิ์และอ่านค่าใหม่”

## สร้าง APK ผ่าน GitHub Actions

1. สร้าง GitHub repository ใหม่
2. แตก ZIP นี้ แล้วอัปโหลดเนื้อหาทั้งหมดเข้า repository (ให้ `app/`, `build.gradle.kts` และ `.github/` อยู่ที่ root)
3. เปิดแท็บ Actions
4. รอ workflow `Build Animation Control APK` ทำงานเสร็จ
5. ดาวน์โหลด Artifact ชื่อ `AnimationControl-debug-apk`
6. แตกไฟล์ แล้วติดตั้ง `app-debug.apk`

Workflow ใช้ Java 17, Gradle 8.9 และ Android SDK 35

## ให้อัปเดตแอปทับได้ (ทำครั้งเดียว)

```bash
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug"
base64 -w0 debug.keystore   # macOS: base64 -i debug.keystore
```

นำผลลัพธ์ไปใส่ที่ GitHub > Settings > Secrets and variables > Actions ชื่อ `DEBUG_KEYSTORE_BASE64` เก็บไฟล์ไว้ และอย่าอัปโหลดเข้า repository

ถ้าติดตั้งเวอร์ชันเก่าไว้แล้ว ต้องถอนก่อนหนึ่งครั้ง แล้วให้สิทธิ์ ADB ใหม่

## ข้อจำกัด

- การควบคุมใช้ Android Global Settings API
- อุปกรณ์หรือ ROM อาจจำกัดการเปลี่ยนค่าบางรายการ
- แอปบางตัวอาจไม่สนใจ Animation Scale ของระบบ
- ค่า 1.0x เป็นค่าเริ่มต้นทั่วไป ไม่ได้รับประกันว่าเป็นค่าจากโรงงานของทุก ROM
- ควรทดสอบทีละค่า และคืนค่า 1.0x หากพบพฤติกรรมผิดปกติ

## Package

`com.patipan.animationcontrol`
