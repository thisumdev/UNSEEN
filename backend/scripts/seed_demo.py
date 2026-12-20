"""One-off demo seed: two extra accounts and two posts each for three members.

Run it by hand from backend/:  python -m scripts.seed_demo
It writes to the real Supabase project named in .env, and it is safe to run twice —
accounts that already exist are reused and places with the same title are skipped.
"""

import uuid

import httpx

from app.core.config import get_settings
from app.core.supabase import get_supabase

# Wikimedia Commons serves the original through Special:FilePath; the width keeps each
# download well under the 5 MB the photo endpoint allows.
COMMONS = "https://commons.wikimedia.org/wiki/Special:FilePath"

# Wikimedia answers 403 unless the User-Agent names the client and links somewhere.
USER_AGENT = "UnseenSeedScript/1.0 (university project; https://meta.wikimedia.org/wiki/User-Agent_policy)"

NEW_ACCOUNTS = [
    {
        "email": "thisum98@gmail.com",
        "password": "Thisum98@",
        "display_name": "Thisum Perera",
        "bio": "Weekend hiker chasing waterfalls and cold mountain mornings around Uva.",
    },
    {
        "email": "primeminds.admin@gmail.com",
        "password": "Primemind9@",
        "display_name": "Prime Minds",
        "bio": "Documenting the old forts, temples and trails most visitors drive straight past.",
    },
]

EXISTING_EMAIL = "thisumebuss@gmail.com"

PLACES = [
    {
        "email": EXISTING_EMAIL,
        "title": "Sigiriya Rock Fortress",
        "province": "Central",
        "exact_location": "Matale District, Sigiriya, Central Province",
        "category": "Historical",
        "description": (
            "A fifth-century palace built on top of a 200 metre column of rock, reached by "
            "a staircase that climbs between the paws of a carved lion. The water gardens "
            "at the base still fill during the monsoon. Start the climb before seven if you "
            "want shade and a clear view across the plain."
        ),
        "photo": "Sigiriya from Pidurangala 2023.jpg",
    },
    {
        "email": EXISTING_EMAIL,
        "title": "Nine Arch Bridge",
        "province": "Uva",
        "exact_location": "Badulla District, Gotuwala, Demodara - Ella Road",
        "category": "Hidden Gem",
        "description": (
            "A stone railway viaduct with nine arches, built without steel and left standing "
            "in the middle of tea country. The walk in from Ella runs along the track through "
            "the plantations. Check the train times at the Demodara station first so you are "
            "on the viewing bank when one crosses."
        ),
        "photo": "Nine arch bridge, Ella, Sri lanka.jpg",
    },
    {
        "email": "thisum98@gmail.com",
        "title": "Ravana Falls",
        "province": "Uva",
        "exact_location": "Badulla District, Ella - Wellawaya Road, near Ella",
        "category": "Nature",
        "description": (
            "A twenty-five metre fall that drops straight onto the roadside below Ella, "
            "widest in the weeks after the north-east monsoon. There are shallow pools to one "
            "side where people swim. The rock stays slippery all year, so keep off the ledges "
            "right under the spray."
        ),
        "photo": "Ravana Falls Ella.jpg",
    },
    {
        "email": "thisum98@gmail.com",
        "title": "Galle Dutch Fort",
        "province": "Southern",
        "exact_location": "Galle District, Church Street, Galle Fort",
        "category": "Historical",
        "description": (
            "A walled town the Portuguese began and the Dutch finished, still lived in rather "
            "than fenced off as a monument. The rampart walk runs the whole way round to the "
            "lighthouse. Late afternoon is when the walls fill up with cricket games and the "
            "sea breeze finally arrives."
        ),
        "photo": "SL Galle Fort asv2020-01 img23.jpg",
    },
    {
        "email": "primeminds.admin@gmail.com",
        "title": "Temple of the Sacred Tooth Relic",
        "province": "Central",
        "exact_location": "Kandy District, Sri Dalada Veediya, Kandy",
        "category": "Cultural",
        "description": (
            "The temple beside Kandy lake that holds the Buddha's tooth relic, and the reason "
            "the Esala Perahera fills the city every August. The relic chamber opens three "
            "times a day for the drumming. Shoulders and knees covered, shoes left at the "
            "gate, and expect a queue at the evening service."
        ),
        "photo": "Sri Dalada Maligawa-20-kandy-Sri Lanka.jpg",
    },
    {
        "email": "primeminds.admin@gmail.com",
        "title": "World's End, Horton Plains",
        "province": "Central",
        "exact_location": "Nuwara Eliya District, Horton Plains National Park",
        "category": "Nature",
        "description": (
            "A cliff at the southern edge of the plateau where the ground simply stops and "
            "falls away nearly 900 metres. The loop from the entrance takes about three hours "
            "and passes Baker's Falls. Be there by half past nine, because the cloud comes up "
            "the escarpment and the view is gone until the next morning."
        ),
        "photo": "World's End, Horton Plains National Park.jpg",
    },
]


