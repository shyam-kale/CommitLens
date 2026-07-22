from __future__ import annotations

import logging

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.core.config import get_settings
from app.routers import diff

settings = get_settings()

logging.basicConfig(
    level=settings.log_level,
    format="%(asctime)s %(levelname)s [%(name)s] %(message)s",
)

app = FastAPI(
    title="CommitLens Diff Service",
    description="Computes structured, syntax-highlighted diffs for pull request files.",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # tightened at the ingress/gateway layer in production
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)

app.include_router(diff.router)


@app.get("/health", tags=["health"])
def health_check() -> dict[str, str]:
    return {"status": "UP", "service": settings.app_name}
