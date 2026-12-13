# 📦 Express Station Management System
A robust desktop application designed for express stations to manage daily package drop-offs and pickups. Built with Java Swing and JDBC, featuring Role-Based Access Control (RBAC) for both administrators and customers.

- Course: Java Programming Final Project
- Author: tarkchech
- Tech Stack: Java (Swing) | MySQL | JDBC

## 📖 1. Introduction
This system simulates a real-world express station workflow. It replaces inefficient manual record-keeping with a clean graphical user interface (GUI). The system distinguishes between two roles:

**Administrator (Admin)** : Manages inbound/outbound packages, tracks timestamps, and monitors warehouse status.

**Customer (Buyer)**: Queries specific packages using their phone number without accessing the global database.

## ✨ 2. Key Features 
### 👨‍💼 Administrator Mode
- **Secure Login**: Authenticate via Admin ID and Password.

- **Inbound Operation**: Record new arriving packages. Prevents duplicate tracking numbers using database `UNIQUE` constraints.

- **Outbound Operation**: Select packages to mark them as picked up, automatically recording the exact outbound timestamp `NOW()`.

- **Advanced Query**: Search packages by phone number.

- **Real-time Status Bar**: Dynamically calculates and displays the total count of pending packages.

- **Sleek UI Layout**: Left-side data table, right-side operation panel with `GridBagLayout`.

### 🛍️ Buyer Mode
- **Quick Access**: Log in using only a phone number.

- **Privacy Protection**: Strictly filters the database. Buyers can only see stored packages belonging to their entered phone number. No management buttons are visible.

## 🗄️ 3. Database Design
**The application uses a MySQL database named `express_station`.**

### Table: `packages`
| Field | Type | Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | INT | PK, Auto Increment | Unique identifier (hidden in UI) |
| `tracking_number` | VARCHAR(50) | UNIQUE, NOT NULL | Express tracking number |
| `phone` | VARCHAR(20) | | Recipient's phone number |
| `status` | VARCHAR(20) | Default 'stored' | Package status (`stored` / `picked up`) |
| `create_time` | DATETIME | Default CURRENT_TIMESTAMP | Inbound timestamp |
| `outbound_time` | DATETIME | DEFAULT NULL | Outbound timestamp |

### Table: `admins`
| Field | Type | Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | INT | PK, Auto Increment | Unique identifier |
| `admin_no` | VARCHAR(20) | UNIQUE, NOT NULL | Admin login account |
| `password` | VARCHAR(50) | NOT NULL | Admin login password |

## 🚀 4. Getting Started
### Prerequisites
- JDK 8 or higher
- MySQL 8.0+
- IDE (IntelliJ IDEA / Eclipse)
- mysql-connector-j-26.10.0.jar

### Installation Steps
- **Database Initialization**: Execute the database.sql script in your MySQL client.
(Tip: If you haven't generated the file, run the SQL statements from the Database Design section).

- **Configure JDBC**: Open LoginFrame.java and MainFrame.java and update the constants:

```java
private static final String url = 
        "jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
private static final String username = "root";
private static final String password = "Yuanli0311";
```
- **Run the Application**: Locate the main method in the LoginFrame class and run it.

## 💻 5. Usage Guide
- **Start the App**: 
  - Run LoginFrame.java.
- **Test Administrator Flow**: 
  - Select role Admin.
- **Log in with ID**: 
  - admin001 / Password: 123456.
  - Enter a new tracking number and phone number, then click Inbound.
  - Select a row in the table, click Outbound to mark it as picked up.
  - Check the bottom status bar for the pending package count.
- **Test Buyer Flow**:
  - Log out (System -> Exit), or restart the app.
  - Select role Buyer.
  - Enter the phone number used in the previous step. (Only stored packages will be shown).

## 🧠 6. Technical Highlights
- **MVC/DAO Architecture**: Separated UI components from database logic for better maintainability.

- **Role-Based Views (RBAC)**: Used `CardLayout` for smooth panel switching and dynamic component hiding (the function `setVisible(false)`) for privacy.

- **Data Integrity & Security**: Used `PreparedStatement` to strictly prevent SQL injection. Handled `SQLIntegrityConstraintViolationException` for graceful duplicate tracking number alerts.

- **Concurrency Control**: `UPDATE` statements execute based on the selected `tracking_number`, ensuring safe state transitions.

- **UI/UX Design**: Replaced clunky layouts with `BorderLayout` and `GridBagLayout` for a responsive, professional admin dashboard.


