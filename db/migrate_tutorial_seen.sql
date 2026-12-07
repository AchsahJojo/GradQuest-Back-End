-- New-user-only tutorial: persist whether the walkthrough was already shown.
-- Safe to re-run.
--
-- IMPORTANT: Apply this script on Supabase / shared Postgres BEFORE deploying
-- app code that reads users.tutorial_seen. Hibernate ddl-auto=update may add
-- the column with DEFAULT false for every existing row; this migration
-- backfills only NULL values to TRUE so current accounts never re-see the
-- tutorial. New inserts default to FALSE.
--
-- From backend root (uses .env DB_*):
--   NODE_PATH=~/.cache/gradquest-db/node_modules node db/apply.cjs
-- Or run this file alone against Postgres / Supabase.

ALTER TABLE public.users
    ADD COLUMN IF NOT EXISTS tutorial_seen boolean;

-- Existing accounts (column newly added / still null) must not re-see the walkthrough.
UPDATE public.users
SET tutorial_seen = TRUE
WHERE tutorial_seen IS NULL;

ALTER TABLE public.users
    ALTER COLUMN tutorial_seen SET DEFAULT FALSE;

ALTER TABLE public.users
    ALTER COLUMN tutorial_seen SET NOT NULL;
