# راهنمای ساده بک‌اند درمارین

این برنامه API سایت و پنل کلینیک است. فناوری‌ها: Java 21، Spring Boot 4.2، Maven 3، PostgreSQL و Flyway. قیمت‌های واقعی، مشخصات کلینیک، ساعت کاری و اطلاعات متخصصان ساختگی وارد نشده‌اند.

## اجرای محلی

1. Java 21 و Maven 3 را نصب کنید.
2. `.env.example` را به `.env` کپی کنید و رمز دیتابیس را عوض کنید. برای ساخت ادمین، مقدار `ADMIN_BOOTSTRAP_USERNAME` و `ADMIN_BOOTSTRAP_PASSWORD` را در محیط سیستم تنظیم کنید. برنامه رمز را با BCrypt هش می‌کند؛ رمز پیش‌فرضی در کد نیست.
3. PostgreSQL را با `docker compose up -d` اجرا کنید.
4. برنامه را با `mvn spring-boot:run` اجرا کنید. Flyway جدول‌ها را می‌سازد.
5. Swagger UI: `http://localhost:8080/swagger-ui.html`؛ سلامت سرویس: `/actuator/health`.

برای ورود مدیریتی ابتدا `GET /api/v1/admin/auth/csrf` را بزنید و کوکی CSRF را نگه دارید، سپس `POST /api/v1/admin/auth/login` را با نام کاربری و گذرواژه ارسال کنید. نشست در کوکی HttpOnly نگه داشته می‌شود. برای درخواست‌های تغییردهنده، مقدار کوکی CSRF را در `X-XSRF-TOKEN` بفرستید. در محیط واقعی HTTPS و `CORS_ALLOWED_ORIGINS` محدود لازم است.

## لایه‌ها و فایل‌ها

- `pom.xml`: وابستگی‌ها؛ web، JPA، Security، اعتبارسنجی، Flyway، PostgreSQL و Swagger.
- `compose.yaml`: دیتابیس محلی PostgreSQL همراه volume و healthcheck.
- `.env.example`: نمونه نام تنظیمات؛ رمز خالی نمونه را برای محیط واقعی تنظیم کنید.
- `src/main/resources/application.yml`: نشانی دیتابیس، منطقه زمانی، CORS و ادمین اولیه از environment.
- `src/main/resources/db/migration/V1__schema.sql`: جدول‌های پایه و قید PostgreSQL برای جلوگیری از نوبت هم‌پوشان.
- `V2__booking_and_clinic_tables.sql`: ساعات کار، استثناهای تقویم، تاریخچه، پرداخت و اعلان.
- `V3__audit_events.sql`: رخدادهای مدیریتی.
- `V4__specialist_photo_and_customer_archive.sql`: تصویر متخصص و بایگانی مشتری.
- `DermarinApplication.java`: شروع Spring و زمان‌بندی انقضای hold.
- `api/ApiDtos.java`: قراردادهای JSON و اعتبارسنجی ورودی.
- `api/PublicController.java`: سرویس‌ها، متخصصان، availability، رزرو، پیگیری و پیام تماس عمومی.
- `api/AdminController.java`: ورود کاربر فعلی، خدمات، متخصصان، نوبت‌ها، پرداخت، تنظیمات و اعلان‌ها.
- `api/AdminOperationsController.java`: داشبورد، مشتریان، تقویم، گزارش و رخدادهای audit.
- `api/AuthController.java` و `CsrfController.java`: ورود/خروج نشست و دریافت CSRF.
- `api/ApiExceptionHandler.java`: تبدیل خطاها به Problem Details با پیام فارسی.
- `config/SecurityConfig.java`: BCrypt، نقش‌ها، حفاظت مسیرهای ادمین و ساخت ادمین اختیاری از متغیر محیطی.
- `config/CorsConfig.java`: محدود کردن originهای مجاز.
- `config/OpenApiConfig.java`: نام و توضیح Swagger.
- `repository/ClinicRepository.java`: پرس‌وجوی کاتالوگ از PostgreSQL.
- `service/AvailabilityService.java`: slotها را از ساعات کلینیک، برنامه متخصص و تداخل نوبت حساب می‌کند.
- `service/BookingService.java`: ثبت تراکنشی رزرو، تطبیق موبایل، snapshot خدمت، کد پیگیری و پیام تماس.
- `service/HoldExpirationService.java`: منقضی کردن درخواست‌های pending و ثبت تاریخچه.
- `service/PhoneNumbers.java`: تبدیل ارقام فارسی/عربی و canonical کردن موبایل.

## مسیرهای مهم

APIها با `/api/v1` شروع می‌شوند. عمومی: `/public/clinic`, `/public/services`, `/public/specialists`, `/public/availability`, `/public/bookings`, `/public/contact-messages`. پنل: `/admin/auth/*`, `/admin/services`, `/admin/specialists`, `/admin/appointments`, `/admin/customers`, `/admin/calendar`, `/admin/dashboard`, `/admin/reports/services`, `/admin/payments`, `/admin/notifications`, `/admin/settings`, `/admin/audit-events`.

رزرو باید تا وقتی مدیر تنظیمات و ساعات کار را وارد نکرده غیرفعال بماند. درآمد فقط از پرداخت‌های ثبت‌شده دستی جمع می‌شود. درگاه، پیامک و ایمیل متصل نیستند. داده‌های PII را در log قرار ندهید.

