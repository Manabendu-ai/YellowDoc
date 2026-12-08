from fastapi import UploadFile
from pathlib import Path

from .user_storage import safe_document_name


class FileService:

    async def save(self, file: UploadFile, persist_dir: str = "docs/") -> str:
        filename = safe_document_name(file.filename or "document.pdf")
        file_path = Path(persist_dir) / filename
        file_path.parent.mkdir(parents=True, exist_ok=True)
        content = await file.read()
        file_path.write_bytes(content)
        return str(file_path)