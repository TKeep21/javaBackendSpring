const state = {
    chats: [],
    contacts: [],
    selectedChatId: null,
    editingChatId: null,
    editingContactId: null,
    stompClient: null
};

const ui = {
    viewChats: document.getElementById('view-chats'),
    viewContacts: document.getElementById('view-contacts'),
    goChats: document.getElementById('goChats'),
    goContacts: document.getElementById('goContacts'),
    status: document.getElementById('status'),
    chatsTableBody: document.querySelector('#chatsTable tbody'),
    contactsTableBody: document.querySelector('#contactsTable tbody'),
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
    contactCancelEdit: document.getElementById('contactCancelEdit'),
    chatWorkspace: document.getElementById('chatWorkspace'),
    chatWorkspaceTitle: document.getElementById('chatWorkspaceTitle'),
    participantForm: document.getElementById('participantForm'),
    participantContactId: document.getElementById('participantContactId'),
    participantsList: document.getElementById('participantsList'),
    messageForm: document.getElementById('messageForm'),
    messageAuthorId: document.getElementById('messageAuthorId'),
    messageContent: document.getElementById('messageContent'),
    messagesList: document.getElementById('messagesList')
};

function showStatus(message, isError = false) {
    ui.status.textContent = message;
    ui.status.style.background = isError ? '#b00020' : '#202124';
    ui.status.classList.add('show');
    setTimeout(() => ui.status.classList.remove('show'), 2500);
}

async function api(path, options = {}) {
    const response = await fetch(path, {
        headers: { 'Content-Type': 'application/json' },
        ...options
    });
    if (!response.ok) {
        let errorMessage = `HTTP ${response.status}`;
        try {
            const payload = await response.json();
            errorMessage = payload.message || errorMessage;
        } catch (_) {
            // ignore parse error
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
    ui.viewChats.classList.remove('active');
    ui.viewContacts.classList.remove('active');
    if (viewName === 'contacts') {
        ui.viewContacts.classList.add('active');
    } else {
        ui.viewChats.classList.add('active');
    }
}

function fillContactSelect(select, selectedValue) {
    select.innerHTML = '';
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
    state.contacts = await api('/api/contacts');
    renderContacts();
    fillContactSelect(ui.chatOwner);
    fillContactSelect(ui.participantContactId);
    fillContactSelect(ui.messageAuthorId);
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
}

async function openChat(chatId) {
    state.selectedChatId = chatId;
    const chat = state.chats.find(item => item.id === chatId);
    ui.chatWorkspaceTitle.textContent = `Чат: ${chat ? chat.title : chatId}`;
    ui.chatWorkspace.classList.remove('hidden');
    await Promise.all([loadParticipants(chatId), loadMessages(chatId)]);
    connectSocket(chatId);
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

function connectSocket(chatId) {
    if (state.stompClient) {
        state.stompClient.disconnect();
        state.stompClient = null;
    }
    const socket = new SockJS('/ws');
    const client = Stomp.over(socket);
    client.debug = null;
    client.connect({}, () => {
        client.subscribe(`/topic/chats/${chatId}/messages`, async () => {
            await loadMessages(chatId);
            await loadChats();
            await loadParticipants(chatId);
        });
    }, () => showStatus('Ошибка WebSocket', true));
    state.stompClient = client;
}

async function init() {
    ui.goChats.addEventListener('click', () => showView('chats'));
    ui.goContacts.addEventListener('click', () => showView('contacts'));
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
            phone: ui.contactPhone.value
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
            authorId: Number(ui.messageAuthorId.value),
            content: ui.messageContent.value
        };
        try {
            if (state.stompClient && state.stompClient.connected) {
                state.stompClient.send(`/app/chats/${state.selectedChatId}/messages`, {}, JSON.stringify(payload));
            } else {
                await api(`/api/chats/${state.selectedChatId}/messages`, { method: 'POST', body: JSON.stringify(payload) });
                await loadMessages(state.selectedChatId);
                await loadChats();
                await loadParticipants(state.selectedChatId);
            }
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

    window.addEventListener('beforeunload', () => {
        if (state.stompClient) {
            state.stompClient.disconnect();
        }
    });

    await loadContacts();
    await loadChats();
}

init().catch(error => showStatus(error.message, true));
