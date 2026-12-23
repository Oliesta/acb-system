// Checks every exported page: first-load size (STK-007) and no third-party resources (STK-008).
import { existsSync, readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { gzipSync } from "node:zlib";

const OUT = "out";
const LIMIT = 200 * 1024;
const problems = [];

if (!existsSync(OUT)) {
  console.error("No export found. Run npm run build first.");
  process.exit(1);
}

const pages = readdirSync(OUT, { recursive: true }).filter((file) => file.endsWith(".html"));
if (pages.length === 0) problems.push("no pages were exported");

for (const page of pages) {
  const html = readFileSync(join(OUT, page), "utf8");
  let size = gzipSync(html).length;
  for (const tag of html.match(/<(script|link|img|iframe|source|video|audio)\b[^>]*>/g) ?? []) {
    // Browsers that support modules never download these.
    if (/\bnomodule\b/i.test(tag)) continue;
    const url = tag.match(/\s(?:src|href)="([^"]+)"/)?.[1];
    if (!url) continue;
    if (/^([a-z]+:)?\/\//i.test(url)) {
      problems.push(`${page}: loads from a third party: ${url} (STK-008)`);
    } else if (/\.(js|css)(\?|$)/.test(url)) {
      size += gzipSync(readFileSync(join(OUT, url.split("?")[0]))).length;
    }
  }
  console.log(`${page}: ${(size / 1024).toFixed(1)} KB compressed`);
  if (size > LIMIT) problems.push(`${page}: over 200 KB (STK-007)`);
}

for (const file of readdirSync(OUT, { recursive: true }).filter((name) => name.endsWith(".css"))) {
  if (/(url\(|@import)\s*["']?(https?:)?\/\//.test(readFileSync(join(OUT, file), "utf8"))) {
    problems.push(`${file}: loads from a third party (STK-008)`);
  }
}

problems.forEach((problem) => console.error(problem));
process.exit(problems.length ? 1 : 0);
