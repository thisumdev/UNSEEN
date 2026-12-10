"""enable row level security

Revision ID: 42d067dbacf7
Revises: 1ce16127fbc5
Create Date: 2026-12-10 11:22:05.000000

The backend talks to Supabase with the service-role key, which ignores RLS completely.
These policies are the safety net for anything that ever connects with the anon key
(a mistake in the app, a leaked publishable key) so a member can never read or write
rows that are not theirs.
"""
from typing import Sequence, Union

from alembic import op

revision: str = '42d067dbacf7'
down_revision: Union[str, Sequence[str], None] = '1ce16127fbc5'
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None

TABLES = ["users", "places", "saved_places", "reports"]


def upgrade() -> None:
    for table in TABLES:
        op.execute(f"ALTER TABLE {table} ENABLE ROW LEVEL SECURITY")

    # A signed-in member can read and edit only their own profile row.
    op.execute("""
        CREATE POLICY users_select_own ON users
        FOR SELECT TO authenticated USING (id = auth.uid())
    """)
    op.execute("""
        CREATE POLICY users_update_own ON users
        FOR UPDATE TO authenticated USING (id = auth.uid())
    """)

    # Places are public to anyone signed in, but only the author can change their own.
    op.execute("""
        CREATE POLICY places_select_all ON places
        FOR SELECT TO authenticated USING (true)
    """)
    op.execute("""
        CREATE POLICY places_insert_own ON places
        FOR INSERT TO authenticated WITH CHECK (author_id = auth.uid())
    """)
    op.execute("""
        CREATE POLICY places_update_own ON places
        FOR UPDATE TO authenticated USING (author_id = auth.uid())
    """)
    op.execute("""
        CREATE POLICY places_delete_own ON places
        FOR DELETE TO authenticated USING (author_id = auth.uid())
    """)

    # Bookmarks are private: you only ever see and touch your own rows.
    op.execute("""
        CREATE POLICY saved_places_own ON saved_places
        FOR ALL TO authenticated USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid())
    """)

    # Members can file a report but never read the reports table. Only admins see reports,
    # and they go through the backend, which uses the service-role key.
    op.execute("""
        CREATE POLICY reports_insert_own ON reports
        FOR INSERT TO authenticated WITH CHECK (reporter_id = auth.uid())
    """)


def downgrade() -> None:
    op.execute("DROP POLICY IF EXISTS reports_insert_own ON reports")
    op.execute("DROP POLICY IF EXISTS saved_places_own ON saved_places")
    op.execute("DROP POLICY IF EXISTS places_delete_own ON places")
    op.execute("DROP POLICY IF EXISTS places_update_own ON places")
    op.execute("DROP POLICY IF EXISTS places_insert_own ON places")
    op.execute("DROP POLICY IF EXISTS places_select_all ON places")
    op.execute("DROP POLICY IF EXISTS users_update_own ON users")
    op.execute("DROP POLICY IF EXISTS users_select_own ON users")

    for table in TABLES:
        op.execute(f"ALTER TABLE {table} DISABLE ROW LEVEL SECURITY")
