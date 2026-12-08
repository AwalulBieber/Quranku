import { qfGet } from "../lib/quran-foundation.js";

export default async function handler(req, res) {
  if (req.method !== "GET") {
    res.setHeader("Allow", "GET");
    return res.status(405).json({ error: "Method not allowed" });
  }

  try {
    const data = await qfGet("resources/translations", {
      language: req.query.language || "id"
    });
    res.setHeader("Cache-Control", "s-maxage=86400, stale-while-revalidate=604800");
    return res.status(200).json(data);
  } catch (error) {
    console.error("Quranku translations error:", error.message);
    return res.status(error.statusCode || 500).json({
      error: "Unable to load translation resources",
      message: error.statusCode === 503 ? error.message : "Please try again later."
    });
  }
}
