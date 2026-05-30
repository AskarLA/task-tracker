// Global State
let projects = [];
let users = [];
let tasks = [];
let selectedProjectId = '';
let selectedTaskIdForAssign = null;

// DOM Elements
const projectSelect = document.getElementById('project-select');
const sortSelect = document.getElementById('sort-select');
const containerTodo = document.getElementById('container-todo');
const containerProgress = document.getElementById('container-progress');
const containerDone = document.getElementById('container-done');

const countTodo = document.getElementById('count-todo');
const countProgress = document.getElementById('count-progress');
const countDone = document.getElementById('count-done');

// Init
document.addEventListener('DOMContentLoaded', () => {
    initApp();
    setupListeners();
});

async function initApp() {
    await fetchProjects();
    await fetchUsers();

    if (projects.length > 0) {
        selectedProjectId = projects[0].id;
        projectSelect.value = selectedProjectId;
    }
    populateDropdowns();
    await loadTasks();
}

function setupListeners() {
    projectSelect.addEventListener('change', async (e) => {
        selectedProjectId = e.target.value;
        await loadTasks();
    });
}

// Fetch APIs
async function fetchProjects() {
    try {
        const res = await fetch('/api/projects');
        if (res.ok) projects = await res.json();
    } catch (e) {
        showToast('Error loading projects', true);
    }
}

async function fetchUsers() {
    try {
        const res = await fetch('/api/users');
        if (res.ok) users = await res.json();
    } catch (e) {
        showToast('Error loading users', true);
    }
}

async function loadTasks() {
    if (!selectedProjectId) {
        renderTasks([]);
        return;
    }

    const sortBy = sortSelect.value;
    let url = `/api/tasks/project/${selectedProjectId}`;
    if (sortBy) {
        url += `?sortBy=${sortBy}`;
    }

    try {
        const res = await fetch(url);
        if (res.ok) {
            tasks = await res.json();
            renderTasks(tasks);
        }
    } catch (e) {
        showToast('Error loading tasks', true);
    }
}

// Dropdowns
function populateDropdowns() {
    projectSelect.innerHTML = projects.map(p => `<option value="${p.id}">${p.name} (${p.projectKey})</option>`).join('');
    if (projects.length === 0) {
        projectSelect.innerHTML = '<option value="">No projects available</option>';
    }

    // Modal Dropdowns
    const taskProject = document.getElementById('task-project');
    taskProject.innerHTML = '<option value="">Select Project</option>' + 
        projects.map(p => `<option value="${p.id}">${p.name}</option>`).join('');

    const taskAssignee = document.getElementById('task-assignee');
    taskAssignee.innerHTML = '<option value="">Unassigned</option>' + 
        users.map(u => `<option value="${u.id}">${u.username}</option>`).join('');

    const assignUser = document.getElementById('assign-user-select');
    assignUser.innerHTML = '<option value="">Unassigned</option>' + 
        users.map(u => `<option value="${u.id}">${u.username}</option>`).join('');
}

// Render Board
function renderTasks(taskList) {
    containerTodo.innerHTML = '';
    containerProgress.innerHTML = '';
    containerDone.innerHTML = '';

    let todo = 0, progress = 0, done = 0;

    taskList.forEach(task => {
        const card = createTaskCard(task);
        if (task.status === 'TODO') {
            containerTodo.appendChild(card);
            todo++;
        } else if (task.status === 'IN_PROGRESS') {
            containerProgress.appendChild(card);
            progress++;
        } else if (task.status === 'DONE') {
            containerDone.appendChild(card);
            done++;
        }
    });

    countTodo.textContent = todo;
    countProgress.textContent = progress;
    countDone.textContent = done;
}

function createTaskCard(task) {
    const card = document.createElement('div');
    card.className = 'task-card';

    const project = projects.find(p => p.id === task.projectId);
    const keyPrefix = project ? project.projectKey : 'TASK';
    const taskKey = `${keyPrefix}-${task.id}`;

    const assignee = users.find(u => u.id === task.assigneeId);
    const assigneeName = assignee ? assignee.username : 'Unassigned';
    const initials = assigneeName.split('_').map(n => n[0]).join('').toUpperCase().substring(0, 2);

    card.innerHTML = `
        <div class="card-header">
            <span class="task-key">${taskKey}</span>
            <span class="badge badge-${task.priority.toLowerCase()}">${task.priority}</span>
        </div>
        <h3>${escapeHtml(task.title)}</h3>
        <p>${escapeHtml(task.description || 'No description.')}</p>
        ${task.dueDate ? `<div class="task-due-date">Due: ${task.dueDate}</div>` : ''}
        <div class="card-footer">
            <div class="assignee-avatar" onclick="openAssignModal(${task.id}, ${task.assigneeId || 'null'})" title="Click to assign">
                <div class="avatar-circle">${initials}</div>
                <span>${assigneeName}</span>
            </div>
            <div class="card-actions">
                <button class="btn-action-sm btn-delete-card" onclick="deleteTask(${task.id})">Delete</button>
                ${task.status !== 'DONE' ? `<button class="btn-action-sm" onclick="advanceTask(${task.id})">Advance &rarr;</button>` : ''}
            </div>
        </div>
    `;

    return card;
}

