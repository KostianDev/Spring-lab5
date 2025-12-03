-- Тестові дані для таблиці команд
INSERT INTO teams (name) VALUES ('Динамо Київ');
INSERT INTO teams (name) VALUES ('Шахтар Донецьк');
INSERT INTO teams (name) VALUES ('Дніпро-1');
INSERT INTO teams (name) VALUES ('Зоря Луганськ');
INSERT INTO teams (name) VALUES ('Ворскла Полтава');
INSERT INTO teams (name) VALUES ('Колос Ковалівка');
INSERT INTO teams (name) VALUES ('Металіст 1925');
INSERT INTO teams (name) VALUES ('Чорноморець Одеса');
INSERT INTO teams (name) VALUES ('Рух Львів');
INSERT INTO teams (name) VALUES ('Кривбас Кривий Ріг');

-- Тестові дані для таблиці ігор
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-10 18:00:00', 1, 2);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-11 19:30:00', 3, 4);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-12 17:00:00', 5, 6);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-13 20:00:00', 7, 8);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-14 16:00:00', 9, 10);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-15 18:00:00', 2, 3);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-16 19:00:00', 4, 5);
INSERT INTO games (date_time, home_team_id, away_team_id) VALUES ('2025-12-17 17:30:00', 6, 7);

-- Тестові дані для таблиці результатів (тільки для завершених ігор)
INSERT INTO game_results (game_id, home_score, away_score) VALUES (1, 2, 1);
INSERT INTO game_results (game_id, home_score, away_score) VALUES (2, 0, 0);
INSERT INTO game_results (game_id, home_score, away_score) VALUES (3, 3, 2);
INSERT INTO game_results (game_id, home_score, away_score) VALUES (4, 1, 1);
