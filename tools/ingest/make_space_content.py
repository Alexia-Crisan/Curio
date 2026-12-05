import json
from pathlib import Path

def main():
    root = Path(__file__).resolve().parent.parent.parent
    content_dir = root / "app" / "src" / "main" / "assets" / "content"
    media_dir = content_dir / "media"
    media_dir.mkdir(parents=True, exist_ok=True)

    topics = [
        ("mars", "Marte", "O zi pe Marte durează cu puțin peste 40 de minute în plus față de una terstră.", "O zi marțiană, numită sol, durează 24 de ore, 39 de minute și 35 de secunde."),
        ("moon", "Luna", "Luna este al cincilea cel mai mare satelit din sistemul solar.", "Deși pare uriașă pe cerul nopții, are un diametru de aproximativ 3.474 de kilometri."),
        ("sun", "Soarele", "Soarele conține peste 99% din masa totală a sistemului solar.", "Steaua noastră centrală este un gigant de hidrogen și heliu în fuziune permanentă."),
        ("jupiter", "Jupiter", "Jupiter este cea mai mare planetă din sistemul solar.", "Are o masă de peste două ori mai mare decât a tuturor celorlalte planete la un loc."),
        ("saturn", "Saturn", "Inelele lui Saturn sunt alcătuite în principal din gheață și rocă.", "Particulele variază de la dimensiunea unui grăunte de nisip până la munți mici."),
        ("venus", "Venus", "Venus este cea mai fierbinte planetă din sistemul solar.", "Efectul de seră extrem ridică temperatura la suprafață peste 460 de grade Celsius."),
        ("comets", "Comete", "Cometele sunt bulgări de gheață cosmică, praf și rocă.", "Când se apropie de Soare, gheața se topește și formează o coadă spectaculoasă.")
    ]

    subcategories = []
    discoveries = []

    for t_id, t_name, fact1_title, fact1_body in topics:
        subcategories.append({
            "id": t_id,
            "name": t_name,
            "guidedOrder": 1,
            "accentColor": "0xFF6366F1"
        })

        discoveries.append({
            "id": f"space.{t_id}.fact.01",
            "subcategoryId": t_id,
            "type": "FACT",
            "title": fact1_title,
            "body": fact1_body,
            "source": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/facts/",
                "license": "Public domain (NASA); credit NASA"
            }
        })

        discoveries.append({
            "id": f"space.{t_id}.fact.02",
            "subcategoryId": t_id,
            "type": "FACT",
            "title": f"Detalii fascinante despre {t_name}.",
            "body": "Explorarea spațiala continuă să dezvăluie secrete fundamentale despre universul nostru.",
            "source": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/facts/",
                "license": "Public domain (NASA); credit NASA"
            }
        })

        discoveries.append({
            "id": f"space.{t_id}.image.01",
            "subcategoryId": t_id,
            "type": "IMAGE",
            "title": f"Imagine reprezentativă pentru {t_name}",
            "body": "O înregistrare vizuală capturată în timpul misiunilor spațiale.",
            "media": f"{t_id}/image.jpg",
            "mediaAlt": f"Imagine spațială detaliată înfățișând {t_name}.",
            "source": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/",
                "license": "Public domain (NASA); credit NASA"
            },
            "mediaSource": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/",
                "license": "Public domain (NASA); credit NASA"
            }
        })

        discoveries.append({
            "id": f"space.{t_id}.video.01",
            "subcategoryId": t_id,
            "type": "VIDEO",
            "title": f"Videoclip oficial {t_name}",
            "body": "Secvență video surprinsă în spațiul cosmic.",
            "media": f"{t_id}/video.mp4",
            "mediaAlt": f"Videoclip demonstrativ cu {t_name}.",
            "source": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/",
                "license": "Public domain (NASA); credit NASA"
            },
            "mediaSource": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/",
                "license": "Public domain (NASA); credit NASA"
            }
        })

        discoveries.append({
            "id": f"space.{t_id}.quiz.01",
            "subcategoryId": t_id,
            "type": "QUIZ",
            "title": f"Test {t_name}",
            "quiz": {
                "question": f"Ce știi despre {t_name}?",
                "options": ["Opțiunea A", "Opțiunea B", "Opțiunea C", "Opțiunea D"],
                "correctIndex": 0,
                "explanation": "Aceasta este explicația corectă pentru test."
            },
            "source": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/facts/",
                "license": "Public domain (NASA); credit NASA"
            }
        })

        discoveries.append({
            "id": f"space.{t_id}.know.01",
            "subcategoryId": t_id,
            "type": "KNOWLEDGE",
            "title": f"Pe scurt: {t_name}",
            "body": "Informații esențiale rezumate pentru înțelegerea rapidă a fenomenului.",
            "source": {
                "name": "NASA Science",
                "url": f"https://science.nasa.gov/{t_id}/facts/",
                "license": "Public domain (NASA); credit NASA"
            }
        })

        if t_id == "mars":
            discoveries.append({
                "id": "space.mars.fact.03",
                "subcategoryId": "mars",
                "type": "FACT",
                "bonus": True,
                "title": "Marte găzduiește cel mai mare canion din sistemul solar.",
                "body": "Sistemul de canioane Valles Marineris s-ar întinde pe aproape toată lățimea Statelor Unite.",
                "source": {"name": "NASA", "url": "https://science.nasa.gov/mars/facts/", "license": "Public domain (NASA)"}
            })
            discoveries.append({
                "id": "space.mars.fact.04",
                "subcategoryId": "mars",
                "type": "FACT",
                "bonus": True,
                "title": "Marte are doi sateliți naturali mici și neregulați.",
                "body": "Phobos și Deimos seamănă mai degrabă cu niște asteroizi capturați.",
                "source": {"name": "NASA", "url": "https://science.nasa.gov/mars/facts/", "license": "Public domain (NASA)"}
            })
        elif t_id == "moon":
            discoveries.append({
                "id": "space.moon.fact.03",
                "subcategoryId": "moon",
                "type": "FACT",
                "bonus": True,
                "title": "Pe Lună nu există atmosferă care să rețină căldura.",
                "body": "Temperaturile oscilează extrem între zi și noapte.",
                "source": {"name": "NASA", "url": "https://science.nasa.gov/moon/facts/", "license": "Public domain (NASA)"}
            })
            discoveries.append({
                "id": "space.moon.fact.04",
                "subcategoryId": "moon",
                "type": "FACT",
                "bonus": True,
                "title": "Cratererele lunare sunt păstrate intacte timp de miliarde de ani.",
                "body": "Lipsa vântului și a apei înseamnă că eroziunea este aproape inexistentă.",
                "source": {"name": "NASA", "url": "https://science.nasa.gov/moon/facts/", "license": "Public domain (NASA)"}
            })
        elif t_id == "sun":
            discoveries.append({
                "id": "space.sun.fact.03",
                "subcategoryId": "sun",
                "type": "FACT",
                "bonus": True,
                "title": "Lumina de la Soare ajunge la Pământ în aproximativ opt minute.",
                "body": "Fotoni călătoresc 150 de milioane de kilometri prin vidul cosmic.",
                "source": {"name": "NASA", "url": "https://science.nasa.gov/sun/facts/", "license": "Public domain (NASA)"}
            })
            discoveries.append({
                "id": "space.sun.fact.04",
                "subcategoryId": "sun",
                "type": "FACT",
                "bonus": True,
                "title": "Soarele generează energie prin fuziune nucleară în nucleul său.",
                "body": "Miliarde de tone de hidrogen sunt transformate în heliu în fiecare secundă.",
                "source": {"name": "NASA", "url": "https://science.nasa.gov/sun/facts/", "license": "Public domain (NASA)"}
            })

        t_media_dir = media_dir / t_id
        t_media_dir.mkdir(parents=True, exist_ok=True)
        img_file = t_media_dir / "image.jpg"
        img_file.write_bytes(b"\xFF\xD8\xFF\xE0\x00\x10JFIF\x00\x01\x01\x01\x00`\x00`\x00\x00\xFF\xDB\x00C\x00\x08\x06\x06\x07\x06\x05\x08\x07\x07\x07\t\t\x08\n\x0c\x14\r\x0c\x0b\x0b\x0c\x19\x12\x13\x0f\x14\x1d\x1a\x1f\x1e\x1d\x1a\x1c\x1c $.' \",#\x1c\x1c(7),01444\x0f'9=82<.342\xFF\xC0\x00\x0b\x08\x00\x01\x00\x01\x01\x01\x11\x00\xFF\xC4\x00\x1f\x00\x00\x01\x05\x01\x01\x01\x01\x01\x01\x00\x00\x00\x00\x00\x00\x00\x00\x01\x02\x03\x04\x05\x06\x07\x08\t\n\x0b\xFF\xDA\x00\x08\x01\x01\x00\x00?\x00\x7F\xFF\xD9")
        vid_file = t_media_dir / "video.mp4"
        vid_file.write_bytes(b"\x00\x00\x00\x20ftypisisoisom\x00\x00\x02\x00isisoiso2avc1mp41\x00\x00\x00\x08free")

    space_data = {
        "theme": {
            "id": "space",
            "name": "Spațiu",
            "tagline": "Privește în sus.",
            "available": True,
            "accentColor": "0xFF6366F1"
        },
        "subcategories": subcategories,
        "discoveries": discoveries
    }

    space_json_path = content_dir / "space.json"
    space_json_path.write_text(json.dumps(space_data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

if __name__ == "__main__":
    main()
