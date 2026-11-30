-- verify in Postgresql that the tables are created
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

--Verify the database
SELECT
	id,
	full_name,
	email,
	passwordhash,
	created_at
FROM users;

-- Drop database
DROP DATABASE savesphere_db;