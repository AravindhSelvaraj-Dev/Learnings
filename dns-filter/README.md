# DNS Filter

A DNS resolver that blocks malicious domains, flags suspicious ones with machine learning, and shows all activity on a dashboard.

## How it works

For each query, the resolver checks in this order:

1. Your allow and block rules. The most specific rule wins.
2. The threat feed ([StevenBlack hosts](https://github.com/StevenBlack/hosts)), updated daily.
3. An ML model that spots machine-generated names. It flags them for review and does not block them by default.

Blocked domains get an `NXDOMAIN` reply. Everything else is forwarded to `1.1.1.1`.

| Folder | What it is |
|--------|------------|
| `resolver` | Python DNS server and ML model |
| `backend` | Spring Boot API |
| `frontend` | React dashboard |
| `db` | PostgreSQL schema |

## Run

Start Docker Desktop, then:

```
docker compose up -d --build
```

- Dashboard: http://localhost:3000
- DNS: `127.0.0.1` port `5300`

Send a test query from the `resolver` folder:

```
python -m venv .venv
.\.venv\Scripts\python -m pip install -r requirements.txt
.\.venv\Scripts\python -m dnslib.client --server 127.0.0.1:5300 example.net A
```

Set `ML_BLOCK=true` to block what the model flags. Stop everything with `docker compose down`.

## Tests

```
cd resolver
.\.venv\Scripts\python -m unittest

cd backend
.\mvnw test
```

## Train the model

```
cd resolver
.\.venv\Scripts\python train_model.py
```

It uses the [DGA domains dataset](https://github.com/chrmor/DGA_domains_dataset). On names it had not seen, the model caught 61% of the malicious ones and wrongly flagged 0.2% of the safe ones.

## Limits

- It has no login, so it only listens on your own computer.
- The model looks for random-looking names. It does not detect phishing names made of real words.
- Browsers with secure DNS turned on can bypass it.
