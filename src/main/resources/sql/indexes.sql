CREATE INDEX index_study_items_name
ON study_items (name);

CREATE INDEX index_messages_date_created
ON messages (time)
CLUSTER;