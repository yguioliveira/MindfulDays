import io
import unittest
from unittest.mock import Mock
from server import reflect


class ReflectionTests(unittest.TestCase):
    def test_credential_absent(self):
        self.assertEqual(503, reflect({"id": 2, "language": "pt"}, None)[0])

    def test_rejects_invalid_input_before_network(self):
        transport = Mock()
        for data in [None, {"id": 0}, {"id": True, "language": "en"}, {"id": 4, "language": []}]:
            self.assertEqual(400, reflect(data, None, transport)[0])
        transport.assert_not_called()

    def test_response_and_request(self):
        transport = Mock(return_value=io.BytesIO(b'{"candidates":[{"content":{"parts":[{"text":"Breathe."}]}}]}'))
        status, data = reflect({"id": 3, "language": "pt"}, "test-only", transport)
        self.assertEqual((200, {"text": "Breathe."}), (status, data))
        request = transport.call_args.args[0]
        self.assertIn(b"Acceptance", request.data)
        self.assertIn(b"Portuguese", request.data)
        self.assertNotIn("test-only", request.full_url)

    def test_failures_are_sanitized(self):
        for transport in [Mock(side_effect=TimeoutError()), Mock(return_value=io.BytesIO(b"{}"))]:
            self.assertEqual((502, {}), reflect({"id": 9, "language": "es"}, "test-only", transport))
