-- Email + password credentials for local sign-up / sign-in (alongside OAuth).
-- Safe to re-run. Apply manually on Supabase / shared Postgres BEFORE deploying
-- Back-End code that reads users.password_hash.
--
-- NOT wired into db/apply.cjs — run this file alone (SQL editor or psql / node).
--
-- From backend root (uses .env DB_*):
--   NODE_PATH=~/.cache/gradquest-db/node_modules node -e "
--     const {Client}=require('pg'); const fs=require('fs'); const path=require('path');
--     const env={}; for (const line of fs.readFileSync('.env','utf8').split(/\\r?\\n/)) {
--       const t=line.trim(); if (!t||t.startsWith('#')||!t.includes('=')) continue;
--       const i=t.indexOf('='); env[t.slice(0,i).trim()]=t.slice(i+1).trim();
--     }
--     (async()=>{ const c=new Client({host:env.DB_HOST,port:+env.DB_PORT,database:env.DB_NAME,
--       user:env.DB_USER,password:env.DB_PASSWORD,ssl:{rejectUnauthorized:false}});
--       await c.connect(); await c.query(fs.readFileSync('db/migrate_email_credentials.sql','utf8'));
--       console.log('Applied migrate_email_credentials.sql'); await c.end(); })().catch(e=>{console.error(e);process.exit(1);});
--   "

-- BCrypt hash; NULL for OAuth-only accounts.
ALTER TABLE public.users
    ADD COLUMN IF NOT EXISTS password_hash text;

-- Normalize existing emails to lower-case so the unique index is consistent.
UPDATE public.users
SET email = lower(trim(email))
WHERE email IS NOT NULL
  AND email <> lower(trim(email));

-- Case-insensitive unique email (Postgres). Keep the legacy UNIQUE(email) if present;
-- with lowercased values they agree. This index is the authoritative guard for new rows.
CREATE UNIQUE INDEX IF NOT EXISTS users_email_lower_uk
    ON public.users (lower(email))
    WHERE email IS NOT NULL;
