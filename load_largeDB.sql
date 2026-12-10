SELECT setseed(0.167); -- set seed is only so results can reproduced.

-- 10000 students added
INSERT INTO Student (first_name, last_name, email)
SELECT 'First' || i, 'Last' || i, 'student' || i || '@ucr.edu'
FROM generate_series(1, 10000) AS i;

-- 7000 events added
INSERT INTO Event (name, start_time, end_time, venue_ID, club_ID)
SELECT 'Event' || i, t, t + INTERVAL '2 hours', 1 + floor(random() * 8)::int, 1 + floor(random() * 18)::int
FROM (SELECT i, TIMESTAMP '2026-01-01 18:00' + floor(random() * 365) * INTERVAL '1 day' AS t FROM generate_series(1, 7000) AS i) AS s;

-- accounting for the initial manually created database, we have 10100 students and 7016 events.
INSERT INTO Attendance (student_ID, event_ID)
SELECT 1 + floor(random() * 10100)::int, 1 + floor(random() * 7016)::int
FROM generate_series(1, 200000)
EXCEPT
SELECT student_ID, event_ID FROM Attendance; -- removal of pairs that already exist in the DB
