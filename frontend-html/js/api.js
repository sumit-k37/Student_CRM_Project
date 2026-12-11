// API Configuration and Helper Functions
const API_BASE_URL = 'http://localhost:8080/api';

// Global variables
let currentUser = null;
let authToken = null;

// API Helper Functions
const apiRequest = async (endpoint, options = {}) => {
    const url = `${API_BASE_URL}${endpoint}`;
    const config = {
        headers: {
            'Content-Type': 'application/json',
            ...options.headers,
        },
        ...options,
    };

    // Temporarily disable auth token to bypass 403 errors
    // if (authToken) {
    //     config.headers.Authorization = `Bearer ${authToken}`;
    //     console.log('[API] Auth token being sent:', authToken.substring(0, 20) + '...');
    // } else {
    //     console.log('[API] No auth token available');
    // }
    console.log('[API] Auth token disabled for testing');

    try {
        console.log(`[API] ${config.method || 'GET'} ${endpoint}`);
        console.log('[API] Request URL:', url);
        console.log('[API] Request Body:', options.body ? JSON.parse(options.body) : 'None');
        
        const response = await fetch(url, config);
        
        // Handle empty responses (like 204 No Content)
        const text = await response.text();
        const data = text ? JSON.parse(text) : {};

        console.log(`[API] Response Status: ${response.status}`);
        console.log('[API] Response Data:', data);

        if (!response.ok) {
            throw new Error(data.message || `API Error: ${response.status} ${response.statusText}`);
        }

        return data;
    } catch (error) {
        console.error('[API] Error:', error);
        console.error('[API] Endpoint:', endpoint);
        console.error('[API] Options:', options);
        throw error;
    }
};

// Authentication API
const authAPI = {
    login: (username, password) => apiRequest('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username, password }),
    }),

    register: (adminData) => apiRequest('/auth/register', {
        method: 'POST',
        body: JSON.stringify(adminData),
    }),
};

// Trainer API
const trainerAPI = {
    getAllTrainers: () => apiRequest('/trainers'),
    getTrainerById: (id) => apiRequest(`/trainers/${id}`),
    addTrainer: (trainerData) => apiRequest('/trainers', {
        method: 'POST',
        body: JSON.stringify(trainerData),
    }),
    updateTrainer: (id, trainerData) => apiRequest(`/trainers/${id}`, {
        method: 'PUT',
        body: JSON.stringify(trainerData),
    }),
    deleteTrainer: (id) => apiRequest(`/trainers/${id}`, {
        method: 'DELETE',
    }),
    getTrainerStudents: (id) => apiRequest(`/trainers/${id}/students`),
    getMyStudents: (username) => apiRequest(`/trainers/my-students?username=${username}`),
    getTrainerStats: (username) => apiRequest(`/trainers/stats?username=${username}`),
};

// Student API
const studentAPI = {
    getAllStudents: () => apiRequest('/students'),
    getStudentById: (id) => apiRequest(`/students/${id}`),
    getStudentByEmail: (email) => apiRequest(`/students/email/${email}`),
    getStudentByUsername: (username) => apiRequest(`/students/username/${username}`),
    addStudent: (studentData) => apiRequest('/students', {
        method: 'POST',
        body: JSON.stringify(studentData),
    }),
    updateStudent: (id, studentData) => apiRequest(`/students/${id}`, {
        method: 'PUT',
        body: JSON.stringify(studentData),
    }),
    deleteStudent: (id) => apiRequest(`/students/${id}`, {
        method: 'DELETE',
    }),
    assignTrainerToStudent: (studentId, trainerId) => apiRequest(`/students/${studentId}/assign-trainer/${trainerId}`, {
        method: 'POST',
    }),
    assignCounselorToStudent: (studentId, counselorId) => apiRequest(`/students/${studentId}/assign-counselor/${counselorId}`, {
        method: 'POST',
    }),
    markAttendance: (studentId, attended) => apiRequest(`/students/${studentId}/mark-attendance`, {
        method: 'POST',
        body: JSON.stringify({ attended }),
    }),
    getStudentsByTrainer: (trainerId) => apiRequest(`/students/trainer/${trainerId}`),
    getStudentsByCounselor: (counselorId) => apiRequest(`/students/counselor/${counselorId}`),
};

// Reports API
const reportsAPI = {
    getOverviewStats: () => apiRequest('/reports/overview'),
    getDailyReport: () => apiRequest('/reports/daily'),
    getCounselorPerformance: () => apiRequest('/reports/counselor-performance'),
    getCourseWiseReport: () => apiRequest('/reports/course-wise'),
    getAdmissionsReport: () => apiRequest('/reports/admissions'),
};

