from app.core.errors import AppError
from app.core.supabase import get_supabase, get_supabase_anon


def _load_profile(user_id: str) -> dict:
    """Read display_name and role out of our own users table."""
    try:
        result = get_supabase().table("users").select("display_name, role").eq("id", user_id).single().execute()
        return result.data
    except Exception as error:
        print(f"[auth] profile row missing for {user_id}: {error}")
        raise AppError("Account has no profile", 404)


def register(email: str, password: str, display_name: str, bio: str | None = None) -> dict:
    """Create the Supabase Auth account, then our profile row, then sign in."""
    print(f"[auth] registering {email}")

    try:
        # email_confirm skips the confirmation mail - there is no inbox in a phone demo.
        created = get_supabase().auth.admin.create_user(
            {"email": email, "password": password, "email_confirm": True}
        )
    except Exception as error:
        print(f"[auth] could not create account for {email}: {error}")
        if "already" in str(error).lower():
            raise AppError("That email is already registered", 409)
        raise AppError("Could not create the account", 400)

    user_id = created.user.id

    try:
        row = {"id": user_id, "display_name": display_name}
        if bio:
            row["bio"] = bio
        get_supabase().table("users").insert(row).execute()
    except Exception as error:
        # An auth account with no profile row would break every later request, so undo it.
        print(f"[auth] profile insert failed for {user_id}, removing the account: {error}")
        try:
            get_supabase().auth.admin.delete_user(user_id)
        except Exception as cleanup_error:
            print(f"[auth] cleanup also failed for {user_id}: {cleanup_error}")
        raise AppError("Could not create the profile", 400)

    print(f"[auth] registered {email} as {user_id}")
    return login(email, password)


def login(email: str, password: str) -> dict:
    """Check the password with Supabase, then attach our own profile fields."""
    print(f"[auth] login attempt for {email}")

    try:
        result = get_supabase_anon().auth.sign_in_with_password({"email": email, "password": password})
    except Exception as error:
        print(f"[auth] login failed for {email}: {error}")
        raise AppError("Invalid email or password", 401)

    session = result.session
    if session is None:
        raise AppError("Invalid email or password", 401)

    profile = _load_profile(result.user.id)
    print(f"[auth] login ok for {email} as {profile['role']}")

    return {
        "access_token": session.access_token,
        "refresh_token": session.refresh_token,
        "user_id": result.user.id,
        "display_name": profile["display_name"],
        "role": profile["role"],
    }


def refresh(refresh_token: str) -> dict:
    """Swap a refresh token for a fresh access token."""
    print("[auth] refreshing a session")

    try:
        result = get_supabase_anon().auth.refresh_session(refresh_token)
    except Exception as error:
        print(f"[auth] refresh failed: {error}")
        raise AppError("Session expired, please log in again", 401)

    session = result.session
    if session is None:
        raise AppError("Session expired, please log in again", 401)

    profile = _load_profile(result.user.id)

    return {
        "access_token": session.access_token,
        "refresh_token": session.refresh_token,
        "user_id": result.user.id,
        "display_name": profile["display_name"],
        "role": profile["role"],
    }
