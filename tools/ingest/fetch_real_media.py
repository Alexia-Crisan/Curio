import json
import os
import shutil
import subprocess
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

    media_map = {
        "mars": {
            "img": "https://images-assets.nasa.gov/image/PIA07081/PIA07081~medium.jpg",
            "vid": "https://images-assets.nasa.gov/video/JPL-20210430-TECHs-0002-Ingenuity%204th%20Flight%20Recap/JPL-20210430-TECHs-0002-Ingenuity%204th%20Flight%20Recap~mobile.mp4",
            "img_title": "Peisaj marțian capturat de roverul Opportunity",
            "img_alt": "Fotografie panoramică pe suprafața roșie a planetei Marte cu roci și dune de nisip.",
            "img_desc": "Suprafața roșie a planetei Marte fotografiată de misiunea de explorare a NASA.",
            "vid_title": "Zborul elicopterului Ingenuity pe Marte",
            "vid_alt": "Secvență video scurtă înfățișând zborul elicopterului Ingenuity pe Marte.",
            "vid_desc": "Secvență video capturată în timpul misiunii istorice de explorare pe Marte."
        },
        "moon": {
            "img": "https://images-assets.nasa.gov/image/art002e016299/art002e016299~large.jpg",
            "vid": "https://images-assets.nasa.gov/video/GSFC_20140717_LROC_m11612_Lunar_Pit/GSFC_20140717_LROC_m11612_Lunar_Pit~mobile.mp4",
            "img_title": "Răsăritul Pământului văzut din orbita Lunii",
            "img_alt": "Celebrul răsărit al Pământului albastru deasupra orizontului pustiu al Lunii.",
            "img_desc": "Imagini spectaculoase capturate din spațiul cosmic în timpul misiunilor Artemis.",
            "vid_title": "Survol orbital deasupra craterelor lunare",
            "vid_alt": "Clip video scurt înfățișând craterele și suprafața Lunii.",
            "vid_desc": "Înregistrare orbitală a suprafeței lunare realizată de sonda LROC."
        },
        "sun": {
            "img": "https://images-assets.nasa.gov/image/PIA26681/PIA26681~medium.jpg",
            "vid": "https://images-assets.nasa.gov/video/GSFC_20140404_SDO_m11517_Flare/GSFC_20140404_SDO_m11517_Flare~mobile.mp4",
            "img_title": "Erupție solară capturată în ultraviolet",
            "img_alt": "Imagine spectaculoasă a Soarelui în raze ultraviolete cu erupții solare la margine.",
            "img_desc": "Captură în ultraviolet realizată de observatorul spațial SDO al NASA.",
            "vid_title": "Dinamica erupțiilor solare în ultraviolet",
            "vid_alt": "Videoclip uimitor înfățișând bulele de plasmă și erupțiile solare.",
            "vid_desc": "Animație time-lapse a activității solare înfățișând erupțiile de plasmă."
        },
        "jupiter": {
            "img": "https://images-assets.nasa.gov/image/PIA21771/PIA21771~medium.jpg",
            "vid": "https://images-assets.nasa.gov/video/GSFC_20130314_Jupiter_m11204_HotSpots/GSFC_20130314_Jupiter_m11204_HotSpots~mobile.mp4",
            "img_title": "Furtunile uriașe din atmosfera lui Jupiter",
            "img_alt": "Fotografie din spațiu a norilor învolburați și a Marii Pete Roșii de pe Jupiter.",
            "img_desc": "Imagini de înaltă rezoluție transmise de sonda spațială Juno.",
            "vid_title": "Furtunile și punctele fierbinți de pe Jupiter",
            "vid_alt": "Secvență video înfățișând mișcarea benzilor de nori ale lui Jupiter.",
            "vid_desc": "Secvențe de imagini asamblate prezentând turbulențele atmosferice ale lui Jupiter."
        },
        "saturn": {
            "img": "https://images-assets.nasa.gov/image/PIA22766/PIA22766~small.jpg",
            "vid": "https://images-assets.nasa.gov/video/ksc_082404_newmoons/ksc_082404_newmoons~mobile.mp4",
            "img_title": "Inelele maiestuoase ale lui Saturn",
            "img_alt": "Vedere panoramică a planetei Saturn cu inelele sale strălucitoare de gheață.",
            "img_desc": "Viziune uimitoare transmisă de misiunea internațională Cassini.",
            "vid_title": "Survol al sondei Cassini lângă inelele lui Saturn",
            "vid_alt": "Clip video cu inelele lui Saturn și umbra planetei.",
            "vid_desc": "Secvență video capturată în timpul orbitării planetei Saturn."
        },
        "venus": {
            "img": "https://images-assets.nasa.gov/image/PIA00207/PIA00207~medium.jpg",
            "vid": "https://images-assets.nasa.gov/video/JPL-20230501-WHATSUf-0001-Whats_Up_May_2023cc/JPL-20230501-WHATSUf-0001-Whats_Up_May_2023cc~mobile.mp4",
            "img_title": "Harta radar globală a suprafeței lui Venus",
            "img_alt": "Imagine radar a planetei Venus evidențiind structurile vulcanice.",
            "img_desc": "Hartă topografică a suprafeței lui Venus generată prin semnale radar.",
            "vid_title": "Observarea planetei Venus pe cerul nocturn",
            "vid_alt": "Animație video a planetei Venus și a atmosferei sale dense.",
            "vid_desc": "Observații astronomice înfățișând strălucirea planetei Venus."
        },
        "comets": {
            "img": "https://images-assets.nasa.gov/image/PIA18032/PIA18032~small.jpg",
            "vid": "https://images-assets.nasa.gov/video/GSFC_20150915_SOHO_m11975_comets/GSFC_20150915_SOHO_m11975_comets~mobile.mp4",
            "img_title": "Cometa NEOWISE strălucind pe cerul nocturn",
            "img_alt": "Fotografie a cometei NEOWISE cu coada sa dublă de praf și gaz pe cerul nopții.",
            "img_desc": "Fotografie astronomică a unei comete strălucitoare apropiate de Soare.",
            "vid_title": "Comete descoperite de sonda spațială SOHO",
            "vid_alt": "Secvență video înfățișând coada cometei împinsă de vântul solar.",
            "vid_desc": "Înregistrări coronagrafice ale corpurilor cometare apropiate de Soare."
        }
    }

    try:
        from PIL import Image
    except ImportError:
        print("Pillow missing")
        return

    def download_img(url_str, dest_file):
        tmp_file = dest_file.with_suffix(".tmp.jpg")
        cmd = ["curl.exe", "-s", "-L", "-o", str(tmp_file), url_str]
        subprocess.run(cmd, check=True)
        with Image.open(tmp_file) as img:
            img = img.convert("RGB")
            if img.width > 1080:
                h = round(img.height * 1080 / img.width)
                img = img.resize((1080, h), Image.LANCZOS)
            img.save(dest_file, "JPEG", quality=80, optimize=True)
        if tmp_file.exists():
            tmp_file.unlink()

    def download_vid(url_str, dest_file):
        cmd = ["curl.exe", "-s", "-L", "-o", str(dest_file), url_str]
        subprocess.run(cmd, check=True)

    for t_id, info in media_map.items():
        t_dir = media_dir / t_id
        t_dir.mkdir(parents=True, exist_ok=True)

        space_t_dir = media_dir / "space" / t_id
        space_t_dir.mkdir(parents=True, exist_ok=True)

        img_dest = t_dir / "image.jpg"
        space_img_dest = space_t_dir / "image.jpg"
        print(f"Downloading image for {t_id}...")
        download_img(info["img"], img_dest)
        shutil.copyfile(img_dest, space_img_dest)

        vid_dest = t_dir / "video.mp4"
        space_vid_dest = space_t_dir / "video.mp4"
        print(f"Downloading video for {t_id}...")
        download_vid(info["vid"], vid_dest)
        shutil.copyfile(vid_dest, space_vid_dest)

    for d in space_data["discoveries"]:
        t_id = d["subcategoryId"]
        info = media_map.get(t_id)
        if not info:
            continue

        if d["type"] == "IMAGE":
            d["title"] = info["img_title"]
            d["body"] = info["img_desc"]
            d["mediaAlt"] = info["img_alt"]
            d["mediaSource"] = {
                "name": f"NASA Image and Video Library, {info['img_title']}",
                "url": info["img"],
                "license": "Public domain (NASA media usage guidelines)"
            }
        elif d["type"] == "VIDEO":
            d["title"] = info["vid_title"]
            d["body"] = info["vid_desc"]
            d["mediaAlt"] = info["vid_alt"]
            d["mediaSource"] = {
                "name": f"NASA Image and Video Library, {info['vid_title']}",
                "url": info["vid"],
                "license": "Public domain (NASA media usage guidelines)"
            }

    space_json_path.write_text(json.dumps(space_data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("All NASA images and videos downloaded and applied successfully!")

if __name__ == "__main__":
    main()
