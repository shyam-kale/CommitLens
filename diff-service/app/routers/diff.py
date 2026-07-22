from __future__ import annotations

import logging

from fastapi import APIRouter, HTTPException

from app.core.config import get_settings
from app.core.diff_engine import collapse_context, compute_line_diff
from app.core.highlighter import highlight_line
from app.models.schemas import DiffRequest, FileDiff

router = APIRouter(prefix="/api/v1", tags=["diff"])
logger = logging.getLogger(__name__)


@router.post("/diff", response_model=FileDiff, response_model_by_alias=True)
def compute_diff(request: DiffRequest) -> FileDiff:
    settings = get_settings()

    old_size = len(request.old_content or "")
    new_size = len(request.new_content or "")
    if old_size > settings.max_file_size_bytes or new_size > settings.max_file_size_bytes:
        raise HTTPException(
            status_code=413,
            detail=f"File exceeds the {settings.max_file_size_bytes} byte diff limit",
        )

    diff_lines, additions, deletions = compute_line_diff(request.old_content, request.new_content)
    diff_lines = collapse_context(diff_lines, settings.context_lines)

    for line in diff_lines:
        line.highlighted_html = highlight_line(request.file_path, line.content)

    logger.info(
        "Computed diff for %s: +%d/-%d (%d lines rendered)",
        request.file_path, additions, deletions, len(diff_lines),
    )

    return FileDiff(
        file_path=request.file_path,
        change_type=request.change_type.value,
        additions=additions,
        deletions=deletions,
        lines=diff_lines,
    )
