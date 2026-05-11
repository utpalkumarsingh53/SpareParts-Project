package com.autoparts.db;

import java.sql.*;

public class DatabaseConnection {

    // ─── Configure your MySQL credentials here ───────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "autoparts_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "Root@1234";   // ← change this
    // ─────────────────────────────────────────────────────────────────────────

    private static final String DB_URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&autoReconnect=true";

    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Add mysql-connector-j to classpath.", e);
        }
        return connection;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id       INT AUTO_INCREMENT PRIMARY KEY,
                    name     VARCHAR(100) NOT NULL,
                    email    VARCHAR(150) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    phone    VARCHAR(20),
                    address  TEXT,
                    role     VARCHAR(20) DEFAULT 'customer',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS categories (
                    id          INT AUTO_INCREMENT PRIMARY KEY,
                    name        VARCHAR(100) NOT NULL,
                    description TEXT,
                    icon        VARCHAR(10)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id                  INT AUTO_INCREMENT PRIMARY KEY,
                    name                VARCHAR(200) NOT NULL,
                    description         TEXT,
                    category_id         INT,
                    price               DECIMAL(10,2) NOT NULL,
                    stock               INT DEFAULT 0,
                    low_stock_threshold INT DEFAULT 10,
                    sku                 VARCHAR(100) UNIQUE,
                    brand               VARCHAR(100),
                    compatibility       VARCHAR(255),
                    image_path          VARCHAR(255),
                    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (category_id) REFERENCES categories(id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orders (
                    id               INT AUTO_INCREMENT PRIMARY KEY,
                    user_id          INT NOT NULL,
                    total_amount     DECIMAL(10,2) NOT NULL,
                    status           VARCHAR(30) DEFAULT 'PENDING',
                    shipping_address TEXT,
                    notes            TEXT,
                    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS order_items (
                    id         INT AUTO_INCREMENT PRIMARY KEY,
                    order_id   INT NOT NULL,
                    product_id INT NOT NULL,
                    quantity   INT NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    FOREIGN KEY (order_id)   REFERENCES orders(id),
                    FOREIGN KEY (product_id) REFERENCES products(id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS notifications (
                    id         INT AUTO_INCREMENT PRIMARY KEY,
                    title      VARCHAR(200) NOT NULL,
                    message    TEXT NOT NULL,
                    type       VARCHAR(20) DEFAULT 'INFO',
                    is_read    TINYINT(1) DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                seedData(conn);
            }
            rs.close();

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        conn.createStatement().execute(
                "INSERT INTO users (name, email, password, role) VALUES " +
                        "('Admin', 'admin@autoparts.com', 'admin123', 'admin')," +
                        "('John Doe', 'john@example.com', 'john123', 'customer')"
        );

        conn.createStatement().execute(
                "INSERT INTO categories (name, description, icon) VALUES " +
                        "('Engine Parts','Engine components and accessories','🔧')," +
                        "('Brakes','Brake pads, rotors, and calipers','🛑')," +
                        "('Suspension','Shocks, struts, and springs','🔩')," +
                        "('Electrical','Batteries, alternators, and wiring','⚡')," +
                        "('Filters','Oil, air, and fuel filters','🔄')," +
                        "('Transmission','Gears, clutches, and fluids','⚙️')," +
                        "('Body Parts','Bumpers, mirrors, and panels','🚗')," +
                        "('Cooling','Radiators, coolants, and fans','❄️')"
        );

        conn.createStatement().execute(
                "INSERT INTO products (name,description,category_id,price,stock,low_stock_threshold,sku,brand,compatibility) VALUES " +
                        "('Bosch Spark Plug Set','High performance iridium spark plugs set of 4',1,1299.00,45,10,'ENG-001','Bosch','Universal Fit')," +
                        "('ACDelco Oil Filter','Premium oil filter for extended engine life',5,349.00,8,10,'FLT-001','ACDelco','Honda Toyota Suzuki')," +
                        "('Brembo Brake Pad Set','OEM replacement ceramic brake pads',2,2499.00,30,8,'BRK-001','Brembo','Maruti Hyundai Tata')," +
                        "('Monroe Shock Absorber','Gas-charged shock absorber for smooth ride',3,3799.00,5,8,'SUS-001','Monroe','Swift i20 Alto')," +
                        "('Exide Car Battery 65Ah','MF maintenance-free battery',4,5499.00,22,5,'ELC-001','Exide','Universal 12V')," +
                        "('Mann Air Filter','High-flow performance air filter',5,899.00,60,15,'FLT-002','Mann','Diesel and Petrol Engines')," +
                        "('ZF Clutch Kit','Complete clutch assembly kit',6,8999.00,3,5,'TRN-001','ZF','Maruti Suzuki')," +
                        "('Bosch Alternator','14V 90A high-output alternator',4,12499.00,12,5,'ELC-002','Bosch','Multi-brand compatible')," +
                        "('NGK Oxygen Sensor','Wideband lambda sensor',1,2199.00,18,8,'ENG-002','NGK','OBD2 vehicles')," +
                        "('Denso Radiator','Aluminum core radiator 2-row',8,6799.00,9,5,'COL-001','Denso','Innova Fortuner')," +
                        "('Valeo Wiper Blade Set','Frameless flat beam wiper blades',7,799.00,75,20,'BDY-001','Valeo','Universal 24/16 inch')," +
                        "('Motul Engine Oil 5W40','Fully synthetic engine oil 4L',1,2899.00,40,12,'ENG-003','Motul','4-stroke petrol/diesel')"
        );

        System.out.println("Seed data inserted.");
    }
}