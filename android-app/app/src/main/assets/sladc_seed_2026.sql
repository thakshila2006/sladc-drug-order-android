-- SLADC 2026 Shared Data Layer Schema & Seed Data
-- Compatible with SQLite (Windows .NET 10 / Microsoft.Data.Sqlite & Android Room)
PRAGMA foreign_keys = OFF;
BEGIN TRANSACTION;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS drugs;
DROP TABLE IF EXISTS categories;

CREATE TABLE categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name_si TEXT NOT NULL UNIQUE,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE drugs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    category_id INTEGER NOT NULL,
    name_si TEXT NOT NULL,
    pack_size TEXT NOT NULL,
    unit_price REAL NOT NULL DEFAULT 0.0,
    is_active INTEGER NOT NULL DEFAULT 1,
    price_effective_date TEXT NOT NULL DEFAULT '2026-01-01',
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

CREATE TABLE orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_code TEXT NOT NULL UNIQUE,
    order_date TEXT NOT NULL,
    total_items INTEGER NOT NULL DEFAULT 0,
    total_amount REAL NOT NULL DEFAULT 0.0,
    status TEXT NOT NULL DEFAULT 'DRAFT',
    notes TEXT DEFAULT ''
);

CREATE TABLE order_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER NOT NULL,
    drug_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    unit_price REAL NOT NULL DEFAULT 0.0,
    line_total REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (drug_id) REFERENCES drugs(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_drugs_category_id ON drugs(category_id);
CREATE INDEX IF NOT EXISTS idx_drugs_name_si ON drugs(name_si);
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);

-- Seed Categories
INSERT INTO categories (id, name_si, sort_order) VALUES (1, 'අරිෂ්ට', 1);
INSERT INTO categories (id, name_si, sort_order) VALUES (2, 'ක්වාථ', 2);
INSERT INTO categories (id, name_si, sort_order) VALUES (3, 'ආසව', 3);
INSERT INTO categories (id, name_si, sort_order) VALUES (4, 'ලේහ', 4);
INSERT INTO categories (id, name_si, sort_order) VALUES (5, 'කොවිඩ් නිෂ්පාදන', 5);
INSERT INTO categories (id, name_si, sort_order) VALUES (6, 'මෝදක', 6);
INSERT INTO categories (id, name_si, sort_order) VALUES (7, 'ලේප බාම්', 7);
INSERT INTO categories (id, name_si, sort_order) VALUES (8, 'තෛල වර්ග', 8);
INSERT INTO categories (id, name_si, sort_order) VALUES (9, 'චූර්ණ', 9);
INSERT INTO categories (id, name_si, sort_order) VALUES (10, 'කල්ක', 10);
INSERT INTO categories (id, name_si, sort_order) VALUES (11, 'ලේප', 11);
INSERT INTO categories (id, name_si, sort_order) VALUES (12, 'රසායන', 12);
INSERT INTO categories (id, name_si, sort_order) VALUES (13, 'සිරප්', 13);
INSERT INTO categories (id, name_si, sort_order) VALUES (14, 'බ්ලිස්ටර් පැක් - ගුගුල්', 14);
INSERT INTO categories (id, name_si, sort_order) VALUES (15, 'බ්ලිස්ටර් පැක් - පෙති', 15);
INSERT INTO categories (id, name_si, sort_order) VALUES (16, 'බ්ලිස්ටර් පැක් - කරල්', 16);
INSERT INTO categories (id, name_si, sort_order) VALUES (17, 'බ්ලිස්ටර් පැක් - රස', 17);
INSERT INTO categories (id, name_si, sort_order) VALUES (18, 'බ්ලිස්ටර් පැක් - වටී', 18);
INSERT INTO categories (id, name_si, sort_order) VALUES (19, 'තොග ඇසුරුම් - ගුගුල්', 19);
INSERT INTO categories (id, name_si, sort_order) VALUES (20, 'තොග ඇසුරුම් - පෙති', 20);
INSERT INTO categories (id, name_si, sort_order) VALUES (21, 'තොග ඇසුරුම් - කරල්', 21);
INSERT INTO categories (id, name_si, sort_order) VALUES (22, 'තොග ඇසුරුම් - රස', 22);
INSERT INTO categories (id, name_si, sort_order) VALUES (23, 'තොග ඇසුරුම් - වටී', 23);
INSERT INTO categories (id, name_si, sort_order) VALUES (24, 'මී පැණි සහ අනෙකුත් තෙල්', 24);
INSERT INTO categories (id, name_si, sort_order) VALUES (25, 'ෆේස් වොෂ්', 25);
INSERT INTO categories (id, name_si, sort_order) VALUES (26, 'බොඩි වොෂ්', 26);
INSERT INTO categories (id, name_si, sort_order) VALUES (27, 'ෂැම්පු', 27);
INSERT INTO categories (id, name_si, sort_order) VALUES (28, 'හෑන්ඩ් වොෂ් සහ ජෙල්', 28);
INSERT INTO categories (id, name_si, sort_order) VALUES (29, 'මවුත් වොෂ්', 29);
INSERT INTO categories (id, name_si, sort_order) VALUES (30, 'ටී බෑග්', 30);
INSERT INTO categories (id, name_si, sort_order) VALUES (31, 'නව නිෂ්පාදන', 31);
INSERT INTO categories (id, name_si, sort_order) VALUES (32, 'වෙනත්', 32);

