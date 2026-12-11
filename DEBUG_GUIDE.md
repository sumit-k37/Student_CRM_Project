# 🔧 StudentCRM - Complete Debug & Fix Guide

## Quick Start (3 Steps)

### Step 1: Start the Backend
```bash
cd StudentCRM/backend-java
java -jar target/student-crm-backend-0.0.1-SNAPSHOT.jar
```

**Expected Output:**
```
...
Started StudentCrmApplication in 5.2 seconds (JVM running for 6.1)
Tomcat started on port(s): 8080 (http)
```

### Step 2: Open API Debug Tool
1. Open your browser and go to: `http://localhost:5500/frontend-html/debug-api.html`
2. Click **"Check Backend Status"**
3. ✓ You should see green success message: "Backend is running and responding!"

### Step 3: Test Endpoints
Use the debug tool to test each endpoint:
- [ ] GET All Leads
- [ ] GET All Users
- [ ] GET Counselor Leads (enter username: `Shivam`)
- [ ] POST Add Lead (fill JSON)

---

## Detailed Debugging Workflow

### 1. Verify Backend is Running

**Method A: Using Debug Tool**
```
1. Open: http://localhost:5500/frontend-html/debug-api.html
2. Click: "Check Backend Status"
3. Check console for: [API] Response Status: 200
```

**Method B: Using curl**
```bash
curl http://localhost:8080/api/users
```

Expected response:
```json
{
  "success": true,
  "users": [...]
}
```

**Method C: Check logs in terminal**
Look for errors like:
- `Failed to bind to port 8080` → Another process using port 8080
- `Connection refused` → Backend not running
- `SQLException` → MySQL not running

---

### 2. Verify Database Connection

**Check MySQL is running:**
```bash
# Windows
tasklist | findstr mysqld

# Linux/Mac
ps aux | grep mysql
```

**Test connection:**
```bash
mysql -h localhost -u root -p -e "USE studentcrm; SHOW TABLES;"
```

Expected output:
```
Tables_in_studentcrm
counselor
student
leads
...
```

---

### 3. Test Form Submission Flow

#### A. Open Browser DevTools
1. Press `F12` or `Ctrl+Shift+I`
2. Go to **Console** tab
3. Keep it open while testing

#### B. Test Adding a Lead via Debug Tool
1. Go to `http://localhost:5500/frontend-html/debug-api.html`
2. In **"POST Add Lead"** section
3. Edit the JSON:
```json
{
  "studentName": "Test Student",
  "phone": "9999999999",
  "email": "test@example.com",
  "course": "BCA",
  "source": "Meta",
  "status": "NEW_ENQUIRY"
}
```
4. Click **"Add Lead"** button
5. Check console for:

```
[API] POST /api/leads
[API] Response Status: 200
[API] Response Data: {"success": true, "id": 1, ...}
```

If you see status: 200 with success:true → ✅ **API is working!**

---

### 4. Test Frontend Form Submission

#### A. Go to Counselor Dashboard
1. Open: `http://localhost:5500/index.html`
2. Select **Counselor** from role dropdown
3. Username: `Shivam`
4. Password: `password123`
5. Click **Login**

#### B. Add a Lead via Form
1. Go to **Add Lead** tab
2. Fill the form:
   - Name: Test Student
   - Phone: 9999999999
   - Email: test@example.com
   - Course: BCA
   - College: ABC College
   - University: XYZ University
   - Qualification: 12th Pass
   - Location: Mumbai
   - Source: Meta
3. Click **Add Lead** button
4. Open Browser DevTools (F12)
5. Check console for log entries starting with `[Counselor]` or `[API]`

**Expected logs:**
```
[Counselor] Loading my leads...
[Counselor] Username: Shivam
[API] POST /api/counselor/leads
[API] Request Body: {...}
[API] Response Status: 200
[API] Response Data: {"success": true}
```

#### C: Verify Data in Database
```bash
mysql -h localhost -u root -p -e "USE studentcrm; SELECT * FROM leads ORDER BY id DESC LIMIT 1;"
```

Should show your newly added lead!

---

## Troubleshooting Guide

### ❌ "Backend not responding" in Debug Tool

**Cause:** Backend not running
**Fix:**
```bash
cd StudentCRM/backend-java
mvn clean package -DskipTests
java -jar target/student-crm-backend-0.0.1-SNAPSHOT.jar
```

---

### ❌ "Failed to connect to MySQL"

**Cause:** MySQL server not running
**Fix (Windows):**
```bash
# Start MySQL service
net start MySQL80

# Or start MariaDB if you're using that
net start MariaDB
```

