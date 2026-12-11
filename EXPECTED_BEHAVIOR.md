# Expected Behavior & Testing Guide

## What Should Happen When Everything Works

### 1. Backend Starts Successfully

**Terminal Output:**
```
... 
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_|\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v2.x.x)

...
2024-01-15 10:30:45.123  INFO 1234 --- [           main] c.s.StudentCrmApplication   : Started StudentCrmApplication in 5.2 seconds (JVM running for 6.1)
2024-01-15 10:30:45.234  INFO 1234 --- [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8080 (http)
```

✅ **Backend Ready!** You should see "Started StudentCrmApplication" and "Tomcat started on port(s): 8080"

---

### 2. Debug Tool Shows Backend Running

**Open:** `http://localhost:5500/frontend-html/debug-api.html`

**Click:** "Check Backend Status"

**Expected Result:**
```
[Check Backend Status] ✓ Backend is running and responding!
```

**Browser Console Should Show:**
```
[API] GET /api/users
[API] Request URL: http://localhost:8080/api/users
[API] Request Body: None
[API] Response Status: 200
[API] Response Data: {success: true, users: Array(n)}
```

✅ **API Connection Working!**

---

### 3. Testing GET All Users Endpoint

**Debug Tool:** Click "Fetch All Users" button

**Expected Response:**
```json
{
  "success": true,
  "users": [
    {
      "userId": 1,
      "username": "Shivam",
      "email": "shivam@example.com",
      "name": "Shivam Kumar",
      "role": "counselor",
      "status": "ACTIVE"
    },
    {
      "userId": 2,
      "username": "admin",
      "email": "admin@example.com",
      "name": "Admin User",
      "role": "admin",
      "status": "ACTIVE"
    }
  ]
}
```

**Browser Console:**
```
[API] GET /api/users
[API] Response Status: 200
[API] Response Data: {success: true, users: Array(3)}
```

✅ **Database Connection Working!**

---

### 4. Testing POST Add Lead

**Debug Tool:**
1. Scroll to "POST Add Lead" section
2. Enter JSON data:
```json
{
  "studentName": "Raj Kumar",
  "phone": "9876543210",
  "email": "raj@example.com",
  "course": "BCA",
  "source": "Meta",
  "status": "NEW_ENQUIRY"
}
```
3. Click "Add Lead" button

**Expected Browser Console:**
```
[API] POST /api/leads
[API] Request URL: http://localhost:8080/api/leads
[API] Request Body: {studentName: "Raj Kumar", phone: "9876543210", ...}
[API] Response Status: 201
[API] Response Data: {success: true, id: 123, message: "Lead added successfully"}
```

**Expected Debug Tool Output:**
```
[ADD] POST /api/leads
[RESPONSE] Status: 201
[DATA] {"success": true, "id": 123, "studentName": "Raj Kumar", ...}
```

✅ **Add Lead Working!**

---

### 5. Testing Form Submission (End-to-End)

#### A. Login to Counselor Dashboard
1. Open: `http://localhost:5500/index.html`
2. Select Role: **Counselor**
3. Username: **Shivam**
4. Password: **password123**
5. Click **Login**

#### B. Navigate to Add Lead Tab
1. On left sidebar, click **➕ Add Lead**
2. Should see form with fields:
   - Student Name
   - Phone
   - Email
   - Course
   - College
   - University
   - Qualification
   - Location
   - Source (dropdown)

#### C. Fill Form
```
Student Name: John Doe
Phone: 9999999999
Email: john@example.com
Course: BCA
College: ABC Engineering College
University: Delhi University
Qualification: 12th Pass
Location: New Delhi
Source: Meta
```

#### D. Open Browser DevTools (F12) and Check Console

**Expected Console Logs:**
```
handleAddLead called
Username: Shivam
Lead Data: {
  studentName: "John Doe",
  phone: "9999999999",
  email: "john@example.com",
  course: "BCA",
  college: "ABC Engineering College",
  university: "Delhi University",
  qualification: "12th Pass",
  location: "New Delhi",
  source: "Meta",
  username: "Shivam"
}

[API] POST /api/counselor/leads
[API] Request URL: http://localhost:8080/api/counselor/leads
[API] Request Body: {...}
[API] Response Status: 200
[API] Response Data: {success: true, id: 123}
```

#### E. Expected Frontend Behavior
1. ✅ Toast notification appears: "Lead added successfully! ✓"
2. ✅ Form clears automatically
3. ✅ Dashboard switches to "My Leads" tab
4. ✅ New lead appears in the table

✅ **Form Submission End-to-End Working!**

---

### 6. Verify Data in Database

**Open Terminal/Command Prompt:**
```bash
mysql -h localhost -u root -p -e "USE studentcrm; SELECT id, studentName, phone, email, course, source FROM leads ORDER BY id DESC LIMIT 5;"
```

**Expected Output:**
```
+----+----------+----------+---------------+--------+--------+
| id | studentName | phone | email | course | source |
+----+----------+----------+---------------+--------+--------+
| 123 | John Doe | 9999999999 | john@example.com | BCA | Meta |
+----+----------+----------+---------------+--------+--------+
```

✅ **Data Persisted to Database!**

---

### 7. Test Call Records

#### A. From My Leads Tab
1. Go to **📞 My Leads** tab
2. See table with leads
3. Click **Call** button on a lead

#### B. Fill Call Record Form
```
Call Type: OUTBOUND
Call Outcome: CONNECTED
Call Date: 2024-01-15
Follow-up Date: 2024-01-17
Notes: Student interested in BCA
```
4. Click **Submit**

