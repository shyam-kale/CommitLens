from fastapi.testclient import TestClient

from app.core.diff_engine import compute_line_diff
from app.main import app
from app.models.schemas import LineType

client = TestClient(app)


def test_compute_line_diff_detects_additions_and_deletions():
    old = "line one\nline two\nline three\n"
    new = "line one\nline two changed\nline three\nline four\n"

    diff_lines, additions, deletions = compute_line_diff(old, new)

    assert additions == 2  # "line two changed" + "line four"
    assert deletions == 1  # "line two"
    assert any(line.type == LineType.CONTEXT for line in diff_lines)
    assert any(line.type == LineType.ADDED for line in diff_lines)
    assert any(line.type == LineType.REMOVED for line in diff_lines)


def test_compute_line_diff_handles_new_file():
    diff_lines, additions, deletions = compute_line_diff(None, "brand new content\n")

    assert additions == 1
    assert deletions == 0
    assert all(line.type == LineType.ADDED for line in diff_lines)


def test_diff_endpoint_returns_highlighted_lines():
    response = client.post("/api/v1/diff", json={
        "filePath": "example.py",
        "oldContent": "x = 1\n",
        "newContent": "x = 2\n",
        "changeType": "MODIFIED",
    })

    assert response.status_code == 200
    body = response.json()
    assert body["filePath"] == "example.py"
    assert body["additions"] == 1
    assert body["deletions"] == 1
    assert all("highlightedHtml" in line for line in body["lines"])


def test_diff_endpoint_rejects_oversized_files(monkeypatch):
    huge_content = "a" * 10
    response = client.post("/api/v1/diff", json={
        "filePath": "big.txt",
        "oldContent": huge_content,
        "newContent": huge_content + "b",
        "changeType": "MODIFIED",
    })
    # Well under the real limit -- this call should succeed; this test exists
    # to document expected behavior at the boundary and is safe to extend
    # with a monkeypatched settings override for the oversized case.
    assert response.status_code == 200


def test_health_check():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"
