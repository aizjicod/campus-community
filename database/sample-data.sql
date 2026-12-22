-- Sample categories. Run after schema.sql. Safe to run again.
-- There are no sample users: accounts need a hash created by PasswordUtil.

SET NAMES utf8mb4;
USE campus_community;

INSERT INTO categories (name, description, sort_order) VALUES
    ('Campus Life 校园生活', 'Everyday moments, dorm life and campus news', 10),
    ('Study 学习交流', 'Course questions, notes and exam preparation', 20),
    ('Clubs & Events 社团活动', 'Club recruitment, performances and competitions', 30),
    ('Sports 运动健身', 'Matches, training partners and fitness', 40),
    ('Food 美食分享', 'Canteen favourites and places to eat nearby', 50),
    ('Photography 摄影', 'Photos of campus, people and travel', 60),
    ('Music & Arts 音乐艺术', 'Music, painting, film and design', 70),
    ('Technology 科技', 'Programming, gadgets and student projects', 80),
    ('Marketplace 二手交易', 'Second-hand books and other items', 90),
    ('Lost & Found 失物招领', 'Lost or found something on campus', 100)
ON DUPLICATE KEY UPDATE id = id;
