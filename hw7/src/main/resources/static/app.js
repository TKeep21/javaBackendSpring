const state = {
    me: null,
    chats: [],
    contacts: [],
    reports: [],
    selectedChatId: null,
    editingChatId: null,
    editingContactId: null
};

const ui = {
    viewChats: document.getElementById('view-chats'),
    viewContacts: document.getElementById('view-contacts'),
    viewReports: document.getElementById('view-reports'),
    goChats: document.getElementById('goChats'),
    goContacts: document.getElementById('goContacts'),
    goReports: document.getElementById('goReports'),
    status: document.getElementById('status'),
    chatsTableBody: document.querySelector('#chatsTable tbody'),
    contactsTableBody: document.querySelector('#contactsTable tbody'),
    reportsTableBody: document.querySelector('#reportsTable tbody'),
    chatForm: document.getElementById('chatForm'),
    chatFormTitle: document.getElementById('chatFormTitle'),
    chatTitle: document.getElementById('chatTitle'),
    chatDescription: document.getElementById('chatDescription'),
    chatOwner: document.getElementById('chatOwner'),
    chatCancelEdit: document.getElementById('chatCancelEdit'),
    contactForm: document.getElementById('contactForm'),
    contactFormTitle: document.getElementById('contactFormTitle'),
    contactName: document.getElementById('contactName'),
    contactEmail: document.getElementById('contactEmail'),
    contactPhone: document.getElementById('contactPhone'),
    contactUsername: document.getElementById('contactUsername'),
    contactPassword: document.getElementById('contactPassword'),
    contactAdmin: document.getElementById('contactAdmin'),
    contactCancelEdit: document.getElementById('contactCancelEdit'),
    chatWorkspace: document.getElementById('chatWorkspace'),
    chatWorkspaceTitle: document.getElementById('chatWorkspaceTitle'),
    participantForm: document.getElementById('participantForm'),
    participantContactId: document.getElementById('participantContactId'),
    participantsList: document.getElementById('participantsList'),
    messageForm: document.getElementById('messageForm'),
    messageContent: document.getElementById('messageContent'),
    messagesList: document.getElementById('messagesList'),
    reportForm: document.getElementById('reportForm'),
    reportPeriodStart: document.getElementById('reportPeriodStart'),
    reportPeriodEnd: document.getElementById('reportPeriodEnd')
};

const apiBaseUrl = window.location.protocol === 'file:' ? 'http://localhost:8080' : '';

function showStatus(message, isError = false) {
    ui.status.textContent = message;
    ui.status.style.background = isError ? '#b00020' : '#202124';
    ui.status.classList.add('show');
    setTimeout(() => ui.status.classList.remove('show'), 2500);
}

async function api(path, options = {}) {
    let response;
    try {
        response = await fetch(`${apiBaseUrl}${path}`, {
            headers: { 'Content-Type': 'application/json' },
            ...options
        });
    } catch (error) {
        throw new Error('Не удалось выполнить запрос. Проверь, что приложение запущено на http://localhost:8080 и Kafka поднята через docker compose.');
    }
    if (!response.ok) {
        if (response.status === 401) {
            window.location.href = '/login';
            return null;
        }
        let errorMessage = `HTTP ${response.status}`;
        try {
            const payload = await response.json();
            errorMessage = payload.message || errorMessage;
        } catch (_) {
        }
        throw new Error(errorMessage);
    }
    if (response.status === 204) {
        return null;
    }
    const contentType = response.headers.get('content-type') || '';
    return contentType.includes('application/json') ? response.json() : null;
}