-- Seed Drugs
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (1, 1, 'අභයාරිෂ්ටය', '750 ml', 1810.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (2, 1, 'අමෘතාරිෂ්ටය', '750 ml', 1180.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (3, 1, 'අර්ජුනාරිෂ්ටය', '750 ml', 1690.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (4, 1, 'අශෝකාරිෂ්ටය', '750 ml', 1020.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (5, 1, 'අශ්වගන්ධාරිෂ්ටය', '750 ml', 2750.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (6, 1, 'බලාරිෂ්ටය', '750 ml', 1950.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (7, 1, 'දන්ත්‍යාරිෂ්ටය', '750 ml', 820.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (8, 1, 'දශමූලාරිෂ්ටය', '750 ml', 1780.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (9, 1, 'ද්‍රාක්ෂාරිෂ්ටය', '750 ml', 2570.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (10, 1, 'ඛදිරාරිෂ්ටය', '750 ml', 2720.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (11, 1, 'මුස්තාක්‍යාද්‍යාරිෂ්ටය', '750 ml', 1030.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (12, 1, 'නිම්බාරිෂ්ටය', '750 ml', 780.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (13, 1, 'සරස්වතාරිෂ්ටය', '750 ml', 770.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (14, 2, 'චිරබිල්වාදී ක්වාථය', '750 ml', 2030.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (15, 2, 'දන්තිමූල ක්වාථය', '750 ml', 1100.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (16, 2, 'ධාන්‍යපංචක ක්වාථය', '750 ml', 1180.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (17, 2, 'දාරුපර්පට ක්වාථය', '750 ml', 1260.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (18, 2, 'දශමූල ක්වාථය', '750 ml', 910.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (19, 2, 'දේවදාරු දෙබටු ක්වාථය', '750 ml', 1090.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (20, 2, 'දේවදාර පංචක ක්වාථය', '750 ml', 1270.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (21, 2, 'එරණ්ඩ සප්තක ක්වාථය', '750 ml', 920.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (22, 2, 'මධුමේහ හරණී ක්වාථය', '750 ml', 1210.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (23, 2, 'මධුමේහ හරණී ක්වාථය', '500 ml', 700.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (24, 2, 'මේද හරණී ක්වාථය', '750 ml', 1370.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (25, 2, 'නවකර්ෂක ක්වාථය', '750 ml', 1930.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (26, 2, 'පංචමූල ක්වාථය', '750 ml', 1960.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (27, 2, 'පටෝල කටුකහිරු ක්වාථය', '750 ml', 2190.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (28, 2, 'ප්‍රත්‍යක්ෂ ධාත්‍රී ක්වාථය', '750 ml', 970.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (29, 2, 'පුනර්නවාෂ්ටක ක්වාථය', '750 ml', 2220.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (30, 2, 'රාස්නා සප්තක ක්වාථය', '750 ml', 1160.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (31, 2, 'ශ්‍රේෂ්ඨ නිම්බ ක්වාථය', '750 ml', 1010.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (32, 2, 'ත්‍රිකටුකාදී ක්වාථය', '750 ml', 2150.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (33, 2, 'ත්‍රිඵලා ක්වාථය', '750 ml', 1050.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (34, 2, 'ත්‍රිකාලුහිංගු ක්වාථය', '750 ml', 5410.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (35, 2, 'යක්ෂාක්ෂ්‍යාදී ක්වාථය', '750 ml', 1280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (36, 2, 'මහා රාස්නාදී ක්වාථය', '750 ml', 1700.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (37, 2, 'ශාරිවාදී ක්වාථය', '750 ml', 2300.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (38, 2, 'රාස්නා සීග්‍ර ක්වාථය', '750 ml', 1150.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (39, 2, 'හර්ද්‍රාදී ක්වාථය', '750 ml', 1160.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (40, 3, 'අරවින්දාසවය', '750 ml', 880.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (41, 3, 'චන්දනාසවය', '750 ml', 900.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (42, 3, 'කනකාසවය', '750 ml', 980.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (43, 3, 'ලෞහාසවය', '750 ml', 1060.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (44, 3, 'පිප්පල්‍යාද්‍යාසවය', '750 ml', 1030.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (45, 3, 'පුනර්නවාසවය', '750 ml', 890.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (46, 3, 'ශාරිබාද්‍යාසවය', '750 ml', 1660.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (47, 3, 'උශීරාසවය', '750 ml', 890.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (48, 4, 'ච්‍යවනප්‍රාශය', '400 g', 2530.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (49, 4, 'කණ්ටකාර්‍යාවලේහය', '400 g', 3950.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (50, 4, 'කුෂ්මාණ්ඩකාවලේහය', '400 g', 4480.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (51, 4, 'වාසාවලේහය', '400 g', 1500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (52, 4, 'වෙල්ලවෙන්ගයම් ලේහය', '400 g', 2150.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (53, 5, 'සුවධරණී', '500 g', 870.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (54, 5, 'සුවධරණී', '50 g', 160.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (55, 5, 'ගුඩුච්චාදී කෂාය', '500 g', 2960.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (56, 5, 'ගුඩුච්චාදී කෂාය', '50 g', 260.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (57, 5, 'ධූමයානය', '50 g', 200.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (58, 6, 'කාමේශ්වරී මෝදකය', '50 g', 430.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (59, 6, 'මදන මෝදකය', '100 g', 750.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (60, 7, 'ලේප බාම්', '15 g', 270.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (61, 7, 'ලේප බාම්', '10 g', 195.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (62, 7, 'ලේප බාම්', '5 g', 80.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (63, 8, 'අශ්වගන්ධ තෛලය', '750 ml', 6000.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (64, 8, 'බකුචි තෛලය', '750 ml', 2450.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (65, 8, 'බටු තෛලය', '750 ml', 5720.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (66, 8, 'භෘංගාමලක තෛලය', '750 ml', 6000.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (67, 8, 'දිව්‍යංගනාදී තෛලය', '750 ml', 3170.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (68, 8, 'ඉරිමේදාදී තෛලය', '750 ml', 3780.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (69, 8, 'කැඩුම් බිඳුම් තෛලය', '750 ml', 3000.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (70, 8, 'කෝලශ්ලේෂ්ම තෛලය', '750 ml', 5500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (71, 8, 'මහා කොරණ්ඩ තෛලය', '750 ml', 6400.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (72, 8, 'මහා මාෂ තෛලය', '750 ml', 8250.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (73, 8, 'නාරායණ තෛලය', '750 ml', 5950.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (74, 8, 'නීල්‍යාදී තෛලය', '750 ml', 3710.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (75, 8, 'නිල්ම තෛලය', '750 ml', 1750.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (76, 8, 'නිර්ගුණ්ඩ්‍යාදී තෛලය', '750 ml', 3650.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (77, 8, 'පට තෛලය', '750 ml', 6300.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (78, 8, 'ප්‍රාණජීව තෛලය', '750 ml', 7090.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (79, 8, 'පීනස් තෛලය', '750 ml', 4380.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (80, 8, 'පිණ්ඩ තෛලය', '750 ml', 3950.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (81, 8, 'සර්ෂපාදී තෛලය', '750 ml', 3450.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (82, 8, 'සර්වවිෂාදී තෛලය', '750 ml', 6240.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (83, 8, 'සීතෝදක තෛලය', '750 ml', 4500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (84, 8, 'ශූලහර තෛලය', '750 ml', 3550.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (85, 8, 'සිද්ධාර්ථ තෛලය', '750 ml', 5500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (86, 8, 'ත්‍රිඵලා තෛලය', '750 ml', 3600.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (87, 8, 'විසර්පහර තෛලය', '750 ml', 3560.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (88, 8, 'වාතවිදුරංග තෛලය', '750 ml', 8050.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (89, 8, 'සරස්වතී තෛලය', '750 ml', 0.00, 0, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (90, 8, 'පස් තෙල්', '750 ml', 0.00, 0, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (91, 8, 'කෙන්ද පෙරළුම් තෛලය', '750 ml', 3272.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (92, 8, 'කුබ්ජ ප්‍රසාරණී තෛලය', '750 ml', 5910.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (93, 8, 'බලකොරණ්ඩ තෛලය', '750 ml', 6800.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (94, 9, 'අශ්වගන්ධ චූර්ණය', '500 g', 2600.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (95, 9, 'අවිපත්තිකර චූර්ණය', '500 g', 1460.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (96, 9, 'භාස්කරලවණ චූර්ණය', '500 g', 2050.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (97, 9, 'දශාංග ලේප චූර්ණය', '500 g', 3050.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (98, 9, 'ධාත්‍රී චූර්ණය', '500 g', 810.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (99, 9, 'හිංගුවෂ්ටක චූර්ණය', '500 g', 7970.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (100, 9, 'හිසතෙල් ගෑමේ චූර්ණය', '500 g', 0.00, 0, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (101, 9, 'ජාතිඵලාදී චූර්ණය', '500 g', 5930.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (102, 9, 'කට්ඵල චූර්ණය', '500 g', 1980.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (103, 9, 'මණිභද්‍ර චූර්ණය', '500 g', 990.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (104, 9, 'මංජනේ සෘක් චූර්ණය', '500 g', 1200.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (105, 9, 'පුෂ්‍යානුග චූර්ණය', '500 g', 4280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (106, 9, 'සීතෝපලාදී චූර්ණය', '500 g', 3915.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (107, 9, 'ශෘංගාදී චූර්ණය', '500 g', 4990.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (108, 9, 'සුදර්ශන චූර්ණය', '500 g', 2710.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (109, 9, 'සුකුමාර චූර්ණය', '500 g', 730.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (110, 9, 'තාලීසාදී චූර්ණය', '500 g', 1970.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (111, 9, 'ත්‍රිඵලා චූර්ණය', '500 g', 1020.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (112, 9, 'වජ්ජක්ෂාර චූර්ණය', '500 g', 3570.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (113, 9, 'සෆූෆේ සුරිංජාන්', '500 g', 2770.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (114, 9, 'ස්ථූලහරණී චූර්ණය', '500 g', 1250.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (115, 10, 'බුද්ධරාජ කල්කය', '250 g', 7515.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (116, 10, 'චන්ද්‍ර කල්කය', '250 g', 1550.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (117, 10, 'දේශදුන් කල්කය', '400 g', 1840.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (118, 10, 'දේශදුන් කල්කය', '250 g', 1180.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (119, 10, 'නවරත්න කල්කය', '250 g', 1000.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (120, 10, 'ශර්කරාදී කල්කය', '250 g', 2050.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (121, 11, 'ලාක්ෂාදී ලේපය', '250 g', 1180.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (122, 11, 'රෝගනිකාෂ් ලේපය', '250 g', 1380.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (123, 11, 'තිලාදී ලේපය', '250 g', 1400.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (124, 12, 'රණහංස රසායනය (ගජබල)', '50 g', 2750.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (125, 13, 'ධරණී සිරප්', '750 ml', 2260.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (126, 13, 'ධරණී සිරප්', '200 ml', 650.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (127, 13, 'කණ්ටකාරී සිරප්', '750 ml', 4520.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (128, 13, 'මධුක සිරප්', '750 ml', 2590.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (129, 13, 'සිද්ධ ජීවාමෘත සිරප්', '750 ml', 6400.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (130, 13, 'සිද්ධ ජීවාමෘත සිරප්', '500 ml', 4280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (131, 13, 'වාසක සිරප්', '750 ml', 1200.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (132, 14, 'කෛශෝර ගුගුල්', 'පෙති 30', 462.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (133, 14, 'ගෝක්ෂුර ගුගුල්', 'පෙති 30', 520.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (134, 14, 'යෝගරාජ ගුගුල්', 'පෙති 30', 445.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (135, 15, 'මේදහරණී පෙති', 'පෙති 30', 368.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (136, 15, 'ත්‍රිඵලා පෙති', 'පෙති 30', 329.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (137, 15, 'සුදර්ශන පෙති', 'පෙති 30', 414.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (138, 15, 'දාරුපර්පට පෙති', 'පෙති 30', 613.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (139, 16, 'සුදර්ශන කරල්', 'කරල් 30', 553.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (140, 16, 'සුවධරණී කරල්', 'කරල් 30', 530.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (141, 16, 'කුරුඳු කරල්', 'කරල් 30', 507.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (142, 16, 'කොතලහිඹුටු කරල්', 'කරල් 30', 492.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (143, 16, 'ධාත්‍රී කරල්', 'කරල් 30', 537.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (144, 16, 'මේදහරණී කරල්', 'කරල් 30', 491.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (145, 16, 'අශ්වගන්ධ කරල්', 'කරල් 30', 549.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (146, 17, 'ත්‍රිභුවන කීර්ති රස', 'ගුලි 30', 531.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (147, 17, 'පුනර්නවාදී මණ්ඩූර', 'ගුලි 30', 1143.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (148, 17, 'මෘත්‍යුංජය රස', 'ගුලි 30', 714.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (149, 17, 'රාමබාණ රස', 'ගුලි 30', 445.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (150, 17, 'වාතගජේන්ද්‍රසිංහ රස', 'ගුලි 30', 447.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (151, 17, 'ශ්වාසකුඨාර රස', 'ගුලි 30', 620.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (152, 17, 'සෝමනාථ රස', 'ගුලි 30', 327.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (153, 18, 'ආරෝග්‍යවර්ධන වටී', 'ගුලි 30', 394.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (154, 18, 'ක්‍රිමිඝාතනී වටී', 'ගුලි 30', 344.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (155, 18, 'සීතාරාම වටී', 'ගුලි 30', 341.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (156, 18, 'ජීවනානන්ද වටී', 'ගුලි 30', 440.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (157, 18, 'සුරන් විදුර වටී', 'ගුලි 30', 384.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (158, 18, 'මහා ශංඛ වටී', 'ගුලි 30', 1329.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (159, 18, 'සර්පගන්ධ වටී', 'ගුලි 30', 316.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (160, 18, 'චන්ද්‍රප්‍රභා වටී', 'ගුලි 30', 516.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (161, 19, 'කෛශෝර ගුගුල්', 'පෙති 500', 2625.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (162, 19, 'ගෝක්ෂුර ගුගුල්', 'පෙති 500', 2890.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (163, 19, 'යෝගරාජ ගුගුල්', 'පෙති 500', 2450.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (164, 19, 'කාංචනාර ගුගුල්', 'පෙති 500', 2585.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (165, 20, 'මේදහරණී පෙති', 'පෙති 500', 1275.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (166, 20, 'සුදර්ශන පෙති', 'පෙති 500', 1190.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (167, 20, 'පුනර්නවාෂ්ටක පෙති', 'පෙති 500', 4275.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (168, 20, 'දාරුපර්පට පෙති', 'පෙති 500', 6020.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (169, 21, 'සුදර්ශන කරල්', 'කරල් 500', 1720.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (170, 21, 'සුවධරණී කරල්', 'කරල් 500', 1977.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (171, 21, 'මේදහරණී කරල්', 'කරල් 500', 1880.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (172, 21, 'අශ්වගන්ධ කරල්', 'කරල් 500', 2360.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (173, 22, 'ත්‍රිභුවන කීර්ති රස', 'ගුලි 1000', 8795.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (174, 22, 'ත්‍රිභුවන කීර්ති රස', 'ගුලි 2000', 17435.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (175, 22, 'පුනර්නවාදී මණ්ඩූර', 'ගුලි 500', 10150.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (176, 22, 'මෘත්‍යුංජය රස', 'ගුලි 1000', 16550.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (177, 22, 'මෘත්‍යුංජය රස', 'ගුලි 2000', 32910.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (178, 22, 'රාමබාණ රස', 'ගුලි 2000', 12730.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (179, 22, 'වාතගජේන්ද්‍රසිංහ රස', 'ගුලි 1000', 6320.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (180, 22, 'වාතගජේන්ද්‍රසිංහ රස', 'ගුලි 2000', 12500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (181, 22, 'ශ්වාසකුඨාර රස', 'ගුලි 1000', 11840.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (182, 22, 'ශ්වාසකුඨාර රස', 'ගුලි 2000', 23520.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (183, 22, 'සෝමනාථ රස', 'ගුලි 2000', 5450.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (184, 23, 'ආරෝග්‍යවර්ධන වටී', 'ගුලි 2000', 7100.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (185, 23, 'ක්‍රිමිඝාතනී වටී', 'ගුලි 2000', 4585.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (186, 23, 'සීතාරාම වටී', 'ගුලි 2000', 6580.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (187, 23, 'ජීවනානන්ද වටී', 'ගුලි 2000', 12910.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (188, 23, 'සුරන් විදුර වටී', 'ගුලි 2000', 10175.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (189, 23, 'මහා ශංඛ වටී', 'ගුලි 250', 5425.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (190, 23, 'මහා ශංඛ වටී', 'ගුලි 500', 10565.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (191, 23, 'සර්පගන්ධ වටී', 'ගුලි 500', 1260.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (192, 23, 'චන්ද්‍රප්‍රභා වටී', 'ගුලි 500', 3000.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (193, 24, 'මී පැණි', '250 ml', 1500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (194, 24, 'එඬරු තෙල්', '250 ml', 1040.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (195, 24, 'ගිතෙල්', '250 ml', 1900.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (196, 24, 'මී තෙල්', '250 ml', 990.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (197, 24, 'කොහොඹ තෙල්', '250 ml', 1150.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (198, 24, 'අබ තෙල්', '250 ml', 920.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (199, 24, 'පස් තෙල්', '250 ml', 0.00, 0, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (200, 24, 'තල තෙල්', '250 ml', 750.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (201, 25, 'සුදු හඳුන් ෆේස් වොෂ්', '100 ml', 460.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (202, 25, 'සුදු හඳුන් ෆේස් වොෂ්', '50 ml', 290.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (203, 25, 'ගස්ලබු ෆේස් වොෂ්', '100 ml', 490.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (204, 25, 'ගස්ලබු ෆේස් වොෂ්', '50 ml', 280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (205, 25, 'පිපිඤ්ඤා ෆේස් වොෂ්', '100 ml', 450.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (206, 25, 'පිපිඤ්ඤා ෆේස් වොෂ්', '50 ml', 280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (207, 25, 'කැරට් ෆේස් වොෂ්', '100 ml', 280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (208, 25, 'කැරට් ෆේස් වොෂ්', '50 ml', 160.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (209, 25, 'රත් හඳුන් ෆේස් වොෂ්', '100 ml', 480.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (210, 25, 'රත් හඳුන් ෆේස් වොෂ්', '50 ml', 320.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (211, 26, 'වෙනිවැල් බොඩි වොෂ්', '210 ml', 590.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (212, 26, 'වෙනිවැල් බොඩි වොෂ්', '100 ml', 350.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (213, 26, 'පංචවල්කල බොඩි වොෂ්', '210 ml', 560.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (214, 26, 'පංචවල්කල බොඩි වොෂ්', '100 ml', 275.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (215, 27, 'කෝමාරිකා ෂැම්පු', '95 ml', 395.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (216, 27, 'කෝමාරිකා ෂැම්පු', '105 ml', 430.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (217, 28, 'වෙනිවැල් හෑන්ඩ් වොෂ්', '300 ml', 890.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (218, 28, 'එතෝ කෝමාරිකා හෑන්ඩ් ජෙල්', '300 ml', 900.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (219, 28, 'එතෝ කෝමාරිකා හෑන්ඩ් ජෙල්', '65 ml', 235.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (220, 28, 'එතෝ කෝමාරිකා හෑන්ඩ් ජෙල්', '50 ml', 190.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (221, 29, 'මවුත් වොෂ් (පැකට් 10)', 'පැකට් 10', 160.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (222, 29, 'මවුත් වොෂ් (පැකට් 25)', 'පැකට් 25', 340.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (223, 30, 'ඉරමුසු ටී බෑග්', '2g x 25', 800.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (224, 30, 'කුරුඳු ටී බෑග්', '2g x 25', 600.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (225, 30, 'කොතලහිඹුටු ටී බෑග්', '2g x 25', 350.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (226, 30, 'මස්බැද්ද මිශ්‍ර ටී බෑග්', '2g x 25', 520.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (227, 30, 'මස්බැද්ද මිශ්‍ර ටී බෑග්', '2g x 10', 280.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (228, 30, 'නෙල්ලි රසකිඳ ටී බෑග්', '2g x 25', 440.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (229, 31, 'තැවිලි පොට්ටනි (පිණ්ඩ/නිර්ගුණ්ඩ්‍යාදී/නාරායණ)', 'පෙට්ටි 1', 500.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (230, 31, 'ප්‍රථමාධාර පෙට්ටිය', 'පෙට්ටි 1', 6600.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (231, 31, 'සගන්ධ තෙල් ඇසුරුම', 'පෙට්ටි 1', 1425.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (232, 31, 'පංචවල්කල ෂැම්පු', '95 ml', 300.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (233, 31, 'රත් හඳුන් බොඩි වොෂ්', '200 ml', 580.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (234, 31, 'පිණ්ඩ බාම්', '50 g', 480.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (235, 31, 'ඇටමිදුළු පේස්ට් (Bone Marrow Paste)', '50 g', 615.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (236, 32, 'පස්පංගුව', '50 g', 140.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (237, 32, 'පේයාව', '5 g', 45.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (238, 32, 'තැම්බුම්හොදි (රසම්)', '5 g', 45.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (239, 32, 'සුදු හඳුන් කුඩු', '50 g', 475.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (240, 32, 'පැඟිරි තෙල්', '50 ml', 380.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (241, 32, 'වෙනිවැල් සැනිටයිසර්', '100 ml', 480.00, 1, '2026-01-01');
INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES (242, 32, 'බුලත් සැප (Bulath Sape)', '30 g', 160.00, 1, '2026-01-01');

COMMIT;
PRAGMA foreign_keys = ON;
