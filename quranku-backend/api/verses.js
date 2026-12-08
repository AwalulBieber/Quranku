import { qfGet } from "../lib/quran-foundation.js";

export default async function handler(req, res) {
  if (req.method !== "GET") {
    res.setHeader("Allow", "GET");
    return res.status(405).json({ error: "Method not allowed" });
  }

  const chapter = Number(req.query.chapter);
  if (!Number.isInteger(chapter) || chapter < 1 || chapter > 114) {
    return res.status(400).json({ error: "chapter must be an integer from 1 to 114" });
  }

  try {
    const query = {
      language: "id",
      words: "false",
      translations: req.query.translations || "33,57",
      fields: "text_uthmani,juz_number,page_number",
      per_page: 50
    };
    const first = await qfGet(`verses/by_chapter/${chapter}`, { ...query, page: 1 });
    const verses = [...(first.verses || [])];
    const totalPages = first.pagination?.total_pages || 1;

    for (let page = 2; page <= totalPages; page++) {
      const next = await qfGet(`verses/by_chapter/${chapter}`, { ...query, page });
      verses.push(...(next.verses || []));
    }

    res.setHeader("Cache-Control", "s-maxage=3600, stale-while-revalidate=86400");
    return res.status(200).json({ verses });
  } catch (error) {
    console.error("Quranku verses error:", error.message);
    return res.status(error.statusCode || 500).json({
      error: "Unable to load Quran verses",
      message: error.statusCode === 503 ? error.message : "Please try again later."
    });
  }
}
