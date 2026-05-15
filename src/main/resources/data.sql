-- Sample Categories
INSERT INTO categories (name, description, created_at) VALUES
('Lernen', 'Spring Boot und Java Entwicklung Tutorials', NOW()),
('Arbeit', 'Berufliche Aufgaben und Projekte', NOW()),
('Persönlich', 'Persönliche Ziele und Aktivitäten', NOW());

-- Sample Tasks for "Lernen" category
INSERT INTO tasks (title, description, status, due_date, created_at, updated_at, category_id) VALUES
('Spring Boot Grundlagen lernen', 'REST Controller, Services, Repositories verstehen', 'DONE', '2026-04-15', NOW(), NOW(), 1),
('JPA und Hibernate Beziehungen', '@OneToMany, @ManyToOne, Lazy Loading', 'IN_PROGRESS', '2026-05-10', NOW(), NOW(), 1),
('Exception Handling implementieren', '@ControllerAdvice und Custom Exceptions', 'TODO', '2026-05-20', NOW(), NOW(), 1);

-- Sample Tasks for "Arbeit" category
INSERT INTO tasks (title, description, status, due_date, created_at, updated_at, category_id) VALUES
('Team-Meeting vorbereiten', 'Agenda für Sprint Review', 'IN_PROGRESS', '2026-04-30', NOW(), NOW(), 2),
('Code Review durchführen', 'Pull Requests aus dem Team reviewen', 'TODO', '2026-05-05', NOW(), NOW(), 2),
('Dokumentation aktualisieren', 'API Dokumentation für neue Endpoints', 'TODO', '2026-05-15', NOW(), NOW(), 2);

-- Sample Tasks for "Persönlich" category
INSERT INTO tasks (title, description, status, due_date, created_at, updated_at, category_id) VALUES
('Joggen gehen', '30 Minuten laufen', 'TODO', '2026-04-29', NOW(), NOW(), 3),
('Buch lesen', 'Clean Code - Robert C. Martin', 'IN_PROGRESS', NULL, NOW(), NOW(), 3);
