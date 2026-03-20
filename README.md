# 🏦 Java Bank System

A multithreaded console-based banking application written in Java that supports multiple user sessions, real-time transactions, and persistent ledger logging.

---

## 📋 Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Class Overview](#class-overview)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Ledger & Logging](#ledger--logging)
- [Known Limitations](#known-limitations)

---

## ✨ Features

- Create multiple bank users with unique IDs and initial balances
- Each user runs in their own **thread** (via `UserSession extends Thread`)
- Perform core banking operations:
  - Deposit
  - Withdraw
  - Check Balance
  - Transfer funds to another user
- Timestamped transaction entries
- Per-user transaction ledger files (`User_<ID>_ledger.txt`)
- Global bank ledger (`Bank_Ledger.txt`) capturing all transactions across all users

---

## 📁 Project Structure

```
BankSystem.java         # Main entry point and user session manager
├── Payment.java        # Interface defining banking operations
├── BankLedger.java     # Handles global bank-wide transaction logging
├── User.java           # Data model for a bank user
└── UserSession.java    # Thread-based session handling per user

Bank_Ledger.txt         # Auto-generated: global transaction log
User_<ID>_ledger.txt    # Auto-generated: per-user transaction log
```

> All classes are currently defined in a single file for simplicity.

---

## 🧩 Class Overview

### `Payment` (Interface)
Defines the contract for all banking operations:
- `deposit(double amount)`
- `withdraw(double amount)`
- `checkBalance()`
- `transfer(UserSession toUser, double amount)`

---

### `User`
Holds the core data for a bank user:

| Field        | Type     | Description                        |
|--------------|----------|------------------------------------|
| `id`         | `String` | Unique user ID (e.g., `U1001`)     |
| `name`       | `String` | User's full name                   |
| `balance`    | `double` | Current account balance            |
| `ledgerFile` | `String` | Path to the user's ledger file     |

- Initializes a personal ledger file on creation.
- `updateLedger(String entry)` — synchronized method to append transaction entries.

---

### `BankLedger`
A utility class for global logging:
- `log(String entry)` — synchronized static method that appends all transactions to `Bank_Ledger.txt`.

---

### `UserSession` (extends `Thread`, implements `Payment`)
Manages an interactive banking session for a single user:
- Runs a menu loop in its own thread.
- Implements all `Payment` operations.
- `receive(double amount, User fromUser)` — handles incoming transfers and notifies the recipient.
- Uses `timestamp()` to prefix all ledger entries with the current date and time.

---

### `BankSystem`
The main class and application entry point:
- Maintains a `Map<String, UserSession>` of all active sessions.
- Provides a top-level menu to:
  1. Create a new user
  2. Start a user session (launches the thread)
  3. Exit the application
- Auto-generates user IDs starting from `U1001`.

---

## 🚀 Getting Started

### Prerequisites
- Java JDK 8 or higher

### Compile

```bash
javac BankSystem.java
```

### Run

```bash
java BankSystem
```

---

## 🖥️ Usage

### Main Menu
```
=== Bank System ===
1. Create New User
2. Start Session
3. Exit
```

### User Session Menu
```
--- Menu for Alice ---
1. Deposit
2. Withdraw
3. Check Balance
4. Transfer
5. Exit
```

### Example Workflow

1. **Create User**: Enter name `Alice`, initial balance `5000` → assigned ID `U1001`
2. **Create User**: Enter name `Bob`, initial balance `2000` → assigned ID `U1002`
3. **Start Session** for `U1001` (Alice)
4. Alice deposits `1000`, checks balance, then transfers `500` to `U1002` (Bob)
5. Bob receives a notification and the transfer is logged in both ledgers

---

## 📒 Ledger & Logging

### Per-User Ledger (`User_U1001_ledger.txt`)
```
User: Alice
UserID: U1001
-------------------------
[2025-06-01 10:32:11] Deposit: 1000.0 | Balance: 6000.0
[2025-06-01 10:33:45] Sent: 500.0 to Bob (U1002) | Balance: 5500.0
```

### Global Bank Ledger (`Bank_Ledger.txt`)
```
[2025-06-01 10:32:11] Deposit: 1000.0 | Balance: 6000.0 | User: Alice (U1001)
[2025-06-01 10:33:45] Sent: 500.0 to Bob (U1002) | Balance: 5500.0 | User: Alice (U1001)
[2025-06-01 10:33:45] Received: 500.0 from Alice (U1001) | Balance: 2500.0 | User: Bob (U1002)
```

---

## ⚠️ Known Limitations

| Issue | Description |
|-------|-------------|
| **Race Conditions** | `user.balance` is not an atomic field. Concurrent access from multiple sessions on the same user object may cause inconsistencies. Consider using `synchronized` blocks or `AtomicDouble`. |
| **Thread Reuse** | Calling `us.start()` on an already-started thread throws an `IllegalThreadStateException`. Each session should only be started once. |
| **No Persistence** | User data (balances, accounts) is stored only in memory and is lost when the application exits. Ledger files are preserved. |
| **Single Scanner** | Sharing a single `Scanner` across threads can cause input conflicts in concurrent sessions. |
| **No Authentication** | There is no PIN or password protecting user sessions. |

---

## 📄 License

This project is open source and available for educational use.
