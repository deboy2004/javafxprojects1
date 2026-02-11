import sqlite3
import sys

db_path = sys.argv[1] if len(sys.argv) > 1 else "DMS.db"

try:
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()
    
    print("=== USERS TABLE (Admin/Proctor) ===")
    cursor.execute("SELECT username, password, role FROM users")
    for row in cursor.fetchall():
        print(f"Username: {row[0]}")
        print(f"Password: {row[1]}")
        print(f"Role: {row[2]}")
        print("---")
    
    print("\n=== STUDENTS TABLE (Sample) ===")
    cursor.execute("SELECT full_name, student_id FROM students LIMIT 3")
    for row in cursor.fetchall():
        print(f"Full Name: {row[0]}")
        print(f"Student ID: {row[1]}")
        print("---")
    
    conn.close()
except Exception as e:
    print(f"Error: {e}")
