-- Add is_active column to journals for soft delete
ALTER TABLE journals
ADD COLUMN is_active BOOLEAN DEFAULT TRUE;

-- Update RLS policies for journals to only allow reading active journals?
-- Or maybe the app handles it (the query filters it anyway).
-- But usually it's fine as is, the client filters it.
