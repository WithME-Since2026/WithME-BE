-- 할 일 마감 시간 (null = 시간 미지정/종일)
ALTER TABLE todos ADD COLUMN IF NOT EXISTS due_time TIME NULL;
