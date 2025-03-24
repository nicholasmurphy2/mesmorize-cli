-- When a user creates an account, a root folder with the name firstname_lastname is also created for that user, 
-- along with some default tags for them to use.
CREATE OR REPLACE TRIGGER create_root_folder_and_tags
AFTER INSERT ON accounts
REFERENCING NEW AS new_account
FOR EACH ROW
BEGIN
    DECLARE max_id INTEGER;
    SELECT max_id INTO max_id FROM (SELECT MAX(id) AS max_id FROM folders);
    INSERT INTO folders (id, account_email, parent_folder_id, name, description) VALUES
    (max_id + 1, new_account.email, NULL, new_account.first_name || '_' || new_account.last_name, 'Root folder for ' || new_account.first_name || ' ' || new_account.last_name);

    INSERT INTO tags (name, account_email) VALUES
    ('default_tag1', new_account.email);
    INSERT INTO tags (name, account_email) VALUES
    ('default_tag2', new_account.email);
    INSERT INTO tags (name, account_email) VALUES
    ('default_tag3', new_account.email);
END;


-- When a user shares a study item with a group that they are in, 
-- this trigger automatically sends a message from a person’s account to notify a group that they have shared that study item.
CREATE OR REPLACE TRIGGER notify_group_on_shared_study_item
AFTER INSERT ON group_shared_study_item
REFERENCING NEW AS new_ssi
FOR EACH ROW
BEGIN
    -- CHECK VARCHAR length
    DECLARE study_item_name VARCHAR(100);
    DECLARE user_email VARCHAR(50);
    DECLARE max_id INTEGER;
    
    SELECT name INTO study_item_name FROM study_items WHERE id = new_ssi.item_id;
    SELECT account_email INTO user_email FROM folders WHERE id = (SELECT folder_id from study_items WHERE id = new_ssi.item_id);
    SELECT max_id INTO max_id FROM (SELECT MAX(id) AS max_id FROM messages);

    INSERT INTO messages (id, group_id, account_email, message_type, time, message)
    VALUES (max_id + 1, new_ssi.group_id, user_email, 'normal', CURRENT TIMESTAMP, user_email || ' has shared ' || study_item_name || ' with the group.');
END;