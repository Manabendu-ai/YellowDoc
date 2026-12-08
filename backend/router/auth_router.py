from fastapi import APIRouter, Depends, HTTPException, status
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from ..auth.google import verify_google_id_token
from ..auth.oauth2 import get_current_user
from ..db.database import get_db
from ..db.hashing import hash_password, verify_password
from ..db.models import AuthUser
from ..auth.token import create_access_token
from ..dto.user_dto import (
    AuthResponse,
    AuthUserResponse,
    GoogleTokenRequest,
    UserRegistration,
)

router = APIRouter(prefix="/auth", tags=["Authentication"])


def _auth_response(user: AuthUser) -> AuthResponse:
    return AuthResponse(
        access_token=create_access_token({"sub": str(user.id)}),
        user=AuthUserResponse(id=user.id, name=user.name, email=user.email),
    )


def _commit_user(db: Session, user: AuthUser) -> None:
    try:
        db.add(user)
        db.commit()
        db.refresh(user)
    except IntegrityError as error:
        db.rollback()
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="An account with this email or Google identity already exists.",
        ) from error


@router.post("/signup", response_model=AuthResponse, status_code=status.HTTP_201_CREATED)
def signup(request: UserRegistration, db: Session = Depends(get_db)) -> AuthResponse:
    email = str(request.email).strip().lower()
    if db.query(AuthUser).filter(AuthUser.email == email).first():
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="An account with this email already exists.",
        )

    user = AuthUser(
        name=request.name,
        email=email,
        password=hash_password(request.password),
    )
    _commit_user(db, user)
    return _auth_response(user)


@router.post("/login", response_model=AuthResponse)
def login(
    request: OAuth2PasswordRequestForm = Depends(),
    db: Session = Depends(get_db),
) -> AuthResponse:
    email = request.username.strip().lower()
    user = db.query(AuthUser).filter(AuthUser.email == email).first()
    if user is None or user.password is None or not verify_password(
        request.password, user.password
    ):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid email or password.",
            headers={"WWW-Authenticate": "Bearer"},
        )
    return _auth_response(user)


@router.post("/google", response_model=AuthResponse)
def google_login(
    request: GoogleTokenRequest,
    db: Session = Depends(get_db),
) -> AuthResponse:
    claims = verify_google_id_token(request.id_token)
    google_sub = str(claims["sub"])
    email = str(claims["email"]).strip().lower()
    name = str(claims.get("name") or email.partition("@")[0]).strip()[:100]

    user = db.query(AuthUser).filter(AuthUser.google_sub == google_sub).first()
    if user is not None:
        if user.email != email:
            email_owner = db.query(AuthUser).filter(AuthUser.email == email).first()
            if email_owner is not None and email_owner.id != user.id:
                raise HTTPException(
                    status_code=status.HTTP_409_CONFLICT,
                    detail="This Google account email belongs to another account.",
                )
            user.email = email
            user.name = name or user.name
            db.commit()
            db.refresh(user)
        return _auth_response(user)

    user = db.query(AuthUser).filter(AuthUser.email == email).first()
    if user is not None:
        if user.google_sub and user.google_sub != google_sub:
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail="This email is already linked to a different Google account.",
            )
        user.google_sub = google_sub
        db.commit()
        db.refresh(user)
        return _auth_response(user)

    user = AuthUser(
        name=name or email.partition("@")[0],
        email=email,
        google_sub=google_sub,
    )
    _commit_user(db, user)
    return _auth_response(user)


@router.get("/me", response_model=AuthUserResponse)
def current_user_profile(
    user: AuthUser = Depends(get_current_user),
) -> AuthUserResponse:
    return AuthUserResponse(id=user.id, name=user.name, email=user.email)