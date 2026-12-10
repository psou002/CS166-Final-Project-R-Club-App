\copy Category    FROM 'category.csv'    WITH (FORMAT csv, HEADER)
\copy Tag         FROM 'tag.csv'         WITH (FORMAT csv, HEADER)
\copy Venue       FROM 'venue.csv'       WITH (FORMAT csv, HEADER)
\copy Student     FROM 'student.csv'     WITH (FORMAT csv, HEADER)
\copy Club        FROM 'club.csv'        WITH (FORMAT csv, HEADER)
\copy ClubTag     FROM 'clubtag.csv'     WITH (FORMAT csv, HEADER)
\copy Membership  FROM 'membership.csv'  WITH (FORMAT csv, HEADER)
\copy JoinRequest FROM 'joinrequest.csv' WITH (FORMAT csv, HEADER)
\copy Event       FROM 'event.csv'       WITH (FORMAT csv, HEADER)
\copy Attendance  FROM 'attendance.csv'  WITH (FORMAT csv, HEADER)
\copy Expense     FROM 'expense.csv'     WITH (FORMAT csv, HEADER)

SELECT setval('category_category_id_seq', (SELECT MAX(category_ID) FROM Category));
SELECT setval('tag_tag_id_seq',           (SELECT MAX(tag_ID) FROM Tag));
SELECT setval('venue_venue_id_seq',       (SELECT MAX(venue_ID) FROM Venue));
SELECT setval('student_student_id_seq',   (SELECT MAX(student_ID) FROM Student));
SELECT setval('club_club_id_seq',         (SELECT MAX(club_ID) FROM Club));
SELECT setval('event_event_id_seq',       (SELECT MAX(event_ID) FROM Event));
SELECT setval('expense_expense_id_seq',   (SELECT MAX(expense_ID) FROM Expense));