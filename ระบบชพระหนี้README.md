# Pay Debt (ระบบรับชำระหนี้โครงการส่งเสริมอาชีพ)
### สหกรณ์การเกษตรศุภนิมิตมหาสารคาม จำกัด

ระบบบริหารจัดการรายได้และรับชำระหนี้เกษตรกรสมาชิกแบบอัตโนมัติ (Automated Revenue & Debt Repayment System)

---

## 🌟 ฟังก์ชันหลักของระบบ (Core Features)

1. **Pay Debt (รับชำระหนี้ & หักหนี้อัตโนมัติ)**
   - ระบบคำนวณหักรายได้ตามขั้นบันไดไร้รอยต่อ (Gap-free Tiered Deductions: 10%, 15%, 20%, 30%)
   - ระบบการันตีรายได้ขั้นต่ำคุ้มครองเกษตรกร (Floor Guarantee Protection 543 บาท)
   - ป้องกันการหักเงินซ้ำซ้อนด้วย Idempotency Guard
   - ตัดชำระหนี้แบบ FIFO Cascade ตามลำดับสัญญา (ดอกเบี้ยค้าง -> ค่าปรับ -> ดอกเบี้ยงวด -> เงินต้น)
   - บันทึกส่วนเกินเข้ากองทุนเงินสัจจะสะสม (Excess Savings)
   - ระบบความปลอดภัยด้วย PIN Code 4 หลัก พร้อมระบบระงับเมื่อใส่ผิดเกินกำหนด

2. **สมาชิก & แดชบอร์ด (Member Auth & Debt Dashboard)**
   - รองรับ Firebase Authentication (Email/Password & Google Sign-In)
   - ผูกโปรไฟล์บัญชีสมาชิกระดับบุคคล (MB-001, MB-002, MB-003)
   - แดชบอร์ดตรวจสอบสถานะหนี้คงค้าง, เงินต้น, ดอกเบี้ย, และยอดเงินสัจจะสะสม
   - ฟังก์ชันลงชื่อออกจากระบบ `onSignOut = { viewModel.toggleGoogleSignIn(false) }` พร้อมเคลียร์ Firebase Auth session อย่างปลอดภัย

3. **สรุปสัญญาหนี้ (Member Loans Summary)**
   - แสดงรายการสัญญาทั้งหมดและลำดับคิว FIFO
   - สรุปยอดหนี้รายบุคคลแบบเรียลไทม์

4. **ประวัติและรายงาน (Audit Log & CSV Export)**
   - บันทึก JSON Payload และ Log รายการแบบไม่สูญหาย (Append-Only Audit Trail)
   - ส่งออกรายงานการชำระหนี้เป็นไฟล์ CSV (UTF-8 with BOM) สำหรับเปิดใน Microsoft Excel และ Google Sheets
   - ระบบจำลองเชื่อมต่อและซิงค์ข้อมูล Google Sheets

---

## 🔐 สถาปัตยกรรมการลงชื่อออก (Sign-Out Architecture)

```kotlin
// ใน MainActivity.kt และ AuthScreen.kt
onSignOut = { viewModel.toggleGoogleSignIn(false) }

// การทำงานภายใน ViewModel
fun toggleGoogleSignIn(isSignedIn: Boolean) {
    if (!isSignedIn) {
        try {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
        } catch (_: Exception) {}
    }
    repository.toggleGoogleSignIn(isSignedIn)
    _uiEventMessage.value = if (isSignedIn) "ลงชื่อเข้าใช้ด้วย Google Account แล้ว" else "ลงชื่อออกจากระบบแล้ว"
}
```
