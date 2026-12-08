import os
import re
from dataclasses import dataclass
from pathlib import Path

from fastapi import HTTPException, status


@dataclass(frozen=True)
class UserStorage:
    root: Path

    @classmethod
    def for_user(cls, user_id: int) -> "UserStorage":
        base_dir = Path(os.getenv("YELLOWDOC_USER_DATA_DIR", "user_data"))
        return cls(base_dir / str(user_id))

    @property
    def uploads(self) -> Path:
        return self.root / "docs"

    @property
    def markdown(self) -> Path:
        return self.root / "md_files"

    @property
    def json(self) -> Path:
        return self.root / "json_files"

    @property
    def excel(self) -> Path:
        return self.root / "excel_files"

    @property
    def vector_store(self) -> Path:
        return self.root / "faiss_store"

    def ensure_directories(self) -> None:
        for directory in (
            self.uploads,
            self.markdown,
            self.json,
            self.excel,
            self.vector_store,
        ):
            directory.mkdir(parents=True, exist_ok=True)


def safe_document_name(raw_name: str, *, strip_extension: bool = False) -> str:
    name = Path(raw_name.replace("\\", "/").strip()).name
    if strip_extension:
        name = Path(name).stem
    if (
        not name
        or name in {".", ".."}
        or len(name) > 120
        or not re.fullmatch(r"[\w .()-]+", name, flags=re.UNICODE)
    ):
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="The document name contains unsupported characters.",
        )
    return name
