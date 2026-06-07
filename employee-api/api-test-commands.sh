#!/bin/bash
# ============================================================
#  Employee API — Sample curl Commands
#  Base URL: http://localhost:8080/api/v1/employees
# ============================================================

BASE="http://localhost:8080/api/v1/employees"

# ----------------------------------------------------------
# 1. CREATE — POST /api/v1/employees
# ----------------------------------------------------------
echo "=== CREATE Employee ==="
curl -s -X POST "$BASE" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "department": "Engineering",
    "position": "Backend Developer",
    "salary": 85000
  }' | python3 -m json.tool

# ----------------------------------------------------------
# 2. GET ALL — GET /api/v1/employees
# ----------------------------------------------------------
echo ""
echo "=== GET All Employees ==="
curl -s "$BASE" | python3 -m json.tool

# ----------------------------------------------------------
# 3. GET BY ID — GET /api/v1/employees/{id}
# ----------------------------------------------------------
echo ""
echo "=== GET Employee by ID (id=1) ==="
curl -s "$BASE/1" | python3 -m json.tool

# ----------------------------------------------------------
# 4. FILTER BY DEPARTMENT — GET /api/v1/employees?department=Engineering
# ----------------------------------------------------------
echo ""
echo "=== GET Employees by Department ==="
curl -s "$BASE?department=Engineering" | python3 -m json.tool

# ----------------------------------------------------------
# 5. UPDATE — PUT /api/v1/employees/{id}
# ----------------------------------------------------------
echo ""
echo "=== UPDATE Employee (id=1) ==="
curl -s -X PUT "$BASE/1" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "department": "Engineering",
    "position": "Senior Backend Developer",
    "salary": 95000
  }' | python3 -m json.tool

# ----------------------------------------------------------
# 6. DELETE — DELETE /api/v1/employees/{id}
# ----------------------------------------------------------
echo ""
echo "=== DELETE Employee (id=1) ==="
curl -s -X DELETE "$BASE/1" | python3 -m json.tool

# ----------------------------------------------------------
# 7. VALIDATION ERROR — Missing required fields
# ----------------------------------------------------------
echo ""
echo "=== VALIDATION ERROR (missing fields) ==="
curl -s -X POST "$BASE" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "",
    "email": "not-an-email"
  }' | python3 -m json.tool

# ----------------------------------------------------------
# 8. NOT FOUND — Invalid ID
# ----------------------------------------------------------
echo ""
echo "=== NOT FOUND (id=999) ==="
curl -s "$BASE/999" | python3 -m json.tool

# ----------------------------------------------------------
# 9. DUPLICATE EMAIL — Conflict
# ----------------------------------------------------------
echo ""
echo "=== DUPLICATE EMAIL (conflict) ==="
curl -s -X POST "$BASE" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alice",
    "lastName": "Johnson",
    "email": "alice.johnson@company.com",
    "department": "Engineering",
    "position": "Developer",
    "salary": 80000
  }' | python3 -m json.tool
