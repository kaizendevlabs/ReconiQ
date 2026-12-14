
# ReconiQ
### Transaction Reconciliation & Verification System

ReconiQ is a Java-based desktop application designed to compare Purchase Orders (POs) with Supplier Invoices and identify transaction mismatches.

The system stores transaction records in a MySQL database, provides a graphical interface for managing records, and uses Python to generate mismatch reports.

## Features

1. **Add Purchase Order**
   - Add purchase order details.
   - Automatically calculate the total amount.
   - Store records in MySQL.

2. **Add Supplier Invoice**
   - Enter supplier invoice details.
   - Validate the related Purchase Order.
   - Check supplier and item details.
   - Automatically calculate the invoice amount.

3. **View Records**
   - View all Purchase Orders.
   - View all Supplier Invoices.
   - Refresh records from the database.

4. **Compare Transactions**
   - Compare Purchase Orders with Supplier Invoices.
   - Check supplier name, item name, quantity, unit price and total amount.
   - Identify matching and mismatching fields.

5. **View Mismatch Report**
   - Use Python to retrieve transaction records from MySQL.
   - Identify missing invoices.
   - Detect mismatched transaction details.
   - Display a field-wise mismatch report.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application logic |
| Java Swing | Desktop graphical interface |
| JDBC | Java-MySQL connectivity |
| MySQL 8.0 | Database management |
| Python | Mismatch analysis and reporting |
| MySQL Connector/Python | Python-MySQL connectivity |
| Git & GitHub | Version control and project hosting |
| IntelliJ IDEA | Java development |
| Visual Studio Code | Python development |

## Database Structure

Database Name: `reconiq_db`

### 1. purchase_orders

Stores Purchase Order information.

- po_id
- po_number
- supplier_name
- item_name
- quantity
- unit_price
- total_amount
- order_date

### 2. supplier_invoices

Stores Supplier Invoice information.

- invoice_id
- invoice_number
- po_number
- supplier_name
- item_name
- quantity
- unit_price
- total_amount
- invoice_date

The `po_number` field connects Supplier Invoices with their corresponding Purchase Orders.

## Project Setup

### Prerequisites

Install the following software:

- JDK
- IntelliJ IDEA
- MySQL Server 8.0
- MySQL Workbench
- Python
- Visual Studio Code
- MySQL Connector/J
- MySQL Connector/Python

### 1. Clone the Repository

```bash
git clone https://github.com/kaizendevlabs/ReconiQ.git
```

Open the downloaded project folder in IntelliJ IDEA or Visual Studio Code.

### 2. Create the MySQL Database

Open MySQL Workbench and execute the following SQL commands:

```sql
CREATE DATABASE reconiq_db;

USE reconiq_db;

CREATE TABLE purchase_orders
(
    po_id INT AUTO_INCREMENT PRIMARY KEY,
    po_number VARCHAR(30) UNIQUE NOT NULL,
    supplier_name VARCHAR(100) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    order_date DATE NOT NULL
);

CREATE TABLE supplier_invoices
(
    invoice_id INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(30) UNIQUE NOT NULL,
    po_number VARCHAR(30) UNIQUE NOT NULL,
    supplier_name VARCHAR(100) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    invoice_date DATE NOT NULL,
    FOREIGN KEY (po_number)
    REFERENCES purchase_orders(po_number)
);
```

### 3. Configure Database Connection

Create a file named `db_config.ini` in the project root directory.

Add your local MySQL connection details:

```ini
[DEFAULT]
host=localhost
port=3306
database=reconiq_db
username=root
password=YOUR_MYSQL_PASSWORD
```

Replace `YOUR_MYSQL_PASSWORD` with your local MySQL password.

**Important:** Do not upload your database password or `db_config.ini` file to GitHub.

### 4. Configure Java

- Open the project in IntelliJ IDEA.
- Configure the JDK.
- Add MySQL Connector/J to the project dependencies.
- Open `src/Main.java`.
- Run the `Main` class.

The ReconiQ desktop application will open.

### 5. Configure Python

Install the required Python package:

```bash
python -m pip install mysql-connector-python
```

Open the project folder in Visual Studio Code.

Open the terminal and navigate to the project directory.

Run the mismatch report:

```bash
python mismatch_report.py
```

The Python script retrieves transaction records from MySQL and displays the mismatch report in the terminal.

## Application Workflow

1. Add a Purchase Order.
2. Add its corresponding Supplier Invoice.
3. View stored transaction records.
4. Compare the Purchase Order and Supplier Invoice.
5. Generate a mismatch report using Python.

## Purpose

ReconiQ demonstrates basic transaction reconciliation by identifying differences between Purchase Orders and Supplier Invoices.

It is an educational project developed to practice Java desktop application development, database connectivity, SQL operations and Python-based data analysis.

## Author

Developed as an academic software development project.

---

**ReconiQ – Transaction Reconciliation & Verification System**