def find_user_id(email: str) -> str | None:
    """Look an account up in Supabase Auth by email, so a rerun reuses it."""
    try:
        users = get_supabase().auth.admin.list_users()
    except Exception as error:
        print(f"[seed] could not list auth users: {error}")
        return None

    for user in users:
        if (user.email or "").lower() == email.lower():
            return user.id
    return None


def ensure_account(account: dict) -> str | None:
    """Create the auth account and the profile row, or return the existing id."""
    existing = find_user_id(account["email"])
    if existing:
        print(f"[seed] {account['email']} already exists as {existing}")
        return existing

    try:
        created = get_supabase().auth.admin.create_user(
            {"email": account["email"], "password": account["password"], "email_confirm": True}
        )
    except Exception as error:
        print(f"[seed] could not create {account['email']}: {error}")
        return None

    user_id = created.user.id

    try:
        get_supabase().table("users").insert(
            {"id": user_id, "display_name": account["display_name"], "bio": account["bio"]}
        ).execute()
    except Exception as error:
        # An auth account with no profile row breaks every later request, so undo it.
        print(f"[seed] profile insert failed for {user_id}, removing the account: {error}")
        try:
            get_supabase().auth.admin.delete_user(user_id)
        except Exception as cleanup_error:
            print(f"[seed] cleanup also failed for {user_id}: {cleanup_error}")
        return None

    print(f"[seed] created {account['email']} as {user_id}")
    return user_id


def download_photo(filename: str) -> bytes | None:
    url = f"{COMMONS}/{filename}?width=1600"
    try:
        response = httpx.get(url, follow_redirects=True, timeout=60.0, headers={"User-Agent": USER_AGENT})
        response.raise_for_status()
    except Exception as error:
        print(f"[seed] could not download {filename}: {error}")
        return None

    print(f"[seed] downloaded {filename} ({len(response.content)} bytes)")
    return response.content


def place_exists(title: str) -> bool:
    try:
        result = get_supabase().table("places").select("id").eq("title", title).execute()
        return len(result.data) > 0
    except Exception as error:
        # If the check itself fails, skip the row rather than risk a duplicate.
        print(f"[seed] could not check for '{title}': {error}")
        return True


def seed_place(place: dict, author_id: str) -> None:
    if place_exists(place["title"]):
        print(f"[seed] '{place['title']}' is already there, skipping")
        return

    content = download_photo(place["photo"])
    if content is None:
        return

    row = {key: place[key] for key in ("title", "province", "exact_location", "category", "description")}
    try:
        result = get_supabase().table("places").insert({**row, "author_id": author_id}).execute()
    except Exception as error:
        print(f"[seed] insert failed for '{place['title']}': {error}")
        return

    place_id = result.data[0]["id"]
    path = f"{place_id}/{uuid.uuid4().hex}.jpg"
    bucket = get_supabase().storage.from_(get_settings().SUPABASE_STORAGE_BUCKET)

    try:
        bucket.upload(path, content, {"content-type": "image/jpeg"})
        get_supabase().table("places").update({"photo_paths": [path]}).eq("id", place_id).execute()
    except Exception as error:
        # A post with no photo looks broken in the feed, so take the row back out.
        print(f"[seed] photo failed for {place_id}, removing the post: {error}")
        try:
            get_supabase().table("places").delete().eq("id", place_id).execute()
        except Exception as cleanup_error:
            print(f"[seed] cleanup also failed for {place_id}: {cleanup_error}")
        return

    print(f"[seed] seeded '{place['title']}' as {place_id}")


def main() -> None:
    print("[seed] starting")

    author_ids = {}
    for account in NEW_ACCOUNTS:
        user_id = ensure_account(account)
        if user_id:
            author_ids[account["email"]] = user_id

    existing_id = find_user_id(EXISTING_EMAIL)
    if existing_id:
        author_ids[EXISTING_EMAIL] = existing_id
    else:
        print(f"[seed] {EXISTING_EMAIL} has no account, its posts will be skipped")

    for place in PLACES:
        author_id = author_ids.get(place["email"])
        if author_id is None:
            print(f"[seed] no author for '{place['title']}', skipping")
            continue
        seed_place(place, author_id)

    print("[seed] done")


if __name__ == "__main__":
    main()
