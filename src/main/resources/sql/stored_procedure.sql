-- Recommends an random study items out of a set of the oldest items in a folder 
-- Input: 
--  user_email (VARCHAR), email of the user to recommend the study item to
--  folder_id (INT), NULL for the root folder (optional)
--  recursive (BOOLEAN), Whether to select study items recursively down the folder_id
--  size (INT), Number of the least recently studied items to make the random selection from
-- Output:
--  (id, folder_id, name, description, last_practiced) of the selected study item
CREATE OR REPLACE PROCEDURE RECOMMEND_STUDY_ITEM(
    IN user_email VARCHAR(50), 
    IN folder_id INT, 
    IN recursive BOOLEAN, 
    IN size INT DEFAULT 3, 
    OUT id INT
)
BEGIN
    DECLARE v_id INT;
    DECLARE v_folder_id INT;
    DECLARE v_name VARCHAR(100);
    DECLARE v_description VARCHAR(500);
    DECLARE v_last_practiced TIMESTAMP;
    DECLARE v_random_index INT;
    DECLARE v_counter INT DEFAULT 0;
    DECLARE at_end INT DEFAULT 0;
    DECLARE not_found CONDITION FOR SQLSTATE '02000';

    DECLARE c1 CURSOR FOR
        WITH all_folder (id, level) AS (
            SELECT id, 1 AS level
            FROM folders
            WHERE id = COALESCE(folder_id, (SELECT id FROM folders WHERE parent_folder_id IS NULL AND account_email = user_email FETCH FIRST 1 ROWS ONLY))
            UNION ALL
            SELECT f.id, af.level + 1
            FROM folders f, all_folder af
            WHERE recursive = TRUE AND f.parent_folder_id = af.id AND af.level < 5
        ),
        items_not_practiced AS (
            SELECT si.id, si.folder_id, si.name, si.description, MAX(ps.date_created) AS last_practiced
            FROM study_items si
            JOIN all_folder af ON si.folder_id = af.id
            LEFT JOIN study_items_practiced sip ON si.id = sip.item_id
            LEFT JOIN practice_sessions ps ON sip.session_id = ps.id
            LEFT JOIN practice_participations pp ON ps.id = pp.session_id AND pp.account_email = user_email
            GROUP BY si.id, si.folder_id, si.name, si.description
        )
        SELECT id, folder_id, name, description, last_practiced
        FROM items_not_practiced
        ORDER BY last_practiced ASC NULLS FIRST,
        FETCH FIRST size ROWS ONLY;
    
    DECLARE c2 CURSOR WITH RETURN TO CALLER FOR VALUES (v_id);

    DECLARE CONTINUE HANDLER FOR not_found SET at_end = 1;

    OPEN c1;

    -- Random selection logic
    SET v_random_index = ROUND(1 + (RAND() * (size - 1)));

    WHILE at_end = 0 DO
        FETCH c1 INTO v_id, v_folder_id, v_name, v_description, v_last_practiced;
        SET v_counter = v_counter + 1;
        IF v_counter = 1 THEN
            SET id = v_id;
        ELSEIF v_counter = v_random_index THEN
            SET id = v_id;
        END IF;
    END WHILE;

    CLOSE c1;
END;

-- INSERT INTO study_items (id, folder_id, name, description, date_created) VALUES
-- INSERT INTO study_items_practiced (session_id, item_id) VALUES
-- INSERT INTO practice_sessions (id, group_id, name, date_created, length) VALUES
-- INSERT INTO practice_participations (session_id, account_email) VALUES