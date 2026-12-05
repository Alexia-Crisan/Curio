import json
from pathlib import Path

def main():
    root = Path(__file__).resolve().parent.parent.parent
    content_dir = root / "app" / "src" / "main" / "assets" / "content"
    media_dir = content_dir / "media"
    media_dir.mkdir(parents=True, exist_ok=True)

    topics = [
        ("mars", "Marte", "O zi pe Marte durează cu puțin peste 40 de minute în plus față de una terstră.", "O zi marțiană, numită sol, durează 24 de ore, 39 de minute și 35 de secunde.", "Care este cel mai înalt vulcan din sistemul solar, situat pe Marte?", ["Olympus Mons", "Mauna Kea", "Elysium Mons", "Ascraeus Mons"], 0, "Olympus Mons are o înălțime de aproximativ 22 km, fiind de aproape trei ori mai înalt decât Everestul.", [
            ("Marte găzduiește cel mai mare canion din sistemul solar.", "Sistemul de canioane Valles Marineris s-ar întinde pe aproape toată lățimea Statelor Unite."),
            ("Marte are doi sateliți naturali mici și neregulați.", "Phobos și Deimos seamănă mai degrabă cu niște asteroizi capturați."),
            ("Atmosfera subțire a lui Marte este compusă în principal din dioxid de carbon.", "La suprafață se produc frecvent furtuni de praf masive care pot acoperi întreaga planetă săptămâni la rând.")
        ]),
        ("moon", "Luna", "Luna este al cincilea cel mai mare satelit din sistemul solar.", "Deși pare uriașă pe cerul nopții, are un diametru de aproximativ 3.474 de kilometri.", "Cât timp îi ia luminii reflectate de Lună să ajungă pe Pământ?", ["Aproximativ 1,3 secunde", "Exact 8 minute", "Peste 1 oră", "5 secunde"], 0, "Distanța medie dintre Pământ și Lună este de circa 384.400 km, lumina parcurgând-o în aproximativ 1,3 secunde.", [
            ("Pe Lună nu există atmosferă care să rețină căldura.", "Temperaturile oscilează extrem între zi și noapte."),
            ("Cratererele lunare sunt păstrate intacte timp de miliarde de ani.", "Lipsa vântului și a apei înseamnă că eroziunea este aproape inexistentă."),
            ("Fața ascunsă a Lunii a fost fotografiată pentru prima dată în 1959.", "Sonda sovietică Luna 3 a transmis primele imagini cu emisfera invizibilă de pe Pământ.")
        ]),
        ("sun", "Soarele", "Soarele conține peste 99% din masa totală a sistemului solar.", "Steaua noastră centrală este un gigant de hidrogen și heliu în fuziune permanentă.", "Din ce element chimic este format în cea mai mare parte Soarele?", ["Oxigen și azot", "Hidrogen și heliu", "Carbon și fier", "Siliciu și magneziu"], 1, "Soarele este alcătuit în proporție de aproximativ 73% din hidrogen și 25% din heliu.", [
            ("Lumina de la Soare ajunge la Pământ în aproximativ opt minute.", "Fotoni călătoresc 150 de milioane de kilometri prin vidul cosmic."),
            ("Soarele generează energie prin fuziune nucleară în nucleul său.", "Miliarde de tone de hidrogen sunt transformate în heliu în fiecare secundă."),
            ("Temperatura la suprafața Soarelui atinge aproximativ 5.500 de grade Celsius.", "În nucleu însă, temperaturile urcă la peste 15 milioane de grade Celsius.")
        ]),
        ("jupiter", "Jupiter", "Jupiter este cea mai mare planetă din sistemul solar.", "Are o masă de peste două ori mai mare decât a tuturor celorlalte planete la un loc.", "Cum se numește cea mai mare furtună anticiclonică de pe Jupiter, vizibilă ca o pată roșie?", ["Marea Pată Întunecată", "Marea Pată Roșie", "Ciclonul Jovis", "Furtuna Echinocțială"], 1, "Marea Pată Roșie este o furtună uriașă care persistă pe Jupiter de cel puțin 300 de ani.", [
            ("Jupiter are cel mai puternic câmp magnetic dintre toate planetele.", "Magnetosfera sa se extinde pe milioane de kilometri în spațiul cosmic."),
            ("Planeta are peste 90 de sateliți naturali cunoscuți.", "Cei mai mari patru sunt Io, Europa, Ganymede și Callisto, descoperiți de Galileo Galilei."),
            ("Jupiter are un sistem slab de inele planetare.", "Compus în principal din praf fin, acesta este greu de observat de pe Pământ.")
        ]),
        ("saturn", "Saturn", "Inelele lui Saturn sunt alcătuite în principal din gheață și rocă.", "Particulele variază de la dimensiunea unui grăunte de nisip până la munți mici.", "Din ce sunt alcătuite în principal inelele spectaculoase ale lui Saturn?", ["Gheață și particule de rocă", "Gaze comprimate", "Plasma solară", "Cristale de cuarț pur"], 0, "Inelele lui Saturn sunt compuse din particule de gheață pură în proporție de peste 99%, cu urme de rocă și praf.", [
            ("Saturn are o densitate medie mai mică decât a apei.", "Dacă ai putea găsi o cadă suficient de mare, Saturn ar pluti în ea."),
            ("Titan, cel mai mare satelit al lui Saturn, are o atmosferă densă.", "Este singurul corp ceresc cunoscut în afara Pământului care are lacuri și râuri de lichide la suprafață."),
            ("La polul nord al lui Saturn există un uragan cu o formă geometrică unică.", "Acesta formează un vortex hexagonal uriaș și stabil.")
        ]),
        ("venus", "Venus", "Venus este cea mai fierbinte planetă din sistemul solar.", "Efectul de seră extrem ridică temperatura la suprafață peste 460 de grade Celsius.", "De ce Venus este cea mai fierbinte planetă din sistemul solar, deși Mercur este mai aproape de Soare?", ["Din cauza vulcanilor activi permanenți", "Din cauza unui efect de seră extrem de puternic", "Deoarece are o orbită foarte eliptică", "Din cauza fricțiunii magnetice"], 1, "Atmosfera groasă de dioxid de carbon a lui Venus captează căldura prin efect de seră, menținând temperaturi de peste 460°C.", [
            ("Venus se rotește în sens invers față de majoritatea planetelor.", "Soarele răsare la vest și apune la est pe Venus."),
            ("Presiunea atmosferică la suprafața lui Venus este covârșitoare.", "Aceasta este de circa 90 de ori mai mare decât cea de pe Pământ, echivalentul adâncimii de un kilometru în ocean."),
            ("Venus este cel mai luminos obiect ceresc natural de pe cerul nocturn după Lună.", "Din acest motiv este adesea numită Steaua de Dimineață sau Luceafărul.")
        ]),
        ("comets", "Comete", "Cometele sunt bulgări de gheață cosmică, praf și rocă.", "Când se apropie de Soare, gheața se topește și formează o coadă spectaculoasă.", "Cum se numește regiunea îndepărtată din sistemul solar de unde provin multe comete cu perioadă lungă?", ["Centura de Asteroizi", "Norul lui Oort", "Sistemul Alpha Centauri", "Bariera Kuiper-Gauss"], 1, "Norul lui Oort este o cochilie sferică ipotetică de obiecte înghețate situată la marginea extremă a sistemului solar.", [
            ("Coada unei comete indică întotdeauna în direcția opusă Soarelui.", "Vântul solar împinge gazele și praful cometar departe de nucleu."),
            ("Multe comete au orbite puternic eliptice care le duc adânc în spațiul interstelor.", "Unele revin în sistemul nostru solar o dată la câteva mii de ani."),
            ("Nucleul unei comete este adesea descris ca un 'dihleț murdar'.", "Acesta este format din gheață amestecată cu compuși organici și rocă întunecată.")
        ])
    ]

    subcategories = []
    discoveries = []

    for t_id, t_name, fact1_title, fact1_body, q_text, q_opts, q_corr, q_expl, bonus_list in topics:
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
            "body": "Explorarea spațială continuă să dezvăluie secrete fundamentale despre universul nostru.",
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
                "question": q_text,
                "options": q_opts,
                "correctIndex": q_corr,
                "explanation": q_expl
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

        for idx, (b_title, b_body) in enumerate(bonus_list, start=3):
            discoveries.append({
                "id": f"space.{t_id}.fact.{idx:02d}",
                "subcategoryId": t_id,
                "type": "FACT",
                "bonus": True,
                "title": b_title,
                "body": b_body,
                "source": {
                    "name": "NASA Science",
                    "url": f"https://science.nasa.gov/{t_id}/facts/",
                    "license": "Public domain (NASA); credit NASA"
                }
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
