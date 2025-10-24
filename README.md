# 💰 Bank Account Simulator

## 🧩 Description
A simple **Java console application** that simulates a bank account system using a **PostgreSQL database (via JDBC)**.  
This project demonstrates how to perform **transactions, deposits, withdrawals, and transfers** with **rollback and commit** mechanisms, while providing a **menu-driven user interface** via `Scanner`.

The system allows users to:
- Create new bank accounts
- Deposit and withdraw funds
- Transfer money between accounts
- Display all accounts and balances

All interactions are done via the console.

---

## 💡 Concepts Used
- **JDBC transactions** with commit and rollback
- **PreparedStatement** for safe SQL execution
- **ResultSet mapping** to read database records
- **Database connection management**
- **Scanner** for console-based user input
- Modular design using multiple classes:
    - `BankSimulator.java` – handles all banking operations
    - `DatabaseConnection.java` – manages PostgreSQL connections
    - `Main.java` – entry point with interactive menu
- Error handling for SQL exceptions
- Auto-creation of the `accounts` table if it doesn’t exist

---

## ⚙️ Features
- **Create a new account** with account holder name and initial balance
- **Deposit funds** into an existing account
- **Withdraw funds** from an account (with insufficient funds check)
- **Transfer funds** between accounts (transactional with rollback)
- **Show all accounts** with current balances
- Menu-driven **console interface** with input validation
- Database table automatically created if missing

---

## 🧑‍💻 Developed By
**Name:** Sajid Hussain  
**Project:** 💰 Bank Account Simulator  
**Language:** ☕ Java  
**Date:** 24 October 2025
