// Authentication Module
const auth = {
    init() {
        this.checkAuthStatus();
        this.bindEvents();
    },

    checkAuthStatus() {
        const token = localStorage.getItem('authToken');
        const user = localStorage.getItem('currentUser');

        if (token && user) {
            authToken = token;
            currentUser = JSON.parse(user);
            this.showDashboard();
        } else {
            this.showRoleSelection();
        }
    },

    bindEvents() {
        // Role selection buttons
        const adminLoginBtn = document.getElementById('admin-login-btn');
        if (adminLoginBtn) {
            adminLoginBtn.addEventListener('click', this.showAdminLoginForm.bind(this));
        }

        const counselorLoginBtn = document.getElementById('counselor-login-btn');
        if (counselorLoginBtn) {
            counselorLoginBtn.addEventListener('click', this.showCounselorLoginForm.bind(this));
        }

        const trainerLoginBtn = document.getElementById('trainer-login-btn');
        if (trainerLoginBtn) {
            trainerLoginBtn.addEventListener('click', this.showTrainerLoginForm.bind(this));
        }

        const studentLoginBtn = document.getElementById('student-login-btn');
        if (studentLoginBtn) {
            studentLoginBtn.addEventListener('click', this.showStudentLoginForm.bind(this));
        }

        // Admin login form
        const adminLoginForm = document.getElementById('admin-login-form');
        if (adminLoginForm) {
            adminLoginForm.addEventListener('submit', this.handleAdminLogin.bind(this));
        }

        // Counselor login form
        const counselorLoginForm = document.getElementById('counselor-login-form');
        if (counselorLoginForm) {
            counselorLoginForm.addEventListener('submit', this.handleCounselorLogin.bind(this));
        }

        // Trainer login form
        const trainerLoginForm = document.getElementById('trainer-login-form');
        if (trainerLoginForm) {
            trainerLoginForm.addEventListener('submit', this.handleTrainerLogin.bind(this));
        }

        // Student login form
        const studentLoginForm = document.getElementById('student-login-form');
        if (studentLoginForm) {
            studentLoginForm.addEventListener('submit', this.handleStudentLogin.bind(this));
        }

        // Back buttons
        const backToRoleSelection = document.getElementById('back-to-role-selection');
        if (backToRoleSelection) {
            backToRoleSelection.addEventListener('click', this.showRoleSelection.bind(this));
        }

        const backToRoleSelection2 = document.getElementById('back-to-role-selection-2');
        if (backToRoleSelection2) {
            backToRoleSelection2.addEventListener('click', this.showRoleSelection.bind(this));
        }

        const backToRoleSelection3 = document.getElementById('back-to-role-selection-3');
        if (backToRoleSelection3) {
            backToRoleSelection3.addEventListener('click', this.showRoleSelection.bind(this));
        }

        const backToRoleSelection4 = document.getElementById('back-to-role-selection-4');
        if (backToRoleSelection4) {
            backToRoleSelection4.addEventListener('click', this.showRoleSelection.bind(this));
        }

        // Register form
        const registerForm = document.getElementById('register-form');
        if (registerForm) {
            registerForm.addEventListener('submit', this.handleRegister.bind(this));
        }

        // Register role selection - show/hide course field
        const registerRoleSelect = document.getElementById('register-role');
        if (registerRoleSelect) {
            registerRoleSelect.addEventListener('change', this.handleRegisterRoleChange.bind(this));
        }

        // Toggle buttons
        const showRegisterBtn = document.getElementById('show-register-btn');
        if (showRegisterBtn) {
            showRegisterBtn.addEventListener('click', this.showRegisterForm.bind(this));
        }

        const showLoginBtn = document.getElementById('show-login-btn');
        if (showLoginBtn) {
            showLoginBtn.addEventListener('click', this.showRoleSelection.bind(this));
        }

        // Logout buttons (all dashboards)
        this.bindLogoutButtons();
    },

    handleRegisterRoleChange(e) {
        const role = e.target.value;
        const courseGroup = document.getElementById('register-course-group');
        const courseInput = document.getElementById('register-course');

        if (role === 'student') {
            courseGroup.style.display = 'block';
            courseInput.required = true;
        } else {
            courseGroup.style.display = 'none';
            courseInput.required = false;
            courseInput.value = '';
        }
    },

    bindLogoutButtons() {
        // Admin dashboard logout button
        const adminLogoutBtn = document.querySelector('#dashboard #logout-btn');
        if (adminLogoutBtn) {
            adminLogoutBtn.removeEventListener('click', this.handleLogout.bind(this));
            adminLogoutBtn.addEventListener('click', this.handleLogout.bind(this));
        }

        // Counselor dashboard logout button
        const counselorLogoutBtn = document.querySelector('#counselor-dashboard #logout-btn');
        if (counselorLogoutBtn) {
            counselorLogoutBtn.removeEventListener('click', this.handleLogout.bind(this));
            counselorLogoutBtn.addEventListener('click', this.handleLogout.bind(this));
        }

        // Trainer dashboard logout button
        const trainerLogoutBtn = document.querySelector('#trainer-dashboard #logout-btn');
        if (trainerLogoutBtn) {
            trainerLogoutBtn.removeEventListener('click', this.handleLogout.bind(this));
            trainerLogoutBtn.addEventListener('click', this.handleLogout.bind(this));
        }

        // Student dashboard logout button
        const studentLogoutBtn = document.querySelector('#student-dashboard #logout-btn');
        if (studentLogoutBtn) {
            studentLogoutBtn.removeEventListener('click', this.handleLogout.bind(this));
            studentLogoutBtn.addEventListener('click', this.handleLogout.bind(this));
        }
    },

    async handleAdminLogin(e) {
        e.preventDefault();

        const username = document.getElementById('admin-username').value;
        const password = document.getElementById('admin-password').value;
        const loginBtn = document.getElementById('admin-login-submit');
        const errorDiv = document.getElementById('login-error');

        loginBtn.disabled = true;
        loginBtn.textContent = 'Logging in...';
        errorDiv.style.display = 'none';

        try {
            const response = await authAPI.login(username, password);

            console.log('Admin login response:', response); // Debug log

            if (response.success) {
                authToken = response.token;
                currentUser = response.user;

                localStorage.setItem('authToken', authToken);
                localStorage.setItem('currentUser', JSON.stringify(currentUser));
                localStorage.setItem('username', currentUser.username || currentUser.name);

                this.showDashboard();
                showSuccess('Admin login successful!');
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (error) {
            console.error('Admin login error:', error); // Debug log
            console.error('Error details:', {
                message: error.message,
                status: error.response?.status,
                data: error.response?.data
            }); // Debug log
            
            // Show appropriate error message
            let errorMessage = 'Login failed';
            if (error.message) {
                errorMessage = error.message;
            } else if (error.response?.status === 401) {
                errorMessage = 'Invalid username or password';
            } else if (error.response?.status === 403) {
                errorMessage = 'Access denied. Please check your credentials.';
            }
            
            errorDiv.textContent = errorMessage;
            errorDiv.style.display = 'block';
            errorDiv.style.color = '#d32f2f'; // Red color for errors
        } finally {
            loginBtn.disabled = false;
            loginBtn.textContent = 'Login as Admin';
        }
    },

    async handleCounselorLogin(e) {
        e.preventDefault();

        const username = document.getElementById('counselor-username').value;
        const password = document.getElementById('counselor-password').value;
        const loginBtn = document.getElementById('counselor-login-submit');
        const errorDiv = document.getElementById('counselor-login-error');

        loginBtn.disabled = true;
        loginBtn.textContent = 'Logging in...';
        errorDiv.style.display = 'none';

        console.log('=== COUNSELOR LOGIN ATTEMPT ==='); // Debug log
        console.log('Username:', username); // Debug log
        console.log('Password provided:', !!password); // Debug log

        try {
            const response = await authAPI.login(username, password);

            console.log('Counselor login response:', response); // Debug log
            console.log('Response success:', response.success); // Debug log
            console.log('Response user:', response.user); // Debug log

            if (response.success) {
                console.log('=== LOGIN SUCCESSFUL ==='); // Debug log
                authToken = response.token;
                currentUser = response.user;

                console.log('Setting currentUser to:', currentUser); // Debug log
                console.log('User role from response:', currentUser.role); // Debug log

                localStorage.setItem('authToken', authToken);
                localStorage.setItem('currentUser', JSON.stringify(currentUser));
                localStorage.setItem('username', currentUser.username || currentUser.name);

                console.log('Calling showDashboard()...'); // Debug log
                this.showDashboard();
                showSuccess('Counselor login successful!');
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (error) {
            console.error('Counselor login error:', error); // Debug log
            console.error('Error details:', {
                message: error.message,
                status: error.response?.status,
                data: error.response?.data
            }); // Debug log
            
            // Show appropriate error message
            let errorMessage = 'Login failed';
            if (error.message) {
                errorMessage = error.message;
            } else if (error.response?.status === 401) {
                errorMessage = 'Invalid username or password';
            } else if (error.response?.status === 403) {
                errorMessage = 'Access denied. Please check your credentials.';
            }
            
            errorDiv.textContent = errorMessage;
            errorDiv.style.display = 'block';
            errorDiv.style.color = '#d32f2f'; // Red color for errors
        } finally {
            loginBtn.disabled = false;
            loginBtn.textContent = 'Login as Counselor';
        }
    },

    async handleTrainerLogin(e) {
        e.preventDefault();

        const username = document.getElementById('trainer-username').value;
        const password = document.getElementById('trainer-password').value;
        const loginBtn = document.getElementById('trainer-login-submit');
        const errorDiv = document.getElementById('trainer-login-error');

        loginBtn.disabled = true;
        loginBtn.textContent = 'Logging in...';
        errorDiv.style.display = 'none';

        try {
            const response = await authAPI.login(username, password);

            if (response.success) {
                authToken = response.token;
                currentUser = response.user;

                localStorage.setItem('authToken', authToken);
                localStorage.setItem('currentUser', JSON.stringify(currentUser));
                localStorage.setItem('username', currentUser.username || currentUser.name);

                this.showDashboard();
                showSuccess('Trainer login successful!');
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (error) {
            console.error('Trainer login error:', error);
            
            let errorMessage = 'Login failed';
            if (error.message) {
                errorMessage = error.message;
            } else if (error.response?.status === 401) {
                errorMessage = 'Invalid username or password';
            }
            
            errorDiv.textContent = errorMessage;
            errorDiv.style.display = 'block';
            errorDiv.style.color = '#d32f2f';
        } finally {
            loginBtn.disabled = false;
            loginBtn.textContent = 'Login as Trainer';
        }
    },

    async handleStudentLogin(e) {
        e.preventDefault();

        const username = document.getElementById('student-username').value;
        const password = document.getElementById('student-password').value;
        const loginBtn = document.getElementById('student-login-submit');
        const errorDiv = document.getElementById('student-login-error');

        loginBtn.disabled = true;
        loginBtn.textContent = 'Logging in...';
        errorDiv.style.display = 'none';

        try {
            const response = await authAPI.login(username, password);

            if (response.success) {
                authToken = response.token;
                currentUser = response.user;

                localStorage.setItem('authToken', authToken);
                localStorage.setItem('currentUser', JSON.stringify(currentUser));
                localStorage.setItem('username', currentUser.username);

                this.showDashboard();
                showSuccess('Student login successful!');
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (error) {
            console.error('Student login error:', error);

            let errorMessage = 'Login failed';
            if (error.message) {
                errorMessage = error.message;
            } else if (error.response?.status === 401) {
                errorMessage = 'Invalid username or password';
            }

            errorDiv.textContent = errorMessage;
            errorDiv.style.display = 'block';
            errorDiv.style.color = '#d32f2f';
        } finally {
            loginBtn.disabled = false;
            loginBtn.textContent = 'Login as Student';
        }
    },

    async handleRegister(e) {
        e.preventDefault();

        const name = document.getElementById('register-name').value;
        const email = document.getElementById('register-email').value;
        const phone = document.getElementById('register-phone').value;
        const username = document.getElementById('register-username').value;
        const password = document.getElementById('register-password').value;
        const role = document.getElementById('register-role').value;
        const course = document.getElementById('register-course').value;
        const registerBtn = document.getElementById('register-btn');
        const errorDiv = document.getElementById('login-error');

        if (!role) {
            errorDiv.textContent = 'Please select a role';
            errorDiv.style.display = 'block';
            return;
        }

        if (role === 'student' && !course) {
            errorDiv.textContent = 'Please enter your course';
            errorDiv.style.display = 'block';
            return;
        }

        registerBtn.disabled = true;
        registerBtn.textContent = 'Registering...';
        errorDiv.style.display = 'none';

        try {
            const response = await authAPI.register({ name, email, phone, username, password, role, course });

            if (response.success) {
                showSuccess('Registration successful! Please login now.');
                this.showLogin();
                document.getElementById('register-form').reset();
                document.getElementById('register-course-group').style.display = 'none';
            } else {
                throw new Error(response.message);
            }
        } catch (error) {
            errorDiv.textContent = error.message;
            errorDiv.style.display = 'block';
        } finally {
            registerBtn.disabled = false;
            registerBtn.textContent = 'Register';
        }
    },

    showLoginForm() {
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-form').style.display = 'block';
        document.querySelector('.auth-toggle').style.display = 'block';
        document.getElementById('login-error').style.display = 'none';
    },

    showRegisterForm() {
        document.getElementById('role-selection').style.display = 'none';
        document.getElementById('admin-login-form').style.display = 'none';
        document.getElementById('counselor-login-form').style.display = 'none';
        document.getElementById('trainer-login-form').style.display = 'none';
        document.getElementById('student-login-form').style.display = 'none';
        document.getElementById('register-form').style.display = 'block';
        document.querySelector('.auth-toggle').style.display = 'none';
        document.getElementById('login-error').style.display = 'none';
        document.getElementById('counselor-login-error').style.display = 'none';
        document.getElementById('trainer-login-error').style.display = 'none';
        document.getElementById('student-login-error').style.display = 'none';
    },

    showRoleSelection() {
        document.getElementById('role-selection').style.display = 'block';
        document.getElementById('admin-login-form').style.display = 'none';
        document.getElementById('counselor-login-form').style.display = 'none';
        document.getElementById('trainer-login-form').style.display = 'none';
        document.getElementById('student-login-form').style.display = 'none';
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-error').style.display = 'none';
        document.getElementById('counselor-login-error').style.display = 'none';
        document.getElementById('trainer-login-error').style.display = 'none';
        document.getElementById('student-login-error').style.display = 'none';
    },

    showAdminLoginForm() {
        document.getElementById('role-selection').style.display = 'none';
        document.getElementById('admin-login-form').style.display = 'block';
        document.getElementById('counselor-login-form').style.display = 'none';
        document.getElementById('trainer-login-form').style.display = 'none';
        document.getElementById('student-login-form').style.display = 'none';
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-error').style.display = 'none';
        document.getElementById('counselor-login-error').style.display = 'none';
        document.getElementById('trainer-login-error').style.display = 'none';
        document.getElementById('student-login-error').style.display = 'none';
    },

    showCounselorLoginForm() {
        document.getElementById('role-selection').style.display = 'none';
        document.getElementById('admin-login-form').style.display = 'none';
        document.getElementById('counselor-login-form').style.display = 'block';
        document.getElementById('trainer-login-form').style.display = 'none';
        document.getElementById('student-login-form').style.display = 'none';
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-error').style.display = 'none';
        document.getElementById('counselor-login-error').style.display = 'none';
        document.getElementById('trainer-login-error').style.display = 'none';
        document.getElementById('student-login-error').style.display = 'none';
    },

    showTrainerLoginForm() {
        document.getElementById('role-selection').style.display = 'none';
        document.getElementById('admin-login-form').style.display = 'none';
        document.getElementById('counselor-login-form').style.display = 'none';
        document.getElementById('trainer-login-form').style.display = 'block';
        document.getElementById('student-login-form').style.display = 'none';
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-error').style.display = 'none';
        document.getElementById('counselor-login-error').style.display = 'none';
        document.getElementById('trainer-login-error').style.display = 'none';
        document.getElementById('student-login-error').style.display = 'none';
    },

    showStudentLoginForm() {
        document.getElementById('role-selection').style.display = 'none';
        document.getElementById('admin-login-form').style.display = 'none';
        document.getElementById('counselor-login-form').style.display = 'none';
        document.getElementById('trainer-login-form').style.display = 'none';
        document.getElementById('student-login-form').style.display = 'block';
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-error').style.display = 'none';
        document.getElementById('counselor-login-error').style.display = 'none';
        document.getElementById('trainer-login-error').style.display = 'none';
        document.getElementById('student-login-error').style.display = 'none';
    },

    showLogin() {
        document.getElementById('login-container').style.display = 'flex';
        document.getElementById('dashboard').style.display = 'none';
        document.getElementById('counselor-dashboard').style.display = 'none';
        document.getElementById('trainer-dashboard').style.display = 'none';
        document.getElementById('student-dashboard').style.display = 'none';
        this.showRoleSelection();
    },

    handleLogout() {
        authToken = null;
        currentUser = null;
        localStorage.removeItem('authToken');
        localStorage.removeItem('currentUser');
        this.showLogin();
        showSuccess('Logged out successfully!');
    },

    showLogin() {
        document.getElementById('login-container').style.display = 'flex';
        document.getElementById('dashboard').style.display = 'none';
    },

    showDashboard() {
        console.log('=== SHOWDASHBOARD CALLED ==='); // Debug log
        document.getElementById('login-container').style.display = 'none';

        // Get user role and display name
        console.log('showDashboard called, currentUser:', currentUser); // Debug log
        console.log('currentUser.type:', typeof currentUser); // Debug log
        console.log('currentUser keys:', currentUser ? Object.keys(currentUser) : 'null'); // Debug log

        let displayName = 'User'; // Default fallback
        let userRole = 'admin'; // Default role

        if (currentUser && currentUser.name) {
            console.log('Using currentUser.name:', currentUser.name); // Debug log
            displayName = currentUser.name;
        } else if (currentUser && currentUser.username) {
            console.log('Using currentUser.username:', currentUser.username); // Debug log
            displayName = currentUser.username;
        } else if (currentUser && currentUser.email) {
            console.log('Using currentUser.email:', currentUser.email); // Debug log
            displayName = currentUser.email;
        } else {
            // Try to get from localStorage as last resort
            const storedUser = localStorage.getItem('currentUser');
            if (storedUser) {
                try {
                    const parsedUser = JSON.parse(storedUser);
                    displayName = parsedUser.name || parsedUser.username || parsedUser.email || 'User';
                    userRole = parsedUser.role || 'admin';
                    console.log('Using stored user data:', displayName, 'role:', userRole); // Debug log
                } catch (e) {
                    console.log('Failed to parse stored user'); // Debug log
                }
            }
        }

        // Route based on user role
        if (currentUser && currentUser.role) {
            userRole = currentUser.role.toLowerCase();
        }

        console.log('=== ROUTING DECISION ==='); // Debug log
        console.log('User role:', userRole); // Debug log
        console.log('Current user object:', currentUser); // Debug log

        if (userRole === 'counselor') {
            console.log('=== SHOWING COUNSELOR DASHBOARD ==='); // Debug log

            // Check if counselor dashboard element exists
            const counselorDashboardElement = document.getElementById('counselor-dashboard');
            console.log('Counselor dashboard element:', counselorDashboardElement); // Debug log

            if (counselorDashboardElement) {
                console.log('Counselor dashboard element found, showing it'); // Debug log
                // Show counselor dashboard
                document.getElementById('dashboard').style.display = 'none';
                document.getElementById('trainer-dashboard').style.display = 'none';
                document.getElementById('student-dashboard').style.display = 'none';
                document.getElementById('counselor-dashboard').style.display = 'flex';
                document.getElementById('counselor-user-name').textContent = `Welcome, ${displayName}`;
                console.log('Showing counselor dashboard for:', displayName); // Debug log

                // Initialize counselor dashboard
                try {
                    counselorDashboard.init();
                    console.log('Counselor dashboard initialized successfully'); // Debug log
                } catch (error) {
                    console.error('Error initializing counselor dashboard:', error); // Debug log
                }
            } else {
                console.log('Counselor dashboard element NOT found!'); // Debug log
                alert('Counselor dashboard element not found! Please refresh the page.');
            }
        } else if (userRole === 'trainer') {
            console.log('=== SHOWING TRAINER DASHBOARD ==='); // Debug log

            // Check if trainer dashboard element exists
            const trainerDashboardElement = document.getElementById('trainer-dashboard');
            console.log('Trainer dashboard element:', trainerDashboardElement); // Debug log

            if (trainerDashboardElement) {
                console.log('Trainer dashboard element found, showing it'); // Debug log
                // Show trainer dashboard
                document.getElementById('dashboard').style.display = 'none';
                document.getElementById('counselor-dashboard').style.display = 'none';
                document.getElementById('student-dashboard').style.display = 'none';
                document.getElementById('trainer-dashboard').style.display = 'flex';
                document.getElementById('trainer-user-name').textContent = `Welcome, ${displayName}`;
                console.log('Showing trainer dashboard for:', displayName); // Debug log

                // Initialize trainer dashboard
                try {
                    trainerDashboard.init();
                    console.log('Trainer dashboard initialized successfully'); // Debug log
                } catch (error) {
                    console.error('Error initializing trainer dashboard:', error); // Debug log
                }
            } else {
                console.log('Trainer dashboard element NOT found!'); // Debug log
                alert('Trainer dashboard element not found! Please refresh the page.');
            }
        } else if (userRole === 'student') {
            console.log('=== SHOWING STUDENT DASHBOARD ==='); // Debug log

            // Check if student dashboard element exists
            const studentDashboardElement = document.getElementById('student-dashboard');
            console.log('Student dashboard element:', studentDashboardElement); // Debug log

            if (studentDashboardElement) {
                console.log('Student dashboard element found, showing it'); // Debug log
                // Show student dashboard
                document.getElementById('dashboard').style.display = 'none';
                document.getElementById('counselor-dashboard').style.display = 'none';
                document.getElementById('trainer-dashboard').style.display = 'none';
                document.getElementById('student-dashboard').style.display = 'flex';
                document.getElementById('student-user-name').textContent = `Welcome, ${displayName}`;
                console.log('Showing student dashboard for:', displayName); // Debug log

                // Initialize student dashboard
                try {
                    studentDashboard.init();
                    console.log('Student dashboard initialized successfully'); // Debug log
                } catch (error) {
                    console.error('Error initializing student dashboard:', error); // Debug log
                }
            } else {
                console.log('Student dashboard element NOT found!'); // Debug log
                alert('Student dashboard element not found! Please refresh the page.');
            }
        } else {
            console.log('=== SHOWING ADMIN DASHBOARD ==='); // Debug log
            // Show admin dashboard
            document.getElementById('counselor-dashboard').style.display = 'none';
            document.getElementById('trainer-dashboard').style.display = 'none';
            document.getElementById('student-dashboard').style.display = 'none';
            document.getElementById('dashboard').style.display = 'flex';
            document.getElementById('admin-user-name').textContent = `Welcome, ${displayName}`;
            console.log('Showing admin dashboard for:', displayName); // Debug log
            dashboard.init();
            // Rebind logout buttons after dashboard is loaded
            setTimeout(() => this.bindLogoutButtons(), 100);
        }
    }
};
