"""grant api role privileges

Revision ID: b0387208f4a2
Revises: 42d067dbacf7
Create Date: 2026-12-10 11:28:40.000000

Tables made through the Supabase dashboard get these grants automatically. Tables made by
Alembic do not, so the API roles cannot see them and every request fails with
"permission denied for table". This migration adds the grants by hand.

service_role is what the backend uses and it bypasses RLS anyway. authenticated gets the
basic verbs, but the RLS policies from the previous migration still decide which rows.
"""
from typing import Sequence, Union

from alembic import op

revision: str = 'b0387208f4a2'
down_revision: Union[str, Sequence[str], None] = '42d067dbacf7'
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None

TABLES = ["users", "places", "saved_places", "reports"]


def upgrade() -> None:
    for table in TABLES:
        op.execute(f"GRANT ALL ON TABLE public.{table} TO service_role")
        op.execute(f"GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.{table} TO authenticated")


def downgrade() -> None:
    for table in TABLES:
        op.execute(f"REVOKE ALL ON TABLE public.{table} FROM authenticated")
        op.execute(f"REVOKE ALL ON TABLE public.{table} FROM service_role")