// Action triggers
async function advanceTask(taskId) {
    try {
        const res = await fetch(`/api/tasks/${taskId}/advance`, { method: 'PATCH' });
        if (res.ok) {
            showToast('Task advanced');
            await loadTasks();
        } else {
            showToast('Failed to advance task', true);
        }
    } catch (e) {
        showToast('Connection error', true);
    }
}

async function deleteTask(taskId) {
    if (!confirm('Are you sure you want to delete this task?')) return;
    try {
        const res = await fetch(`/api/tasks/${taskId}`, { method: 'DELETE' });
        if (res.ok) {
            showToast('Task deleted');
            await loadTasks();
        } else {
            showToast('Failed to delete task', true);
        }
    } catch (e) {
        showToast('Connection error', true);
    }
}

// Form Handlers
async function handleCreateProject(e) {
    e.preventDefault();
    const name = document.getElementById('project-name').value;
    const projectKey = document.getElementById('project-key').value.toUpperCase();
    const description = document.getElementById('project-desc').value;

    try {
        const res = await fetch('/api/projects', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, description, projectKey })
        });
        if (res.ok) {
            showToast('Project created successfully');
            closeModal('project-modal');
            document.getElementById('create-project-form').reset();
            await initApp();
        } else {
            const err = await res.json();
            showToast(err.message || 'Failed to create project', true);
        }
    } catch (e) {
        showToast('Connection error', true);
    }
}

async function handleCreateUser(e) {
    e.preventDefault();
    const username = document.getElementById('user-username').value;
    const email = document.getElementById('user-email').value;
    const role = document.getElementById('user-role').value;

    try {
        const res = await fetch('/api/users', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, role })
        });
        if (res.ok) {
            showToast('User created successfully');
            closeModal('user-modal');
            document.getElementById('create-user-form').reset();
            await initApp();
        } else {
            const err = await res.json();
            showToast(err.message || 'Failed to create user', true);
        }
    } catch (e) {
        showToast('Connection error', true);
    }
}

async function handleCreateTask(e) {
    e.preventDefault();
    const title = document.getElementById('task-title').value;
    const description = document.getElementById('task-desc').value;
    const projectId = document.getElementById('task-project').value;
    const priority = document.getElementById('task-priority').value;
    const dueDateStr = document.getElementById('task-due').value;
    const assigneeIdStr = document.getElementById('task-assignee').value;

    const payload = {
        title,
        description,
        priority,
        projectId: parseInt(projectId)
    };
    if (dueDateStr) payload.dueDate = dueDateStr;
    if (assigneeIdStr) payload.assigneeId = parseInt(assigneeIdStr);

    try {
        const res = await fetch('/api/tasks', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        if (res.ok) {
            showToast('Task created successfully');
            closeModal('task-modal');
            document.getElementById('create-task-form').reset();
            await loadTasks();
        } else {
            const err = await res.json();
            showToast(err.message || 'Failed to create task', true);
        }
    } catch (e) {
        showToast('Connection error', true);
    }
}

// Assignment Modal
function openAssignModal(taskId, currentAssigneeId) {
    selectedTaskIdForAssign = taskId;
    document.getElementById('assign-task-id').value = taskId;
    document.getElementById('assign-user-select').value = currentAssigneeId || '';
    openModal('assign-modal');
}

async function handleAssignTask(e) {
    e.preventDefault();
    const taskId = selectedTaskIdForAssign;
    const userId = document.getElementById('assign-user-select').value;
    
    if (!taskId || !userId) {
        showToast('Please select a user', true);
        return;
    }

    try {
        const res = await fetch(`/api/tasks/${taskId}/assign/${userId}`, { method: 'PATCH' });
        if (res.ok) {
            showToast('Task assigned');
            closeModal('assign-modal');
            await loadTasks();
        } else {
            showToast('Failed to assign task', true);
        }
    } catch (e) {
        showToast('Connection error', true);
    }
}

// Modal Helpers
function openModal(id) {
    document.getElementById(id).classList.add('active');
}

function closeModal(id) {
    document.getElementById(id).classList.remove('active');
}

// Toast
function showToast(message, isError = false) {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    if (isError) {
        toast.classList.add('error');
    } else {
        toast.classList.remove('error');
    }
    toast.classList.add('active');
    setTimeout(() => {
        toast.classList.remove('active');
    }, 3000);
}

function escapeHtml(str) {
    if (!str) return '';
    return str
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}
