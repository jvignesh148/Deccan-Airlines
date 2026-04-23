

-- ================================================================
-- ADMIN USER
-- Password: Admin@123 (BCrypt hash with 12 rounds)
-- Generate your own hash at: https://bcrypt-generator.com/
-- ================================================================

INSERT IGNORE INTO users (
    user_id, first_name, last_name, email, password_hash,
    phone, role, is_active, created_at, updated_at
) VALUES (
    1,
    'Admin',
    'Deccan',
    'admin@deccan.com',
    '$2a$12$LJ3m4ys3ez4WjMbUaJJk9eZDBPnGI0MmDaOV98bWGFa0SgvGlOBMC',
    '9000000000',
    'ADMIN',
    true,
    NOW(),
    NOW()
);
-- ================================================================
-- SECURITY QUESTIONS
-- ================================================================

INSERT IGNORE INTO security_questions (question_text, is_active) VALUES
('What is the name of your first pet?', true),
('What city were you born in?', true),
('What is your mother''s maiden name?', true),
('What was the name of your first school?', true),
('What is your favorite movie?', true),
('What is the name of the street you grew up on?', true),
('What was your childhood nickname?', true),
('What is your favorite book?', true);


-- ================================================================
-- FLIGHTS (departures from tomorrow onward so Tatkal window works)
-- Adjust dates if testing later — Tatkal needs flights within 24h
-- ================================================================

INSERT IGNORE INTO flights (flight_id, flight_number, airline_name, origin_code, dest_code,
    departure_time, arrival_time, total_seats, available_seats,
    tatkal_quota_seats, available_tatkal_seats, base_fare, status) VALUES

-- Chennai → Mumbai (tomorrow 6:45 PM — within Tatkal window for testing)
(101, 'DA 203', 'Deccan Airlines', 'MAA', 'BOM',
 DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 18 HOUR + INTERVAL 45 MINUTE,
 DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 21 HOUR,
 180, 42, 20, 12, 4599.00, 'SCHEDULED'),

-- Mumbai → Delhi (tomorrow 8:00 AM)
(102, 'DA 310', 'Deccan Airlines', 'BOM', 'DEL',
 DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 8 HOUR,
 DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 10 HOUR + INTERVAL 15 MINUTE,
 200, 85, 25, 18, 5250.00, 'SCHEDULED'),

-- Delhi → Bangalore (tomorrow 2:30 PM)
(103, 'DA 415', 'Deccan Airlines', 'DEL', 'BLR',
 DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR + INTERVAL 30 MINUTE,
 DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 17 HOUR + INTERVAL 15 MINUTE,
 160, 60, 18, 10, 4800.00, 'SCHEDULED'),

-- Chennai → Delhi (day after tomorrow 10:00 AM — outside Tatkal window)
(104, 'DA 520', 'Deccan Airlines', 'MAA', 'DEL',
 DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 10 HOUR,
 DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 12 HOUR + INTERVAL 45 MINUTE,
 180, 120, 20, 20, 6100.00, 'SCHEDULED'),

-- Bangalore → Mumbai (day after tomorrow 7:00 AM)
(105, 'DA 118', 'Deccan Airlines', 'BLR', 'BOM',
 DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 7 HOUR,
 DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 8 HOUR + INTERVAL 45 MINUTE,
 150, 95, 15, 15, 3800.00, 'SCHEDULED');


-- ================================================================
-- SEATS for Flight 101 (DA 203 MAA→BOM)
-- Regular seats: 1A-6C (18 seats)
-- Tatkal seats: T1-T6 (6 seats)
-- ================================================================