**Fix (Linux/Mac):**
```bash
# Start MySQL
sudo systemctl start mysql

# Or with brew on Mac
brew services start mysql
```

---

### ❌ Form submission shows generic error

**Solution:**
1. Open Browser DevTools (F12)
2. Go to **Network** tab
3. Perform form submission
4. Look for red failed requests
5. Click the request → **Response** tab
6. See actual error from backend

**Common Backend Errors:**
- `400 Bad Request` → Missing required fields or wrong format
- `401 Unauthorized` → JWT token invalid/expired
- `500 Internal Server Error` → Backend crash, check terminal logs

---

### ❌ Data not saving to database

**Debugging Steps:**
1. Run Debug Tool → POST Add Lead → Check response status
2. If status is 200 but data not saved → Backend bug
3. Check MySQL terminal:
```bash
mysql -h localhost -u root -p
USE studentcrm;
SELECT * FROM leads;
```

4. If table doesn't exist → Run this:
```sql
USE studentcrm;
SHOW TABLES;
```

If empty, backend table creation failed. Check backend logs for Hibernate errors.

---

### ❌ "Cannot find module" errors in Frontend

**Solution:**
Check if all JS files are properly linked in index.html:
```html
<script src="js/api.js"></script>
<script src="js/app.js"></script>
<script src="js/auth.js"></script>
<script src="js/dashboard.js"></script>
<script src="js/counselor-dashboard.js"></script>
<script src="js/leads.js"></script>
<script src="js/users.js"></script>
```

All should exist in `frontend-html/js/` folder.

---

## Log Reading Guide

### Success Logs Look Like:
```
[API] GET /api/leads
[API] Response Status: 200
[API] Response Data: {"success":true,"leads":[...]}

OR with Counselor operations:

[Counselor] Loading my leads...
[Counselor] Username: Shivam
[Counselor] My Leads Response: {"success":true,"leads":[...]}
```

### Error Logs Look Like:
```
[API] Error: TypeError: Failed to fetch
[API] Endpoint: /api/leads
[API] Options: {"method":"GET",...}

OR form validation error:

[Counselor] Lead Data: {studentName:"",phone:""}  # Missing required fields!
```

---

## Testing Checklist

### Before going to user:
- [ ] Start backend: `java -jar target/...`
- [ ] Open debug tool: `http://localhost:5500/debug-api.html`
- [ ] Test: "Check Backend Status" ✓ Green
- [ ] Test: "Fetch All Users" ✓ Shows users
- [ ] Test: "Fetch All Leads" ✓ Shows leads or empty array
- [ ] Login to counselor dashboard
- [ ] Add lead via form
- [ ] Check browser console for [API] logs ✓
- [ ] Verify data in database: `SELECT * FROM leads`
- [ ] ✅ All 6 dashboard features working:
  - 📊 Overview (stats loading)
  - 📞 My Leads (showing leads table)
  - ➕ Add Lead (form submitting)
  - 📝 Call Records (adding call records)
  - 📅 Follow-ups (scheduling follow-ups)
  - 📈 Performance (showing performance stats)

---

## Key Files Modified

1. **frontend-html/js/api.js**
   - Enhanced error logging
   - Better request/response logging

2. **frontend-html/js/counselor-dashboard.js**
   - Added console logs to all functions
   - Better form validation
   - Improved error messages

3. **frontend-html/js/leads.js**
   - Added logging to form submission
   - Better error handling

4. **frontend-html/js/users.js**
   - Added logging to form submission
   - Better error handling

5. **frontend-html/js/lists.js**
   - Added logging to form submission

6. **NEW: frontend-html/debug-api.html**
   - API testing tool for debugging

---

## Quick Reference

| What | Where | Action |
|------|-------|--------|
| Start Backend | Terminal | `java -jar target/...jar` |
| Debug API | Browser | `http://localhost:5500/debug-api.html` |
| View Console | Browser | F12 → Console tab |
| Check Logs | Terminal | Where you started java jar |
| Check Database | Terminal | `mysql -h localhost -u root -p` |
| Reload Frontend | Browser | Ctrl+Shift+R (hard reload) |
| Check Backend Endpoints | Browser DevTools | Network tab |

---

## Contact Points for Different Issues

- **Form not submitting?** → Check browser console for [API] logs
- **Data not saving?** → Check MySQL is running and database connection works
- **Backend errors?** → Check terminal output where java jar is running
- **API 500 errors?** → Check backend stack trace in terminal
- **Authentication issues?** → Check JWT token in browser LocalStorage

---

Last Updated: Post-Debug Improvements
Status: 🟢 Ready for Testing
