from sqlalchemy.orm import DeclarativeBase


class Base(DeclarativeBase):
    """Every table model inherits from this. Alembic reads Base.metadata to autogenerate migrations."""
