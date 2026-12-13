ALTER TABLE group_rounds ADD COLUMN IF NOT EXISTS round_number INTEGER;
ALTER TABLE group_rounds ADD COLUMN IF NOT EXISTS round_end_time TIME(0);
ALTER TABLE group_rounds ADD COLUMN IF NOT EXISTS round_end_date DATE;

UPDATE group_rounds r
SET round_number = numbered.sequence_number
FROM (
    SELECT round_id, ROW_NUMBER() OVER (PARTITION BY group_id ORDER BY round_id) AS sequence_number
    FROM group_rounds
) numbered
WHERE r.round_id = numbered.round_id AND r.round_number IS NULL;

ALTER TABLE group_rounds ALTER COLUMN round_number SET DEFAULT 1;
ALTER TABLE group_rounds ALTER COLUMN round_number SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'group_rounds'::regclass AND conname = 'uq_group_round_number') THEN
        ALTER TABLE group_rounds ADD CONSTRAINT uq_group_round_number UNIQUE (group_id, round_number);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'group_rounds'::regclass AND conname = 'ck_group_round_number') THEN
        ALTER TABLE group_rounds ADD CONSTRAINT ck_group_round_number CHECK (round_number > 0);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'group_rounds'::regclass AND conname = 'ck_group_round_end_time') THEN
        ALTER TABLE group_rounds ADD CONSTRAINT ck_group_round_end_time CHECK (
            (round_end_time IS NULL AND round_end_date IS NULL)
            OR (round_end_time IS NOT NULL
                AND (COALESCE(round_end_date, round_date) + round_end_time) > (round_date + round_time))
        );
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uq_group_response_round_member
    ON group_responses (round_id, member_id);
ALTER TABLE group_members ADD COLUMN IF NOT EXISTS joined_at TIMESTAMP;
