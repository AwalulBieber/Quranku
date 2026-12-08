export default function handler(req, res) {
  if (req.method !== "GET") {
    res.setHeader("Allow", "GET");
    return res.status(405).json({ ok: false, error: "Method not allowed" });
  }

  return res.status(200).json({
    ok: true,
    service: "Quranku API",
    provider: "Quran Foundation",
    environment: "production",
    apiRoute: "/api/chapters",
    credentialsConfigured: Boolean(
      (process.env.QF_CLIENT_ID || process.env.qf_client_id) &&
      (process.env.QF_CLIENT_SECRET || process.env.qf_client_secret)
    )
  });
}
