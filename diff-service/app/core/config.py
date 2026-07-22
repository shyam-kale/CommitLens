from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_name: str = "commitlens-diff-service"
    environment: str = "development"
    log_level: str = "INFO"
    max_file_size_bytes: int = 2_000_000  # 2 MB safety cap for diffed files
    context_lines: int = 3

    model_config = SettingsConfigDict(env_prefix="DIFF_SERVICE_")


@lru_cache
def get_settings() -> Settings:
    return Settings()
