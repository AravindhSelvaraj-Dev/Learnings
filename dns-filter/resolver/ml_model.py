from functools import lru_cache

import joblib
import tldextract

from config import MODEL_FILE

MIN_LENGTH = 7

extract = tldextract.TLDExtract(suffix_list_urls=())
model = joblib.load(MODEL_FILE) if MODEL_FILE.exists() else None


def main_label(domain):
    parts = extract(domain)
    return parts.domain if parts.suffix else ""


@lru_cache(maxsize=10000)
def score_domain(domain):
    label = main_label(domain)
    if model is None or len(label) < MIN_LENGTH or domain.endswith(".arpa"):
        return 0.0
    return float(model.predict_proba([label])[0][1])
