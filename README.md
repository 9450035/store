# فروشگاه آنلاین - Online Store Application

یک سیستم کامل فروشگاه آنلاین با Backend (Spring Boot) و Frontend (React) با پشتیبانی کامل از زبان فارسی و طراحی واکنش‌گرا برای موبایل.

## ویژگی‌ها

### ویژگی‌های ادمین:
- ورود با نام کاربری و رمز عبور
- مدیریت دسته‌بندی‌ها با تصویر و زیردسته‌ها
- مدیریت محصولات با ویژگی‌های پویا
- مدیریت کدهای تخفیف و تخفیف عمومی
- داشبورد آمار و گزارشات:
  - موجودی حساب (ماهانه، سالانه، فصلی)
  - پرفروش‌ترین محصولات
  - سودآورترین محصولات
- سیستم حسابداری خرده‌فروشی:
  - مدیریت فروش
  - مدیریت موجودی
  - مدیریت مشتریان و تامین‌کنندگان
  - ورود و خروج کالا
  - مدیریت پرداخت‌ها
  - گزارش‌های مختلف

### ویژگی‌های کاربر:
- ثبت نام و ورود (نام کاربری/رمز عبور یا OTP با شماره تلفن)
- مشاهده محصولات بر اساس دسته‌بندی
- جستجو و فیلتر محصولات
- سبد خرید
- تسویه حساب و پرداخت
- مشاهده سفارشات

## پیش‌نیازها

- Java 21
- Maven 3.6+
- PostgreSQL
- Node.js 16+ و npm

## راه‌اندازی Backend

1. ایجاد دیتابیس PostgreSQL:
```sql
CREATE DATABASE store_db;
```

2. تنظیمات دیتابیس در `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/store_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. اجرای Backend:
```bash
./mvnw spring-boot:run
```

Backend روی پورت 8080 اجرا می‌شود.

## راه‌اندازی Frontend

1. نصب وابستگی‌ها:
```bash
cd frontend
npm install
```

2. اجرای Frontend:
```bash
npm start
```

Frontend روی پورت 3000 اجرا می‌شود.

## ساختار پروژه

```
store/
├── src/main/java/com/store/store/
│   ├── controller/     # REST Controllers
│   ├── model/          # Entity Models
│   ├── repository/     # JPA Repositories
│   ├── service/        # Business Logic
│   ├── security/       # JWT Security
│   └── dto/            # Data Transfer Objects
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── admin/  # Admin Components
│   │   │   ├── user/   # User Components
│   │   │   ├── auth/   # Authentication Components
│   │   │   └── common/ # Common Components
│   │   └── services/   # API Services
│   └── public/
└── pom.xml
```

## API Endpoints

### Authentication
- `POST /api/auth/login` - ورود
- `POST /api/auth/signup` - ثبت نام
- `POST /api/auth/otp/request` - درخواست OTP
- `POST /api/auth/otp/login` - ورود با OTP

### User APIs
- `GET /api/user/products` - لیست محصولات
- `GET /api/user/products/{id}` - جزئیات محصول
- `GET /api/user/cart` - سبد خرید
- `POST /api/user/cart/items` - افزودن به سبد
- `POST /api/user/checkout` - تسویه حساب

### Admin APIs
- `GET /api/admin/categories` - مدیریت دسته‌بندی‌ها
- `GET /api/admin/products` - مدیریت محصولات
- `GET /api/admin/statistics/*` - آمار و گزارشات
- `GET /api/admin/accounting/*` - حسابداری

## نکات مهم

1. فونت فارسی: از فونت Vazirmatn استفاده شده است که از Google Fonts لود می‌شود.
2. RTL Support: تمام صفحات با پشتیبانی RTL طراحی شده‌اند.
3. Responsive Design: طراحی واکنش‌گرا برای موبایل و تبلت.
4. JWT Authentication: استفاده از JWT برای احراز هویت.
5. File Upload: آپلود تصاویر برای دسته‌بندی‌ها و محصولات.

## ایجاد ادمین اولیه

برای ایجاد ادمین اولیه، می‌توانید از طریق دیتابیس یا یک اسکریپت اولیه استفاده کنید:

```sql
INSERT INTO admins (username, password, enabled, created_at)
VALUES ('admin', '$2a$10$...', true, NOW());
```

(رمز عبور باید با BCrypt هش شده باشد)

## مجوز

این پروژه برای استفاده آموزشی و تجاری آزاد است.





