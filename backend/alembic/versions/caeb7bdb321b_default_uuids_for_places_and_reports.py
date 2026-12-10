"""default uuids for places and reports

Revision ID: caeb7bdb321b
Revises: b0387208f4a2
Create Date: 2026-12-10 12:26:10.000000

The id columns originally had a Python-side default, which only runs when SQLAlchemy does
the insert. Everything in this app writes through supabase-py, so Postgres has to generate
the id itself or the insert fails with a not-null error.
"""
from typing import Sequence, Union

from alembic import op

revision: str = 'caeb7bdb321b'
down_revision: Union[str, Sequence[str], None] = 'b0387208f4a2'
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    op.execute("ALTER TABLE places ALTER COLUMN id SET DEFAULT gen_random_uuid()")
    op.execute("ALTER TABLE reports ALTER COLUMN id SET DEFAULT gen_random_uuid()")


def downgrade() -> None:
    op.execute("ALTER TABLE reports ALTER COLUMN id DROP DEFAULT")
    op.execute("ALTER TABLE places ALTER COLUMN id DROP DEFAULT")
