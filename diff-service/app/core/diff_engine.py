"""
Structured diff computation.

Rather than returning a raw unified-diff string, this module produces a list
of DiffLine objects that already carry old/new line numbers, so the frontend
diff viewer and core-api's inline-comment anchoring don't need to re-parse
anything.
"""
from __future__ import annotations

import difflib

from app.models.schemas import DiffLine, LineType


def _split_lines(content: str | None) -> list[str]:
    if not content:
        return []
    return content.splitlines()


def compute_line_diff(old_content: str | None, new_content: str | None) -> tuple[list[DiffLine], int, int]:
    """
    Computes a line-level diff between two file contents using Python's
    difflib.SequenceMatcher (Myers-like algorithm), returning:
      - the ordered list of DiffLine entries (context, added, removed)
      - total number of added lines
      - total number of removed lines
    """
    old_lines = _split_lines(old_content)
    new_lines = _split_lines(new_content)

    matcher = difflib.SequenceMatcher(a=old_lines, b=new_lines, autojunk=False)

    diff_lines: list[DiffLine] = []
    additions = 0
    deletions = 0

    for tag, i1, i2, j1, j2 in matcher.get_opcodes():
        if tag == "equal":
            for offset in range(i2 - i1):
                diff_lines.append(DiffLine(
                    type=LineType.CONTEXT,
                    old_line_no=i1 + offset + 1,
                    new_line_no=j1 + offset + 1,
                    content=old_lines[i1 + offset],
                    highlighted_html="",  # filled in by the highlighter pass
                ))
        elif tag == "delete":
            for offset in range(i2 - i1):
                diff_lines.append(DiffLine(
                    type=LineType.REMOVED,
                    old_line_no=i1 + offset + 1,
                    new_line_no=None,
                    content=old_lines[i1 + offset],
                    highlighted_html="",
                ))
                deletions += 1
        elif tag == "insert":
            for offset in range(j2 - j1):
                diff_lines.append(DiffLine(
                    type=LineType.ADDED,
                    old_line_no=None,
                    new_line_no=j1 + offset + 1,
                    content=new_lines[j1 + offset],
                    highlighted_html="",
                ))
                additions += 1
        elif tag == "replace":
            # Treat a replace block as a full removal followed by a full
            # insertion, which reads more clearly in a side-by-side/unified
            # diff viewer than trying to align partially-similar lines.
            for offset in range(i2 - i1):
                diff_lines.append(DiffLine(
                    type=LineType.REMOVED,
                    old_line_no=i1 + offset + 1,
                    new_line_no=None,
                    content=old_lines[i1 + offset],
                    highlighted_html="",
                ))
                deletions += 1
            for offset in range(j2 - j1):
                diff_lines.append(DiffLine(
                    type=LineType.ADDED,
                    old_line_no=None,
                    new_line_no=j1 + offset + 1,
                    content=new_lines[j1 + offset],
                    highlighted_html="",
                ))
                additions += 1

    return diff_lines, additions, deletions


def collapse_context(diff_lines: list[DiffLine], context_lines: int) -> list[DiffLine]:
    """
    Trims long unchanged runs down to `context_lines` on each side of a
    change, mirroring GitHub's collapsed "... N unchanged lines ..." regions.
    A run entirely surrounded by other context (i.e. no changes at all in
    the file) is left untouched so small/unchanged files still render fully.
    """
    if not diff_lines:
        return diff_lines

    keep = [False] * len(diff_lines)
    for idx, line in enumerate(diff_lines):
        if line.type != LineType.CONTEXT:
            keep[idx] = True
            for neighbor in range(max(0, idx - context_lines), min(len(diff_lines), idx + context_lines + 1)):
                keep[neighbor] = True

    if all(keep):
        return diff_lines

    return [line for idx, line in enumerate(diff_lines) if keep[idx]]
