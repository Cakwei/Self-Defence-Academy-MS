<div align="center">

# 🥋 Self-Defence Academy Management System (SDAMS)

**A centralized Java Swing desktop application built for the Object-Oriented Development with Java (OODJ) assignment.**

[![Unit Tests](https://github.com/Cakwei/Self-Defence-Academy-MS/actions/workflows/maven-tests.yml/badge.svg)](https://github.com/Cakwei/Self-Defence-Academy-MS/actions/workflows/maven-tests.yml)
![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge)
![FlatLaf](https://img.shields.io/badge/Theme-FlatLaf%203.7.2-4F46E5?style=for-the-badge)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/Tests-JUnit%20Jupiter-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![BCrypt](https://img.shields.io/badge/Security-BCrypt-1E293B?style=for-the-badge)

</div>

---

## 📖 Assignment Overview

Self-Defence Academy previously managed student records, class schedules, payments, attendance, and facility maintenance manually across disconnected formats. **SDAMS** replaces those manual workflows with a unified desktop application featuring:

- **Role-Based Access Control (RBAC)** across 6 distinct user roles
- **Plain-Text Persistence** (`db/*.txt` CSV files) without an external DBMS
- **Core OOP Architecture**: Encapsulation, Inheritance, Abstraction, and Polymorphism
- **Modern UI** powered by **FlatLaf** and a custom `DojoTheme`

---

## 👥 User Roles & Capabilities

| Role                   | Dashboard Responsibilities                                                                                                                                                                                 |
| :--------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Manager**            | Manage Administrator accounts (create, edit details, delete); view, search, filter, and export **Revenue Reports** and **Staff Reports** (read-only).                                                      |
| **Administrator**      | Manage Staff accounts (with role assignment), manage Student accounts, and view/export **Payment Records**.                                                                                                |
| **Instructor**         | Create, edit/reschedule (`DatePicker` + calculated time slots), cancel, and view enrolled rosters for their own classes; report, edit, and delete their own **Facility Issues**.                           |
| **Student**            | Browse & book available classes, reschedule or cancel bookings (with automatic remaining-balance / refund-notice handling for `PAID` bookings), pay fees, and rate instructors after attendance is marked. |
| **Attendance Officer** | Mark student attendance (`PRESENT`, `ABSENT`, `LATE`) and view/export **Attendance Reports**.                                                                                                              |
| **Facilities Officer** | Manage academy **Equipment** inventory, monitor & resolve **Facility Issues**, and view/export **Stock Reports**.                                                                                          |

---

## ✨ Additional Features

- **BCrypt Password Hashing** (`PasswordUtils`) — Secures user credentials in `Users.txt` using `at.favre.lib:bcrypt`.
- **CSV Report Exporting** (`CsvExportUtil`) — Exports table data to `.csv` across Revenue, Staff, Attendance, Stock, and Payment reports.
- **Payment Receipt Generation** (`ReceiptHelper`) — Generates formatted receipts for completed student payments.
- **Automatic Database Seeding** (`DatabaseSeeder`) — Populates sample records in `db/*.txt` when files are missing or empty.
- **Automated Expiry, Cutoffs & Session Security** — Auto-cancels `UNPAID` bookings (including upgraded reschedule balances) after 24 hours, marks past classes `EXPIRED`, enforces a 24-hour reschedule/cancellation cutoff, auto-closes past `PENDING` attendance to `ABSENT` (and blocks `PRESENT`/`LATE` on unpaid bookings), enforces a 14-day instructor rating window, and auto-logs out idle sessions after 15 minutes.
- **Custom UI Components** — `StatusBadgeRenderer` status pills, reusable `DatePicker` calendar popup, and `ProfileDialog` for self-service profile updates.

---

## 🏗️ Project Structure

```text
src/
├── main/java/com/cakwei/self/defence/academy/ms/
│   ├── Main.java                 # Application entry point & view registration
│   ├── db/                       # Plain-text CSV database files (*.txt)
│   ├── managers/                 # Business logic & persistence managers
│   ├── ui/                       # Swing dashboards, panels, dialogs & .form files
│   └── utils/                    # FileHandler, PasswordUtils, CsvExportUtil, ReceiptHelper, Validators
└── test/java/                    # JUnit Jupiter unit & UI initialization tests
```

---

## 🚀 Getting Started

### Prerequisites

- **JDK 25**
- **Apache Maven**

### Run Tests

```bash
mvn test
```

### Compile

```bash
mvn compile
```

### Run Application

```bash
Run Main.java
```

### Login Credentials

Log in using any seeded **username** and **password** (all seeded accounts default to `!Cakweipassword1`):

| Role                   | Username     | Default Password   |
| :--------------------- | :----------- | :----------------- |
| **Manager**            | `Cakwei`     | `!Cakweipassword1` |
| **Administrator**      | `MarcusA`    | `!Cakweipassword1` |
| **Instructor**         | `ProfJane`   | `!Cakweipassword1` |
| **Student**            | `AlexM`      | `!Cakweipassword1` |
| **Attendance Officer** | `AttendSam`  | `!Cakweipassword1` |
| **Facilities Officer** | `OfficerBob` | `!Cakweipassword1` |
