from sqlalchemy import Column, DateTime, Enum, ForeignKey, String, Table, Text, func, text
from sqlalchemy.dialects.postgresql import JSONB, UUID

from app.core.db import Base

# Supabase owns auth.users. This stub only exists so the foreign key below can resolve —
# Alembic never creates or changes it, because it only manages the public schema.
Table("users", Base.metadata, Column("id", UUID(as_uuid=True), primary_key=True), schema="auth")

# These two become real Postgres enum types. Named so Alembic can create and drop them.
user_role = Enum("USER", "ADMIN", name="user_role")
report_status = Enum("PENDING", "REMOVED", "DISMISSED", name="report_status")


class User(Base):
    """Profile row for an account. The id is the same id Supabase Auth gives the user."""

    __tablename__ = "users"

    id = Column(UUID(as_uuid=True), ForeignKey("auth.users.id", ondelete="CASCADE"), primary_key=True)
    display_name = Column(String(60), nullable=False)
    role = Column(user_role, nullable=False, server_default="USER")
    theme_preference = Column(String(10), nullable=False, server_default="light")
    # Both filled in at account setup and both optional: a member can skip that step.
    avatar_path = Column(String(200), nullable=True)
    bio = Column(String(200), nullable=True)
    created_at = Column(DateTime(timezone=True), nullable=False, server_default=func.now())


class Place(Base):
    """A shared place. Likes and comments live here as JSONB instead of their own tables."""

    __tablename__ = "places"

    # The default has to be a database one: rows are inserted by supabase-py, not by SQLAlchemy.
    id = Column(UUID(as_uuid=True), primary_key=True, server_default=text("gen_random_uuid()"))
    author_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    title = Column(String(120), nullable=False)
    province = Column(String(20), nullable=False)
    exact_location = Column(String(200), nullable=False)
    category = Column(String(40), nullable=False)
    description = Column(Text, nullable=False)
    photo_paths = Column(JSONB, nullable=False, server_default="[]")
    liked_user_ids = Column(JSONB, nullable=False, server_default="[]")
    comments = Column(JSONB, nullable=False, server_default="[]")
    created_at = Column(DateTime(timezone=True), nullable=False, server_default=func.now())
    updated_at = Column(DateTime(timezone=True), nullable=False, server_default=func.now(), onupdate=func.now())


class SavedPlace(Base):
    """A bookmark. The two ids together are the primary key, so the same place can't be saved twice."""

    __tablename__ = "saved_places"

    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), primary_key=True)
    place_id = Column(UUID(as_uuid=True), ForeignKey("places.id", ondelete="CASCADE"), primary_key=True)
    saved_at = Column(DateTime(timezone=True), nullable=False, server_default=func.now())


class Report(Base):
    """A member's report on a place and the admin's decision about it."""

    __tablename__ = "reports"

    id = Column(UUID(as_uuid=True), primary_key=True, server_default=text("gen_random_uuid()"))
    # Reports stay as history after a post is removed, so this is SET NULL instead of CASCADE.
    place_id = Column(UUID(as_uuid=True), ForeignKey("places.id", ondelete="SET NULL"), nullable=True)
    reporter_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="SET NULL"), nullable=True)
    reason = Column(String(40), nullable=False)
    details = Column(String(300), nullable=True)
    status = Column(report_status, nullable=False, server_default="PENDING")
    reviewed_by = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="SET NULL"), nullable=True)
    reviewed_at = Column(DateTime(timezone=True), nullable=True)
    created_at = Column(DateTime(timezone=True), nullable=False, server_default=func.now())
