BEGIN EXECUTE IMMEDIATE 'DROP TABLE applications PURGE'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE adopters PURGE'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE animals PURGE'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/

CREATE TABLE animals (
animal_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
name VARCHAR2(50) NOT NULL,
type VARCHAR2(10) NOT NULL CHECK (type IN ('DOG', 'CAT', 'RABBIT', 'BIRD')),
breed VARCHAR2(50),
age NUMBER(3) NOT NULL CHECK (age >= 0),
animal_size VARCHAR2(10) NOT NULL CHECK (animal_size IN ('SMALL', 'MEDIUM', 'LARGE')),
temperament VARCHAR2(15) NOT NULL CHECK (temperament IN ('CALM', 'FRIENDLY', 'SHY', 'ENERGETIC', 'AGGRESSIVE')),
activity_level VARCHAR2(10) NOT NULL CHECK (activity_level IN ('LOW', 'MEDIUM', 'HIGH')),
daily_care_hours NUMBER(2) NOT NULL CHECK (daily_care_hours >= 0),
good_with_kids NUMBER(1) DEFAULT 1 NOT NULL CHECK (good_with_kids IN (0, 1)),
house_trained NUMBER(1) CHECK (house_trained IN (0, 1)),
indoor_only NUMBER(1) CHECK (indoor_only IN (0, 1)),
status VARCHAR2(10) DEFAULT 'AVAILABLE' NOT NULL CHECK (status IN ('AVAILABLE', 'PENDING', 'ADOPTED')),
date_rescued DATE DEFAULT SYSDATE NOT NULL
);

CREATE TABLE adopters (
adopter_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
name VARCHAR2(50) NOT NULL,
phone VARCHAR2(15) NOT NULL,
email VARCHAR2(100) NOT NULL UNIQUE,
preferred_type VARCHAR2(10) DEFAULT 'ANY' NOT NULL CHECK (preferred_type IN ('DOG', 'CAT', 'RABBIT', 'BIRD', 'ANY')),
preferred_size VARCHAR2(10) DEFAULT 'ANY' NOT NULL CHECK (preferred_size IN ('SMALL', 'MEDIUM', 'LARGE', 'ANY')),
preferred_activity VARCHAR2(10) NOT NULL CHECK (preferred_activity IN ('LOW', 'MEDIUM', 'HIGH')),
living_environment VARCHAR2(20) NOT NULL CHECK (living_environment IN ('APARTMENT', 'HOUSE', 'HOUSE_WITH_YARD')),
available_hours_per_day NUMBER(2) NOT NULL CHECK (available_hours_per_day BETWEEN 0 AND 24),
has_experience NUMBER(1) DEFAULT 0 NOT NULL CHECK (has_experience IN (0, 1)),
has_children NUMBER(1) DEFAULT 0 NOT NULL CHECK (has_children IN (0, 1)),
registered_on DATE DEFAULT SYSDATE NOT NULL
);

