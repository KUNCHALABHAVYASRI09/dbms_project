from datetime import datetime, timedelta, timezone
from typing import Annotated

import httpx
import jwt
from fastapi import Depends, FastAPI, Header, HTTPException, status
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

JWT_SECRET = "change-this-demo-secret-change-this-demo-secret"
JWT_ALGORITHM = "HS256"
BACKEND_URL = "http://localhost:8081"
NODE_BACKEND_URL = "http://localhost:3001"

USERS = {
    "admin@configui.local": {
        "password": "admin123",
        "name": "Aarav Sharma",
        "role": "ADMIN",
    },
    "manager@configui.local": {
        "password": "manager123",
        "name": "Maya Iyer",
        "role": "CONFIG_MANAGER",
    },
    "viewer@configui.local": {
        "password": "viewer123",
        "name": "Rohan Mehta",
        "role": "VIEWER",
    },
}

app = FastAPI(
    title="Settings Configuration API Gateway",
    description="JWT-secured FastAPI gateway for the DBMS project.",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:5500", "http://127.0.0.1:5500", "null"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


class LoginRequest(BaseModel):
    email: str
    password: str


class SettingUpdateRequest(BaseModel):
    valueId: int
    newValue: str


class ChangeRequestCreate(BaseModel):
    title: str
    applicationCode: str
    settingKey: str
    requestedValue: str
    reason: str


class ChangeRequestStatusUpdate(BaseModel):
    status: str
    decisionNote: str | None = None


def create_token(email: str, user: dict) -> str:
    now = datetime.now(timezone.utc)
    payload = {
        "sub": email,
        "name": user["name"],
        "role": user["role"],
        "iat": now,
        "exp": now + timedelta(minutes=45),
    }
    return jwt.encode(payload, JWT_SECRET, algorithm=JWT_ALGORITHM)


def current_user(authorization: Annotated[str | None, Header()] = None) -> dict:
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Missing bearer token")
    token = authorization.removeprefix("Bearer ").strip()
    try:
        return jwt.decode(token, JWT_SECRET, algorithms=[JWT_ALGORITHM])
    except jwt.PyJWTError as exc:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid token") from exc


async def forward(method: str, path: str, token: str, json_body: dict | None = None):
    async with httpx.AsyncClient(timeout=10) as client:
        response = await client.request(
            method,
            f"{BACKEND_URL}{path}",
            headers={"Authorization": token},
            json=json_body,
        )
    if response.status_code >= 400:
        raise HTTPException(status_code=response.status_code, detail=response.text)
    return response.json()


async def forward_node(method: str, path: str, token: str, json_body: dict | None = None):
    async with httpx.AsyncClient(timeout=10) as client:
        response = await client.request(
            method,
            f"{NODE_BACKEND_URL}{path}",
            headers={"Authorization": token},
            json=json_body,
        )
    if response.status_code >= 400:
        raise HTTPException(status_code=response.status_code, detail=response.text)
    if response.status_code == 204:
        return {"status": "deleted"}
    return response.json()


@app.get("/health")
def health():
    return {"status": "UP", "service": "api-gateway"}


@app.post("/auth/login")
def login(request: LoginRequest):
    user = USERS.get(request.email.lower())
    if not user or user["password"] != request.password:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid credentials")
    token = create_token(request.email.lower(), user)
    return {
        "accessToken": token,
        "tokenType": "Bearer",
        "user": {"email": request.email.lower(), "name": user["name"], "role": user["role"]},
    }


@app.get("/api/dashboard")
async def dashboard(
    user: Annotated[dict, Depends(current_user)],
    authorization: Annotated[str, Header()],
):
    return await forward("GET", "/api/dashboard", authorization)


@app.put("/api/settings/value")
async def update_setting(
    request: SettingUpdateRequest,
    user: Annotated[dict, Depends(current_user)],
    authorization: Annotated[str, Header()],
):
    if user["role"] == "VIEWER":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Viewer cannot update settings")
    return await forward("PUT", "/api/settings/value", authorization, request.model_dump())


@app.get("/api/change-requests")
async def change_requests(
    user: Annotated[dict, Depends(current_user)],
    authorization: Annotated[str, Header()],
):
    return await forward_node("GET", "/api/change-requests", authorization)


@app.post("/api/change-requests")
async def create_change_request(
    request: ChangeRequestCreate,
    user: Annotated[dict, Depends(current_user)],
    authorization: Annotated[str, Header()],
):
    if user["role"] == "VIEWER":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Viewer cannot create change requests")
    return await forward_node("POST", "/api/change-requests", authorization, request.model_dump())


@app.put("/api/change-requests/{request_id}/status")
async def update_change_request_status(
    request_id: str,
    request: ChangeRequestStatusUpdate,
    user: Annotated[dict, Depends(current_user)],
    authorization: Annotated[str, Header()],
):
    if user["role"] != "ADMIN":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Only admin can approve or reject requests")
    return await forward_node("PUT", f"/api/change-requests/{request_id}/status", authorization, request.model_dump())


@app.delete("/api/change-requests/{request_id}")
async def delete_change_request(
    request_id: str,
    user: Annotated[dict, Depends(current_user)],
    authorization: Annotated[str, Header()],
):
    if user["role"] != "ADMIN":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Only admin can delete requests")
    return await forward_node("DELETE", f"/api/change-requests/{request_id}", authorization)
