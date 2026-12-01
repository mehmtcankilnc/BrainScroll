"""Live check of the boards of the feed games in every word language against the REAL Supabase project (not part of `npm test`).

    PYTHONUTF8=1 python supabase/tests/live_boards_check.py

Same way as live_social_check.py: only the public publishable key, one new anonymous player, and it only READS the boards. It shows
whether the migrations that added the word languages (Spanish, French, Portuguese, German, Italian) are in the live project:
before them a board of such a language is refused, which the app shows as "the table could not be loaded".
"""
import json, urllib.request, urllib.error

URL = "https://lxrfnaxecvofmgkdtvrn.supabase.co"
KEY = "sb_publishable_K6wdedPxnM_zY9NIuV0SJQ__Cwf2eIP"


def call(path, body=None, token=None):
    req = urllib.request.Request(URL + path, method="POST", data=json.dumps(body or {}).encode(),
                                 headers={"apikey": KEY, "Content-Type": "application/json",
                                          **({"Authorization": f"Bearer {token}"} if token else {})})
    try:
        with urllib.request.urlopen(req, timeout=30) as r:
            raw = r.read().decode()
            return r.status, (json.loads(raw) if raw else None)
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
        try:
            return e.code, json.loads(raw)
        except Exception:
            return e.code, raw


status, body = call("/auth/v1/signup", {})
assert status == 200, (status, body)
token = body["access_token"]

failures = 0
for lang in ("EN", "TR", "ES", "FR", "PT", "DE", "IT"):
    for scope in ("TODAY", "ALL_TIME"):
        s, b = call("/rest/v1/rpc/get_game_leaderboard",
                    {"p_game": "word", "p_scope": scope, "p_friends": False, "p_difficulty": 1, "p_language": lang}, token)
        ok = s == 200 and isinstance(b, dict) and isinstance(b.get("rows"), list)
        print(("PASS " if ok else "FAIL ") + f"word board {lang} {scope}" + ("" if ok else f"  {s} {b}"))
        failures += 0 if ok else 1
s, b = call("/rest/v1/rpc/get_game_leaderboard",
            {"p_game": "topicgroups", "p_scope": "ALL_TIME", "p_friends": False, "p_difficulty": 1}, token)
ok = s == 200 and isinstance(b, dict) and isinstance(b.get("rows"), list)
print(("PASS " if ok else "FAIL ") + "topic groups board" + ("" if ok else f"  {s} {b}"))
failures += 0 if ok else 1
print("\nAll boards open." if failures == 0 else f"\n{failures} board(s) failed.")
