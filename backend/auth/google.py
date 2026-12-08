import os
from typing import Any

from fastapi import HTTPException, status
from google.auth.exceptions import TransportError
from google.auth.transport.requests import Request
from google.oauth2 import id_token


def verify_google_id_token(token: str) -> dict[str, Any]:
    client_id = os.getenv("GOOGLE_CLIENT_ID")
    if not client_id:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="Google sign-in is not configured on the server.",
        )

    try:
        claims = id_token.verify_oauth2_token(token, Request(), client_id)
    except ValueError as error:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="The Google sign-in token is invalid or expired.",
        ) from error
    except TransportError as error:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="Google sign-in could not be verified right now.",
        ) from error

    if (
        not claims.get("sub")
        or not claims.get("email")
        or claims.get("email_verified") is not True
    ):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Google did not provide a verified email address.",
        )
    return claims
