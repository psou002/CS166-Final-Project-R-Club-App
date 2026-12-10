DROP TABLE IF EXISTS Student, Category, Tag, Venue, Club, 
Event, Expense, ClubTag, Membership, JoinRequest, Attendance CASCADE;

CREATE TABLE Student (
    student_ID SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    UNIQUE (email),
    CHECK (email LIKE '%_@ucr.edu')
);

CREATE TABLE Category (
    category_ID SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    UNIQUE (name)
);

CREATE TABLE Tag (
    tag_ID SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    UNIQUE (name)
);

CREATE TABLE Venue (
    venue_ID SERIAL PRIMARY KEY,
    building VARCHAR(100) NOT NULL,
    room_number VARCHAR(10) NOT NULL,
    capacity INT NOT NULL,
    UNIQUE (building, room_number),
    CHECK (capacity > 0)
);

CREATE TABLE Club (
    club_ID SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    budget NUMERIC(10, 2) NOT NULL,
    description TEXT,
    UNIQUE (name),
    category_ID INT NOT NULL,
    CHECK (budget > 0),
    FOREIGN KEY (category_ID) REFERENCES Category(category_ID) ON DELETE RESTRICT
);

CREATE TABLE Event (
    event_ID SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    venue_ID INT NOT NULL,
    club_ID INT NOT NULL,
    CHECK (end_time > start_time),
    FOREIGN KEY (venue_ID) REFERENCES Venue(venue_ID) ON DELETE RESTRICT,
    FOREIGN KEY (club_ID) REFERENCES Club(club_ID) ON DELETE RESTRICT
);

CREATE TABLE Expense (
    expense_ID SERIAL PRIMARY KEY,
    amount NUMERIC(10, 2) NOT NULL,
    description TEXT,
    expense_date DATE NOT NULL DEFAULT CURRENT_DATE,
    submitted_by INT NOT NULL,
    club_ID INT NOT NULL,
    event_ID INT,
    CHECK (amount > 0), -- free expenses do not need to be documented
    FOREIGN KEY (submitted_by) REFERENCES Student(student_ID) ON DELETE RESTRICT,
    FOREIGN KEY (event_ID) REFERENCES Event(event_ID) ON DELETE SET NULL,
    FOREIGN KEY (club_ID) REFERENCES Club(club_ID) ON DELETE RESTRICT
);

-- relationship tables
CREATE TABLE ClubTag (
    club_ID INT,
    tag_ID INT,
    PRIMARY KEY (club_ID, tag_ID),
    FOREIGN KEY (club_ID) REFERENCES Club(club_ID) ON DELETE CASCADE,
    FOREIGN KEY (tag_ID) REFERENCES Tag(tag_ID) ON DELETE CASCADE
);

CREATE TABLE Membership (
    student_ID INT,
    club_ID INT,
    role VARCHAR(15) NOT NULL DEFAULT 'member',
    PRIMARY KEY (student_ID, club_ID),
    FOREIGN KEY (student_ID) REFERENCES Student(student_ID) ON DELETE CASCADE,
    FOREIGN KEY (club_ID) REFERENCES Club(club_ID) ON DELETE CASCADE,
    CHECK (role IN ('member', 'officer')) -- president excluded from options to keep simplicity
);

CREATE TABLE JoinRequest (
    student_ID INT,
    club_ID INT,
    PRIMARY KEY (student_ID, club_ID),
    FOREIGN KEY (student_ID) REFERENCES Student(student_ID) ON DELETE CASCADE,
    FOREIGN KEY (club_ID) REFERENCES Club(club_ID) ON DELETE CASCADE
);

CREATE TABLE Attendance (
    student_ID INT,
    event_ID INT,
    PRIMARY KEY (student_ID, event_ID),
    FOREIGN KEY (student_ID) REFERENCES Student(student_ID) ON DELETE CASCADE,
    FOREIGN KEY (event_ID) REFERENCES Event(event_ID) ON DELETE CASCADE
);

-- triggers to check for certain rules

-- check if a club has more than 10 tags, if so, reject the insert (that is too many tags tbh)
CREATE OR REPLACE FUNCTION check_tag_limit()
RETURNS TRIGGER AS $$
BEGIN
    IF (SELECT COUNT(*) FROM ClubTag WHERE club_ID = NEW.club_ID) >= 10 THEN
        RAISE EXCEPTION 'A club cannot have more than 10 tags.';
    END IF;
    RETURN NEW;
END; $$ LANGUAGE plpgsql;

CREATE TRIGGER tag_limit 
BEFORE INSERT ON ClubTag
FOR EACH ROW EXECUTE FUNCTION check_tag_limit();

-- trigger if a student who is already in a club tries to join again, rejects them

CREATE OR REPLACE FUNCTION check_membership()
RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM Membership WHERE student_ID = NEW.student_ID AND club_ID = NEW.club_ID) THEN
        RAISE EXCEPTION 'Student % is already a member of club %',
        NEW.student_ID, NEW.club_ID;
    END IF;
    RETURN NEW;
END; $$ LANGUAGE plpgsql;

CREATE TRIGGER membership_check
BEFORE INSERT ON JoinRequest
FOR EACH ROW EXECUTE FUNCTION check_membership();

-- indexes

CREATE INDEX idx_attendance_event ON Attendance(event_ID);
CREATE INDEX idx_event_club_start ON Event(club_ID, start_time);