"""add avatar and bio to users

Revision ID: d31a7f90c4e2
Revises: caeb7bdb321b
Create Date: 2026-12-17 09:10:00.000000

Account setup asks a new member for a profile photo and a short description. Both are
optional, so the two columns are nullable and existing rows need no backfill.
"""
from typing import Sequence, Union

import sqlalchemy as sa
from alembic import op

revision: str = 'd31a7f90c4e2'
down_revision: Union[str, Sequence[str], None] = 'caeb7bdb321b'
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    op.add_column("users", sa.Column("avatar_path", sa.String(length=200), nullable=True))
    op.add_column("users", sa.Column("bio", sa.String(length=200), nullable=True))


def downgrade() -> None:
    op.drop_column("users", "bio")
    op.drop_column("users", "avatar_path")
