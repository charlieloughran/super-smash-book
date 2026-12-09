-- Super Smashbook demo seed data
--
-- Fills the development database with Super Smash Bros characters, their posts,
-- comments, likes and friendships, so the feed, profiles, search and friends
-- pages have something to show.
--
-- This is NOT a Flyway migration on purpose: it lives outside db/migration so it
-- never runs against the test database or production. Run it by hand:
--
--   psql -d acebook_springboot_development -f src/main/resources/db/seeds/smash_seed.sql
--
-- Run the app once first (./gradlew bootRun) so Flyway has created the tables.
--
-- It is safe to run again: it deletes the previous seed data first. Every seed
-- user has a username ending in @smashbook.test, which is how it finds them.
-- Real users who signed in through Zitadel are never deleted.

BEGIN;

-- 1. Clear out any previous seed data ---------------------------------------
-- posts.user_id and comments.user_id are ON DELETE SET NULL (not CASCADE), so
-- the seed users' posts and comments are deleted explicitly before the users.
-- Likes and friendships cascade on their own.

DELETE FROM comments WHERE user_id IN (SELECT id FROM users WHERE username LIKE '%@smashbook.test');
DELETE FROM posts    WHERE user_id IN (SELECT id FROM users WHERE username LIKE '%@smashbook.test');
DELETE FROM users    WHERE username LIKE '%@smashbook.test';

-- 2. Users ------------------------------------------------------------------

