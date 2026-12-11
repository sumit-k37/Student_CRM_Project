// Lists Management Module
const lists = {
    init() {
        console.log('=== LISTS MODULE INIT CALLED ===');
        this.bindModalEvents();
    },

    bindModalEvents() {
        // List modal
        const listModal = document.getElementById('list-modal');
        const listModalClose = document.getElementById('list-modal-close');
        const listForm = document.getElementById('list-form');

        if (listModalClose) {
            listModalClose.addEventListener('click', () => this.hideListModal());
        }

        if (listForm) {
            listForm.addEventListener('submit', this.handleListSubmit.bind(this));
        }

        // Close modal when clicking outside
        window.addEventListener('click', (e) => {
            if (e.target === listModal) {
                this.hideListModal();
            }
        });
    },

    async loadLists() {
        try {
            const response = await listsAPI.getAllLists();
            if (response.success) {
                this.renderLists(response.lists);
            }
        } catch (error) {
            console.error('Error loading lists:', error);
            showError('Failed to load lists');
        }
    },

    renderLists(lists) {
        const tbody = document.getElementById('lists-tbody');
        tbody.innerHTML = '';

        lists.forEach(list => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${list.name}</td>
                <td>${list.source}</td>
                <td>${list.totalLeads}</td>
                <td>${list.description || 'N/A'}</td>
                <td>${formatDate(list.createdDate)}</td>
                <td>
                    <button class="btn-sm" onclick="lists.editList(${list.id})">Edit</button>
                    <button class="btn-sm btn-danger" onclick="lists.deleteList(${list.id})">Delete</button>
                </td>
            `;
            tbody.appendChild(row);
        });
    },

    showAddListModal() {
        document.getElementById('list-modal-title').textContent = 'Create New List';
        document.getElementById('list-id').value = '';
        document.getElementById('list-form').reset();
        document.getElementById('list-modal').style.display = 'flex';
    },

    editList(listId) {
        // Find list and populate form
        const rows = document.querySelectorAll('#lists-tbody tr');
        rows.forEach(row => {
            const cells = row.querySelectorAll('td');
            if (cells[5] && cells[5].textContent.includes(`lists.editList(${listId})`)) {
                document.getElementById('list-modal-title').textContent = 'Edit List';
                document.getElementById('list-id').value = listId;
                document.getElementById('list-name').value = cells[0].textContent;
                document.getElementById('list-source').value = cells[1].textContent;
                document.getElementById('list-description').value = cells[3].textContent === 'N/A' ? '' : cells[3].textContent;
                document.getElementById('list-modal').style.display = 'flex';
            }
        });
    },

    hideListModal() {
        document.getElementById('list-modal').style.display = 'none';
    },

    async handleListSubmit(e) {
        e.preventDefault();

        console.log('handleListSubmit called');

        const listId = document.getElementById('list-id').value;
        const listData = {
            name: document.getElementById('list-name').value,
            source: document.getElementById('list-source').value,
            description: document.getElementById('list-description').value,
        };

        console.log('List Data:', listData);

        try {
            if (listId) {
                // Update list
                const response = await listsAPI.updateList(listId, listData);
                console.log('Update Response:', response);
                showSuccess('List updated successfully! ✓');
            } else {
                // Create new list
                const response = await listsAPI.createList(listData);
                console.log('Create Response:', response);
                showSuccess('List created successfully! ✓');
            }

            this.hideListModal();
            this.loadLists();
        } catch (error) {
            console.error('Error handling list:', error);
            showError('Error: ' + error.message);
        }
    },

    async deleteList(listId) {
        if (confirm('Are you sure you want to delete this list?')) {
            try {
                await listsAPI.deleteList(listId);
                showSuccess('List deleted successfully!');
                this.loadLists();
            } catch (error) {
                showError(error.message);
            }
        }
    }
};
