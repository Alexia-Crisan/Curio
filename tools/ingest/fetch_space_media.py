import json
import os
import shutil
import urllib.request
import urllib.parse
from pathlib import Path

def main():
    root = Path(__file__).resolve().parent.parent.parent
    assets_dir = root / "app" / "src" / "main" / "assets" / "content"
    media_dir = assets_dir / "media"

    space_json_path = assets_dir / "space.json"
    if not space_json_path.is_file():
        print("space.json missing")
        return

    space_data = json.loads(space_json_path.read_text(encoding="utf-8"))

    topics_info = {
        "mars": {
            "img_q": "mars rover panorama",
            "vid_q": "mars helicopter flight",
            "img_title": "Peisaj marțian capturat de roverul Perseverance",
            "img_alt": "Fotografie panoramică pe suprafața roșie a planetei Marte cu roci și dune de nisip.",
            "img_desc": "Suprafața roșie a planetei Marte fotografiată de misiunea de explorare a NASA.",
            "vid_title": "Zbor de explorare deasupra planetei Marte",
            "vid_alt": "Secvență video scurtă înfățișând atmosfera și relieful marțian.",
            "vid_desc": "Secvență video capturată în timpul misiunilor speciale de explorare a planetei Marte."
        },
        "moon": {
            "img_q": "earthrise apollo",
            "vid_q": "lunar reconnaissance orbiter moon",
            "img_title": "Răsăritul Pământului văzut de pe Lună",
            "img_alt": "Celebrul răsărit al Pământului albastru deasupra orizontului pustiu al Lunii.",
            "img_desc": "Imagini istorice capturate de astronauții misiunilor Apollo.",
            "vid_title": "Survol pe deasupra craterelor lunare",
            "vid_alt": "Clip video scurt înfățișând craterele și suprafața Lunii.",
            "vid_desc": "Înregistrare orbitală a suprafeței lunare realizată de sondele spațiale NASA."
        },
        "sun": {
            "img_q": "solar dynamics observatory sun flare",
            "vid_q": "solar dynamics observatory sun",
            "img_title": "Erupție solară capturată în ultraviolet",
            "img_alt": "Imagine spectaculoasă a Soarelui în raze ultraviolete cu erupții solare la margine.",
            "img_desc": "Captură în ultraviolet realizată de observatorul spațial SDO al NASA.",
            "vid_title": "Dinamica coroanei solare în fuziune",
            "vid_alt": "Videoclip uimitor înfățișând bulele de plasmă și erupțiile solare.",
            "vid_desc": "Animație time-lapse a activității solare înfățișând erupțiile de plasmă."
        },
        "jupiter": {
            "img_q": "juno jupiter great red spot",
            "vid_q": "juno jupiter flyby",
            "img_title": "Furtunile uriașe din atmosfera lui Jupiter",
            "img_alt": "Fotografie din spațiu a norilor învolburați și a Marii Pete Roșii de pe Jupiter.",
            "img_desc": "Imagini de înaltă rezoluție transmise de sonda spațială Juno.",
            "vid_title": "Rotația atmosferei gigantului gazos Jupiter",
            "vid_alt": "Secvență video înfățișând mișcarea benzilor de nori ale lui Jupiter.",
            "vid_desc": "Secvențe de imagini asamblate prezentând turbulențele atmosferice ale lui Jupiter."
        },
        "saturn": {
            "img_q": "cassini saturn rings",
            "vid_q": "cassini saturn",
            "img_title": "Inelele maiestuoase ale lui Saturn",
            "img_alt": "Vedere panoramică a planetei Saturn cu inelele sale strălucitoare de gheață.",
            "img_desc": "Viziune uimitoare transmisă de misiunea internațională Cassini.",
            "vid_title": "Survol al sondei Cassini deasupra inelelor lui Saturn",
            "vid_alt": "Clip video cu inelele lui Saturn și umbra planetei.",
            "vid_desc": "Secvență video capturată în timpul orbitării planetei Saturn."
        },
        "venus": {
            "img_q": "magellan venus global",
            "vid_q": "venus atmosphere radar",
            "img_title": "Harta radar globală a suprafeței lui Venus",
            "img_alt": "Imagine radar a planetei Venus evidențiind structurile vulcanice.",
            "img_desc": "Hartă topografică a suprafeței lui Venus generată prin semnale radar.",
            "vid_title": "Rotirea norilor denși ai planetei Venus",
            "vid_alt": "Animație video a atmosferei dense de dioxid de carbon de pe Venus.",
            "vid_desc": "Observații atmosferice înfățișând circulația globală a norilor pe Venus."
        },
        "comets": {
            "img_q": "comet neowise",
            "vid_q": "soho comet",
            "img_title": "Cometa NEOWISE strălucind pe cerul nocturn",
            "img_alt": "Fotografie a cometei NEOWISE cu coada sa dublă de praf și gaz pe cerul nopții.",
            "img_desc": "Fotografie astronomică a unei comete strălucitoare apropiate de Soare.",
            "vid_title": "Trecerea unei comete prin fața Soarelui",
            "vid_alt": "Secvență video înfățișând coada cometei împinsă de vântul solar.",
            "vid_desc": "Înregistrări coronagrafice ale corpurilor cometare apropiate de Soare."
        }
    }

    try:
        from PIL import Image
    except ImportError:
        print("Pillow missing")
        return

    def download_image(query, dest_file):
        url = f"https://images-api.nasa.gov/search?q={urllib.parse.quote(query)}&media_type=image"
        req = urllib.request.Request(url, headers={"User-Agent": "CurioIngest/1.0"})
        data = json.loads(urllib.request.urlopen(req, timeout=15).read().decode("utf-8"))
        items = data.get("collection", {}).get("items", [])
        img_url = None
        page_url = "https://images.nasa.gov"
        nasa_title = query
        for item in items:
            data_list = item.get("data", [{}])
            title = data_list[0].get("title", "")
            nasa_id = data_list[0].get("nasa_id", "")
            links = item.get("links", [])
            for link in links:
                href = link.get("href", "")
                if href.endswith("~small.jpg") or href.endswith("~medium.jpg") or href.endswith(".jpg"):
                    img_url = href
                    if nasa_id:
                        page_url = f"https://images.nasa.gov/details/{nasa_id}"
                    if title:
                        nasa_title = title
                    break
            if img_url:
                break
        if not img_url:
            return None

        tmp_file = dest_file.with_suffix(".tmp.jpg")
        safe_url = urllib.parse.quote(img_url, safe=":/?=")
        urllib.request.urlretrieve(safe_url, tmp_file)
        with Image.open(tmp_file) as img:
            img = img.convert("RGB")
            if img.width > 1080:
                h = round(img.height * 1080 / img.width)
                img = img.resize((1080, h), Image.LANCZOS)
            img.save(dest_file, "JPEG", quality=80, optimize=True)
        if tmp_file.exists():
            tmp_file.unlink()
        return page_url, nasa_title

    def download_video(query, dest_file):
        url = f"https://images-api.nasa.gov/search?q={urllib.parse.quote(query)}&media_type=video"
        req = urllib.request.Request(url, headers={"User-Agent": "CurioIngest/1.0"})
        data = json.loads(urllib.request.urlopen(req, timeout=15).read().decode("utf-8"))
        items = data.get("collection", {}).get("items", [])
        vid_url = None
        page_url = "https://images.nasa.gov"
        nasa_title = query
        for item in items[:10]:
            href = item.get("href", "")
            if not href:
                continue
            try:
                href_enc = urllib.parse.quote(href, safe=":/?=")
                req2 = urllib.request.Request(href_enc, headers={"User-Agent": "CurioIngest/1.0"})
                files = json.loads(urllib.request.urlopen(req2, timeout=10).read().decode("utf-8"))
                small_mp4s = [f for f in files if isinstance(f, str) and ("~mobile.mp4" in f or "~small.mp4" in f or "~preview.mp4" in f)]
                if small_mp4s:
                    vid_url = small_mp4s[0]
                    nasa_id = item.get("data", [{}])[0].get("nasa_id", "")
                    if nasa_id:
                        page_url = f"https://images.nasa.gov/details/{nasa_id}"
                    title = item.get("data", [{}])[0].get("title", "")
                    if title:
                        nasa_title = title
                    break
            except Exception:
                pass
        if not vid_url:
            return None

        safe_vid_url = urllib.parse.quote(vid_url, safe=":/?=")
        urllib.request.urlretrieve(safe_vid_url, dest_file)
        return page_url, nasa_title

    for d in space_data["discoveries"]:
        t_id = d["subcategoryId"]
        info = topics_info.get(t_id)
        if not info:
            continue

        t_media_dir = media_dir / t_id
        t_media_dir.mkdir(parents=True, exist_ok=True)

        space_media_dir = media_dir / "space" / t_id
        space_media_dir.mkdir(parents=True, exist_ok=True)

        if d["type"] == "IMAGE":
            target_img = t_media_dir / "image.jpg"
            space_img = space_media_dir / "image.jpg"
            print(f"Fetching IMAGE for {t_id}...", flush=True)
            res = download_image(info["img_q"], target_img)
            if res:
                page_url, nasa_title = res
                shutil.copyfile(target_img, space_img)
                d["title"] = info["img_title"]
                d["body"] = info["img_desc"]
                d["mediaAlt"] = info["img_alt"]
                d["mediaSource"] = {
                    "name": f"NASA Image and Video Library, {nasa_title}",
                    "url": page_url,
                    "license": "Public domain (NASA media usage guidelines)"
                }

        elif d["type"] == "VIDEO":
            target_vid = t_media_dir / "video.mp4"
            space_vid = space_media_dir / "video.mp4"
            print(f"Fetching VIDEO for {t_id}...", flush=True)
            res = download_video(info["vid_q"], target_vid)
            if res:
                page_url, nasa_title = res
                shutil.copyfile(target_vid, space_vid)
                d["title"] = info["vid_title"]
                d["body"] = info["vid_desc"]
                d["mediaAlt"] = info["vid_alt"]
                d["mediaSource"] = {
                    "name": f"NASA Image and Video Library, {nasa_title}",
                    "url": page_url,
                    "license": "Public domain (NASA media usage guidelines)"
                }

    space_json_path.write_text(json.dumps(space_data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Space content and media updated successfully!", flush=True)

if __name__ == "__main__":
    main()
