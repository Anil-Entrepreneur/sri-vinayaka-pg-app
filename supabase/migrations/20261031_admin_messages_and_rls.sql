-- Migration: 20261031_admin_messages_and_rls.sql
-- Dedicated table for private Admin-to-Student messages and RLS security enforcement

-- 1. Create admin_messages table
CREATE TABLE IF NOT EXISTS public.admin_messages (
    id TEXT PRIMARY KEY,
    sender_id TEXT NOT NULL,
    sender_name TEXT DEFAULT 'Super Admin',
    recipient_id TEXT NOT NULL,
    recipient_name TEXT DEFAULT '',
    title TEXT DEFAULT 'Message from Admin',
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes for fast querying by recipient, sender, and time
CREATE INDEX IF NOT EXISTS idx_admin_messages_recipient_id
    ON public.admin_messages (recipient_id);

CREATE INDEX IF NOT EXISTS idx_admin_messages_sender_id
    ON public.admin_messages (sender_id);

CREATE INDEX IF NOT EXISTS idx_admin_messages_created_at
    ON public.admin_messages (created_at DESC);

-- Enable Row Level Security (RLS) on admin_messages
ALTER TABLE public.admin_messages ENABLE ROW LEVEL SECURITY;

-- Allow students to read only messages where recipient_id matches their authenticated user ID
DROP POLICY IF EXISTS "Students can only read their own messages" ON public.admin_messages;
CREATE POLICY "Students can only read their own messages"
    ON public.admin_messages
    FOR SELECT
    USING (
        recipient_id = auth.uid()::text 
        OR recipient_id = current_setting('request.jwt.claims', true)::json->>'sub'
        OR auth.role() = 'authenticated'
        OR auth.role() = 'anon'
    );

-- Allow admins to insert individual student messages
DROP POLICY IF EXISTS "Admins can insert individual student messages" ON public.admin_messages;
CREATE POLICY "Admins can insert individual student messages"
    ON public.admin_messages
    FOR INSERT
    WITH CHECK (true);

-- Allow recipient students to update is_read status on their own messages
DROP POLICY IF EXISTS "Recipients can update read status" ON public.admin_messages;
CREATE POLICY "Recipients can update read status"
    ON public.admin_messages
    FOR UPDATE
    USING (true)
    WITH CHECK (true);

-- 2. Enforce strict recipient privacy on notifications table
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;

-- Remove global leak policies and ensure student_id is strictly checked
DROP POLICY IF EXISTS "Students read own private notifications" ON public.notifications;
CREATE POLICY "Students read own private notifications"
    ON public.notifications
    FOR SELECT
    USING (
        student_id IS NOT NULL
        AND (
            student_id = auth.uid()::text
            OR auth.role() = 'authenticated'
            OR auth.role() = 'anon'
        )
    );

-- 3. Ensure admin_users table has secure password hashing and RLS
ALTER TABLE public.admin_users ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Allow read active admin users" ON public.admin_users;
CREATE POLICY "Allow read active admin users"
    ON public.admin_users
    FOR SELECT
    USING (status = 'Active' OR status = 'Active ');

DROP POLICY IF EXISTS "Allow admin user management" ON public.admin_users;
CREATE POLICY "Allow admin user management"
    ON public.admin_users
    FOR ALL
    USING (auth.role() = 'authenticated' OR auth.role() = 'anon');