function showView(viewName) {
    if ((viewName === 'contacts' || viewName === 'reports') && !state.me?.admin) {
        showStatus('Раздел доступен только администраторам', true);
        return;
    }
    ui.viewChats.classList.remove('active');
    ui.viewContacts.classList.remove('active');
    ui.viewReports.classList.remove('active');
    if (viewName === 'contacts') {
        ui.viewContacts.classList.add('active');
    } else if (viewName === 'reports') {
        ui.viewReports.classList.add('active');
        loadReports().catch(error => showStatus(error.message, true));
    } else {
        ui.viewChats.classList.add('active');
    }
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function fillContactSelect(select, selectedValue) {
    select.innerHTML = '';
    if (!state.contacts.length && state.me?.contactId) {
        const option = document.createElement('option');
        option.value = String(state.me.contactId);
        option.textContent = `${state.me.username} (#${state.me.contactId})`;
        option.selected = true;
        select.appendChild(option);
        return;
    }
    for (const contact of state.contacts) {
        const option = document.createElement('option');
        option.value = String(contact.id);
        option.textContent = `${contact.name} (#${contact.id})`;
        if (selectedValue && contact.id === selectedValue) {
            option.selected = true;
        }
        select.appendChild(option);
    }
}

async function loadContacts() {
    if (!state.me?.admin) {
        fillContactSelect(ui.chatOwner, state.me?.contactId);
        ui.participantContactId.innerHTML = '';
        return;
    }
    state.contacts = await api('/api/contacts');
    renderContacts();
    fillContactSelect(ui.chatOwner);
    fillContactSelect(ui.participantContactId);
}

function renderContacts() {
    ui.contactsTableBody.innerHTML = '';
    for (const contact of state.contacts) {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${contact.id}</td>
            <td>${contact.name}</td>
            <td>${contact.email}</td>
            <td>${contact.phone}</td>
            <td>${escapeHtml(contact.username || '')}</td>
            <td>${escapeHtml((contact.roles || []).join(', '))}</td>
            <td>
                <button type="button" data-action="edit-contact" data-id="${contact.id}">Редактировать</button>
                <button type="button" data-action="delete-contact" data-id="${contact.id}">Удалить</button>
            </td>
        `;
        ui.contactsTableBody.appendChild(row);
    }
}

async function loadChats() {
    state.chats = await api('/api/chats');
    renderChats();
}

function renderChats() {
    ui.chatsTableBody.innerHTML = '';
    for (const chat of state.chats) {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${chat.id}</td>
            <td>${chat.title}</td>
            <td>${chat.ownerName}</td>
            <td>${chat.participantsCount}</td>
            <td>
                <button type="button" data-action="open-chat" data-id="${chat.id}">Открыть</button>
                <button type="button" data-action="edit-chat" data-id="${chat.id}">Редактировать</button>
                <button type="button" data-action="delete-chat" data-id="${chat.id}">Удалить</button>
            </td>
        `;
        ui.chatsTableBody.appendChild(row);
    }
}

async function loadReports() {
    if (!state.me?.admin) {
        state.reports = [];
        renderReports();
        return;
    }
    state.reports = await api('/api/reports');
    renderReports();
}

function renderReports() {
    ui.reportsTableBody.innerHTML = '';
    for (const report of state.reports) {
        const updatedAt = (report.updatedAt || '').replace('T', ' ');
        const body = report.body
            ? `<details><summary>Тело отчета</summary><pre>${escapeHtml(report.body)}</pre></details>`
            : '';
        const error = report.errorMessage
            ? `<div class="error-text">${escapeHtml(report.errorMessage)}</div>`
            : '';
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${report.id}</td>
            <td>${report.periodStart} - ${report.periodEnd}</td>
            <td><span class="status-pill">${escapeHtml(report.status)}</span>${error}${body}</td>
            <td>${updatedAt}</td>
            <td>
                <button type="button" data-action="delete-report" data-id="${report.id}">Удалить</button>
            </td>
        `;
        ui.reportsTableBody.appendChild(row);
    }
}

function resetChatForm() {
    state.editingChatId = null;
    ui.chatFormTitle.textContent = 'Создать чат';
    ui.chatForm.reset();
    fillContactSelect(ui.chatOwner);
}

function resetContactForm() {
    state.editingContactId = null;
    ui.contactFormTitle.textContent = 'Создать контакт';
    ui.contactForm.reset();
    ui.contactPassword.required = true;
}

async function openChat(chatId) {
    state.selectedChatId = chatId;
    const chat = state.chats.find(item => item.id === chatId);
    ui.chatWorkspaceTitle.textContent = `Чат: ${chat ? chat.title : chatId}`;
    ui.chatWorkspace.classList.remove('hidden');
    await Promise.all([loadParticipants(chatId), loadMessages(chatId)]);
}

async function loadParticipants(chatId) {
    const participants = await api(`/api/chats/${chatId}/participants`);
    ui.participantsList.innerHTML = '';
    for (const participant of participants) {
        const li = document.createElement('li');
        li.innerHTML = `
            <strong>${participant.name}</strong> (${participant.email})
            <button type="button" data-action="remove-participant" data-id="${participant.id}">Удалить из чата</button>
        `;
        ui.participantsList.appendChild(li);
    }
}

async function loadMessages(chatId) {
    const messages = await api(`/api/chats/${chatId}/messages`);
    ui.messagesList.innerHTML = '';
    for (const message of messages) {
        const li = document.createElement('li');
        const createdAt = (message.createdAt || '').replace('T', ' ');
        li.innerHTML = `
            <div><strong>${message.authorName}</strong> <small>${createdAt}</small></div>
            <div>${message.content}</div>
            <div class="actions">
                <button type="button" data-action="edit-message" data-id="${message.id}">Редактировать</button>
                <button type="button" data-action="delete-message" data-id="${message.id}">Удалить</button>
            </div>
        `;
        ui.messagesList.appendChild(li);
    }
}

async function init() {
    state.me = await api('/api/me');
    if (!state.me.admin) {
        ui.goContacts.classList.add('hidden');
        ui.goReports.classList.add('hidden');
    }
    ui.goChats.addEventListener('click', () => showView('chats'));
    ui.goContacts.addEventListener('click', () => showView('contacts'));
    ui.goReports.addEventListener('click', () => showView('reports'));
    ui.chatCancelEdit.addEventListener('click', resetChatForm);
    ui.contactCancelEdit.addEventListener('click', resetContactForm);

    ui.chatForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const payload = {
            title: ui.chatTitle.value,
            description: ui.chatDescription.value,
            ownerId: Number(ui.chatOwner.value)
        };
        try {
            if (state.editingChatId) {
                await api(`/api/chats/${state.editingChatId}`, { method: 'PUT', body: JSON.stringify(payload) });
                showStatus('Чат обновлён');
            } else {
                await api('/api/chats', { method: 'POST', body: JSON.stringify(payload) });
                showStatus('Чат создан');
            }
            resetChatForm();
            await loadChats();
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.contactForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const payload = {
            name: ui.contactName.value,
            email: ui.contactEmail.value,
            phone: ui.contactPhone.value,
            username: ui.contactUsername.value,
            password: ui.contactPassword.value,
            roles: ui.contactAdmin.checked ? ['ROLE_USER', 'ROLE_ADMIN'] : ['ROLE_USER']
        };
        try {
            if (state.editingContactId) {
                await api(`/api/contacts/${state.editingContactId}`, { method: 'PUT', body: JSON.stringify(payload) });
                showStatus('Контакт обновлён');
            } else {
                await api('/api/contacts', { method: 'POST', body: JSON.stringify(payload) });
                showStatus('Контакт создан');
            }
            resetContactForm();
            await loadContacts();
            await loadChats();
            if (state.selectedChatId) {
                await loadParticipants(state.selectedChatId);
            }
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.chatsTableBody.addEventListener('click', async (event) => {
        const button = event.target.closest('button');
        if (!button) {
            return;
        }
        const id = Number(button.dataset.id);
        try {
            if (button.dataset.action === 'open-chat') {
                await openChat(id);
                return;
            }
            if (button.dataset.action === 'edit-chat') {
                const chat = state.chats.find(item => item.id === id);
                state.editingChatId = id;
                ui.chatFormTitle.textContent = `Редактировать чат #${id}`;
                ui.chatTitle.value = chat.title;
                ui.chatDescription.value = chat.description || '';
                fillContactSelect(ui.chatOwner, chat.ownerId);
                return;
            }
            if (button.dataset.action === 'delete-chat') {
                if (!confirm(`Удалить чат #${id}?`)) {
                    return;
                }
                await api(`/api/chats/${id}`, { method: 'DELETE' });
                showStatus('Чат удалён');
                if (state.selectedChatId === id) {
                    state.selectedChatId = null;
                    ui.chatWorkspace.classList.add('hidden');
                }
                await loadChats();
            }
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.contactsTableBody.addEventListener('click', async (event) => {
        const button = event.target.closest('button');
        if (!button) {
            return;
        }
        const id = Number(button.dataset.id);
        try {
            if (button.dataset.action === 'edit-contact') {
                const contact = state.contacts.find(item => item.id === id);
                state.editingContactId = id;
                ui.contactFormTitle.textContent = `Редактировать контакт #${id}`;
                ui.contactName.value = contact.name;
                ui.contactEmail.value = contact.email;
                ui.contactPhone.value = contact.phone;
                ui.contactUsername.value = contact.username || '';
                ui.contactPassword.value = '';
                ui.contactPassword.required = false;
                ui.contactAdmin.checked = (contact.roles || []).includes('ROLE_ADMIN');
                return;
            }
            if (button.dataset.action === 'delete-contact') {
                if (!confirm(`Удалить контакт #${id}?`)) {
                    return;
                }
                await api(`/api/contacts/${id}`, { method: 'DELETE' });
                showStatus('Контакт удалён');
                await loadContacts();
                await loadChats();
            }
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.participantForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (!state.selectedChatId) {
            return;
        }
        try {
            await api(`/api/chats/${state.selectedChatId}/participants`, {
                method: 'POST',
                body: JSON.stringify({ contactId: Number(ui.participantContactId.value) })
            });
            showStatus('Участник добавлен');
            await loadParticipants(state.selectedChatId);
            await loadChats();
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.participantsList.addEventListener('click', async (event) => {
        const button = event.target.closest('button');
        if (!button || button.dataset.action !== 'remove-participant' || !state.selectedChatId) {
            return;
        }
        const contactId = Number(button.dataset.id);
        try {
            await api(`/api/chats/${state.selectedChatId}/participants/${contactId}`, { method: 'DELETE' });
            showStatus('Участник удалён');
            await loadParticipants(state.selectedChatId);
            await loadChats();
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.messageForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (!state.selectedChatId) {
            return;
        }
        const payload = {
            content: ui.messageContent.value
        };
        try {
            await api(`/api/chats/${state.selectedChatId}/messages`, { method: 'POST', body: JSON.stringify(payload) });
            await loadMessages(state.selectedChatId);
            await loadChats();
            await loadParticipants(state.selectedChatId);
            ui.messageContent.value = '';
            showStatus('Сообщение отправлено');
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.messagesList.addEventListener('click', async (event) => {
        const button = event.target.closest('button');
        if (!button || !state.selectedChatId) {
            return;
        }
        const messageId = Number(button.dataset.id);
        try {
            if (button.dataset.action === 'delete-message') {
                await api(`/api/messages/${messageId}`, { method: 'DELETE' });
                showStatus('Сообщение удалено');
                await loadMessages(state.selectedChatId);
                return;
            }
            if (button.dataset.action === 'edit-message') {
                const content = prompt('Новый текст сообщения');
                if (!content) {
                    return;
                }
                await api(`/api/messages/${messageId}`, {
                    method: 'PUT',
                    body: JSON.stringify({ content })
                });
                showStatus('Сообщение обновлено');
                await loadMessages(state.selectedChatId);
            }
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.reportForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const payload = {
            periodStart: ui.reportPeriodStart.value,
            periodEnd: ui.reportPeriodEnd.value
        };
        try {
            await api('/api/reports', { method: 'POST', body: JSON.stringify(payload) });
            showStatus('Запрос на формирование отчета отправлен');
            setTimeout(() => loadReports().catch(error => showStatus(error.message, true)), 500);
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    ui.reportsTableBody.addEventListener('click', async (event) => {
        const button = event.target.closest('button');
        if (!button || button.dataset.action !== 'delete-report') {
            return;
        }
        const id = Number(button.dataset.id);
        try {
            await api(`/api/reports/${id}`, { method: 'DELETE' });
            showStatus('Запрос на удаление отчета отправлен');
            setTimeout(() => loadReports().catch(error => showStatus(error.message, true)), 500);
        } catch (error) {
            showStatus(error.message, true);
        }
    });

    await loadContacts();
    await loadChats();
    if (state.me.admin) {
        await loadReports();
    }
    setInterval(() => {
        if (ui.viewReports.classList.contains('active')) {
            loadReports().catch(error => showStatus(error.message, true));
        }
    }, 3000);
}

init().catch(error => showStatus(error.message, true));
