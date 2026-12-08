import { qfGet } from "../lib/quran-foundation.js";

export default async function handler(req, res) {
  if (req.method !== "GET") {
    res.setHeader("Allow", "GET");
    return res.status(405).json({ error: "Method not allowed" });
  }

  try {
    const data = await qfGet("chapters", {
      language: req.query.language || "id"
    });
    res.setHeader("Cache-Control", "s-maxage=3600, stale-while-revalidate=86400");
    return res.status(200).json(data);
  } catch (error) {
    console.error("Quranku chapters error:", error.message);
    return res.status(error.statusCode || 500).json({
      error: "Unable to load Quran chapters",
      message: error.statusCode === 503 ? error.message : "Please try again later."
    });
  }
}
