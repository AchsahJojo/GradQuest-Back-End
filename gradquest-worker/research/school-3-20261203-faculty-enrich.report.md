# Cal Poly faculty enrich — school-3 snapshot 3-20261203

**When:** 2026-12-03 (America/Los_Angeles)  
**School:** Cal Poly SLO (`school_id` 3)  
**SQL:** `research/school-3-20261203-faculty-enrich.sql`

## Ops

Applied to remote D1 as a new snapshot only (prior `3-20261130` left intact). Wrangler `--file` capped ~25 statements/run, so remainder inserts were applied in follow-up batches.

## Enriched (verified research text, `.edu` sourceUrl)

| Faculty | Source URL | Research words (after chrome strip) |
|---------|------------|-------------------------------------|
| Javier Gonzalez-Sanchez | https://csc.calpoly.edu/faculty/ | 23 |
| Zachary N.J. Peterson | https://ucm.calpoly.edu/faculty-experts/zachary-peterson | 26 |
| Stephen R. Beard | https://users.csc.calpoly.edu/~srbeard/ | 30 |
| Daniel Frishberg | https://users.csc.calpoly.edu/~dfrishbe/ | 38 |
| Aaron Keen | https://users.csc.calpoly.edu/~akeen/ | 50 |
| Foaad Khosmood | https://csc.calpoly.edu/faculty/ | 11 (personal-site row omitted) |

## Still open

| Faculty | Why |
|---------|-----|
| Ayaan Kazerouni / Ayaan M. Kazerouni | No usable `.edu` research blurb: `users.csc.calpoly.edu/~ayaank/` only redirects to `ayaankazerouni.org`; faculty listing remains 6 words after chrome strip (thin). Personal-site row omitted. |

## Snapshot shape

- Facts: overview 5, requirement 7, course 15, faculty 16, deadline 2
- Personal-site faculty rows on this snapshot: 0
