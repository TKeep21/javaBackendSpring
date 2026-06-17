insert into users(username, password_hash, enabled) values
('alice', '$2y$10$7TfRhkAUmQyEHODYIzzjyu10nxJjaxYVKPOc1ZkaJdY9xUF8irfjO', true),
('bob', '$2y$10$7TfRhkAUmQyEHODYIzzjyu10nxJjaxYVKPOc1ZkaJdY9xUF8irfjO', true),
('charlie', '$2y$10$7TfRhkAUmQyEHODYIzzjyu10nxJjaxYVKPOc1ZkaJdY9xUF8irfjO', true);

insert into user_roles(user_id, role) values
((select id from users where username = 'alice'), 'ROLE_USER'),
((select id from users where username = 'alice'), 'ROLE_ADMIN'),
((select id from users where username = 'bob'), 'ROLE_USER'),
((select id from users where username = 'charlie'), 'ROLE_USER');

insert into contacts(name, email, phone, user_id) values
('Alice', 'alice@example.com', '+70000000001', (select id from users where username = 'alice')),
('Bob', 'bob@example.com', '+70000000002', (select id from users where username = 'bob')),
('Charlie', 'charlie@example.com', '+70000000003', (select id from users where username = 'charlie'));

insert into chats(title, description, owner_id) values
('Backend Team', 'Main backend chat', (select id from contacts where email = 'alice@example.com')),
('Project X', 'Feature discussion', (select id from contacts where email = 'bob@example.com'));

insert into chat_participants(chat_id, contact_id) values
((select id from chats where title = 'Backend Team'), (select id from contacts where email = 'alice@example.com')),
((select id from chats where title = 'Backend Team'), (select id from contacts where email = 'bob@example.com')),
((select id from chats where title = 'Project X'), (select id from contacts where email = 'bob@example.com')),
((select id from chats where title = 'Project X'), (select id from contacts where email = 'charlie@example.com'));

insert into chat_messages(chat_id, author_id, content, created_at) values
((select id from chats where title = 'Backend Team'), (select id from contacts where email = 'alice@example.com'), 'Welcome to backend chat', timestamp '2026-05-10 10:00:00'),
((select id from chats where title = 'Backend Team'), (select id from contacts where email = 'bob@example.com'), 'Hi everyone', timestamp '2026-05-10 10:02:00'),
((select id from chats where title = 'Project X'), (select id from contacts where email = 'charlie@example.com'), 'Project X kickoff', timestamp '2026-05-10 11:00:00');
