# منصة إنقاذ وتوزيع الفائض الغذائي المحلي
**Hyper-Local Food Rescue & Redistribution Platform (CS3809)**

## المعمارية وأنماط التصميم (Architecture & Design Patterns)
- **Modular Monolith + Event-Driven Architecture (EDA)**: فصل واضح للوحدات (`auth`, `donors`, `meals`, `orders`, `events`, `routing`, `notifications`, `admin`).
- **Observer Pattern**: عبر `MealCreatedEvent` و `OrderStateChangedEvent` و `MealNotificationObserver` لإشعار المتطوعين وبث التحديثات الحية عبر Server-Sent Events (SSE).
- **Strategy Pattern**: واجهة `VolunteerMatchingStrategy` مع ثلاث استراتيجيات (`NearestDistanceStrategy`, `HighestRatingStrategy`, `LeastOrdersTodayStrategy`) تُدار عبر `VolunteerMatchingContext`.
- **State Pattern & State Machine**: واجهة `OrderState` مع الحالات الصارمة (`AVAILABLE` -> `RESERVED` -> `IN_DELIVERY` -> `DELIVERED` / `CANCELLED`) مدعومة بقفل التفاؤل `@Version` لمنع تضارب الحجز.

## متطلبات التشغيل
- Java 17+
- Maven 3.9+ أو المشغّل المرفق
- PostgreSQL 15+ (أو Docker Compose)
- Node.js 20+

## تشغيل نسخة الاختبار

استخدم قاعدة جديدة منفصلة. يتحقق التطبيق من المخطط عند الإقلاع. لا تطبق هذه الملفات على قاعدة قديمة تحوي بيانات حقيقية. اترك منفذ 5432 متاحا أو حدد `DB_PORT` للخلفية والحاوية معا.

افتح PowerShell في المجلد الذي يحتوي على `docker-compose.yml`. اختر طريقة واحدة لتشغيل قاعدة البيانات.

### قاعدة جديدة باستخدام Docker

استخدم هذه الأوامر عند إنشاء قاعدة محلية جديدة. احتفظ بقيمة `DB_PASS` في مدير كلمات المرور إذا احتجت إلى إعادة الاتصال لاحقًا. يقرأ التطبيق وDocker القيمة من نافذة PowerShell نفسها.

```powershell
$env:DB_PASS = [Guid]::NewGuid().ToString("N")
docker compose up -d --wait
docker compose exec postgres pg_isready -U postgres -d food_rescue_db
```

تنفّذ الحاوية `database/schema.sql` و`database/seed.sql` عند إنشاء قاعدة فارغة. إذا كانت القاعدة موجودة، استخدم كلمة مرورها الحالية. تغيير المتغير وحده لا يغيّر كلمة مرور قاعدة موجودة.

### قاعدة PostgreSQL مثبتة على الجهاز

أنشئ قاعدة بيانات تجريبية فارغة باسم `food_rescue_db`، ثم شغّل `database/schema.sql` مرة واحدة عبر pgAdmin. ملف `database/seed.sql` اختياري. الحسابات النموذجية معطلة، لذا سجّل حسابات جديدة. اضبط كلمة مرور حساب PostgreSQL في النافذة التي ستشغّل منها الخلفية.

```powershell
$env:DB_PASS = [System.Net.NetworkCredential]::new("", (Read-Host "PostgreSQL password" -AsSecureString)).Password
```

القيم الافتراضية للاتصال هي `localhost` والمنفذ `5432` والمستخدم `postgres`. غيّر `DB_HOST` و`DB_PORT` و`DB_USER` و`DB_NAME` عند اختلاف إعداداتك.

### الخلفية

من مجلد `pom.xml` بعد تجهيز القاعدة. بديل المشغل هو `mvn test` ثم `mvn spring-boot:run`. يحتاج أول تشغيل إلى اتصال لتنزيل المكتبات.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

تستخدم الاختبارات قاعدة H2 في الذاكرة. تستخدم المنصة عند التشغيل PostgreSQL. ينشئ التطبيق مفتاح جلسات مؤقتًا عند التشغيل. لتبقى الجلسات صالحة بين مرات التشغيل، اضبط `JWT_SECRET` بقيمة عشوائية خاصة من 32 بايت على الأقل في بيئة الخادم.

