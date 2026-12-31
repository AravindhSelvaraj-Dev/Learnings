import socket
from dnslib import DNSRecord, QTYPE, RCODE

HOST = "127.0.0.1"
PORT = 5300
UPSTREAM = ("1.1.1.1", 53)


def forward(data):
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as upstream:
        upstream.settimeout(3)
        print(f"[3] Forwarding to {UPSTREAM[0]}:{UPSTREAM[1]}")
        upstream.sendto(data, UPSTREAM)
        reply, _ = upstream.recvfrom(4096)
        print(f"[4] Got {len(reply)} bytes back from {UPSTREAM[0]}")
        return reply


server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
server.bind((HOST, PORT))
print(f"Listening on {HOST}:{PORT}")

while True:
    print("\nWaiting for a query...")
    data, client = server.recvfrom(4096)
    print(f"[1] Received {len(data)} bytes from {client[0]}:{client[1]}")

    query = DNSRecord.parse(data)
    name = query.q.qname
    record_type = QTYPE[query.q.qtype]
    print(f"[2] Query id={query.header.id} name={name} type={record_type}")

    try:
        reply = forward(data)
    except TimeoutError:
        print(f"[!] No reply from {UPSTREAM[0]}, skipping this query")
        continue

    answer = DNSRecord.parse(reply)
    print(f"[5] Reply id={answer.header.id} status={RCODE[answer.header.rcode]}")
    for record in answer.rr:
        print(f"    {QTYPE[record.rtype]} {record.rdata} ttl={record.ttl}")

    server.sendto(reply, client)
    print(f"[6] Sent the reply to {client[0]}:{client[1]}")
