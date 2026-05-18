# Personal Finance Tracker Backend

A complete, secure, and production-ready REST API for the Personal Finance Tracker Android app.

## Technologies
- **PHP 7.4+**
- **MySQL / MariaDB**
- **PDO** (Prepared Statements)
- **BCRYPT** (Password Hashing)

---

## Setup Instructions (XAMPP)

1. **Move Folder**: Copy the `backend` folder to your XAMPP `htdocs` directory (e.g., `C:\xampp\htdocs\finance_tracker_api`).
2. **Start XAMPP**: Open XAMPP Control Panel and start **Apache** and **MySQL**.
3. **Configure Database**:
   - Open `config/database.php` and update `DB_HOST`, `DB_USER`, `DB_PASS` if necessary.
   - Run the automatic setup by visiting `http://localhost/finance_tracker_api/database/setup.php` in your browser.
   - Alternatively, import `sql/schema.sql` into phpMyAdmin.

---

## API Documentation

### 1. Authentication

#### Register
- **URL**: `POST /api/auth/register.php`
- **Body**:
  ```json
  {
    "username": "hammad",
    "email": "hammad@example.com",
    "password": "securepassword123"
  }
  ```
- **Response**: `201 Created`

#### Login
- **URL**: `POST /api/auth/login.php`
- **Body**:
  ```json
  {
    "email": "hammad@example.com",
    "password": "securepassword123"
  }
  ```
- **Response**: `200 OK` (returns `token`)

---

### 2. Transactions (Requires Authorization Header)
*All subsequent requests require `Authorization: Bearer <token>`*

#### Get All Transactions
- **URL**: `GET /api/transactions/list.php`
- **Filters**: `?type=expense&start_date=2023-01-01&end_date=2023-12-31`

#### Add Transaction
- **URL**: `POST /api/transactions/add.php`
- **Body**:
  ```json
  {
    "category_id": 1,
    "amount": 500.00,
    "type": "expense",
    "note": "Dinner at restaurant",
    "date": "2023-10-27"
  }
  ```

---

### 3. Dashboard
- **URL**: `GET /api/dashboard/summary.php`
- **Response**: Returns total income, expense, balance, and last 6 months' history.

---

## Android Integration (Java - Retrofit)

### 1. Add Dependencies (`build.gradle`)
```gradle
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
```

### 2. Define API Interface
```java
public interface ApiService {
    @POST("api/auth/login.php")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("api/transactions/list.php")
    Call<List<Transaction>> getTransactions(@Header("Authorization") String token);
}
```

### 3. Initialization
```java
Retrofit retrofit = new Retrofit.Builder()
    .baseUrl("http://10.0.2.2/finance_tracker_api/") // 10.0.2.2 is localhost for Android Emulator
    .addConverterFactory(GsonConverterFactory.create())
    .build();

ApiService apiService = retrofit.create(ApiService.class);
```
