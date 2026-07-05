async function checkAuth() {
    const res = await fetch("/api/auth/check", {
        credentials: "include"
    });

    if (!res.ok) {
        window.location.href = "login.html";
        return false;
    }

    return true;
}