**Expected Console Logs:**
```
handleCallRecordSubmit called
Call Record Data: {
  leadId: 1,
  callType: "OUTBOUND",
  callOutcome: "CONNECTED",
  callDate: "2024-01-15",
  followUpDate: "2024-01-17",
  notes: "Student interested in BCA"
}

[API] POST /api/counselor/leads/1/call-records
[API] Response Status: 200
```

**Expected Frontend:** Toast notification: "Call record added successfully! ✓"

✅ **Call Records Working!**

---

### 8. Test Follow-ups

#### A. From My Leads Tab
1. Click **Follow-up** button on a lead

#### B. Fill Follow-up Form
```
Type: PHONE_CALL
Date: 2024-01-17
Notes: Confirm admission date
```
3. Click **Submit**

**Expected Console:**
```
handleFollowUpSubmit called
Follow-up Data: {
  leadId: 1,
  type: "PHONE_CALL",
  scheduledDate: "2024-01-17",
  notes: "Confirm admission date"
}

[API] POST /api/counselor/leads/1/follow-ups
[API] Response Status: 200
```

✅ **Follow-ups Working!**

---

### 9. Check All 6 Dashboard Features

#### 📊 Overview Tab
- [ ] Shows stats (Today's New Enquiries, Today's Follow-ups, etc.)
- [ ] Numbers appear on stat cards
- [ ] Console shows: `[Counselor] Loading overview...`

#### 📞 My Leads Tab
- [ ] Shows table of assigned leads
- [ ] Has columns: Name, Phone, Email, Course, Stage, Status, Actions
- [ ] Console shows: `[Counselor] Loading my leads...`

#### ➕ Add Lead Tab
- [ ] Form appears with all 8 input fields
- [ ] Can enter data and submit
- [ ] Console shows: `handleAddLead called`

#### 📝 Call Records Tab
- [ ] Shows table of previous call records
- [ ] Can click "➕ Add Call Record" button
- [ ] Modal form appears
- [ ] Console shows: `handleCallRecordSubmit called`

#### 📅 Follow-ups Tab
- [ ] Shows calendar/list of scheduled follow-ups
- [ ] Can click "➕ Schedule Follow-up" button
- [ ] Modal form appears
- [ ] Console shows: `handleFollowUpSubmit called`

#### 📈 Performance Tab
- [ ] Shows performance statistics
- [ ] Shows charts or stats
- [ ] Console shows: `[Counselor] Loading overview...` includes performance data

---

## If Something Doesn't Work

### 1. No Console Logs Appearing?
- [ ] Open DevTools with F12
- [ ] Go to **Console** tab (not Network tab)
- [ ] Refresh page (F5)
- [ ] Try action again
- [ ] Look for any logs starting with `[API]` or `[Counselor]`

### 2. Getting "Failed to fetch" Error?
- [ ] Backend is not running
- [ ] Check terminal where you ran `java -jar` command
- [ ] Look for error messages
- [ ] Restart backend

### 3. Getting 500 Internal Server Error?
- [ ] Backend crashed or encountered error
- [ ] Check terminal output of backend for stack trace
- [ ] May be database connection issue
- [ ] Check MySQL is running

### 4. Form Submits but Data Doesn't Save?
- [ ] Check MySQL database directly
- [ ] Check if table exists: `SHOW TABLES;`
- [ ] Check if records were created: `SELECT * FROM leads;`
- [ ] Check backend terminal for errors

### 5. Data Shows in Database but Not in Table?
- [ ] Refresh the page (F5)
- [ ] Click the tab again to reload data
- [ ] Check console for `[Counselor] Loading my leads...` logs
- [ ] May be filtering issue - check if filters are applied

---

## Test Completion Checklist

- [ ] ✅ Backend starts with "Started StudentCrmApplication"
- [ ] ✅ Debug tool shows "Backend is running"
- [ ] ✅ All endpoints respond with 200 status
- [ ] ✅ Users list appears in debug tool
- [ ] ✅ Can add lead via debug tool
- [ ] ✅ Console shows [API] logs
- [ ] ✅ Dashboard loads for Shivam user
- [ ] ✅ Overview tab shows stats
- [ ] ✅ My Leads tab shows assigned leads
- [ ] ✅ Can submit Add Lead form
- [ ] ✅ Form success message appears (✓)
- [ ] ✅ Data appears in database
- [ ] ✅ Can add call records
- [ ] ✅ Can schedule follow-ups
- [ ] ✅ All 6 dashboard features functional

**If all checked:** 🎉 **Congratulations! StudentCRM is working properly!**

---

## Common Error Messages & Fixes

| Error | Cause | Fix |
|-------|-------|-----|
| `Failed to fetch` | Backend not running | Start backend: `java -jar target/...jar` |
| `500 Internal Error` | Backend error/crash | Check backend terminal logs |
| `No data showing` | API returned empty | Check MySQL - tables may not exist |
| `Login failed` | Wrong credentials | Use username: `Shivam` password: `password123` |
| `Cannot read property 'X' of undefined` | Form field missing | Check HTML has ID like `#lead-name` |
| `CORS error` | Backend CORS not configured | Check CORSConfig in backend code |
| `No 'Access-Control-Allow-Origin'` | CORS issue | Restart backend if config changed |

---

**Last Updated:** Post-Debug Improvements
**Status:** 🟢 Ready for Full Testing

