-- Demo data for PetCare. Every account's password is: demo123
-- Dates are relative to the day the database is created: upcoming reservations fall on next week's
-- working days, the finished one on a Friday before that.

USE pet_care;
SET NAMES utf8mb4;

-- Next Monday (always in the future), so demo reservations land on working days
SET @mon = CURDATE() + INTERVAL IF((9 - DAYOFWEEK(CURDATE())) % 7 = 0, 7, (9 - DAYOFWEEK(CURDATE())) % 7) DAY;
SET @past_fri = @mon - INTERVAL 10 DAY;

-- Users (single table: DTYPE tells which subclass a row is)
INSERT INTO User (id, DTYPE, username, password, name, surname, isAdmin, blocked, city, company_id) VALUES
  (1, 'User', 'admin', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Admin', 'Admin', 1, 0, NULL, NULL),
  (2, 'Company', 'laimingos', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Laimingos letenos', 'UAB', 0, 0, 'Vilnius', NULL),
  (3, 'Company', 'pukuotas', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Pūkuotas draugas', 'UAB', 0, 0, 'Kaunas', NULL),
  (4, 'Employee', 'jonas', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Jonas', 'Jonaitis', 0, 0, NULL, 2),
  (5, 'Employee', 'ruta', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Rūta', 'Rutkauskienė', 0, 0, NULL, 2),
  (6, 'Employee', 'petras', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Petras', 'Petraitis', 0, 0, NULL, 3),
  (7, 'Client', 'ona', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Ona', 'Onaitė', 0, 0, NULL, NULL),
  (8, 'Client', 'tomas', '$2a$10$456WTXlQj708S6SO7DSEX.mw4OE7zwz1Miz7mQR9hiN2NDra9ltcu', 'Tomas', 'Tomaitis', 0, 0, NULL, NULL);

-- Pets
INSERT INTO Pet (id, name, species, size, owner_id) VALUES
  (1, 'Reksas', 'DOG', 'MEDIUM', 7),
  (2, 'Murka', 'CAT', 'SMALL', 7),
  (3, 'Žvirblis', 'BIRD', 'SMALL', 8),
  (4, 'Bimas', 'DOG', 'LARGE', 8);

-- Services
INSERT INTO Service (id, title, description, serviceType, price, durationMinutes, serviceLocation, temporarilyUnavailable, active, maxPetSize, company_id) VALUES
  (1, 'Veterinarinė apžiūra', 'Bendra sveikatos apžiūra ir konsultacija', 'VETERINARY', 35.0, 30, 'AT_PROVIDER', 0, 1, 'LARGE', 2),
  (2, 'Kirpimas ir maudymas', 'Kailio kirpimas, maudymas ir nagų priežiūra', 'GROOMING', 45.0, 90, 'AT_PROVIDER', 0, 1, 'MEDIUM', 2),
  (3, 'Šuns vedžiojimas', 'Valandos pasivaikščiojimas netoli namų', 'WALKING', 12.0, 60, 'AT_CLIENT', 0, 1, 'LARGE', 3),
  (4, 'Gyvūno priežiūra namuose', 'Šėrimas ir priežiūra, kol esate išvykę', 'PET_SITTING', 25.0, 120, 'AT_CLIENT', 0, 1, 'MEDIUM', 3);

INSERT INTO Service_allowedSpecies (Service_id, allowedSpecies) VALUES
  (1, 'DOG'), (1, 'CAT'),
  (2, 'DOG'), (2, 'CAT'),
  (3, 'DOG'),
  (4, 'DOG'), (4, 'CAT'), (4, 'BIRD'), (4, 'RODENT');

-- Which caregivers provide which service
INSERT INTO Service_User (Service_id, assignedCaregivers_id) VALUES
  (1, 4), (2, 5), (3, 6), (4, 6);

-- Work schedules: Monday to Friday 09:00-17:00 with a lunch break 12:00-13:00
INSERT INTO WorkSchedule (id, employee_id, dayOfWeek, startTime, endTime, maxPets) VALUES
  (1, 4, 'MONDAY', '09:00:00', '17:00:00', 1),
  (2, 4, 'TUESDAY', '09:00:00', '17:00:00', 1),
  (3, 4, 'WEDNESDAY', '09:00:00', '17:00:00', 1),
  (4, 4, 'THURSDAY', '09:00:00', '17:00:00', 1),
  (5, 4, 'FRIDAY', '09:00:00', '17:00:00', 1),
  (6, 5, 'MONDAY', '09:00:00', '17:00:00', 2),
  (7, 5, 'TUESDAY', '09:00:00', '17:00:00', 2),
  (8, 5, 'WEDNESDAY', '09:00:00', '17:00:00', 2),
  (9, 5, 'THURSDAY', '09:00:00', '17:00:00', 2),
  (10, 5, 'FRIDAY', '09:00:00', '17:00:00', 2),
  (11, 6, 'MONDAY', '09:00:00', '17:00:00', 3),
  (12, 6, 'TUESDAY', '09:00:00', '17:00:00', 3),
  (13, 6, 'WEDNESDAY', '09:00:00', '17:00:00', 3),
  (14, 6, 'THURSDAY', '09:00:00', '17:00:00', 3),
  (15, 6, 'FRIDAY', '09:00:00', '17:00:00', 3);

INSERT INTO WorkBreak (id, workSchedule_id, breakStart, breakEnd) VALUES
  (1, 1, '12:00:00', '13:00:00'),
  (2, 2, '12:00:00', '13:00:00'),
  (3, 3, '12:00:00', '13:00:00'),
  (4, 4, '12:00:00', '13:00:00'),
  (5, 5, '12:00:00', '13:00:00'),
  (6, 6, '12:00:00', '13:00:00'),
  (7, 7, '12:00:00', '13:00:00'),
  (8, 8, '12:00:00', '13:00:00'),
  (9, 9, '12:00:00', '13:00:00'),
  (10, 10, '12:00:00', '13:00:00'),
  (11, 11, '12:00:00', '13:00:00'),
  (12, 12, '12:00:00', '13:00:00'),
  (13, 13, '12:00:00', '13:00:00'),
  (14, 14, '12:00:00', '13:00:00'),
  (15, 15, '12:00:00', '13:00:00');

-- Rūta is on vacation for a week next month
INSERT INTO UnavailablePeriod (id, employee_id, service_id, dateFrom, dateTo, type) VALUES
  (1, 5, NULL, CURDATE() + INTERVAL 30 DAY, CURDATE() + INTERVAL 37 DAY, 'VACATION');

-- Reservations: one upcoming and confirmed, one waiting for confirmation, one finished
INSERT INTO Reservation (id, client_id, pet_id, service_id, caregiver_id, startTime, endTime, status, actualStart, actualEnd, performedActions, distanceKm, fed) VALUES
  (1, 7, 1, 1, 4, @mon + INTERVAL 10 HOUR, @mon + INTERVAL 630 MINUTE, 'CONFIRMED', NULL, NULL, NULL, NULL, 0),
  (2, 8, 4, 3, 6, @past_fri + INTERVAL 10 HOUR, @past_fri + INTERVAL 11 HOUR, 'COMPLETED',
      @past_fri + INTERVAL 10 HOUR, @past_fri + INTERVAL 665 MINUTE, 'Pasivaikščiojimas Vingio parke', 4.2, 1),
  (3, 7, 2, 2, 5, @mon + INTERVAL 2 DAY + INTERVAL 14 HOUR, @mon + INTERVAL 2 DAY + INTERVAL 930 MINUTE, 'CREATED', NULL, NULL, NULL, NULL, 0);

INSERT INTO Incident (id, reservation_id, incidentMessage, regDate) VALUES
  (1, 2, 'Bimas susidūrė su kitu šunimi, sužalojimų nėra', @past_fri + INTERVAL 640 MINUTE);

-- Chat messages and a review (both live in the Message table)
INSERT INTO Message (id, DTYPE, sender_id, reservation_id, messageBody, dateCreated, readAt, edited, targetUser_id, rating, active) VALUES
  (1, 'Message', 7, 1, 'Ar reikia atsinešti skiepų pasą?', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 20 HOUR, 0, NULL, NULL, NULL),
  (2, 'Message', 4, 1, 'Taip, atsineškite, pasižiūrėsime, kada kita vakcinacija.', NOW() - INTERVAL 20 HOUR, NULL, 0, NULL, NULL, NULL),
  (3, 'Review', 8, 2, 'Puikiai pavedžiojo Bimą, gavau nuotraukų ir ataskaitą.', @past_fri + INTERVAL 1 DAY, NULL, 0, 6, 5, 1);

-- Company comments with a reply (comment tree)
INSERT INTO Comment (id, author_id, company_id, parent_id, text, dateCreated, edited) VALUES
  (1, 7, 2, NULL, 'Labai rūpestingi veterinarai, rekomenduoju!', NOW() - INTERVAL 10 DAY, 0),
  (2, 2, 2, 1, 'Ačiū, Ona! Laukiame jūsų ir Reksiuko vėl.', NOW() - INTERVAL 9 DAY, 0);
