"""
Pydantic schemas for the diff-service API.

These mirror the DTOs consumed by the Java core-api's DiffServiceClient, so
field names must stay in sync with com.commitlens.core.diffclient.*.
"""
from __future__ import annotations

from enum import Enum
from typing import Optional

from pydantic import BaseModel, Field


class ChangeType(str, Enum):
    ADDED = "ADDED"
    MODIFIED = "MODIFIED"
    DELETED = "DELETED"
    RENAMED = "RENAMED"


class DiffRequest(BaseModel):
    file_path: str = Field(..., alias="filePath")
    old_content: Optional[str] = Field(default=None, alias="oldContent")
    new_content: Optional[str] = Field(default=None, alias="newContent")
    change_type: ChangeType = Field(default=ChangeType.MODIFIED, alias="changeType")

    model_config = {
        "populate_by_name": True,
    }


class LineType(str, Enum):
    CONTEXT = "CONTEXT"
    ADDED = "ADDED"
    REMOVED = "REMOVED"


class DiffLine(BaseModel):
    type: LineType
    old_line_no: Optional[int] = Field(default=None, alias="oldLineNo")
    new_line_no: Optional[int] = Field(default=None, alias="newLineNo")
    content: str
    highlighted_html: str = Field(alias="highlightedHtml")

    model_config = {
        "populate_by_name": True,
    }


class FileDiff(BaseModel):
    file_path: str = Field(alias="filePath")
    change_type: str = Field(alias="changeType")
    additions: int
    deletions: int
    lines: list[DiffLine]

    model_config = {
        "populate_by_name": True,
    }
