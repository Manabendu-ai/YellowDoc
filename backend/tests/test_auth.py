import os
import tempfile
import unittest
from datetime import timedelta
from unittest.mock import patch

os.environ.setdefault("MYSQL_USER", "auth_test")
os.environ.setdefault("MYSQL_PASSWORD", "auth_test_password")

from fastapi import FastAPI, HTTPException
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

from backend.auth.google import verify_google_id_token
from backend.auth.token import create_access_token
from backend.db.database import Base, get_db
from backend.db.hashing import hash_password, verify_password
from backend.router.auth_router import router
from backend.router.excel_router import router as excel_router
from backend.router.query_router import router as query_router
from backend.services.user_storage import UserStorage, safe_document_name


class AuthenticationTests(unittest.TestCase):
    def setUp(self):
        self.engine = create_engine(
            "sqlite://",
            connect_args={"check_same_thread": False},
            poolclass=StaticPool,
        )
        Base.metadata.create_all(bind=self.engine)
        self.session_factory = sessionmaker(bind=self.engine)
        self.app = FastAPI()
        self.app.include_router(router)
        self.app.include_router(excel_router)
        self.app.include_router(query_router)

        def override_get_db():
            db = self.session_factory()
            try:
                yield db
            finally:
                db.close()

        self.app.dependency_overrides[get_db] = override_get_db
        self.client = TestClient(self.app)
        self.secret_patch = patch.dict(
            os.environ,
            {"SECRET_KEY": "auth-test-signing-key-with-at-least-32-bytes"},
        )
        self.secret_patch.start()

    def tearDown(self):
        self.secret_patch.stop()
        self.client.close()
        self.app.dependency_overrides.clear()
        Base.metadata.drop_all(bind=self.engine)
        self.engine.dispose()

    def test_signup_login_and_profile_require_valid_credentials(self):
        signup = self.client.post(
            "/auth/signup",
            json={
                "name": "  Ada Lovelace  ",
                "email": "Ada@example.com",
                "password": "a-strong-password",
            },
        )
        self.assertEqual(signup.status_code, 201)
        account = signup.json()
        self.assertEqual(account["user"]["name"], "Ada Lovelace")
        self.assertEqual(account["user"]["email"], "ada@example.com")
        self.assertNotIn("password", account)

        self.assertEqual(
            self.client.post(
                "/auth/signup",
                json={
                    "name": "Ada",
                    "email": "ada@example.com",
                    "password": "another-strong-password",
                },
            ).status_code,
            409,
        )

        self.assertEqual(
            self.client.post(
                "/auth/login",
                data={"username": "ada@example.com", "password": "wrong-password"},
            ).status_code,
            401,
        )
        login = self.client.post(
            "/auth/login",
            data={"username": "ADA@example.com", "password": "a-strong-password"},
        )
        self.assertEqual(login.status_code, 200)

        profile = self.client.get(
            "/auth/me",
            headers={"Authorization": f"Bearer {login.json()['access_token']}"},
        )
        self.assertEqual(profile.status_code, 200)
        self.assertEqual(profile.json()["email"], "ada@example.com")
        self.assertEqual(self.client.get("/auth/me").status_code, 401)

    def test_expired_tokens_are_rejected(self):
        signup = self.client.post(
            "/auth/signup",
            json={
                "name": "Grace",
                "email": "grace@example.com",
                "password": "another-strong-password",
            },
        )
        user_id = signup.json()["user"]["id"]
        expired = create_access_token(
            {"sub": str(user_id)},
            expires_delta=timedelta(seconds=-1),
        )
        response = self.client.get(
            "/auth/me",
            headers={"Authorization": f"Bearer {expired}"},
        )
        self.assertEqual(response.status_code, 401)

    def test_document_and_query_routes_reject_anonymous_requests(self):
        self.assertEqual(
            self.client.get("/excel/download/private.xlsx").status_code,
            401,
        )
        self.assertEqual(self.client.get("/query/documents").status_code, 401)
        self.assertEqual(self.client.post("/query?query=invoice").status_code, 401)

    @patch("backend.router.auth_router.verify_google_id_token")
    def test_google_sign_in_creates_and_reuses_verified_account(self, verify_token):
        verify_token.return_value = {
            "sub": "google-user-123",
            "email": "google@example.com",
            "email_verified": True,
            "name": "Google User",
        }
        first = self.client.post("/auth/google", json={"id_token": "verified-token"})
        second = self.client.post("/auth/google", json={"id_token": "verified-token"})

        self.assertEqual(first.status_code, 200)
        self.assertEqual(second.status_code, 200)
        self.assertEqual(first.json()["user"]["id"], second.json()["user"]["id"])

    def test_password_hash_and_user_storage_are_isolated(self):
        hashed = hash_password("a-strong-password")
        self.assertTrue(verify_password("a-strong-password", hashed))
        self.assertFalse(verify_password("wrong-password", hashed))

        with tempfile.TemporaryDirectory() as root:
            with patch.dict(os.environ, {"YELLOWDOC_USER_DATA_DIR": root}):
                first = UserStorage.for_user(1)
                second = UserStorage.for_user(2)
            first.ensure_directories()
            (first.markdown / "private.md").write_text("private", encoding="utf-8")
            self.assertTrue((first.markdown / "private.md").is_file())
            self.assertFalse((second.markdown / "private.md").exists())

        self.assertEqual(safe_document_name("../invoice.pdf"), "invoice.pdf")
        with self.assertRaises(HTTPException):
            safe_document_name("bad/name?.pdf")

    @patch("backend.auth.google.id_token.verify_oauth2_token")
    def test_google_token_without_verified_email_is_rejected(self, verify_token):
        verify_token.return_value = {
            "sub": "google-user-123",
            "email": "unverified@example.com",
            "email_verified": False,
        }
        with patch.dict(os.environ, {"GOOGLE_CLIENT_ID": "test-client-id"}):
            with self.assertRaises(HTTPException) as raised:
                verify_google_id_token("unverified-token")
        self.assertEqual(raised.exception.status_code, 401)


if __name__ == "__main__":
    unittest.main()
