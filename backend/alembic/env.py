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

# Importing the models registers them on Base.metadata, which is what autogenerate compares against.
import app.models  # noqa: F401, E402

target_metadata = Base.metadata


def include_object(obj, name, type_, reflected, compare_to) -> bool:
    """Skip Supabase's own auth schema. It is only in the metadata so our foreign keys resolve."""
    if type_ == "table" and getattr(obj, "schema", None) == "auth":
        return False
    return True


def run_migrations_offline() -> None:
    """Generate SQL without connecting — `alembic upgrade head --sql`."""
    print("[alembic] running offline, emitting SQL only")
    context.configure(
        url=DATABASE_URL,
        target_metadata=target_metadata,
        include_object=include_object,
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
            context.configure(
                connection=connection,
                target_metadata=target_metadata,
                include_object=include_object,
            )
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
