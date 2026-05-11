# ⚙️ AutoPartsMS — Automobile Spare Parts Management System

Built with **Java 17 + JDBC + MySQL + Swing**

---

## 🚀 Setup & Run

### Step 1 — Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Step 2 — Create the MySQL database

```bash
mysql -u root -p < setup_mysql.sql
```

Or manually in MySQL:
```sql
CREATE DATABASE autoparts_db CHARACTER SET utf8mb4;
```

### Step 3 — Configure credentials

Open `src/main/java/com/autoparts/db/DatabaseConnection.java` and edit:

```java
private static final String HOST     = "localhost";
private static final String PORT     = "3306";
private static final String DATABASE = "autoparts_db";
private static final String USER     = "root";
private static final String PASSWORD = "your_password";  // ← set your MySQL password
```

### Step 4 — Build & Run

```bash
mvn clean package -q
java -jar target/AutoPartsMS.jar
```

Tables and seed data are created **automatically** on first run.

---

## 🔑 Default Login Credentials

| Role     | Email                    | Password  |
|----------|--------------------------|-----------|
| Admin    | admin@autoparts.com      | admin123  |
| Customer | john@example.com         | john123   |

---

## 📁 Project Structure

```
AutoPartsMS/
├── pom.xml                          ← Maven (mysql-connector-j 8.3.0)
├── setup_mysql.sql                  ← Run once to create DB
├── README.md
└── src/main/java/com/autoparts/
    ├── Main.java
    ├── db/
    │   └── DatabaseConnection.java  ← MySQL config & schema init
    ├── model/
    │   ├── User.java
    │   ├── Product.java
    │   ├── Order.java
    │   ├── OrderItem.java
    │   └── Notification.java
    ├── dao/
    │   ├── UserDAO.java
    │   ├── ProductDAO.java          ← Auto triggers low-stock alerts
    │   ├── OrderDAO.java            ← Auto triggers order notifications
    │   └── NotificationDAO.java
    ├── util/
    │   ├── UITheme.java             ← Dark theme, custom widgets
    │   └── SessionManager.java      ← Auth state + cart
    └── ui/
        ├── auth/LoginDialog.java
        ├── landing/LandingPage.java
        ├── customer/
        │   ├── CustomerDashboard.java
        │   ├── ShopPanel.java
        │   ├── CartPanel.java
        │   └── CustomerOrdersPanel.java
        └── admin/
            ├── AdminDashboard.java
            ├── AdminOverviewPanel.java
            ├── AdminProductsPanel.java
            ├── AdminOrdersPanel.java
            ├── AdminNotificationsPanel.java
            └── AdminCustomersPanel.java
```

---

## 🛠️ Troubleshooting

| Error | Fix |
|-------|-----|
| `Access denied for user` | Wrong MySQL password in `DatabaseConnection.java` |
| `Unknown database autoparts_db` | Run `setup_mysql.sql` first |
| `Communications link failure` | MySQL not running — start it with `sudo systemctl start mysql` |
| `Public Key Retrieval is not allowed` | Already handled — `allowPublicKeyRetrieval=true` is in the URL |