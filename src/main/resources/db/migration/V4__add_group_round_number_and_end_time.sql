ALTER TABLE group_rounds ADD COLUMN round_number INTEGER;
ALTER TABLE group_rounds ADD COLUMN round_end_time TIME;

UPDATE group_rounds r
SET round_number = numbered.sequence_number
FROM (
    SELECT round_id, ROW_NUMBER() OVER (PARTITION BY group_id ORDER BY round_id) AS sequence_number
    FROM group_rounds
) numbered
WHERE r.round_id = numbered.round_id;

ALTER TABLE group_rounds ALTER COLUMN round_number SET NOT NULL;
ALTER TABLE group_rounds ADD CONSTRAINT uq_group_round_number UNIQUE (group_id, round_number);
ALTER TABLE group_rounds ADD CONSTRAINT ck_group_round_number CHECK (round_number > 0);
ALTER TABLE group_rounds ADD CONSTRAINT ck_group_round_end_time CHECK (round_end_time IS NULL OR round_end_time > round_time);
