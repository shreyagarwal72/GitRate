# GitRate

Community-driven 1–5 star ratings, version-aware reviews, and quick tags for GitHub repositories and F-Droid apps.

**Live Website:** https://shreyagarwal72.github.io/GitRate/  
**Database Repository:** https://github.com/shreyagarwal72/foss-reviews-db

---

## Overview

GitRate is a static web explorer that reads structured review data directly from [`foss-reviews-db`](https://github.com/shreyagarwal72/foss-reviews-db) (`index.json` and `reviews/<owner>/<repo>.json`) with zero proprietary backend.

## Features

- Search and browse rated GitHub & F-Droid repositories
- Inspect per-user reviews, release version tags, and quick tags
- One-click **Rate this repo** links that open pre-filled GitHub Issues in `foss-reviews-db`
- SEO & GEO ready (`sitemap.xml`, `robots.txt`, `llms.txt`, JSON-LD, Open Graph banner)

## Repository Structure

```text
.
├── index.html       # GitRate web explorer
├── og-banner.jpg    # Open Graph social banner
├── robots.txt       # Crawler rules
├── sitemap.xml      # XML sitemap
└── llms.txt         # AI/GEO index
```

## License

MIT
