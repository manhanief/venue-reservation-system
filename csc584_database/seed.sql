-- =====================================================================
-- Venue Reservation System (VRS) - dummy seed data (Oracle)
-- Run after schema.sql, as the same user. ALL people, emails and phone
-- numbers are fake. Every account's password is: Password123!  (BCrypt, cost 10)
-- Reference "today" for the mockups: Sunday 15 November 2026
-- =====================================================================

SET DEFINE OFF

-- ---------------------------------------------------------------------
-- roles
-- ---------------------------------------------------------------------
INSERT INTO roles (role_id, role_name) VALUES (1, 'Administrator');
INSERT INTO roles (role_id, role_name) VALUES (2, 'Applicant');

-- ---------------------------------------------------------------------
-- users: 2 administrators + 5 applicants (1 inactive)
-- ---------------------------------------------------------------------
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (1, 1, 'Nurul Huda (dummy)', 'huda.admin@staff.example.edu.my', '012-000 1001',
        '$2a$10$I9JM6AV3qP.vxUsJfzXXJeFuTCmhBTqPRG0Y04/qm30VEDTk/pJJ6', 'Active', TIMESTAMP '2026-09-01 09:00:00');
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (2, 1, 'Farid Hakim (dummy)', 'farid.admin@staff.example.edu.my', '012-000 1002',
        '$2a$10$BDARicklEMrTdTNksWtQxuyRicMOiPZsXqpdKaTpCFw5SeOpuERtW', 'Active', TIMESTAMP '2026-09-01 09:05:00');
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (3, 2, 'Aina Sofea (dummy)', 'aina@student.example.edu.my', '013-000 2003',
        '$2a$10$izhK74H38m3HTDSTl.R8..YPnucH/vIY./izc2XIxBjTyKrscgkpq', 'Active', TIMESTAMP '2026-10-05 14:20:00');
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (4, 2, 'Daniel Lim (dummy)', 'daniel@student.example.edu.my', '013-000 2004',
        '$2a$10$dHcoQkY9NUucqr6WcLduuevGC7p2llrw.L5c1trKHAmiOO8HyaIkC', 'Active', TIMESTAMP '2026-10-06 10:10:00');
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (5, 2, 'Priya Nair (dummy)', 'priya@student.example.edu.my', '013-000 2005',
        '$2a$10$GG2/ZKtWP3gq8I3fx/3Jy.QTpLjsinLjPHp7gcN9f9BjLWhaVAMf2', 'Active', TIMESTAMP '2026-10-07 16:45:00');
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (6, 2, 'Hafiz Rahman (dummy)', 'hafiz@staff.example.edu.my', '012-000 2006',
        '$2a$10$oincsVeX83EQs16wRq5zRu2M26aGsy4lxkAAcs7RvC7qsTWYngIHy', 'Active', TIMESTAMP '2026-10-08 08:30:00');
INSERT INTO users (user_id, role_id, full_name, email, phone, password_hash, account_status, created_at)
VALUES (7, 2, 'Siti Mariam (dummy)', 'siti@student.example.edu.my', '013-000 2007',
        '$2a$10$7/hDn5YmZsZPWvIHVtctZehXLlj9I97OuCrdeUNWvbG1xBP9KT9FC', 'Inactive', TIMESTAMP '2026-10-09 11:00:00');

-- ---------------------------------------------------------------------
-- venues: 6 venues (5 active, 1 inactive = soft-deleted)
-- ---------------------------------------------------------------------
INSERT INTO venues (venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active)
VALUES (1, 'DK-A01', 'Lecture Hall A', 'Academic Block A, Level 1', 200, 'Projector, PA system, Air-conditioning, Wi-Fi',
        'Tiered lecture hall suitable for talks, briefings and large classes.', 1);
INSERT INTO venues (venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active)
VALUES (2, 'BS-201', 'Seminar Room 2.01', 'Academic Block B, Level 2', 40, 'Smart TV, Whiteboard, Air-conditioning, Wi-Fi',
        'Flexible seminar room with movable tables for discussions and study groups.', 1);
INSERT INTO venues (venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active)
VALUES (3, 'MPH-01', 'Multipurpose Hall', 'Student Centre, Ground Floor', 500, 'Stage, PA system, Stage lighting, Air-conditioning',
        'Large hall for cultural events, exhibitions and ceremonies.', 1);
INSERT INTO venues (venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active)
VALUES (4, 'LAB-C3', 'Computer Lab 3', 'Computing Block, Level 3', 35, '35 PCs, Projector, Air-conditioning, Wi-Fi',
        'Computer laboratory for workshops, coding sessions and hackathons.', 1);
