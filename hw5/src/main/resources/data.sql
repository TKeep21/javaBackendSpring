insert into contacts(name, email, phone) values
('Alice', 'alice@example.com', '+70000000001'),
('Bob', 'bob@example.com', '+70000000002'),
('Charlie', 'charlie@example.com', '+70000000003');

insert into chats(title, description, owner_id) values
('Backend Team', 'Main backend chat', (select id from contacts where email = 'alice@example.com')),
('Project X', 'Feature discussion', (select id from contacts where email = 'bob@example.com'));

insert into chat_participants(chat_id, contact_id) values
((select id from chats where title = 'Backend Team'), (select id from contacts where email = 'alice@example.com')),
((select id from chats where title = 'Backend Team'), (select id from contacts where email = 'bob@example.com')),
((select id from chats where title = 'Project X'), (select id from contacts where email = 'bob@example.com')),
((select id from chats where title = 'Project X'), (select id from contacts where email = 'charlie@example.com'));
