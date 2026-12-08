from pydantic import BaseModel, ConfigDict, EmailStr, Field, field_validator


class UserRequest(BaseModel):
    name : str
    email : str
    password : str

    class Config:
        from_attributes = True


class UserResponse(BaseModel):
    name : str
    email : str


class UserRegistration(BaseModel):
    name: str = Field(min_length=1, max_length=100)
    email: EmailStr
    password: str = Field(min_length=8, max_length=128)

    @field_validator("name")
    @classmethod
    def name_must_not_be_blank(cls, value: str) -> str:
        normalized = value.strip()
        if not normalized:
            raise ValueError("Name must not be blank.")
        return normalized

class GoogleTokenRequest(BaseModel):
    id_token: str = Field(min_length=1)


class AuthUserResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    email: EmailStr


class AuthResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: AuthUserResponse