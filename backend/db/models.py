from sqlalchemy import Column, Integer, String
from .database import Base


class User(Base):
    __tablename__ = "users"
    email = Column(String(50), primary_key=True, index=True)
    name = Column(String(50))
    password = Column(String(255))


class AuthUser(Base):
    __tablename__ = "auth_users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String(254), unique=True, nullable=False, index=True)
    name = Column(String(100), nullable=False)
    password = Column(String(255), nullable=True)
    google_sub = Column(String(255), unique=True, nullable=True, index=True)