### الواجهة

افتح نافذة أخرى في مجلد المشروع.

```powershell
cd frontend
npm ci
npm run dev
```

افتح [المنصة المحلية](http://localhost:5173). يوجّه Vite مسارات `/api` إلى المنفذ `8080`.

### تجربة الطلب

1. أنشئ حساب مستفيد. يظهر رقم المستفيد بجانب عنوان متابعة الطلبات.
2. أنشئ حساب متطوع قبل نشر الوجبة لتجربة التنبيهات. استخدم متصفحات أو ملفات تعريف مختلفة إذا أردت عرض أكثر من حساب في الوقت نفسه.
3. من حساب المطعم، انشر 15 وجبة بوقت انتهاء لاحق. جرّب أيضًا كمية صفر لإظهار حالة رفض الإدخال.
4. من حساب المتطوع، أدخل الرقم الذي شاركه المستفيد ثم اقبل الطلب. اختر بدء التوصيل ثم تأكيد التسليم.
5. تحقق من تحديث الحالة في حساب المستفيد ومن بقاء قائمة مستفيد آخر فارغة. الطلبات القديمة التي تفتقد رقم مستفيد تظل متاحة للمتطوع المكلّف والإدارة، وتحتاج تحديد المستفيد الفعلي قبل ربطها بأي حساب.

### حساب المدير

يدخل المدير الحالي من صفحة الدخول. لتجهيز مدير لقاعدة تجريبية جديدة، ينشئ المسؤول حساب مستفيد مخصصًا للإدارة ويفحص هويته ورقمه وبريده في قاعدة البيانات قبل ترقيته. ينفّذ مالك القاعدة الأمر التالي بعد استبدال القيمتين بقيم الحساب الذي تحقّق منه، ثم يدخل المدير مجددًا. يجب أن تعيد العملية صفًا واحدًا.

```sql
UPDATE users
SET role = 'ADMIN'
WHERE id = 0 AND email = 'replace@example.invalid'
  AND role = 'BENEFICIARY' AND active = TRUE
RETURNING id, role;
```

راجع حسابات الإدارة الموجودة في أي قاعدة قديمة قبل العرض، خصوصًا الحساب التجريبي السابق. التحديث يقيّد التسجيل الجديد ويحتفظ بأدوار الحسابات الموجودة.

### تجهيز نسخة النشر

استخدم `mvn clean package` من جذر المستودع لتوليد ملف التطبيق، ثم شغّله باستخدام `java -jar target/food-rescue-platform-1.0.0.jar` بعد ضبط متغيرات الاتصال. استخدم `npm run build` داخل الواجهة وانشر محتويات `dist` على خادم يمرّر `/api` إلى Spring Boot ويتيح بث `/api/stream/events` دون تخزين مؤقت. استخدم بيانات قاعدة مستقلة عن بيانات العرض.

[التقرير الفني ونتائج الاختبارات ومساهمات الفريق](docs/CS3809_Project_Documentation.md)


## الاختبار الوظيفي الآلي

افتح نافذة ثالثة في جذر المشروع بعد تشغيل الخلفية على قاعدة اختبار جديدة. شغّل الأمر مرة لكل قاعدة اختبار جديدة. ينشئ حسابات وطلبات وصورة تجريبية. لا تستخدم قاعدة مشتركة مع الفريق.

```powershell
node tests/workflow.mjs 8080
```

لا يهم ترتيب ردي الحجز المتزامن، المهم أن ينجح أحدهما فقط. للتحقق من السجل في PostgreSQL نفذ استعلام القراءة التالي.

```sql
SELECT id, status, beneficiary_id IS NOT NULL AS linked, version
FROM rescue_orders ORDER BY id DESC LIMIT 1;
```

## ملفات العرض والتوثيق

- [المقترح والخطة](docs/PROPOSAL.md)
- [الفحوص](docs/test-results.txt)
- [المراجعات](docs/REVIEW.md)
- [تقسيم عرض الخمس دقائق](docs/DEMO.md)
- [التقرير](docs/Technical-Report.pdf)
- [الشرائح](docs/Presentation.pdf)

قبل النشر اضبط `DB_PASS` و`JWT_SECRET` في بيئة الخادم، واستخدم HTTPS ومجلدًا دائمًا لصور `uploads/meals`.
