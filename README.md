# Library Management System (Java Swing)

## Description
A desktop application to manage books, users, borrow and return operations with fine calculation.

## Features
- Add/View Books
- Borrow Books
- Return Books (with fine calculation)
- View Borrowed Books and Return Status
- Admin and Student user roles

## Requirements
- Java 8+
- MySQL Database
- External libraries in `lib/`:
  - mysql-connector-j
  - itextpdf (optional for PDF reports)

## How to Run
1. Import project into VS Code or NetBeans.
2. Add `lib/*` JARs to your classpath.
3. Run `main.gui.AdminLogin` to start the application.
4. Initialize the database using `database.sql`.
