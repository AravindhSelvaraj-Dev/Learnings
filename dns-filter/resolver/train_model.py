import csv
from urllib.request import urlretrieve

import joblib
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import classification_report
from sklearn.model_selection import train_test_split
from sklearn.pipeline import make_pipeline

from config import FOLDER, ML_THRESHOLD, MODEL_FILE
from ml_model import MIN_LENGTH, main_label

DATA_URL = "https://raw.githubusercontent.com/chrmor/DGA_domains_dataset/master/dga_domains_full.csv"
DATA_FILE = FOLDER / "training_data.csv"


def load_data():
    if not DATA_FILE.exists():
        print("Downloading training data")
        urlretrieve(DATA_URL, DATA_FILE)

    labels = {}
    with open(DATA_FILE, encoding="utf-8") as file:
        for kind, _, domain in csv.reader(file):
            name = main_label(domain)
            if len(name) >= MIN_LENGTH:
                labels[name] = 1 if kind == "dga" else 0
    return list(labels.keys()), list(labels.values())


def main():
    names, answers = load_data()
    print(f"Loaded {len(names)} names, {sum(answers)} of them malicious")

    train_names, test_names, train_answers, test_answers = train_test_split(
        names, answers, test_size=0.2, random_state=42, stratify=answers
    )

    model = make_pipeline(
        TfidfVectorizer(analyzer="char", ngram_range=(1, 3), max_features=20000),
        LogisticRegression(max_iter=1000),
    )
    print("Training")
    model.fit(train_names, train_answers)

    scores = model.predict_proba(test_names)[:, 1]
    guesses = scores >= ML_THRESHOLD
    print(f"Results on names the model has never seen, threshold {ML_THRESHOLD}")
    print(classification_report(test_answers, guesses, target_names=["safe", "malicious"], digits=3))

    joblib.dump(model, MODEL_FILE, compress=3)
    print(f"Saved {MODEL_FILE.name}")


if __name__ == "__main__":
    main()
