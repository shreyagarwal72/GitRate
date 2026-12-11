<div align="center">

<a href="https://gitrate.pages.dev/">
  <img src="docs/mockups/hero.png" alt="GitRate on desktop and mobile" width="100%">
</a>

<br><br>

# GitRate

**Community ratings and version-aware reviews for GitHub and F-Droid apps.**<br>
GitHub stars measure bookmarks. GitRate measures experience.

<br>

[![Live site](https://img.shields.io/website?url=https%3A%2F%2Fgitrate.pages.dev&up_message=online&down_message=offline&label=gitrate.pages.dev&style=flat-square&labelColor=0A0B0D&color=D4FF3A)](https://gitrate.pages.dev/)
[![Reviews database](https://img.shields.io/badge/data-foss--reviews--db-0A0B0D?style=flat-square&labelColor=0A0B0D&color=26282E&logo=github&logoColor=white)](https://github.com/shreyagarwal72/foss-reviews-db)
[![Last commit](https://img.shields.io/github/last-commit/shreyagarwal72/GitRate?style=flat-square&labelColor=0A0B0D&color=26282E)](https://github.com/shreyagarwal72/GitRate/commits/main)
[![Repo size](https://img.shields.io/github/repo-size/shreyagarwal72/GitRate?style=flat-square&labelColor=0A0B0D&color=26282E)](https://github.com/shreyagarwal72/GitRate)
[![Hosted on Cloudflare Pages](https://img.shields.io/badge/hosted%20on-Cloudflare%20Pages-0A0B0D?style=flat-square&logo=cloudflare&logoColor=F38020&labelColor=0A0B0D&color=26282E)](https://pages.cloudflare.com/)
[![License: MIT](https://img.shields.io/github/license/shreyagarwal72/GitRate?style=flat-square&labelColor=0A0B0D&color=26282E)](LICENSE)

[**Open the site**](https://gitrate.pages.dev/) &nbsp;·&nbsp; [Browse repositories](https://gitrate.pages.dev/browse.html) &nbsp;·&nbsp; [Submit a review](https://github.com/shreyagarwal72/foss-reviews-db/issues/new?template=submit-review.yml) &nbsp;·&nbsp; [Reviews database](https://github.com/shreyagarwal72/foss-reviews-db)

</div>

<br>

## Contents

- [Overview](#overview)
- [Screenshots](#screenshots)
- [Features](#features)
- [How it works](#how-it-works)
- [Rating badges for your README](#rating-badges-for-your-readme)
- [Embeddable widget](#embeddable-widget)
- [Data format](#data-format)
- [Project structure](#project-structure)
- [Run locally](#run-locally)
- [Deployment](#deployment)
- [Contributing](#contributing)
- [Credits](#credits)
- [License](#license)

## Overview

GitRate is a static web explorer for community reviews of open-source software. Every repository gets a 1 to 5 star average, individual reviews tied to a release version, and quick tags such as *Lightweight*, *No Trackers* or *Active Dev*.

There is no proprietary backend. The site is plain HTML, CSS and JavaScript that reads structured JSON straight from the public [`foss-reviews-db`](https://github.com/shreyagarwal72/foss-reviews-db) repository. Reviews are submitted as GitHub Issues, so every rating is authenticated by a real GitHub account and permanently auditable in Git history.

## Screenshots

Captured from the live site with real review data.

<p align="center">
  <img src="docs/mockups/desktop-pair.png" alt="Compare and repository pages on desktop" width="100%">
</p>

<p align="center">
  <img src="docs/mockups/mobile-gallery.png" alt="Browse, repository and leaderboard pages on mobile" width="100%">
</p>

<details>
<summary><b>All pages</b></summary>
<br>

| Explorer | Browse |
| :---: | :---: |
| <img src="docs/mockups/home-browser.png" alt="Explorer page"> | <img src="docs/mockups/browse-browser.png" alt="Browse page"> |

| Repository reviews | Compare |
| :---: | :---: |
| <img src="docs/mockups/repo-browser.png" alt="Repository page"> | <img src="docs/mockups/compare-browser.png" alt="Compare page"> |

| Leaderboard | Reviewer profile |
| :---: | :---: |
| <img src="docs/mockups/leaderboard-browser.png" alt="Leaderboard page"> | <img src="docs/mockups/reviewer-browser.png" alt="Reviewer profile page"> |

**Mobile**

<p align="center">
  <img src="docs/mockups/home-phone.png" alt="Explorer on mobile" width="19%">
  <img src="docs/mockups/browse-phone.png" alt="Browse on mobile" width="19%">
  <img src="docs/mockups/repo-phone.png" alt="Repository on mobile" width="19%">
  <img src="docs/mockups/leaderboard-phone.png" alt="Leaderboard on mobile" width="19%">
  <img src="docs/mockups/reviewer-phone.png" alt="Reviewer profile on mobile" width="19%">
</p>

</details>

## Features

| | |
| --- | --- |
| **Explorer** | Search and sort rated repositories, then inspect every review in one split view. |
| **Browse** | Catalogue of F-Droid and GitHub projects with category filters. |
| **Version-aware reviews** | Each review records the release it was written against, so ratings stay meaningful as apps change. |
| **Quick tags** | Short labels such as *Lightweight*, *No Trackers*, *Great UI* and *Active Dev*. |
| **Compare** | Put two repositories side by side: rating, stars, language and last push. |
| **Leaderboard** | Top rated repositories and most active reviewers. |
| **Reviewer profiles** | Every review written by a given GitHub user. |
| **Rating distribution** | Per-repository breakdown from 5 stars down to 1. |
| **One-click rating** | The **Rate this repo** button opens a pre-filled GitHub Issue. |
| **README badges** | Shields.io endpoint badges for any rated repository. |
| **Embeddable widget** | A compact rating card that can be dropped into any page. |
| **Open data** | Raw JSON for every repository, plus an RSS feed of new reviews. |
| **Search ready** | `sitemap.xml`, `robots.txt`, `llms.txt`, JSON-LD and an Open Graph banner. |

## How it works

1. **Submit through GitHub.** Click *Rate* on any repository. Your GitHub account authenticates the review, which keeps bots and spam out.
2. **Automated verification.** A GitHub Action in `foss-reviews-db` validates the rating, keeps one review per user per repository, and rebuilds the static index.
3. **Transparent and permanent.** Every rating, version tag and badge lives in a public Git repository. GitRate only reads it.

```text
 Reader ──► gitrate.pages.dev ──► raw.githubusercontent.com/…/foss-reviews-db
                                   ├─ index.json
                                   ├─ reviews/<owner>/<repo>.json
                                   ├─ badges/<owner>/<repo>.json
                                   └─ feed.xml
 Reviewer ──► GitHub Issue ──► GitHub Action ──► commits updated JSON
```

## Rating badges for your README

Show your GitRate score on any repository that has been reviewed:

```markdown
[![GitRate](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/shreyagarwal72/foss-reviews-db/main/badges/OWNER/REPO.json&labelColor=0A0B0D&color=D4FF3A&style=flat-square)](https://gitrate.pages.dev/repo.html?r=OWNER/REPO)
```

Replace `OWNER/REPO` with the repository path. Live example:

[![GitRate](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/shreyagarwal72/foss-reviews-db/main/badges/shreyagarwal72/Spectra.json&labelColor=0A0B0D&color=D4FF3A&style=flat-square)](https://gitrate.pages.dev/repo.html?r=shreyagarwal72/Spectra)

The **Copy README badge** and **Copy badge** buttons on the site generate this snippet for you.

## Embeddable widget

```html
<iframe
  src="https://gitrate.pages.dev/embed.html?r=OWNER/REPO"
  width="100%" height="80" style="border:0" loading="lazy"
  title="GitRate rating"></iframe>
```

The widget shows the average rating and review count, and links to the full review page. Unrated repositories display a prompt to rate.

## Data format

Reviews are served as static JSON from `foss-reviews-db`.

```jsonc
// reviews/<owner>/<repo>.json
{
  "repo": "owner/repo",
  "averageRating": 5,
  "reviewCount": 1,
  "reviews": [
    {
      "id": "issue-5",
      "author": "github-username",
      "contributor": true,
      "rating": 5,
      "tags": ["Lightweight", "No Trackers"],
      "title": "Short summary",
      "body": "Review text",
      "createdAt": "2026-12-11T18:30:32.554Z"
    }
  ]
}
```

The master list lives at [`index.json`](https://raw.githubusercontent.com/shreyagarwal72/foss-reviews-db/main/index.json).

## Project structure

```text
.
├── index.html         Explorer and landing page
├── browse.html        Repository catalogue
├── repo.html          Reviews for a single repository
├── compare.html       Side-by-side comparison
├── leaderboard.html   Top repositories and reviewers
├── user.html          Reviewer profile
├── embed.html         Embeddable rating widget
├── privacy.html       Privacy policy
├── terms.html         Terms of use
├── 404.html           Not-found page
├── rss.xsl            RSS feed stylesheet
├── manifest.json      Web app manifest
├── sitemap.xml        XML sitemap
├── robots.txt         Crawler rules
├── llms.txt           Machine-readable site summary
├── og-banner.jpg      Open Graph social banner
└── docs/
    ├── screenshots/   Raw captures used for the mockups
    └── mockups/       Device mockups used in this README
```

## Run locally

GitRate has no build step and no dependencies. Serve the folder with any static file server:

```bash
git clone https://github.com/shreyagarwal72/GitRate.git
cd GitRate
python3 -m http.server 8000
```

Then open <http://localhost:8000>. Review data is fetched live from `foss-reviews-db`, so you will see real ratings immediately.

## Deployment

The site is deployed on [Cloudflare Pages](https://pages.cloudflare.com/) from the `main` branch with no build command and the repository root as the output directory. It also works unchanged on any static host such as GitHub Pages, Netlify or Vercel.

## Contributing

- **Add a review:** use [**Rate this repo**](https://gitrate.pages.dev/) on the site, or open the [review form](https://github.com/shreyagarwal72/foss-reviews-db/issues/new?template=submit-review.yml) directly.
- **Report a bug or suggest a feature:** open an [issue](https://github.com/shreyagarwal72/GitRate/issues).
- **Send code:** fork, make your change, and open a pull request. Keep it dependency-free and consistent with the existing style.

## Credits

Designed and created by [Vanshu](https://vanshubhai.vercel.app/). Idea by [Hari Prabhu](https://hariprabhu.com/). Typography: [Geist](https://vercel.com/font). Badges by [Shields.io](https://shields.io/).

## License

Released under the [MIT License](LICENSE).
