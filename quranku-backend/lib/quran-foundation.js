const AUTH_BASE = "https://oauth2.quran.foundation";
const API_BASE = "https://apis.quran.foundation";

let cachedToken = null;
let tokenExpiresAt = 0;

function requiredEnv(name) {
  const value = process.env[name];
  if (!value) {
    const error = new Error(`Missing server environment variable: ${name}`);
    error.statusCode = 503;
    throw error;
  }
  return value;
}

async function getAccessToken() {
  const now = Date.now();
  if (cachedToken && now < tokenExpiresAt - 60_000) return cachedToken;

  const clientId = process.env.QF_CLIENT_ID || requiredEnv("qf_client_id");
  const clientSecret = process.env.QF_CLIENT_SECRET || requiredEnv("qf_client_secret");

  const basic = Buffer.from(`${clientId}:${clientSecret}`).toString("base64");
  const response = await fetch(`${AUTH_BASE}/oauth2/token`, {
    method: "POST",
    headers: {
      Authorization: `Basic ${basic}`,
      "Content-Type": "application/x-www-form-urlencoded",
      "User-Agent": "Quranku/1.0 (Vercel backend)"
    },
    body: new URLSearchParams({
      grant_type: "client_credentials",
      scope: "content.quran.read"
    })
  });

  if (!response.ok) {
    const error = new Error("Quran Foundation authentication failed");
    error.statusCode = 502;
    throw error;
  }

  const data = await response.json();
  if (!data.access_token || !Number.isFinite(data.expires_in)) {
    const error = new Error("Invalid token response from Quran Foundation");
    error.statusCode = 502;
    throw error;
  }

  cachedToken = data.access_token;
  tokenExpiresAt = now + data.expires_in * 1000;
  return cachedToken;
}

export async function qfGet(path, query = {}) {
  const clientId = process.env.QF_CLIENT_ID || requiredEnv("qf_client_id");
  const url = new URL(`${API_BASE}/content/api/v4/${path}`);
  for (const [key, value] of Object.entries(query)) {
    if (value !== undefined && value !== null && value !== "") {
      url.searchParams.set(key, String(value));
    }
  }

  for (let attempt = 0; attempt < 2; attempt++) {
    const token = await getAccessToken();
    const response = await fetch(url, {
      headers: {
        "x-auth-token": token,
        "x-client-id": clientId,
        "User-Agent": "Quranku/1.0"
      }
    });

    if (response.status === 401 && attempt === 0) {
      cachedToken = null;
      tokenExpiresAt = 0;
      continue;
    }

    if (!response.ok) {
      const error = new Error(`Quran Foundation Content API returned ${response.status}`);
      error.statusCode = 502;
      throw error;
    }

    return response.json();
  }

  const error = new Error("Quran Foundation authentication expired");
  error.statusCode = 502;
  throw error;
}
