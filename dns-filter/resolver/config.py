import os
from pathlib import Path

FOLDER = Path(__file__).parent

HOST = os.getenv("DNS_HOST", "127.0.0.1")
PORT = int(os.getenv("DNS_PORT", "5300"))
UPSTREAM = (os.getenv("UPSTREAM_DNS", "1.1.1.1"), 53)
UPSTREAM_TIMEOUT = 3
MAX_WORKERS = 50

DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://dns:dns@127.0.0.1:5433/dns_filter")
RULES_REFRESH_SECONDS = 5

FEED_NAME = "StevenBlack hosts"
FEED_URL = "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts"
FEED_FILE = FOLDER / "feed.txt"
FEED_REFRESH_SECONDS = 24 * 60 * 60

MODEL_FILE = FOLDER / "model.joblib"
ML_THRESHOLD = float(os.getenv("ML_THRESHOLD", "0.95"))
ML_BLOCK = os.getenv("ML_BLOCK", "false").lower() == "true"
