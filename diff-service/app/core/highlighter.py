"""
Per-line syntax highlighting.

We highlight each line independently (rather than the whole file at once) so
a highlighted diff line can be dropped straight into a <td> in the frontend's
diff viewer without needing to track multi-line token state across the
added/removed/context boundary.
"""
from __future__ import annotations

import html

from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import get_lexer_for_filename
from pygments.util import ClassNotFound

_formatter = HtmlFormatter(nowrap=True)

# Cache lexers per file path since get_lexer_for_filename does filename
# pattern matching on every call, which is unnecessary overhead per-line.
_lexer_cache: dict[str, object] = {}


def _get_lexer(file_path: str):
    if file_path in _lexer_cache:
        return _lexer_cache[file_path]

    try:
        lexer = get_lexer_for_filename(file_path, stripnl=False)
    except ClassNotFound:
        lexer = None

    _lexer_cache[file_path] = lexer
    return lexer


def highlight_line(file_path: str, content: str) -> str:
    """
    Returns HTML for a single line of code. Falls back to HTML-escaped plain
    text when the file extension isn't recognized by Pygments.
    """
    lexer = _get_lexer(file_path)

    if lexer is None:
        return html.escape(content)

    try:
        highlighted = highlight(content, lexer, _formatter)
        return highlighted.rstrip("\n")
    except Exception:
        # Never let a highlighting failure break the diff response.
        return html.escape(content)
