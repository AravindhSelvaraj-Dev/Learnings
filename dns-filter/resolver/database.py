import time
from datetime import datetime, timezone
from queue import Empty, Full, Queue
from threading import Event

import psycopg

from config import DATABASE_URL, RULES_REFRESH_SECONDS

INSERT_QUERY = """
    INSERT INTO queries (queried_at, client, domain, record_type, result, reason, rule, score)
    VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
"""

SAVE_FEED = """
    INSERT INTO feeds (name, url, domain_count, updated_at)
    VALUES (%s, %s, %s, %s)
    ON CONFLICT (name) DO UPDATE
    SET url = EXCLUDED.url, domain_count = EXCLUDED.domain_count, updated_at = EXCLUDED.updated_at
"""

rules = {}
feed_status = None
rules_loaded = Event()
waiting = Queue(maxsize=10000)
batch = []


def log_query(client, domain, record_type, result, reason, rule, score):
    row = (datetime.now(timezone.utc), client, domain, record_type, result, reason, rule, score)
    try:
        waiting.put_nowait(row)
    except Full:
        print("Database: log is full, dropped one entry")


def set_feed_status(*status):
    global feed_status
    feed_status = status


def load_rules(connection):
    global rules
    rows = connection.execute("SELECT domain, action FROM domain_rules").fetchall()
    rules = dict(rows)
    rules_loaded.set()


def save_waiting(connection):
    while len(batch) < 1000:
        try:
            batch.append(waiting.get_nowait())
        except Empty:
            break
    if not batch:
        return
    try:
        with connection.transaction(), connection.cursor() as cursor:
            cursor.executemany(INSERT_QUERY, batch)
    except psycopg.DataError as error:
        print(f"Database: skipped {len(batch)} entries, {error}")
    batch.clear()


def save_feed_status(connection):
    global feed_status
    if feed_status:
        connection.execute(SAVE_FEED, feed_status)
        feed_status = None


def keep_synced(stop):
    while not stop.is_set():
        try:
            with psycopg.connect(DATABASE_URL, autocommit=True, connect_timeout=5) as connection:
                print("Database: connected")
                next_refresh = 0
                while not stop.is_set():
                    if time.monotonic() >= next_refresh:
                        load_rules(connection)
                        next_refresh = time.monotonic() + RULES_REFRESH_SECONDS
                    save_feed_status(connection)
                    save_waiting(connection)
                    stop.wait(1)
                save_waiting(connection)
        except psycopg.Error as error:
            print(f"Database: {str(error).splitlines()[0]}, trying again in 5 seconds")
            stop.wait(5)
