from fastapi import Depends, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.core.supabase import get_supabase

bearer_scheme = HTTPBearer(auto_error=False)


def get_current_user(credentials: HTTPAuthorizationCredentials = Depends(bearer_scheme)) -> dict:
    """Turn the Authorization header into the signed-in user, or reject the request.

    The token is checked by Supabase itself rather than decoded here, because this project
    uses asymmetric JWT signing keys and Supabase is the one that holds them.
    """
    if credentials is None:
        raise HTTPException(status_code=401, detail="Not signed in")

    token = credentials.credentials

    try:
        result = get_supabase().auth.get_user(token)
    except Exception as error:
        print(f"[security] token rejected: {error}")
        raise HTTPException(status_code=401, detail="Invalid or expired token")

    if result is None or result.user is None:
        raise HTTPException(status_code=401, detail="Invalid or expired token")

    user_id = result.user.id

    try:
        profile = (
            get_supabase().table("users").select("display_name, role").eq("id", user_id).single().execute()
        )
    except Exception as error:
        print(f"[security] no profile row for {user_id}: {error}")
        raise HTTPException(status_code=401, detail="Account has no profile")

    return {
        "id": user_id,
        "display_name": profile.data["display_name"],
        "role": profile.data["role"],
    }


def require_admin(user: dict = Depends(get_current_user)) -> dict:
    """Guard for every /admin route. The role comes from the database, never from the token."""
    if user["role"] != "ADMIN":
        print(f"[security] user {user['id']} tried an admin route")
        raise HTTPException(status_code=403, detail="Admins only")
    return user