CREATE TABLE applications (
application_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
animal_id NUMBER NOT NULL,
adopter_id NUMBER NOT NULL,
status VARCHAR2(15) DEFAULT 'SUBMITTED' NOT NULL CHECK (status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED')),
compatibility_score NUMBER(3) CHECK (compatibility_score BETWEEN 0 AND 100),
application_date DATE DEFAULT SYSDATE NOT NULL,
remarks VARCHAR2(255),
CONSTRAINT fk_app_animal FOREIGN KEY (animal_id) REFERENCES animals(animal_id),
CONSTRAINT fk_app_adopter FOREIGN KEY (adopter_id) REFERENCES adopters(adopter_id),
CONSTRAINT uq_animal_adopter UNIQUE (animal_id, adopter_id)
);

CREATE INDEX idx_animals_type_status ON animals(type, status);
CREATE INDEX idx_animals_size ON animals(animal_size);
CREATE INDEX idx_applications_status ON applications(status);

INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Bruno', 'DOG', 'Labrador', 3, 'LARGE', 'FRIENDLY', 'HIGH', 4, 1, 1, NULL, 'AVAILABLE', DATE '2026-06-12');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Coco', 'DOG', 'Indie', 2, 'MEDIUM', 'ENERGETIC', 'HIGH', 3, 1, 0, NULL, 'AVAILABLE', DATE '2026-07-03');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Max', 'DOG', 'Beagle', 5, 'MEDIUM', 'CALM', 'MEDIUM', 2, 1, 1, NULL, 'AVAILABLE', DATE '2026-05-21');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Rocky', 'DOG', 'German Shepherd', 4, 'LARGE', 'AGGRESSIVE', 'HIGH', 4, 0, 1, NULL, 'AVAILABLE', DATE '2026-04-09');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Daisy', 'DOG', 'Pomeranian', 1, 'SMALL', 'FRIENDLY', 'MEDIUM', 2, 1, 0, NULL, 'AVAILABLE', DATE '2026-08-15');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Luna', 'CAT', 'Persian', 2, 'SMALL', 'CALM', 'LOW', 1, 1, NULL, 1, 'AVAILABLE', DATE '2026-07-19');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Milo', 'CAT', 'Indie', 1, 'SMALL', 'ENERGETIC', 'HIGH', 2, 1, NULL, 0, 'AVAILABLE', DATE '2026-08-01');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Shadow', 'CAT', 'Bombay', 6, 'MEDIUM', 'SHY', 'LOW', 1, 0, NULL, 1, 'AVAILABLE', DATE '2026-03-30');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Simba', 'CAT', 'Maine Coon', 3, 'MEDIUM', 'FRIENDLY', 'MEDIUM', 1, 1, NULL, 1, 'PENDING', DATE '2026-06-02');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Tommy', 'DOG', 'Spitz', 7, 'SMALL', 'CALM', 'LOW', 1, 1, 1, NULL, 'ADOPTED', DATE '2026-01-25');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Bunny', 'RABBIT', 'Holland Lop', 2, 'SMALL', 'CALM', 'LOW', 2, 1, NULL, 1, 'AVAILABLE', DATE '2026-07-11');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Oreo', 'RABBIT', 'Dutch Rabbit', 1, 'SMALL', 'FRIENDLY', 'MEDIUM', 2, 1, NULL, 1, 'AVAILABLE', DATE '2026-08-05');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Kiwi', 'BIRD', 'Budgerigar', 2, 'SMALL', 'FRIENDLY', 'MEDIUM', 1, 1, NULL, 1, 'AVAILABLE', DATE '2026-06-28');
INSERT INTO animals (name, type, breed, age, animal_size, temperament, activity_level, daily_care_hours, good_with_kids, house_trained, indoor_only, status, date_rescued) VALUES ('Rio', 'BIRD', 'Cockatiel', 3, 'SMALL', 'ENERGETIC', 'HIGH', 2, 1, NULL, 1, 'PENDING', DATE '2026-05-17');

INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Arjun Kumar', '9876543210', 'arjun.kumar@example.com', 'DOG', 'LARGE', 'HIGH', 'HOUSE_WITH_YARD', 5, 1, 1);
INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Priya Nair', '9123456780', 'priya.nair@example.com', 'CAT', 'SMALL', 'LOW', 'APARTMENT', 2, 0, 0);
INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Karthik Raj', '9988776655', 'karthik.raj@example.com', 'ANY', 'MEDIUM', 'MEDIUM', 'HOUSE', 3, 1, 0);
INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Sneha Iyer', '9090909090', 'sneha.iyer@example.com', 'DOG', 'SMALL', 'MEDIUM', 'APARTMENT', 3, 0, 1);
INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Vikram Singh', '9812345678', 'vikram.singh@example.com', 'ANY', 'ANY', 'HIGH', 'HOUSE_WITH_YARD', 6, 1, 0);
INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Meera Krishnan', '9345678901', 'meera.krishnan@example.com', 'RABBIT', 'SMALL', 'LOW', 'APARTMENT', 3, 0, 1);
INSERT INTO adopters (name, phone, email, preferred_type, preferred_size, preferred_activity, living_environment, available_hours_per_day, has_experience, has_children) VALUES ('Rahul Menon', '9567890123', 'rahul.menon@example.com', 'BIRD', 'SMALL', 'MEDIUM', 'HOUSE', 2, 1, 0);

INSERT INTO applications (animal_id, adopter_id, status, compatibility_score, application_date, remarks) VALUES (9, 2, 'APPROVED', 85, DATE '2026-09-10', 'Home visit completed. Approved.');
INSERT INTO applications (animal_id, adopter_id, status, compatibility_score, application_date, remarks) VALUES (1, 1, 'UNDER_REVIEW', 90, DATE '2026-09-25', 'Waiting for reference check.');
INSERT INTO applications (animal_id, adopter_id, status, compatibility_score, application_date, remarks) VALUES (6, 2, 'SUBMITTED', 95, DATE '2026-10-01', NULL);
INSERT INTO applications (animal_id, adopter_id, status, compatibility_score, application_date, remarks) VALUES (10, 4, 'APPROVED', 80, DATE '2026-08-20', 'Adopted successfully.');
INSERT INTO applications (animal_id, adopter_id, status, compatibility_score, application_date, remarks) VALUES (11, 6, 'SUBMITTED', 92, DATE '2026-09-15', 'Suitable home environment.');
INSERT INTO applications (animal_id, adopter_id, status, compatibility_score, application_date, remarks) VALUES (13, 7, 'UNDER_REVIEW', 88, DATE '2026-09-20', 'Checking bird-care experience.');

COMMIT;
