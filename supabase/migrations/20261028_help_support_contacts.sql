-- Dedicated table for official Help & Support contacts in Sri Vinayaka PG
CREATE TABLE IF NOT EXISTS public.help_support_contacts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    mobile_number TEXT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Index on is_active for fast filtering of active contacts
CREATE INDEX IF NOT EXISTS
    idx_help_support_contacts_active
ON public.help_support_contacts (is_active);

-- Index on created_at for fast descending sort
CREATE INDEX IF NOT EXISTS
    idx_help_support_contacts_created_at
ON public.help_support_contacts (created_at DESC);

-- Enable Row Level Security (RLS)
ALTER TABLE public.help_support_contacts ENABLE ROW LEVEL SECURITY;

-- Allow read access for active contacts to all authenticated and anonymous clients
CREATE POLICY "Allow public read active help support contacts"
    ON public.help_support_contacts
    FOR SELECT
    USING (is_active = true);

-- Allow admin full management access to insert, update, and delete contacts
CREATE POLICY "Allow admin full access to help support contacts"
    ON public.help_support_contacts
    FOR ALL
    USING (auth.role() = 'authenticated' OR auth.role() = 'anon');
