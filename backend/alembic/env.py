from logging.config import fileConfig

from sqlalchemy import create_engine, pool

from alembic import context
from app.core.config import get_settings
from app.core.db import Base

config = context.config

if config.config_file_name is not None:
    fileConfig(config.config_file_name)

# The URL comes from .env, never from alembic.ini, so the DB password stays out of git.
DATABASE_URL = get_settings().DATABASE_URL

# Table models get imported here as they are written, so autogenerate can see them.
target_metadata = Base.metadata


def run_migrations_offline() -> None:
    """Generate SQL without connecting — `alembic upgrade head --sql`."""
    print("[alembic] running offline, emitting SQL only")
    context.configure(
        url=DATABASE_URL,
        target_metadata=target_metadata,
        literal_binds=True,
        dialect_opts={"paramstyle": "named"},
    )

    with context.begin_transaction():
        context.run_migrations()


def run_migrations_online() -> None:
    """Connect to Supabase and apply the migrations."""
    print("[alembic] connecting to the database")
    engine = create_engine(DATABASE_URL, poolclass=pool.NullPool)

    try:
        with engine.connect() as connection:
            context.configure(connection=connection, target_metadata=target_metadata)
            with context.begin_transaction():
                context.run_migrations()
        print("[alembic] migrations finished")
    except Exception as error:
        # Usually a wrong password or the pooler URL instead of the direct one.
        print(f"[alembic] could not run migrations: {error}")
        raise


if context.is_offline_mode():
    run_migrations_offline()
else:
    run_migrations_online()
