import socket
from concurrent.futures import ThreadPoolExecutor
from threading import Event, Thread

from dnslib import DNSError, DNSRecord, QTYPE, RCODE

import database
import feed
from config import HOST, MAX_WORKERS, ML_BLOCK, ML_THRESHOLD, PORT, UPSTREAM, UPSTREAM_TIMEOUT
from domain_lists import find_match
from ml_model import score_domain


def decide(domain):
    rule = find_match(domain, database.rules)
    if rule:
        result = "ALLOWED" if database.rules[rule] == "ALLOW" else "BLOCKED"
        return result, "RULE", rule, None

    rule = find_match(domain, feed.domains)
    if rule:
        return "BLOCKED", "FEED", rule, None

    score = score_domain(domain)
    if score >= ML_THRESHOLD:
        return "BLOCKED" if ML_BLOCK else "FLAGGED", "ML", None, score

    return "FORWARDED", None, None, score


def check_reply(query, reply):
    try:
        answer = DNSRecord.parse(reply)
    except DNSError as error:
        raise ConnectionError("Reply could not be read") from error
    same_id = answer.header.id == query.header.id
    same_question = answer.q.qname == query.q.qname and answer.q.qtype == query.q.qtype
    if not same_id or not same_question:
        raise ConnectionError("Reply does not match the query")


def forward_udp(data):
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as upstream:
        upstream.settimeout(UPSTREAM_TIMEOUT)
        upstream.connect(UPSTREAM)
        upstream.send(data)
        return upstream.recv(65535)


def forward_tcp(data):
    with socket.create_connection(UPSTREAM, timeout=UPSTREAM_TIMEOUT) as upstream:
        send_tcp_message(upstream, data)
        return read_tcp_message(upstream)


def read_bytes(connection, count):
    data = b""
    while len(data) < count:
        chunk = connection.recv(count - len(data))
        if not chunk:
            raise ConnectionError("Connection closed early")
        data += chunk
    return data


def read_tcp_message(connection):
    length = int.from_bytes(read_bytes(connection, 2), "big")
    return read_bytes(connection, length)


def send_tcp_message(connection, data):
    connection.sendall(len(data).to_bytes(2, "big") + data)


def show(query_id, message):
    print(f"[{query_id}] {message}\n", end="")


def empty_reply(query, status):
    reply = query.reply()
    reply.header.rcode = status
    return reply.pack()


def answer_query(data, client_ip, forward):
    try:
        query = DNSRecord.parse(data)
    except DNSError:
        print(f"Ignored a bad message from {client_ip}\n", end="")
        return None
    if query.header.qr == 1 or len(query.questions) != 1:
        return None

    query_id = query.header.id
    domain = str(query.q.qname).rstrip(".").lower()
    record_type = QTYPE[query.q.qtype]
    show(query_id, f"1. Received {domain} {record_type} from {client_ip}")

    result, reason, rule, score = decide(domain)
    show(query_id, f"2. Decision: {result} reason={reason} rule={rule} score={score}")

    if result == "BLOCKED":
        reply = empty_reply(query, RCODE.NXDOMAIN)
        show(query_id, "3. Created an NXDOMAIN reply")
    else:
        try:
            show(query_id, f"3. Asking {UPSTREAM[0]}")
            reply = forward(data)
            check_reply(query, reply)
            show(query_id, f"4. Got {len(reply)} bytes back")
        except OSError as error:
            result = "FAILED"
            reply = empty_reply(query, RCODE.SERVFAIL)
            show(query_id, f"4. No answer: {error}")

    database.log_query(client_ip, domain, record_type, result, reason, rule, score)
    return reply


def handle_udp(server, data, client):
    reply = answer_query(data, client[0], forward_udp)
    if reply:
        server.sendto(reply, client)


def handle_tcp(connection, client):
    with connection:
        try:
            connection.settimeout(5)
            reply = answer_query(read_tcp_message(connection), client[0], forward_tcp)
            if reply:
                send_tcp_message(connection, reply)
        except OSError:
            pass


def listen_udp(server, workers, stop):
    while not stop.is_set():
        try:
            data, client = server.recvfrom(4096)
        except (TimeoutError, ConnectionResetError):
            continue
        workers.submit(handle_udp, server, data, client)


def listen_tcp(server, workers, stop):
    while not stop.is_set():
        try:
            connection, client = server.accept()
        except TimeoutError:
            continue
        workers.submit(handle_tcp, connection, client)


def main():
    udp_server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    udp_server.bind((HOST, PORT))
    udp_server.settimeout(1)

    tcp_server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    tcp_server.bind((HOST, PORT))
    tcp_server.settimeout(1)
    tcp_server.listen()

    stop = Event()
    database_thread = Thread(target=database.keep_synced, args=(stop,), daemon=True)
    database_thread.start()

    feed.load_feed()
    feed.update_if_old()
    if not database.rules_loaded.wait(10):
        print("Starting without your rules, the database is not available")

    with ThreadPoolExecutor(MAX_WORKERS) as udp_workers, ThreadPoolExecutor(MAX_WORKERS) as tcp_workers:
        threads = [
            Thread(target=feed.keep_updated, args=(stop,)),
            Thread(target=listen_udp, args=(udp_server, udp_workers, stop)),
            Thread(target=listen_tcp, args=(tcp_server, tcp_workers, stop)),
        ]
        for thread in threads:
            thread.start()
        print(f"Listening on {HOST}:{PORT}, press Ctrl+C to stop")

        try:
            while not stop.wait(1):
                pass
        except KeyboardInterrupt:
            print("Stopping")
        stop.set()
        for thread in threads:
            thread.join()
    database_thread.join()


if __name__ == "__main__":
    main()
