# Curio ingestion tool

Turns open data from museum and science APIs into **candidate topics** that a human reviews, then promotes into the app's content files. It runs on a developer's computer. The app never calls these APIs.

```
fetch   ->   records/        normalised facts, one JSON per artwork (gitignored)
build   ->   candidates/     one topic of 6 cards per record, status "candidate" (Romanian: fields go through glossary/ro.json)
images  ->   images/         the original image of each candidate (gitignored); with --shrink also a copy under 300 KB in the app
review  ->   a human edits the candidate, sets status "approved"
promote ->   app/src/main/assets/content/<theme>.json
```

Nothing in this tool writes into `app/src/main/assets/content` except `promote --write`.

## Setup

Python 3.9 or newer, standard library only. Only `images --shrink` needs Pillow (`py -m pip install pillow`).

```
export CURIO_INGEST_CONTACT="your.email@example.com"
```

The address goes into the `User-Agent` of every request (the Art Institute of Chicago asks for it in `AIC-User-Agent` too). The tool refuses to fetch without it.

## Commands (run from `tools/ingest`)

```
python3 -m curio_ingest fetch --source artic --query "impressionism" --limit 20
python3 -m curio_ingest fetch --source met --query "sunflowers" --limit 20
python3 -m curio_ingest build --template templates/art.json --out candidates/art
python3 -m curio_ingest images --candidates candidates/art --shrink
python3 -m curio_ingest promote --theme art --candidates candidates/art
python3 -m curio_ingest promote --theme art --candidates candidates/art --write
python3 -m unittest discover -s tests -t .
```

- `fetch` keeps only works that the museum marks as public domain, that have an image and an exact page address. Met searches ask for highlights unless you pass `--all-works`. Responses are cached in `.cache/`, so repeating a command costs no request. Requests are spaced (Art Institute at least 1 s, Met 0.25 s) and retried with back-off on 429 and 5xx.
- `build` needs enough different records in `records/` to write the quiz (four different artists, or four different dates). It never overwrites a candidate that already exists, so a human's edits are safe; use `--overwrite` to rebuild.
- `images` downloads each candidate's image and warns when it is larger than 300 KB.
- `promote` is a dry run until you add `--write`. It only touches candidates with `"status": "approved"`.

## Romanian text

`templates/art.json` is written in Romanian (`"language": "ro"`). The museums answer in English, so before the template is filled every record goes through `curio_ingest/localize.py`:

- `medium`, `classification` and `origin` are translated with `glossary/ro.json` (exact match, written by a human). A value with no translation becomes empty, so the template uses its next variant. `build` prints the values that have no translation yet: add them to the glossary and run `build --overwrite`.
- `dimensions` keeps only the centimetres, with a decimal comma (`73,2 × 93,4 cm`).
- `date` keeps years (`1889`, `cca. 1665`, `1885–1886`) and centuries (`secolul al XIX-lea`); anything else becomes empty.
- `credit_line` is never shown on a card (it stays in `provenance`).
- Titles and artist names stay as the museum writes them; titles appear between „ ”.

Every candidate starts with two review warnings: write the topic name in Romanian, and replace the KNOWLEDGE text with the hidden detail (300–1000 characters). `promote` refuses a candidate until its warnings are emptied.

## What a human does between `build` and `promote`

For every candidate you intend to keep (checklist from `CURIO_CONTENT_PLAN.md`, section 8):

1. Open the museum page in `provenance.pageUrl` and confirm each statement on the cards is on that page.
2. Read the six cards: title and body agree, the quiz answer is right and the wrong options are wrong, the wording is clear to a 15-year-old. Fix the text in the candidate file if it is not.
3. Shrink the image under 300 KB (any image tool), save it as `app/src/main/assets/content/media/<media path of the IMAGE card>`, for example `media/art/met-436535.jpg`.
4. Write `mediaAlt` for the IMAGE card yourself (`review.altHint` shows the museum's own description when it has one).
5. Empty `review.warnings` once the warnings are dealt with, put your name in `review.reviewer`, and set `"status": "approved"`.
6. Run `promote` (dry run), read the list, then `promote --write`, then `./gradlew :app:testDebugUnitTest --tests "*ContentAssetsTest"`.
7. `promote --write` adds one row per new card to `app/src/main/assets/content/SOURCES.md`; check them.
8. The theme stays `"available": false` until a human sets it to `true`.

## Files

| Path | Who owns it |
|---|---|
| `curio_ingest/` | code |
| `glossary/ro.json` | a human: Romanian translations of medium, classification and origin values |
| `templates/art.json` | a human: the wording of the cards (Romanian). Placeholders are `{title}`, `{artist}`, `{date}`, `{origin}`, `{medium}`, `{dimensions}`, `{credit_line}`, `{classification}`, `{museum}`, `{theme}`, `{topic_id}`. A variant is used only when all fields in its `requires` are present |
| `themes/art.json` | a human: theme name, tagline, colour |
| `curio_ingest/licenses.py` | a human: the licences the tool accepts (`CC0 1.0`, `Public domain`) |
| `candidates/<theme>/` | reviewed and committed |
| `records/`, `images/`, `.cache/` | local, gitignored |

## Why the text is templated

The cards state facts that the museum's own record says (title, maker, date, materials, size, place, credit line). The wording comes from the template, which a human wrote, never from a model; field values are translated only through the human-written glossary. A card that needs a field the record does not have uses the next variant of the template, or the record is skipped with the reason printed.

## Limits

- Tested only against recorded-shape fixtures in `tests/fixtures`, not against the live APIs. After the first real fetch, open one file in `records/` and check that `artist`, `date`, `medium` and `dimensions` are filled; an empty field means the API field name differs from the one the code reads.
- The Art Institute's image address uses the `iiif_url` of the API response with a 843-pixel width, the size its documentation recommends.
- Public-domain status is the museum's statement. Open the page before trusting it for a card.

## Space media (A6)
The Space images and videos in app/src/main/assets/content/space.json (fields media, mediaAlt, mediaSource) come from NASA's public media library (images.nasa.gov), free to use with credit.
1. `py -m curio_ingest media-candidates --query "<topic>" --media-type image|video` lists candidates from the NASA Images API.
2. A shortlist per topic was ranked with an LLM (curio_ingest/media_match.py, model in curio_ingest/llm.py); media_match.validate_match rejects alt texts over 200 characters or with cedillas.
3. A person reviewed every pick and wrote or corrected the Romanian mediaAlt.
4. The approved files were downloaded with the scripts in this folder (fetch_space_media.py searches the API; fetch_real_media.py and download_all_space_media.py downloaded the approved URLs) and referenced in space.json. The files the app uses are in app/src/main/assets/content/media/<topic>/; do not run these scripts again, they write a second copy to media/space/.
5. Each caption says what the file really shows, checked against its NASA record and by watching the whole video.
Size limits are checked by ContentAssetsTest (images up to 300 KB, videos up to 4 MB, all media up to 40 MB). The credit for each file is shown in Settings → Sources and licenses.
