from contextlib import asynccontextmanager

from fastapi import FastAPI
from .auth.token import get_secret_key
from .router.auth_router import router as auth_router
from .router.excel_router import router as exr
from .router.query_router import router as qrr
from .db.database import Base, engine


@asynccontextmanager
async def lifespan(_: FastAPI):
    get_secret_key()
    yield


app = FastAPI(
    title="YellowDoc.ai",
    version="1.0.0",
    lifespan=lifespan,
    summary="""
    Enterprise AI platform that transform invoices, receipts, tax documents, 
    and financial records into structured intelligence.
    """
)


Base.metadata.create_all(bind=engine)


app.include_router(exr)
app.include_router(qrr)
app.include_router(auth_router)

@app.get("/")
def home():
    return {
        "API" : {
            "application" : "YellowDoc.ai",
            "version" : "1.0.0"
        }
    }