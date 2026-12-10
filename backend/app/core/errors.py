class AppError(Exception):
    """A failure the caller can understand: not found, not yours, bad input.

    Services raise this instead of HTTPException so they stay free of HTTP, and the
    routers turn it into the matching status code.
    """

    def __init__(self, message: str, status_code: int = 400):
        super().__init__(message)
        self.message = message
        self.status_code = status_code