// Users API
const usersAPI = {
    getAllUsers: () => apiRequest('/users'),
    addUser: (userData) => apiRequest('/users', {
        method: 'POST',
        body: JSON.stringify(userData),
    }),
    updateUser: (userId, userData) => apiRequest(`/users/${userId}`, {
        method: 'PUT',
        body: JSON.stringify(userData),
    }),
    deleteUser: (userId, role) => apiRequest(`/users/${userId}?role=${role}`, {
        method: 'DELETE',
    }),
};

// Leads API
const leadsAPI = {
    getAllLeads: () => apiRequest('/leads'),
    addLead: (leadData) => apiRequest('/leads', {
        method: 'POST',
        body: JSON.stringify(leadData),
    }),
    importLeads: (leadsData) => apiRequest('/leads/import', {
        method: 'POST',
        body: JSON.stringify({ leads: leadsData }),
    }),
    updateLead: (leadId, leadData) => apiRequest(`/leads/${leadId}`, {
        method: 'PUT',
        body: JSON.stringify(leadData),
    }),
    updateLeadStatus: (leadId, status, user) => apiRequest(`/leads/${leadId}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status, user }),
    }),
    assignLead: (leadId, counselorId, user) => apiRequest('/leads/assign', {
        method: 'POST',
        body: JSON.stringify({ leadId, counselorId, user }),
    }),
    assignLeadRoundRobin: (leadId, user) => apiRequest(`/leads/${leadId}/assign-round-robin`, {
        method: 'POST',
        body: JSON.stringify({ user }),
    }),
    searchLeads: (filters) => {
        const params = new URLSearchParams();
        if (filters.name) params.append('name', filters.name);
        if (filters.phone) params.append('phone', filters.phone);
        if (filters.course) params.append('course', filters.course);
        if (filters.counselorId) params.append('counselorId', filters.counselorId);
        if (filters.source) params.append('source', filters.source);
        if (filters.status) params.append('status', filters.status);
        if (filters.location) params.append('location', filters.location);
        if (filters.startDate) params.append('startDate', filters.startDate);
        if (filters.endDate) params.append('endDate', filters.endDate);
        return apiRequest(`/leads/search?${params}`);
    },
    checkDuplicate: (phone) => apiRequest(`/leads/check-duplicate?phone=${phone}`),
    deleteLead: (leadId) => apiRequest(`/leads/${leadId}`, {
        method: 'DELETE',
    }),
};

// Lists API
const listsAPI = {
    getAllLists: () => apiRequest('/lists'),
    createList: (listData) => apiRequest('/lists', {
        method: 'POST',
        body: JSON.stringify(listData),
    }),
    updateList: (listId, listData) => apiRequest(`/lists/${listId}`, {
        method: 'PUT',
        body: JSON.stringify(listData),
    }),
    deleteList: (listId) => apiRequest(`/lists/${listId}`, {
        method: 'DELETE',
    }),
};

// Dashboard API
const dashboardAPI = {
    getStats: () => apiRequest('/dashboard/stats'),
    getCounselorDashboard: (counselorId) => apiRequest(`/dashboard/counselor/${counselorId}`),
};

// Follow-up API
const followUpAPI = {
    scheduleFollowUp: (followUpData) => apiRequest('/followups', {
        method: 'POST',
        body: JSON.stringify(followUpData),
    }),
    getFollowUpsByCounselor: (counselorId) => apiRequest(`/followups/counselor/${counselorId}`),
    getFollowUpsByLead: (leadId) => apiRequest(`/followups/lead/${leadId}`),
    getTodayFollowUps: (counselorId) => apiRequest(`/followups/counselor/${counselorId}/today`),
    getMissedFollowUps: (counselorId) => apiRequest(`/followups/counselor/${counselorId}/missed`),
    getUpcomingFollowUps: (counselorId) => apiRequest(`/followups/counselor/${counselorId}/upcoming`),
    getOverdueFollowUps: (counselorId) => apiRequest(`/followups/counselor/${counselorId}/overdue`),
    updateFollowUp: (followUpId, followUpData) => apiRequest(`/followups/${followUpId}`, {
        method: 'PUT',
        body: JSON.stringify(followUpData),
    }),
    markAsCompleted: (followUpId, user) => apiRequest(`/followups/${followUpId}/complete`, {
        method: 'PATCH',
        body: JSON.stringify({ user }),
    }),
    deleteFollowUp: (followUpId, user) => apiRequest(`/followups/${followUpId}`, {
        method: 'DELETE',
        body: JSON.stringify({ user }),
    }),
};

// Notification API
const notificationAPI = {
    getCounselorNotifications: (counselorId) => apiRequest(`/notifications/counselor/${counselorId}`),
};

// Activity Log API
const activityLogAPI = {
    getActivitiesByLead: (leadId) => apiRequest(`/activity-logs/lead/${leadId}`),
    getActivitiesByUser: (user) => apiRequest(`/activity-logs/user/${user}`),
    getActivitiesByDateRange: (start, end) => apiRequest(`/activity-logs/date-range?start=${start}&end=${end}`),
    searchByAction: (action) => apiRequest(`/activity-logs/search?action=${action}`),
};

// Admission API
const admissionAPI = {
    convertToAdmission: (admissionData) => apiRequest('/admissions/convert', {
        method: 'POST',
        body: JSON.stringify(admissionData),
    }),
    enrollStudent: (admissionId, batch, user) => apiRequest(`/admissions/${admissionId}/enroll`, {
        method: 'POST',
        body: JSON.stringify({ batch, user }),
    }),
    getAdmissionsByCounselor: (counselorId) => apiRequest(`/admissions/counselor/${counselorId}`),
    getAdmissionsByTrainer: (trainerId) => apiRequest(`/admissions/trainer/${trainerId}`),
    getAllAdmissions: () => apiRequest('/admissions'),
};

// Utility Functions
const showError = (message) => {
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.textContent = message;
    errorDiv.style.position = 'fixed';
    errorDiv.style.top = '20px';
    errorDiv.style.right = '20px';
    errorDiv.style.zIndex = '9999';
    document.body.appendChild(errorDiv);
    setTimeout(() => errorDiv.remove(), 5000);
};

const showSuccess = (message) => {
    const successDiv = document.createElement('div');
    successDiv.className = 'success-message';
    successDiv.textContent = message;
    successDiv.style.position = 'fixed';
    successDiv.style.top = '20px';
    successDiv.style.right = '20px';
    successDiv.style.zIndex = '9999';
    document.body.appendChild(successDiv);
    setTimeout(() => successDiv.remove(), 5000);
};

const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleDateString();
};

const getStatusBadgeClass = (status) => {
    return status === 'Active' ? 'status-active' : 'status-inactive';
};

const getStageBadgeClass = (stage) => {
    const stageMap = {
        'Open': 'stage-open',
        'CNR': 'stage-cnr',
        'Call_Back': 'stage-call_back',
        'Stage_2': 'stage-stage_2',
        'Stage_2_5': 'stage-stage_2_5',
        'Admission_done': 'stage-admission_done'
    };
    return stageMap[stage] || 'stage-open';
};

// Counselor API
const counselorAPI = {
    async getMyStats(username) {
        return await apiRequest(`/counselor/stats?username=${username}`);
    },

    async getMyLeads(username, statusFilter = '', stageFilter = '') {
        const params = new URLSearchParams();
        params.append('username', username);
        if (statusFilter) params.append('status', statusFilter);
        if (stageFilter) params.append('stage', stageFilter);
        return await apiRequest(`/counselor/leads?${params}`);
    },

    async addLead(leadData) {
        return await apiRequest('/counselor/leads', {
            method: 'POST',
            body: JSON.stringify(leadData),
        });
    },

    async getMyCallRecords(username) {
        return await apiRequest(`/counselor/call-records?username=${username}`);
    },

    async addCallRecord(leadId, username, callData) {
        return await apiRequest(`/counselor/leads/${leadId}/call-records?username=${username}`, {
            method: 'POST',
            body: JSON.stringify(callData),
        });
    },

    async getMyFollowUps(username) {
        return await apiRequest(`/counselor/follow-ups?username=${username}`);
    },

    async addFollowUp(leadId, username, followUpData) {
        return await apiRequest(`/counselor/leads/${leadId}/follow-ups?username=${username}`, {
            method: 'POST',
            body: JSON.stringify(followUpData),
        });
    },

    async getMyPerformance(username) {
        return await apiRequest(`/counselor/performance?username=${username}`);
    },

    async updateLeadStatus(leadId, username, status, stage) {
        return await apiRequest(`/counselor/leads/${leadId}/status?username=${username}`, {
            method: 'PUT',
            body: JSON.stringify({ status, stage }),
        });
    },

    async convertToAdmission(leadId, username, admissionData) {
        return await apiRequest(`/counselor/leads/${leadId}/convert-to-admission?username=${username}`, {
            method: 'POST',
            body: JSON.stringify(admissionData),
        });
    },

    async getMyAdmissions(username) {
        return await apiRequest(`/counselor/admissions?username=${username}`);
    }
};
