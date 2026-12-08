import os
from datetime import datetime, timedelta, timezone
from typing import Optional

from dotenv import load_dotenv
from jose import JWTError, jwt
from fastapi import HTTPException

load_dotenv()

ALGORITHM = "HS256"
ACCESS_TOKEN_EXPIRE_MINUTES = 24 * 60


def get_secret_key() -> str:
    secret_key = os.getenv("SECRET_KEY")
    if not secret_key or len(secret_key.encode("utf-8")) < 32:
        raise RuntimeError("SECRET_KEY must be configured with at least 32 bytes.")
    return secret_key


def create_access_token(
    data: dict[str, object],
    expires_delta: Optional[timedelta] = None,
) -> str:
    to_encode = data.copy()
    now = datetime.now(timezone.utc)
    to_encode.update(
        {
            "iat": now,
            "exp": now + (expires_delta or timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES)),
        }
    )
    return jwt.encode(to_encode, get_secret_key(), algorithm=ALGORITHM)


def verifyToken(token: str, credentials_exception: HTTPException) -> str:
    try:
        payload = jwt.decode(token, get_secret_key(), algorithms=[ALGORITHM])
        subject = payload.get("sub")
        if not isinstance(subject, str):
            raise credentials_exception
        return subject
    except JWTError as error:
        raise credentials_exception from error
    except RuntimeError as error:
        raise HTTPException(
            status_code=500,
            detail="Authentication is not configured on the server.",
        ) from error