INSERT INTO venues (venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active)
VALUES (5, 'MR-L1', 'Main Meeting Room', 'Administration Building, Level 1', 20, 'Video conferencing, Smart TV, Whiteboard',
        'Boardroom-style meeting room for committee and department meetings.', 1);
INSERT INTO venues (venue_id, venue_code, venue_name, location, capacity, facilities, description, is_active)
VALUES (6, 'OC-01', 'Open Court', 'Sports Complex', 150, 'Floodlights, Portable PA system',
        'Outdoor covered court. Currently closed for resurfacing.', 0);

-- ---------------------------------------------------------------------
-- blocked_periods: 3 upcoming blocks (none overlaps an Approved booking)
-- ---------------------------------------------------------------------
INSERT INTO blocked_periods (blocked_id, venue_id, start_at, end_at, reason, created_by, created_at)
VALUES (1, 1, TIMESTAMP '2026-11-20 08:00:00', TIMESTAMP '2026-11-20 13:00:00', 'Faculty examination', 1, TIMESTAMP '2026-11-02 09:00:00');
INSERT INTO blocked_periods (blocked_id, venue_id, start_at, end_at, reason, created_by, created_at)
VALUES (2, 3, TIMESTAMP '2026-12-05 08:00:00', TIMESTAMP '2026-12-06 18:00:00', 'Convocation rehearsal', 1, TIMESTAMP '2026-11-05 10:30:00');
INSERT INTO blocked_periods (blocked_id, venue_id, start_at, end_at, reason, created_by, created_at)
VALUES (3, 2, TIMESTAMP '2026-11-27 14:00:00', TIMESTAMP '2026-11-27 17:00:00', 'Air-conditioning maintenance', 2, TIMESTAMP '2026-11-10 15:00:00');

-- ---------------------------------------------------------------------
-- reservations: 12 rows -> 4 Pending, 4 Approved, 2 Rejected, 2 Cancelled
--   #7 (Pending) overlaps #1 (Approved) at Lecture Hall A on 25 Nov:
--      used for the admin "automatic conflict check" example.
--   #12 was Approved first and later Cancelled by the applicant.
-- ---------------------------------------------------------------------
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (1, 3, 1, 'Programming Club Talk: Introduction to Java',
        'Introductory talk for new Programming Club members, with a live coding demo.', 120,
        TIMESTAMP '2026-11-25 14:00:00', TIMESTAMP '2026-11-25 17:00:00', 'Approved', NULL, NULL, TIMESTAMP '2026-11-02 10:15:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (2, 3, 2, 'Enterprise Programming Study Group',
        'Weekly group revision of Servlets, JSP and JDBC before the test.', 25,
        TIMESTAMP '2026-11-18 10:00:00', TIMESTAMP '2026-11-18 12:00:00', 'Pending', NULL, NULL, TIMESTAMP '2026-11-12 21:40:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (3, 3, 3, 'Cultural Night Rehearsal',
        'Full rehearsal of dance and music performances for Cultural Night.', 300,
        TIMESTAMP '2026-12-05 19:00:00', TIMESTAMP '2026-12-05 22:00:00', 'Rejected', NULL, NULL, TIMESTAMP '2026-11-01 16:05:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (4, 3, 5, 'Club Committee Meeting',
        'Monthly committee meeting to plan club activities for next semester.', 12,
        TIMESTAMP '2026-11-10 15:00:00', TIMESTAMP '2026-11-10 16:30:00', 'Cancelled', 'Meeting moved online.',
        TIMESTAMP '2026-11-08 18:02:00', TIMESTAMP '2026-11-04 09:00:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (5, 3, 4, 'Hackathon Briefing',
        'Briefing and environment set-up for teams joining the campus hackathon.', 30,
        TIMESTAMP '2026-12-10 09:00:00', TIMESTAMP '2026-12-10 12:00:00', 'Pending', NULL, NULL, TIMESTAMP '2026-11-14 15:30:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (6, 3, 2, 'Peer Tutoring Session',
        'Peer tutoring for first-year students on basic Java programming.', 20,
        TIMESTAMP '2026-11-04 10:00:00', TIMESTAMP '2026-11-04 12:00:00', 'Approved', NULL, NULL, TIMESTAMP '2026-10-28 13:00:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (7, 4, 1, 'Robotics Workshop',
        'Hands-on workshop on building and programming simple line-following robots.', 150,
        TIMESTAMP '2026-11-25 15:00:00', TIMESTAMP '2026-11-25 18:00:00', 'Pending', NULL, NULL, TIMESTAMP '2026-11-13 11:45:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (8, 5, 3, 'Charity Bazaar Briefing',
        'Briefing for stall owners and volunteers before the charity bazaar.', 250,
        TIMESTAMP '2026-11-28 09:00:00', TIMESTAMP '2026-11-28 12:00:00', 'Pending', NULL, NULL, TIMESTAMP '2026-11-14 09:10:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (9, 6, 5, 'Department Meeting',
        'Monthly department meeting for academic staff.', 15,
        TIMESTAMP '2026-11-19 09:00:00', TIMESTAMP '2026-11-19 11:00:00', 'Approved', NULL, NULL, TIMESTAMP '2026-11-05 08:30:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (10, 4, 1, 'AI Awareness Talk',
        'Public talk on responsible use of AI tools in coursework.', 150,
        TIMESTAMP '2026-11-20 14:00:00', TIMESTAMP '2026-11-20 17:00:00', 'Approved', NULL, NULL, TIMESTAMP '2026-11-06 10:00:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (11, 5, 1, 'Debate Practice',
        'Practice rounds for the inter-faculty debate competition.', 80,
        TIMESTAMP '2026-11-12 14:00:00', TIMESTAMP '2026-11-12 16:00:00', 'Rejected', NULL, NULL, TIMESTAMP '2026-11-03 17:20:00');
