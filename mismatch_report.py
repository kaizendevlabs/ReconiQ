
import configparser
import mysql.connector


# Read database configuration
config = configparser.ConfigParser()
config.read("db_config.ini")


# Connect to MySQL database
db = mysql.connector.connect(
    host=config["DEFAULT"]["host"],
    port=config.getint("DEFAULT", "port"),
    database=config["DEFAULT"]["database"],
    user=config["DEFAULT"]["username"],
    password=config["DEFAULT"]["password"]
)

cursor = db.cursor()

# Retrieve Purchase Orders and Supplier Invoices
query = """
SELECT
    po.po_number,
    po.supplier_name,
    po.item_name,
    po.quantity,
    po.unit_price,
    po.total_amount,
    si.invoice_number,
    si.supplier_name,
    si.item_name,
    si.quantity,
    si.unit_price,
    si.total_amount
FROM purchase_orders po
LEFT JOIN supplier_invoices si
ON po.po_number = si.po_number
"""

cursor.execute(query)

records = cursor.fetchall()

print("\n========== RECONIQ MISMATCH REPORT ==========\n")

if not records:
    print("No Purchase Order records found.")

for record in records:

    po_number = record[0]
    invoice_number = record[6]

    print("Purchase Order:", po_number)

    if invoice_number is None:
        print("Status: MISMATCH")
        print("Reason: Supplier Invoice Missing")
        print("--------------------------------------------")
        continue

    print("Supplier Invoice:", invoice_number)

    fields = [
        ("Supplier Name", record[1], record[7]),
        ("Item Name", record[2], record[8]),
        ("Quantity", record[3], record[9]),
        ("Unit Price", record[4], record[10]),
        ("Total Amount", record[5], record[11])
    ]

    mismatch_count = 0

    for field, po_value, invoice_value in fields:

        if field in ["Supplier Name", "Item Name"]:
            is_match = po_value.strip().lower() == invoice_value.strip().lower()

        elif field in ["Unit Price", "Total Amount"]:
            is_match = po_value == invoice_value

        else:
            is_match = po_value == invoice_value

        if is_match:
            print(field + ": MATCH")
        else:
            print(field + ": MISMATCH")
            print("  PO Value:", po_value)
            print("  Invoice Value:", invoice_value)
            mismatch_count += 1

    if mismatch_count == 0:
        print("Final Status: MATCH")
    else:
        print("Final Status: MISMATCH")
        print("Total Mismatches:", mismatch_count)

    print("--------------------------------------------")


cursor.close()
db.close()

print("\nMismatch Report Generated Successfully!")