INSERT INTO users (username, enabled, name, bio, image) VALUES
    ('mario@smashbook.test', true, 'Mario', 'Plumber. Kart racer. Part-time doctor. It''s-a me!',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796817138/mario.jpg'),
    ('luigi@smashbook.test', true, 'Luigi', 'Player 2 forever. Professional ghost hunter. Afraid of most things.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796816483/luigi.jpg'),
    ('peach@smashbook.test', true, 'Princess Peach', 'Ruler of the Mushroom Kingdom. Baker of cakes. Frequently kidnapped, never defeated.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796816501/peach.png'),
    ('bowser@smashbook.test', true, 'Bowser', 'King of the Koopas. Dad of eight. Castle owner. Misunderstood.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796816517/bowser.jpg'),
    ('link@smashbook.test', true, 'Link', '...',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796817282/link.jpg'),
    ('zelda@smashbook.test', true, 'Zelda', 'Princess of Hyrule. Researcher. The game is named after me, actually.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796817809/zelda.jpg'),
    ('ganondorf@smashbook.test', true, 'Ganondorf', 'Gerudo King. Triforce of Power holder. Open to new opportunities in Hyrule.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818067/ganondorf.jpg'),
    ('samus@smashbook.test', true, 'Samus Aran', 'Bounty hunter. Galactic Federation contractor. Yes, I''m the one in the suit.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818158/samus.jpg'),
    ('kirby@smashbook.test', true, 'Kirby', 'Poyo! Star warrior from Dream Land. Will eat anything.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818263/kirby.jpg'),
    ('dedede@smashbook.test', true, 'King Dedede', 'Self-proclaimed king of Dream Land. Hammer enthusiast. Kirby rival.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818380/king_dedede.jpg'),
    ('pikachu@smashbook.test', true, 'Pikachu', 'Pika pika! Electric mouse. Ketchup connoisseur.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818472/pikachu.jpg'),
    ('jigglypuff@smashbook.test', true, 'Jigglypuff', 'Singer. Songwriter. Why does everyone fall asleep at my gigs?',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818631/igglypuff.jpg'),
    ('dk@smashbook.test', true, 'Donkey Kong', 'DK. Donkey Kong. Banana hoarder. Has a tie.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818720/donkey_kong.png'),
    ('fox@smashbook.test', true, 'Fox McCloud', 'Leader of Star Fox. Pilot. Can''t let you do that, Star Wolf.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796818897/fox-mccloud.jpg'),
    ('falco@smashbook.test', true, 'Falco Lombardi', 'Star Fox ace pilot. Personal best: everything.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796819054/falco.jpg'),
    ('captainfalcon@smashbook.test', true, 'Captain Falcon', 'F-Zero champion. Bounty hunter. Show me your moves!',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796819178/captain_faclon.jpg'),
    ('ness@smashbook.test', true, 'Ness', 'From Onett. Baseball cap, baseball bat, PSI powers. Mum makes great steak.',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796819328/ness.jpg'),
    ('yoshi@smashbook.test', true, 'Yoshi', 'Dinosaur. Egg thrower. Mario''s ride. Yoshi!',
     'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796819340/yoshi.png');
    -- 3. Posts ------------------------------------------------------------------
-- created_at is spread over the last few days so the feed has a sensible order
-- (newest first). Users are matched by username, so ids never need hardcoding.

INSERT INTO posts (content, user_id, created_at, image)
SELECT p.content, u.id, now() - p.age, p.image
FROM (VALUES
    ('mario@smashbook.test', 'Just saved the princess again. Third time this week. Anyone know a good locksmith for castles?', interval '3 days 4 hours', NULL),
    ('bowser@smashbook.test', 'For the record, I was just inviting Peach round for dinner. The cage was decorative.', interval '3 days 2 hours',
    'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796826179/Lakeshore_Subspace_Emissary.png'),
    ('peach@smashbook.test', 'Baked a cake for everyone at the castle. Mario, it''s for EVERYONE.', interval '3 days', NULL),
    ('luigi@smashbook.test', 'Does anyone else feel like they''re always in someone''s shadow? Asking for a friend. The friend is me.', interval '2 days 20 hours', NULL),
    ('link@smashbook.test', 'Hyah!', interval '2 days 18 hours', NULL),
    ('zelda@smashbook.test', 'Reminder: I am Zelda. He is Link. Please stop tagging him in my photos.', interval '2 days 15 hours', NULL),
    ('ganondorf@smashbook.test', 'Looking to connect with like-minded people interested in power, wisdom and courage. Mostly power.', interval '2 days 12 hours', NULL),
    ('kirby@smashbook.test', 'Poyo! Ate a whole buffet. Now I can breathe fire.', interval '2 days 9 hours', NULL),
    ('dedede@smashbook.test', 'Whoever ate all the food in my castle: I KNOW IT WAS YOU, KIRBY.', interval '2 days 8 hours',
    'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796825943/Cook_Kirby.jpg'),
    ('pikachu@smashbook.test', 'Pika pika pi! Pikachu!', interval '2 days 2 hours',
    'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796827017/twis2-dj-pikachu-episode-08-wwe-2k25_feature.jpg'),
    ('jigglypuff@smashbook.test', 'New single drops tonight. Lullaby vibes. Please stay awake for the whole thing this time.', interval '1 day 22 hours', NULL),
    ('samus@smashbook.test', 'Another planet, another Metroid. Taking contracts for next month.', interval '1 day 18 hours', NULL),
    ('dk@smashbook.test', 'Someone has stolen my banana hoard. Again. Diddy and I are on the case.', interval '1 day 14 hours',
    'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796825988/SSBU_Diddy_Kong_Banana_Peel.png'),
    ('fox@smashbook.test', 'Barrel roll training this afternoon for the whole team. Slippy, that means you too.', interval '1 day 10 hours', NULL),
    ('falco@smashbook.test', 'Personally I don''t need barrel roll training.', interval '1 day 9 hours', NULL),
    ('captainfalcon@smashbook.test', 'FALCON PUNCH! Just set a new lap record at Mute City. Show me your moves!', interval '1 day 2 hours',
    'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796826282/Falcon_Punch_SSB4.jpg'),
    ('ness@smashbook.test', 'Mum made steak. Best day ever. PK Fire is also going well.', interval '20 hours', NULL),
    ('yoshi@smashbook.test', 'Yoshi! Ate 47 apples today. Feeling egg-cellent.', interval '16 hours', NULL),
    ('mario@smashbook.test', 'Smash Bros tournament at the castle this Friday. Bring your own controller. No items, Fox only, Final Destination.', interval '6 hours', NULL),
    ('bowser@smashbook.test', 'I would like to formally enter the tournament. I will not be kidnapping anyone during it.', interval '3 hours',
    'https://res.cloudinary.com/q1pbcqgl/image/upload/v1796827172/f64ece626183b19fb742c01238e8748d.jpg'),
    ('kirby@smashbook.test', 'Poyo poyo! Who brought snacks for Friday?', interval '1 hour', NULL)
) AS p(username, content, age, image)
JOIN users u ON u.username = p.username;

-- 4. Comments ---------------------------------------------------------------
-- Each comment points at a post by its author and a unique bit of its text.

INSERT INTO comments (post_id, user_id, content, created_at)
SELECT po.id, cu.id, c.content, po.created_at + c.delay
FROM (VALUES
  ('mario@smashbook.test',  'locksmith',            'peach@smashbook.test',         'Thank you Mario! Cake is on its way.',                       interval '30 minutes'),
  ('mario@smashbook.test',  'locksmith',            'bowser@smashbook.test',        'The locks are fine. I have a key.',                          interval '1 hour'),
  ('bowser@smashbook.test', 'decorative',           'mario@smashbook.test',         'Nice try Bowser.',                                           interval '20 minutes'),
  ('peach@smashbook.test',  'for EVERYONE',         'mario@smashbook.test',         'Wahoo! Saving a slice for Luigi. Probably.',                 interval '15 minutes'),
  ('peach@smashbook.test',  'for EVERYONE',         'kirby@smashbook.test',         'Poyo!',                                                      interval '16 minutes'),
  ('luigi@smashbook.test',  'shadow',               'yoshi@smashbook.test',         'Yoshi! (I see you Luigi)',                                   interval '2 hours'),
  ('luigi@smashbook.test',  'shadow',               'mario@smashbook.test',         'Bro you''re the best. Year of Luigi forever.',               interval '3 hours'),
  ('link@smashbook.test',   'Hyah!',                'zelda@smashbook.test',         'Very insightful as always.',                                 interval '1 hour'),
  ('zelda@smashbook.test',  'stop tagging',         'link@smashbook.test',          '...',                                                        interval '40 minutes'),
  ('zelda@smashbook.test',  'stop tagging',         'ganondorf@smashbook.test',     'Interesting. And where exactly is your Triforce kept?',      interval '2 hours'),
  ('dedede@smashbook.test', 'I KNOW IT WAS YOU',    'kirby@smashbook.test',         'Poyo?',                                                      interval '5 minutes'),
  ('pikachu@smashbook.test','Pika pika pi',         'jigglypuff@smashbook.test',    'Jiggly! Come to my show tonight!',                           interval '1 hour'),
  ('jigglypuff@smashbook.test','New single',        'pikachu@smashbook.test',       'Pika... zzz',                                                interval '3 hours'),
  ('fox@smashbook.test',    'Barrel roll',          'falco@smashbook.test',         'Not coming.',                                                interval '10 minutes'),
  ('falco@smashbook.test',  'don''t need',          'fox@smashbook.test',           'See you at 3, Falco.',                                       interval '5 minutes'),
  ('captainfalcon@smashbook.test','Mute City',      'samus@smashbook.test',         'Not bad. Rematch on Zebes.',                                 interval '2 hours'),
  ('mario@smashbook.test',  'tournament',           'fox@smashbook.test',           'Fox only? Finally, a fair rule set.',                        interval '30 minutes'),
  ('mario@smashbook.test',  'tournament',           'falco@smashbook.test',         'Falco is basically Fox. I''m in.',                           interval '45 minutes'),
  ('mario@smashbook.test',  'tournament',           'ness@smashbook.test',          'Can I bring my mum?',                                        interval '1 hour'),
  ('bowser@smashbook.test', 'formally enter',       'peach@smashbook.test',         'I''ll believe that when I see it.',                          interval '20 minutes'),
  ('kirby@smashbook.test',  'snacks for Friday',    'dedede@smashbook.test',        'Absolutely not after last time.',                            interval '10 minutes')
) AS c(post_author, post_match, commenter, content, delay)
JOIN users pu ON pu.username = c.post_author
JOIN posts po ON po.user_id = pu.id AND po.content LIKE '%' || c.post_match || '%'
JOIN users cu ON cu.username = c.commenter;

-- 5. Likes ------------------------------------------------------------------

INSERT INTO likes (user_id, post_id)
SELECT lu.id, po.id
FROM (VALUES
  ('mario@smashbook.test',  'locksmith',     'peach@smashbook.test'),
  ('mario@smashbook.test',  'locksmith',     'luigi@smashbook.test'),
  ('mario@smashbook.test',  'locksmith',     'yoshi@smashbook.test'),
  ('peach@smashbook.test',  'for EVERYONE',  'mario@smashbook.test'),
  ('peach@smashbook.test',  'for EVERYONE',  'kirby@smashbook.test'),
  ('peach@smashbook.test',  'for EVERYONE',  'yoshi@smashbook.test'),
  ('peach@smashbook.test',  'for EVERYONE',  'luigi@smashbook.test'),
  ('luigi@smashbook.test',  'shadow',        'mario@smashbook.test'),
  ('luigi@smashbook.test',  'shadow',        'yoshi@smashbook.test'),
  ('zelda@smashbook.test',  'stop tagging',  'peach@smashbook.test'),
  ('zelda@smashbook.test',  'stop tagging',  'samus@smashbook.test'),
  ('kirby@smashbook.test',  'buffet',        'yoshi@smashbook.test'),
  ('kirby@smashbook.test',  'buffet',        'pikachu@smashbook.test'),
  ('dedede@smashbook.test', 'I KNOW IT WAS YOU', 'bowser@smashbook.test'),
  ('pikachu@smashbook.test','Pika pika pi',  'ness@smashbook.test'),
  ('pikachu@smashbook.test','Pika pika pi',  'jigglypuff@smashbook.test'),
  ('pikachu@smashbook.test','Pika pika pi',  'kirby@smashbook.test'),
  ('samus@smashbook.test',  'Metroid',       'captainfalcon@smashbook.test'),
  ('samus@smashbook.test',  'Metroid',       'fox@smashbook.test'),
  ('dk@smashbook.test',     'banana hoard',  'yoshi@smashbook.test'),
  ('fox@smashbook.test',    'Barrel roll',   'samus@smashbook.test'),
  ('captainfalcon@smashbook.test', 'FALCON PUNCH', 'ness@smashbook.test'),
  ('captainfalcon@smashbook.test', 'FALCON PUNCH', 'falco@smashbook.test'),
  ('captainfalcon@smashbook.test', 'FALCON PUNCH', 'dk@smashbook.test'),
  ('ness@smashbook.test',   'steak',         'luigi@smashbook.test'),
  ('mario@smashbook.test',  'tournament',    'fox@smashbook.test'),
  ('mario@smashbook.test',  'tournament',    'falco@smashbook.test'),
  ('mario@smashbook.test',  'tournament',    'peach@smashbook.test'),
  ('mario@smashbook.test',  'tournament',    'link@smashbook.test'),
  ('mario@smashbook.test',  'tournament',    'kirby@smashbook.test'),
  ('mario@smashbook.test',  'tournament',    'captainfalcon@smashbook.test'),
  ('bowser@smashbook.test', 'formally enter','ganondorf@smashbook.test'),
  ('kirby@smashbook.test',  'snacks for Friday', 'yoshi@smashbook.test')
) AS l(post_author, post_match, liker)
JOIN users pu ON pu.username = l.post_author
JOIN posts po ON po.user_id = pu.id AND po.content LIKE '%' || l.post_match || '%'
JOIN users lu ON lu.username = l.liker
ON CONFLICT (user_id, post_id) DO NOTHING;

-- 6. Friendships ------------------------------------------------------------
-- accepted = true is a friendship, false is a pending request from
-- requester to addressee.

INSERT INTO friendships (requester_id, addressee_id, accepted)
SELECT r.id, a.id, f.accepted
FROM (VALUES
  ('mario@smashbook.test',   'luigi@smashbook.test',        true),
  ('mario@smashbook.test',   'peach@smashbook.test',        true),
  ('mario@smashbook.test',   'yoshi@smashbook.test',        true),
  ('mario@smashbook.test',   'dk@smashbook.test',           true),
  ('luigi@smashbook.test',   'yoshi@smashbook.test',        true),
  ('peach@smashbook.test',   'zelda@smashbook.test',        true),
  ('link@smashbook.test',    'zelda@smashbook.test',        true),
  ('samus@smashbook.test',   'captainfalcon@smashbook.test',true),
  ('fox@smashbook.test',     'falco@smashbook.test',        true),
  ('kirby@smashbook.test',   'pikachu@smashbook.test',      true),
  ('pikachu@smashbook.test', 'jigglypuff@smashbook.test',   true),
  ('ness@smashbook.test',    'pikachu@smashbook.test',      true),
  ('bowser@smashbook.test',  'peach@smashbook.test',        false),
  ('bowser@smashbook.test',  'mario@smashbook.test',        false),
  ('ganondorf@smashbook.test','zelda@smashbook.test',       false),
  ('dedede@smashbook.test',  'kirby@smashbook.test',        false)
) AS f(requester, addressee, accepted)
JOIN users r ON r.username = f.requester
JOIN users a ON a.username = f.addressee
ON CONFLICT DO NOTHING;

-- 7. Make the seed data reach real users ------------------------------------
-- Everyone who has already signed in gets a pending friend request from Mario
-- and is already friends with Kirby, so the friends page works straight away.
-- Sign in once before running this file if you want to be included.

INSERT INTO friendships (requester_id, addressee_id, accepted)
SELECT m.id, u.id, false
FROM users u, users m
WHERE m.username = 'mario@smashbook.test'
  AND u.username NOT LIKE '%@smashbook.test'
ON CONFLICT DO NOTHING;

INSERT INTO friendships (requester_id, addressee_id, accepted)
SELECT k.id, u.id, true
FROM users u, users k
WHERE k.username = 'kirby@smashbook.test'
  AND u.username NOT LIKE '%@smashbook.test'
ON CONFLICT DO NOTHING;

COMMIT;

-- Quick check of what was added
SELECT
  (SELECT count(*) FROM users       WHERE username LIKE '%@smashbook.test') AS seed_users,
  (SELECT count(*) FROM posts p JOIN users u ON u.id = p.user_id WHERE u.username LIKE '%@smashbook.test') AS seed_posts,
  (SELECT count(*) FROM comments c JOIN users u ON u.id = c.user_id WHERE u.username LIKE '%@smashbook.test') AS seed_comments,
  (SELECT count(*) FROM likes l JOIN users u ON u.id = l.user_id WHERE u.username LIKE '%@smashbook.test') AS seed_likes,
  (SELECT count(*) FROM friendships) AS friendships;
