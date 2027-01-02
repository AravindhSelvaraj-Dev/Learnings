import time
from datetime import datetime, timezone
from urllib.request import urlopen

import database
from config import FEED_FILE, FEED_NAME, FEED_REFRESH_SECONDS, FEED_URL

MIN_DOMAINS = 1000

domains = set()


def parse_hosts(text):
    found = set()
    for line in text.splitlines():
        parts = line.split("#")[0].split()
        if len(parts) == 2 and parts[0] == "0.0.0.0" and parts[1] != "0.0.0.0" and "." in parts[1]:
            found.add(parts[1].lower())
    return found


def load_feed():
    global domains
    if not FEED_FILE.exists():
        return
    domains = set(FEED_FILE.read_text(encoding="utf-8").splitlines())
    updated_at = datetime.fromtimestamp(FEED_FILE.stat().st_mtime, timezone.utc)
    database.set_feed_status(FEED_NAME, FEED_URL, len(domains), updated_at)
    print(f"Feed: loaded {len(domains)} domains")


def download_feed():
    print(f"Feed: downloading {FEED_URL}")
    with urlopen(FEED_URL, timeout=30) as response:
        found = parse_hosts(response.read().decode("utf-8"))
    if len(found) < MIN_DOMAINS:
        raise ValueError(f"only {len(found)} domains found, keeping the old feed")

    new_file = FEED_FILE.with_suffix(".tmp")
    new_file.write_text("\n".join(sorted(found)), encoding="utf-8")
    new_file.replace(FEED_FILE)


def is_old():
    return not FEED_FILE.exists() or time.time() - FEED_FILE.stat().st_mtime > FEED_REFRESH_SECONDS


def update_if_old():
    if not is_old():
        return
    try:
        download_feed()
        load_feed()
    except (OSError, ValueError) as error:
        print(f"Feed: update failed, {error}")


def keep_updated(stop):
    while not stop.is_set():
        update_if_old()
        stop.wait(600)
