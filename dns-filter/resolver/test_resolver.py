import unittest
from unittest.mock import patch

from dnslib import DNSRecord, RCODE

import database
import feed
import resolver
from domain_lists import find_match


class FindMatchTest(unittest.TestCase):
    def test_matches_domain_and_subdomains(self):
        self.assertEqual(find_match("bad.com", {"bad.com"}), "bad.com")
        self.assertEqual(find_match("a.b.bad.com", {"bad.com"}), "bad.com")

    def test_does_not_match_similar_names(self):
        self.assertIsNone(find_match("notbad.com", {"bad.com"}))


class ParseHostsTest(unittest.TestCase):
    def test_keeps_only_blocked_domains(self):
        text = "# title\n127.0.0.1 localhost\n0.0.0.0 0.0.0.0\n0.0.0.0 Bad.com # ads\n"
        self.assertEqual(feed.parse_hosts(text), {"bad.com"})


class DecideTest(unittest.TestCase):
    def setUp(self):
        for target, name, value in [
            (database, "rules", {"bad.com": "BLOCK", "good.bad.com": "ALLOW", "ads.com": "ALLOW"}),
            (feed, "domains", {"ads.com", "tracker.com"}),
        ]:
            patcher = patch.object(target, name, value)
            patcher.start()
            self.addCleanup(patcher.stop)

    def test_most_specific_rule_wins(self):
        self.assertEqual(resolver.decide("www.bad.com")[0], "BLOCKED")
        self.assertEqual(resolver.decide("good.bad.com")[0], "ALLOWED")

    def test_rule_wins_over_feed(self):
        self.assertEqual(resolver.decide("ads.com")[:2], ("ALLOWED", "RULE"))
        self.assertEqual(resolver.decide("tracker.com")[:2], ("BLOCKED", "FEED"))

    @patch("resolver.score_domain", return_value=0.99)
    def test_high_score_is_flagged(self, _):
        self.assertEqual(resolver.decide("xk7qz9vbt2.com")[:2], ("FLAGGED", "ML"))


@patch("resolver.database.log_query")
class AnswerQueryTest(unittest.TestCase):
    def ask(self, name, forward):
        query = DNSRecord.question(name)
        reply = DNSRecord.parse(resolver.answer_query(query.pack(), "127.0.0.1", forward))
        self.assertEqual(reply.header.id, query.header.id)
        return reply

    def test_blocked_query_is_not_forwarded(self, _):
        def forward(data):
            self.fail("a blocked query was forwarded")

        with patch.object(database, "rules", {"bad.com": "BLOCK"}):
            self.assertEqual(self.ask("bad.com", forward).header.rcode, RCODE.NXDOMAIN)

    def test_reply_for_another_question_is_rejected(self, _):
        def forward(data):
            fake = DNSRecord.question("other.com").reply()
            fake.header.id = DNSRecord.parse(data).header.id
            return fake.pack()

        self.assertEqual(self.ask("example.com", forward).header.rcode, RCODE.SERVFAIL)

    def test_timeout_returns_servfail(self, _):
        def forward(data):
            raise TimeoutError("timed out")

        self.assertEqual(self.ask("example.com", forward).header.rcode, RCODE.SERVFAIL)


if __name__ == "__main__":
    unittest.main()
