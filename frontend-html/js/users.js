// Users Management Module
const users = {
    init() {
        console.log('=== USERS MODULE INIT CALLED ===');
        this.bindModalEvents();
    },

    bindModalEvents() {
        // User modal
        const userModal = document.getElementById('user-modal');
        const userModalClose = document.getElementById('user-modal-close');
        const userForm = document.getElementById('user-form');
        const userRoleSelect = document.getElementById('user-role');

        if (userModalClose) {
            userModalClose.addEventListener('click', () => this.hideUserModal());
        }

        if (userForm) {
            userForm.addEventListener('submit', this.handleUserSubmit.bind(this));
        }

        if (userRoleSelect) {
            userRoleSelect.addEventListener('change', this.handleRoleChange.bind(this));
        }

        // Close modal when clicking outside
        window.addEventListener('click', (e) => {
            if (e.target === userModal) {
                this.hideUserModal();
            }
        });
    },

    handleRoleChange(e) {
        const role = e.target.value;
        const courseGroup = document.getElementById('user-course-group');

        if (role === 'student') {
            courseGroup.style.display = 'block';
            document.getElementById('user-course').required = true;
        } else {
            courseGroup.style.display = 'none';
            document.getElementById('user-course').required = false;
            document.getElementById('user-course').value = '';
        }
    },

    async loadUsers() {
        try {
            console.log('[Users] Loading all users...');
            const response = await usersAPI.getAllUsers();
            console.log('[Users] Response:', response);
            
            if (response.success && response.users) {
                console.log('[Users] Rendering', response.users.length, 'users');
                this.renderUsers(response.users);
            } else {
                console.warn('[Users] Invalid response format');
                this.renderUsers([]);
            }
        } catch (error) {
            console.error('[Users] Error loading users:', error);
            showError('Failed to load users: ' + error.message);
            this.renderUsers([]);
        }
    },

    renderUsers(users) {
        const tbody = document.getElementById('users-tbody');
        tbody.innerHTML = '';

        users.forEach(user => {
            const row = document.createElement('tr');
            row.dataset.userId = user.id;
            row.dataset.userRole = user.role;
            row.innerHTML = `
                <td>${user.name}</td>
                <td>${user.email}</td>
                <td>${user.phone}</td>
                <td>${user.role}</td>
                <td><span class="status-badge ${getStatusBadgeClass(user.status)}">${user.status}</span></td>
                <td>${user.assignedLeadsCount || 0}</td>
                <td>
                    <button class="btn-sm" onclick="users.viewUser(${user.id}, '${user.role}')">View</button>
                    <button class="btn-sm" onclick="users.editUser(${user.id}, '${user.role}')">Edit</button>
                    <button class="btn-sm btn-danger" onclick="users.deleteUser(${user.id}, '${user.role}')">Delete</button>
                </td>
            `;
            tbody.appendChild(row);
        });
    },

    showAddUserModal() {
        document.getElementById('user-modal-title').textContent = 'Add New User';
        document.getElementById('user-id').value = '';
        document.getElementById('user-form').reset();
        document.getElementById('user-course-group').style.display = 'none';
        document.getElementById('user-course').required = false;
        document.getElementById('user-modal').style.display = 'flex';
    },

    editUser(userId, role) {
        // Find user and populate form
        const rows = document.querySelectorAll('#users-tbody tr');
        rows.forEach(row => {
            if (row.dataset.userId == userId) {
                const cells = row.querySelectorAll('td');
                document.getElementById('user-modal-title').textContent = 'Edit User';
                document.getElementById('user-id').value = userId;
                document.getElementById('user-name').value = cells[0].textContent;
                document.getElementById('user-email').value = cells[1].textContent;
                document.getElementById('user-phone').value = cells[2].textContent;
                document.getElementById('user-role').value = role;
                document.getElementById('user-status').value = cells[4].textContent.trim();

                // Show course field if student
                if (role === 'student') {
                    document.getElementById('user-course-group').style.display = 'block';
                    document.getElementById('user-course').required = true;
                } else {
                    document.getElementById('user-course-group').style.display = 'none';
                    document.getElementById('user-course').required = false;
                }

                document.getElementById('user-modal').style.display = 'flex';
            }
        });
    },

    hideUserModal() {
        document.getElementById('user-modal').style.display = 'none';
    },

    async handleUserSubmit(e) {
        e.preventDefault();

        console.log('handleUserSubmit called');

        const userId = document.getElementById('user-id').value;
        const userData = {
            name: document.getElementById('user-name').value,
            email: document.getElementById('user-email').value,
            phone: document.getElementById('user-phone').value,
            username: document.getElementById('user-username').value,
            password: document.getElementById('user-password').value,
            role: document.getElementById('user-role').value,
            status: document.getElementById('user-status').value,
        };

        console.log('User Data:', userData);

        // Add course if student
        if (userData.role === 'student') {
            userData.course = document.getElementById('user-course').value;
        }

        try {
            if (userId) {
                // Update user
                const response = await usersAPI.updateUser(userId, userData);
                console.log('Update Response:', response);
                showSuccess('User updated successfully! ✓');
            } else {
                // Add new user
                const response = await usersAPI.addUser(userData);
                console.log('Add Response:', response);
                showSuccess('User added successfully! ✓');
            }

            this.hideUserModal();
            this.loadUsers();
        } catch (error) {
            console.error('Error handling user:', error);
            showError('Error: ' + error.message);
        }
    },

    async deleteUser(userId, role) {
        if (confirm('Are you sure you want to delete this user?')) {
            try {
                await usersAPI.deleteUser(userId, role);
                showSuccess('User deleted successfully!');
                this.loadUsers();
            } catch (error) {
                showError(error.message);
            }
        }
    },

    viewUser(userId, role) {
        // Find user and show details
        const rows = document.querySelectorAll('#users-tbody tr');
        rows.forEach(row => {
            if (row.dataset.userId == userId) {
                const cells = row.querySelectorAll('td');
                const userDetails = `
                    <strong>Name:</strong> ${cells[0].textContent}
                    <strong>Email:</strong> ${cells[1].textContent}
                    <strong>Phone:</strong> ${cells[2].textContent}
                    <strong>Role:</strong> ${cells[3].textContent}
                    <strong>Status:</strong> ${cells[4].textContent}
                    <strong>Assigned Leads/Students:</strong> ${cells[5].textContent}
                `;
                alert(userDetails.replace(/</g, '<').replace(/>/g, '>').replace(/strong>/g, 'strong>\n'));
            }
        });
    }
};
