# FinCoreSystem: Advanced Fintech & Digital Banking Engine

FinCoreSystem is a high-performance, secure, and scalable digital banking backend built with **Spring Boot 3.3.4**, **Kafka**, and **MySQL**. It simulates real-world banking operations including multi-role access, multi-factor authentication (MFA), and automated transaction auditing.

## 🚀 Key Features

### 🔐 Security & Identity
- **Two-Step Authentication**: Integrated JWT with Google Authenticator (TOTP) for secure logins.
- **RBAC (Role-Based Access Control)**: Custom permissions for `CUSTOMER`, `SYSTEM_ADMIN`, `ORG_ADMIN`, `CHECKER`, and `FINANCE`.
- **KYC Engine**: Simplified 12-digit Aadhar & PAN verification module with document/photo storage.

### 💸 Transaction Engine
- **Flex Transfer**: Unified search system allows transfers via **Account Number**, **UPI ID (firstname@fincore)**, or **Email**.
- **Razorpay Integration**: Real-world payment gateway integration for "Add Funds" and Bill Payments.
- **Maker-Checker Workflow**: Corporate-grade security where transactions are initiated by an Admin, validated by a Checker, and released by Finance.
- **External Bank Linking**: Link real bank accounts with automated **IFSC Validation** using Razorpay's external API.

### ⚡ Event-Driven Architecture
- **Kafka Integration**: Asynchronous processing for:
    - **Audit Logs**: Every critical action is tracked.
    - **Notifications**: Real-time email/system alerts for debits and credits.
    - **Fraud Detection**: Automated flagging of transactions exceeding safety limits (e.g., ₹50,000).

### 📊 Accounting & Ledger
- **Double-Entry Bookkeeping**: Every transaction creates a corresponding Debit and Credit entry in the immutable Ledger.
- **Balance Consistency**: Uses **Pessimistic Locking** to prevent race conditions during concurrent transfers.

## 🛠 Tech Stack
- **Backend**: Java 17, Spring Boot 3.3.4, Spring Security, Spring Data JPA.
- **Messaging**: Apache Kafka.
- **Database**: MySQL 8.
- **External APIs**: Razorpay (Payments & IFSC).
- **Other**: Lombok, JWT, Google Auth.

## ⚙️ Setup & Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/FinCoreSystem.git
   ```

2. **Configure Environment Variables**:
   Do NOT commit your keys. Set the following in your environment:
   - `JWT_SECRET`
   - `RAZORPAY_KEY_ID`
   - `RAZORPAY_KEY_SECRET`
   - `DB_PASSWORD`

3. **Start Kafka**:
   Ensure Zookeeper and Kafka are running on `localhost:9092`.

4. **Run the Application**:
   ```bash
   ./mvnw spring-boot:run
   ```

---

