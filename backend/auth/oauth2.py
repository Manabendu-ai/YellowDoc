from fastapi import Depends, HTTPException, status
from fastapi.security import OAuth2PasswordBearer
from sqlalchemy.orm import Session

from ..db.database import get_db
from ..db.models import AuthUser
from .token import verifyToken

oauth2_scheme = OAuth2PasswordBearer(tokenUrl="/auth/login")


def get_current_user(
    token: str = Depends(oauth2_scheme),
    db: Session = Depends(get_db),
) -> AuthUser:
    credentials_exception = HTTPException(
        status_code=status.HTTP_401_UNAUTHORIZED,
        detail="Could not validate credentials",
        headers={"WWW-Authenticate": "Bearer"},
    )
    subject = verifyToken(token, credentials_exception)
    try:
        user_id = int(subject)
    except ValueError as error:
        raise credentials_exception from error

    user = db.query(AuthUser).filter(AuthUser.id == user_id).first()
    if user is None:
        raise credentials_exception
    return user