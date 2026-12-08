"""Thin service layer over RAGSearch.

``RagService.__init__`` used to construct a whole ``RAGSearch`` — embedding model,
FAISS read, Groq client — on every single request. It now borrows the shared one.
"""

from __future__ import annotations

from typing import Any, Dict, List, Optional

from RAG.search import get_rag_search
from RAG.structured_response import RAGAnswer


class RagService:
    def __init__(
        self,
        query: str = "",
        top_k: int = 5,
        source: Optional[str] = None,
        markdown_dir: str = "md_files/",
        persist_dir: str = "faiss_store",
    ):
        self.query = query
        self.top_k = top_k
        self.source = source or None
        self.markdown_dir = markdown_dir
        self.persist_dir = persist_dir

    def _search(self):
        return get_rag_search(
            persist_dir=self.persist_dir,
            source_dir=self.markdown_dir,
        )

    def get_response(self) -> RAGAnswer:
        return self._search().search_and_summarize(
            self.query, self.top_k, self.source
        )

    def documents(self) -> List[Dict[str, Any]]:
        """Everything searchable by this user, refreshed against their files."""
        rag = self._search()
        rag.refresh()
        return rag.documents()

    def reindex(self) -> Dict[str, Any]:
        return self._search().reindex()

    def index_document(self, md_path: str) -> Dict[str, Any]:
        return self._search().add_document(md_path)