INSERT INTO reservations (reservation_id, user_id, venue_id, activity_name, purpose, expected_attendees,
                          start_at, end_at, status, cancel_reason, cancelled_at, created_at)
VALUES (12, 6, 2, 'Research Seminar',
        'Research sharing seminar by postgraduate students.', 35,
        TIMESTAMP '2026-12-02 14:00:00', TIMESTAMP '2026-12-02 16:00:00', 'Cancelled', 'Invited speaker is unavailable.',
        TIMESTAMP '2026-11-11 16:45:00', TIMESTAMP '2026-11-02 09:00:00');

-- ---------------------------------------------------------------------
-- reservation_approvals: 7 decisions (4 Approved + 2 Rejected + 1 Approved
-- that was later cancelled). Pending rows and #4 have no decision yet.
-- ---------------------------------------------------------------------
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (1, 1, 1, 'Approved', 'Approved. Please return the hall keys to the security counter by 5:30 pm.', TIMESTAMP '2026-11-03 09:30:00');
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (2, 3, 2, 'Rejected', 'Hall is reserved for convocation rehearsal on 5-6 Dec. Please choose another date.', TIMESTAMP '2026-11-06 11:20:00');
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (3, 6, 1, 'Approved', NULL, TIMESTAMP '2026-10-29 10:00:00');
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (4, 9, 2, 'Approved', NULL, TIMESTAMP '2026-11-05 14:00:00');
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (5, 10, 1, 'Approved', 'Approved. The hall is blocked until 1:00 pm for an examination; set up from 1:30 pm only.', TIMESTAMP '2026-11-07 09:15:00');
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (6, 11, 2, 'Rejected', 'Expected attendees not confirmed by the club advisor.', TIMESTAMP '2026-11-04 10:40:00');
INSERT INTO reservation_approvals (approval_id, reservation_id, admin_id, decision, remarks, decided_at)
VALUES (7, 12, 1, 'Approved', NULL, TIMESTAMP '2026-11-02 15:00:00');

COMMIT;

-- ---------------------------------------------------------------------
-- The rows above use fixed IDs, so move each identity counter past them.
-- Otherwise the first INSERT from the application would reuse ID 1.
-- ---------------------------------------------------------------------
ALTER TABLE roles                 MODIFY role_id        GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE users                 MODIFY user_id        GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE venues                MODIFY venue_id       GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE blocked_periods       MODIFY blocked_id     GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE reservations          MODIFY reservation_id GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);
ALTER TABLE reservation_approvals MODIFY approval_id    GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);

-- ---------------------------------------------------------------------
-- Quick checks (expected results in comments)
-- ---------------------------------------------------------------------
-- SELECT status, COUNT(*) FROM reservations GROUP BY status;
--   Pending 4, Approved 4, Rejected 2, Cancelled 2
-- Conflict example (expect reservation 1):
-- SELECT reservation_id FROM reservations
--  WHERE venue_id = 1 AND status = 'Approved'
--    AND start_at < TIMESTAMP '2026-11-25 18:00:00'
--    AND end_at   > TIMESTAMP '2026-11-25 15:00:00';
