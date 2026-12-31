import socket
from dnslib import DNSRecord, QTYPE

HOST = "127.0.0.1"
PORT = 5300

server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
server.bind((HOST, PORT))
print(f"Listening on {HOST}:{PORT}")

while True:
    data, client = server.recvfrom(4096)
    query = DNSRecord.parse(data)
    name = query.q.qname
    record_type = QTYPE[query.q.qtype]
    print(query.header.id, name, record_type, client)
