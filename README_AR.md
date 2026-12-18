# نظام المفقودات والمعثورات — Lost & Found System

مشروع Full Stack جامعي باستخدام Java 17 وSpring Boot 3 وAngular 14 وMySQL وJWT.

## محتويات المشروع
- `backend/`: REST API، قاعدة البيانات، JWT، إدارة المستخدمين والإعلانات وطلبات الاستلام.
- `frontend/`: واجهة Angular 14 للتسجيل والدخول وعرض الإعلانات والبحث ونشر إعلان وتقديم Claim.
- `POC.pdf`: ملخص فكرة المشروع وإثبات المفهوم وخطة الاختبار.

## متطلبات التشغيل
- JDK 17
- MySQL 8 أو متوافق
- Node.js 16 أو 18 وnpm
- IntelliJ IDEA (للـ backend) وVS Code أو IntelliJ (للـ frontend)

## تشغيل قاعدة البيانات
أنشئ قاعدة البيانات:
```sql
CREATE DATABASE lost_found_db;
```
عدّل `backend/src/main/resources/application.properties` أو عرّف المتغيرات:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` (مفتاح سري قوي لا يقل عن 32 بايت)

## تشغيل Backend
من مجلد `backend`:
```powershell
.\mvnw.cmd spring-boot:run
```
أو إذا Maven مثبت:
```bash
mvn spring-boot:run
```
إذا لم يكن `mvnw.cmd` موجودًا استخدم Maven من IntelliJ أو ثبّت Maven. عنوان API:
`http://localhost:8080`

## تشغيل Frontend
من مجلد `frontend`:
```bash
npm install
npm start
```
افتح `http://localhost:4200`.

## اختبار Postman
1. `POST /api/auth/register`
```json
{"fullName":"Owner User","email":"owner@example.com","password":"Test123456"}
```
2. `POST /api/auth/login` بنفس بيانات المستخدم. انسخ `token` من الاستجابة.
3. أرسل طلب `POST /api/items` مع Bearer Token وBody:
```json
{"title":"Black Wallet","description":"Black leather wallet found near university","category":"Personal Items","location":"University","imageUrl":"","eventDate":"2026-12-17","type":"FOUND"}
```
4. خذ `id` من Response. هذا هو رقم الإعلان الذي يستخدم في رابط Claim.
5. سجّل مستخدمًا ثانيًا وسجّل دخوله، ثم:
`POST /api/claims/items/{id}`
```json
{"message":"I can identify the wallet and its contents."}
```
6. صاحب الإعلان يعرض الطلبات:
`GET /api/claims/received`
7. صاحب الإعلان يوافق:
`PUT /api/claims/{claimId}/approve`
أو يرفض:
`PUT /api/claims/{claimId}/reject`

## أهم Endpoints
| Method | Endpoint | الوظيفة |
|---|---|---|
| POST | `/api/auth/register` | إنشاء حساب |
| POST | `/api/auth/login` | تسجيل الدخول وإصدار JWT |
| GET | `/api/items` | عرض الإعلانات النشطة |
| GET | `/api/items/{id}` | تفاصيل إعلان |
| GET | `/api/items/search?keyword=...` | البحث |
| GET | `/api/items/my-items` | إعلانات المستخدم |
| POST | `/api/items` | إنشاء إعلان |
| PUT | `/api/items/{id}` | تعديل إعلان المالك |
| DELETE | `/api/items/{id}` | حذف إعلان المالك |
| POST | `/api/claims/items/{itemId}` | تقديم طلب استلام |
| GET | `/api/claims/my-claims` | طلباتي |
| GET | `/api/claims/received` | الطلبات على إعلاناتي |
| PUT | `/api/claims/{id}/approve` | قبول طلب |
| PUT | `/api/claims/{id}/reject` | رفض طلب |

## ملاحظات
- كل المسارات تتطلب JWT ما عدا `/api/auth/**`.
- لا يمكن للمستخدم تقديم Claim على إعلانه.
- لا يمكن تقديم Claim إلا على إعلان FOUND حالته ACTIVE.
- عند الموافقة تتحول حالة الإعلان إلى RETURNED ويتم رفض الطلبات المعلقة الأخرى.
- التسجيل العام ينشئ USER فقط. ترقية Admin تتم يدويًا من قاعدة البيانات بواسطة مسؤول النظام.
- `ddl-auto=update` مناسب للتطوير الجامعي فقط، وليس لإدارة schema في الإنتاج.
- غيّر JWT secret وكلمة مرور قاعدة البيانات قبل أي نشر حقيقي.
