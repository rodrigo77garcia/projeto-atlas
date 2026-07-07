from fastapi import FastAPI

app = FastAPI(title="Atlas AI", version="0.0.1")


@app.get("/health", tags=["health"])
def health() -> dict[str, str]:
    return {"status": "UP"}