INSERT IGNORE INTO seats (seat_id, flight_id, seat_number, cabin_class, seat_type, is_available, is_tatkal, price_modifier) VALUES
-- ECONOMY regular
(5001, 101, '1A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(5002, 101, '1B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(5003, 101, '1C', 'ECONOMY', 'AISLE',  true, false, 1.00),
(5004, 101, '2A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(5005, 101, '2B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(5006, 101, '2C', 'ECONOMY', 'AISLE',  true, false, 1.00),
(5007, 101, '3A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(5008, 101, '3B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(5009, 101, '3C', 'ECONOMY', 'AISLE',  true, false, 1.00),
-- BUSINESS regular
(5010, 101, '4A', 'BUSINESS', 'WINDOW', true, false, 1.80),
(5011, 101, '4B', 'BUSINESS', 'AISLE',  true, false, 1.80),
(5012, 101, '5A', 'BUSINESS', 'WINDOW', true, false, 1.80),
(5013, 101, '5B', 'BUSINESS', 'AISLE',  true, false, 1.80),
-- FIRST regular
(5014, 101, '6A', 'FIRST', 'WINDOW', true, false, 3.00),
(5015, 101, '6B', 'FIRST', 'AISLE',  true, false, 3.00),
-- Tatkal seats
(5016, 101, 'T1', 'ECONOMY', 'WINDOW', true, true, 1.00),
(5017, 101, 'T2', 'ECONOMY', 'MIDDLE', true, true, 1.00),
(5018, 101, 'T3', 'ECONOMY', 'AISLE',  true, true, 1.00),
(5019, 101, 'T4', 'ECONOMY', 'WINDOW', true, true, 1.00),
(5020, 101, 'T5', 'ECONOMY', 'MIDDLE', true, true, 1.00),
(5021, 101, 'T6', 'ECONOMY', 'AISLE',  true, true, 1.00);


-- ================================================================
-- SEATS for Flight 102 (DA 310 BOM→DEL)
-- ================================================================

INSERT IGNORE INTO seats (seat_id, flight_id, seat_number, cabin_class, seat_type, is_available, is_tatkal, price_modifier) VALUES
(6001, 102, '1A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(6002, 102, '1B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(6003, 102, '1C', 'ECONOMY', 'AISLE',  true, false, 1.00),
(6004, 102, '2A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(6005, 102, '2B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(6006, 102, '2C', 'ECONOMY', 'AISLE',  true, false, 1.00),
(6007, 102, '3A', 'BUSINESS', 'WINDOW', true, false, 1.80),
(6008, 102, '3B', 'BUSINESS', 'AISLE',  true, false, 1.80),
-- Tatkal
(6009, 102, 'T1', 'ECONOMY', 'WINDOW', true, true, 1.00),
(6010, 102, 'T2', 'ECONOMY', 'MIDDLE', true, true, 1.00),
(6011, 102, 'T3', 'ECONOMY', 'AISLE',  true, true, 1.00),
(6012, 102, 'T4', 'ECONOMY', 'WINDOW', true, true, 1.00);


-- ================================================================
-- SEATS for Flight 103 (DA 415 DEL→BLR)
-- ================================================================

INSERT IGNORE INTO seats (seat_id, flight_id, seat_number, cabin_class, seat_type, is_available, is_tatkal, price_modifier) VALUES
(7001, 103, '1A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(7002, 103, '1B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(7003, 103, '1C', 'ECONOMY', 'AISLE',  true, false, 1.00),
(7004, 103, '2A', 'ECONOMY', 'WINDOW', true, false, 1.00),
(7005, 103, '2B', 'ECONOMY', 'MIDDLE', true, false, 1.00),
(7006, 103, '2C', 'ECONOMY', 'AISLE',  true, false, 1.00),
(7007, 103, '3A', 'BUSINESS', 'WINDOW', true, false, 1.80),
(7008, 103, '3B', 'BUSINESS', 'AISLE',  true, false, 1.80),
-- Tatkal
(7009, 103, 'T1', 'ECONOMY', 'WINDOW', true, true, 1.00),
(7010, 103, 'T2', 'ECONOMY', 'MIDDLE', true, true, 1.00),
(7011, 103, 'T3', 'ECONOMY', 'AISLE',  true, true, 1.00);


-- ================================================================
-- MEAL ITEMS
-- ================================================================

INSERT IGNORE INTO meal_items (meal_item_id, name, description, meal_type, price, is_available, allergens) VALUES
(1, 'Paneer Tikka Masala',    'Cottage cheese in spiced tomato gravy with rice',     'VEG',         250.00, true, 'Dairy'),
(2, 'Chicken Biryani',        'Hyderabadi style dum biryani with raita',             'NON_VEG',     350.00, true, 'None'),
(3, 'Vegan Buddha Bowl',      'Quinoa, roasted vegetables, tahini dressing',         'VEGAN',       280.00, true, 'Sesame'),
(4, 'Grilled Fish Platter',   'Lemon herb grilled fish with steamed vegetables',     'NON_VEG',     400.00, true, 'Fish'),
(5, 'Diabetic Friendly Thali','Low GI rice, dal, sabzi, curd — sugar free',          'DIABETIC',    300.00, true, 'Dairy'),
(6, 'Kids Fun Meal',          'Mini burger, fries, juice box, chocolate cookie',     'CHILD',       200.00, true, 'Gluten, Dairy'),
(7, 'Kosher Meal',            'Kosher certified chicken with vegetables',            'KOSHER',      450.00, true, 'None'),
(8, 'Halal Lamb Curry',       'Halal certified lamb curry with naan',                'HALAL',       420.00, true, 'Gluten'),
(9, 'Gluten Free Pasta',      'Rice pasta with pesto and grilled vegetables',        'GLUTEN_FREE', 320.00, true, 'None'),
(10, 'South Indian Meals',    'Rice, sambar, rasam, poriyal, curd, papad',           'VEG',         220.00, true, 'Dairy');