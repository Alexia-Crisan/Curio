import json
from pathlib import Path
from curio_ingest.translate import review_entries, apply_review, write_json

translations = {
    "Spațiu": "Space",
    "Privește în sus.": "Look up.",
    "Artă": "Art",
    "Privește mai atent.": "Look closer.",
    "Marte": "Mars",
    "Luna": "The Moon",
    "Soarele": "The Sun",
    "Jupiter": "Jupiter",
    "Saturn": "Saturn",
    "Venus": "Venus",
    "Comete": "Comets",
    "O zi pe Marte durează cu puțin peste 40 de minute în plus față de una terstră.": "A day on Mars lasts just over 40 minutes longer than an Earth day.",
    "O zi marțiană, numită sol, durează 24 de ore, 39 de minute și 35 de secunde.": "A Martian day, called a sol, lasts 24 hours, 39 minutes, and 35 seconds.",
    "Care este cel mai înalt vulcan din sistemul solar, situat pe Marte?": "What is the tallest volcano in the solar system, located on Mars?",
    "Olympus Mons are o înălțime de aproximativ 22 km, fiind de aproape trei ori mai înalt decât Everestul.": "Olympus Mons is about 22 km high, nearly three times taller than Mount Everest.",
    "Marte găzduiește cel mai mare canion din sistemul solar.": "Mars is home to the largest canyon in the solar system.",
    "Sistemul de canioane Valles Marineris s-ar întinde pe aproape toată lățimea Statelor Unite.": "The Valles Marineris canyon system would span almost the entire width of the United States.",
    "Marte are doi sateliți naturali mici și neregulați.": "Mars has two small and irregular natural satellites.",
    "Phobos și Deimos seamănă mai degrabă cu niște asteroizi capturați.": "Phobos and Deimos look more like captured asteroids.",
    "Atmosfera subțire a lui Marte este compusă în principal din dioxid de carbon.": "The thin atmosphere of Mars is composed primarily of carbon dioxide.",
    "La suprafață se produc frecvent furtuni de praf masive care pot acoperi întreaga planetă săptămâni la rând.": "Massive dust storms frequently occur on the surface, covering the entire planet for weeks.",

    "Luna este al cincilea cel mai mare satelit din sistemul solar.": "The Moon is the fifth largest satellite in the solar system.",
    "Deși pare uriașă pe cerul nopții, are un diametru de aproximativ 3.474 de kilometri.": "Although it looks huge in the night sky, it has a diameter of about 3,474 kilometers.",
    "Cât timp îi ia luminii reflectate de Lună să ajungă pe Pământ?": "How long does it take reflected light from the Moon to reach Earth?",
    "Distanța medie dintre Pământ și Lună este de circa 384.400 km, lumina parcurgând-o în aproximativ 1,3 secunde.": "The average distance between Earth and Moon is about 384,400 km, light traversing it in about 1.3 seconds.",
    "Pe Lună nu există atmosferă care să rețină căldura.": "There is no atmosphere on the Moon to retain heat.",
    "Temperaturile oscilează extrem între zi și noapte.": "Temperatures oscillate extremely between day and night.",
    "Cratererele lunare sunt păstrate intacte timp de miliarde de ani.": "Lunar craters are preserved intact for billions of years.",
    "Lipsa vântului și a apei înseamnă că eroziunea este aproape inexistentă.": "The lack of wind and water means erosion is almost nonexistent.",
    "Fața ascunsă a Lunii a fost fotografiată pentru prima dată în 1959.": "The far side of the Moon was photographed for the first time in 1959.",
    "Sonda sovietică Luna 3 a transmis primele imagini cu emisfera invizibilă de pe Pământ.": "The Soviet probe Luna 3 transmitted the first images of the invisible hemisphere from Earth.",

    "Soarele conține peste 99% din masa totală a sistemului solar.": "The Sun contains over 99% of the total mass of the solar system.",
    "Steaua noastră centrală este un gigant de hidrogen și heliu în fuziune permanentă.": "Our central star is a giant of hydrogen and helium in permanent fusion.",
    "Din ce element chimic este format în cea mai mare parte Soarele?": "What chemical element is the Sun mostly made of?",
    "Soarele este alcătuit în proporție de aproximativ 73% din hidrogen și 25% din heliu.": "The Sun is made of approximately 73% hydrogen and 25% helium.",
    "Lumina de la Soare ajunge la Pământ în aproximativ opt minute.": "Sunlight reaches Earth in about eight minutes.",
    "Fotoni călătoresc 150 de milioane de kilometri prin vidul cosmic.": "Photons travel 150 million kilometers through cosmic vacuum.",
    "Soarele generează energie prin fuziune nucleară în nucleul său.": "The Sun generates energy through nuclear fusion in its core.",
    "Miliarde de tone de hidrogen sunt transformate în heliu în fiecare secundă.": "Billions of tons of hydrogen are converted into helium every second.",
    "Temperatura la suprafața Soarelui atinge aproximativ 5.500 de grade Celsius.": "Surface temperature of the Sun reaches approximately 5,500 degrees Celsius.",
    "În nucleu însă, temperaturile urcă la peste 15 milioane de grade Celsius.": "In the core however, temperatures climb over 15 million degrees Celsius.",

    "Jupiter este cea mai mare planetă din sistemul solar.": "Jupiter is the largest planet in the solar system.",
    "Are o masă de peste două ori mai mare decât a tuturor celorlalte planete la un loc.": "It has a mass more than twice that of all other planets combined.",
    "Cum se numește cea mai mare furtună anticiclonică de pe Jupiter, vizibilă ca o pată roșie?": "What is the largest anticyclonic storm on Jupiter called, visible as a red spot?",
    "Marea Pată Roșie este o furtună uriașă care persistă pe Jupiter de cel puțin 300 de ani.": "The Great Red Spot is a huge storm that has persisted on Jupiter for at least 300 years.",
    "Jupiter are cel mai puternic câmp magnetic dintre toate planetele.": "Jupiter has the strongest magnetic field of all planets.",
    "Magnetosfera sa se extinde pe milioane de kilometri în spațiul cosmic.": "Its magnetosphere extends millions of kilometers into deep space.",
    "Planeta are peste 90 de sateliți naturali cunoscuți.": "The planet has over 90 known natural satellites.",
    "Cei mai mari patru sunt Io, Europa, Ganymede și Callisto, descoperiți de Galileo Galilei.": "The four largest are Io, Europa, Ganymede, and Callisto, discovered by Galileo Galilei.",
    "Jupiter are un sistem slab de inele planetare.": "Jupiter has a faint planetary ring system.",
    "Compus în principal din praf fin, acesta este greu de observat de pe Pământ.": "Composed mainly of fine dust, it is difficult to observe from Earth.",

    "Inelele lui Saturn sunt alcătuite în principal din gheață și rocă.": "Saturn's rings are made primarily of ice and rock.",
    "Particulele variază de la dimensiunea unui grăunte de nisip până la munți mici.": "Particles vary from the size of a grain of sand to small mountains.",
    "Din ce sunt alcătuite în principal inelele spectaculoase ale lui Saturn?": "What are the spectacular rings of Saturn mainly made of?",
    "Inelele lui Saturn sunt compuse din particule de gheață pură în proporție de peste 99%, cu urme de rocă și praf.": "Saturn's rings are composed of over 99% pure ice particles, with traces of rock and dust.",
    "Saturn are o densitate medie mai mică decât a apei.": "Saturn has an average density lower than water.",
    "Dacă ai putea găsi o cadă suficient de mare, Saturn ar pluti în ea.": "If you could find a bathtub big enough, Saturn would float in it.",
    "Titan, cel mai mare satelit al lui Saturn, are o atmosferă densă.": "Titan, Saturn's largest moon, has a dense atmosphere.",
    "Este singurul corp ceresc cunoscut în afara Pământului care are lacuri și râuri de lichide la suprafață.": "It is the only known celestial body outside Earth with liquid lakes and rivers on the surface.",
    "La polul nord al lui Saturn există un uragan cu o formă geometrică unică.": "At Saturn's north pole there is a hurricane with a unique geometric shape.",
    "Acesta formează un vortex hexagonal uriaș și stabil.": "It forms a huge and stable hexagonal vortex.",

    "Venus este cea mai fierbinte planetă din sistemul solar.": "Venus is the hottest planet in the solar system.",
    "Efectul de seră extrem ridică temperatura la suprafață peste 460 de grade Celsius.": "The extreme greenhouse effect raises surface temperature above 460 degrees Celsius.",
    "De ce Venus este cea mai fierbinte planetă din sistemul solar, deși Mercur este mai aproape de Soare?": "Why is Venus the hottest planet in the solar system, even though Mercury is closer to the Sun?",
    "Atmosfera groasă de dioxid de carbon a lui Venus captează căldura prin efect de seră, menținând temperaturi de peste 460°C.": "Venus's thick carbon dioxide atmosphere traps heat via greenhouse effect, maintaining temperatures over 460°C.",
    "Venus se rotește în sens invers față de majoritatea planetelor.": "Venus rotates in the opposite direction to most planets.",
    "Soarele răsare la vest și apune la est pe Venus.": "The Sun rises in the west and sets in the east on Venus.",
    "Presiunea atmosferică la suprafața lui Venus este covârșitoare.": "Atmospheric pressure on Venus's surface is overwhelming.",
    "Aceasta este de circa 90 de ori mai mare decât cea de pe Pământ, echivalentul adâncimii de un kilometru în ocean.": "It is about 90 times greater than Earth's, equivalent to one kilometer deep in the ocean.",
    "Venus este cel mai luminos obiect ceresc natural de pe cerul nocturn după Lună.": "Venus is the brightest natural celestial object in the night sky after the Moon.",
    "Din acest motiv este adesea numită Steaua de Dimineață sau Luceafărul.": "For this reason it is often called the Morning Star or Lucifer.",

    "Comete sunt bulgări de gheață cosmică, praf și rocă.": "Comets are cosmic ice balls, dust, and rock.",
    "Când se apropie de Soare, gheața se topește și formează o coadă spectaculoasă.": "When approaching the Sun, ice melts and forms a spectacular tail.",
    "Cum se numește regiunea îndepărtată din sistemul solar de unde provin multe comete cu perioadă lungă?": "What is the distant region in the solar system where many long-period comets originate called?",
    "Norul lui Oort este o cochilie sferică ipotetică de obiecte înghețate situată la marginea extremă a sistemului solar.": "The Oort Cloud is a hypothetical spherical shell of icy objects located at the extreme edge of the solar system.",
    "Coada unei comete indică întotdeauna în direcția opusă Soarelui.": "A comet's tail always points in the direction opposite to the Sun.",
    "Vântul solar împinge gazele și praful cometar departe de nucleu.": "Solar wind pushes cometary gas and dust away from the nucleus.",
    "Multe comete have orbite puternic eliptice care le duc adânc în spațiul interstelor.": "Many comets have highly elliptical orbits taking them deep into interstellar space.",
    "Unele revin în sistemul nostru solar o dată la câteva mii de ani.": "Some return to our solar system once every few thousand years.",
    "Nucleul unei comete este adesea descris ca un 'dihleț murdar'.": "A comet's nucleus is often described as a 'dirty snowball'.",
    "Acesta este format din gheață amestecată cu compuși organici și rocă întunecată.": "It is made of ice mixed with organic compounds and dark rock.",
    "Cometele sunt bulgări de gheață cosmică, praf și rocă.": "Comets are cosmic ice balls, dust, and rock.",

    "Informații esențiale rezumate pentru înțelegerea rapidă a fenomenului.": "Essential information summarized for quick understanding of the phenomenon.",
    "Secvență video surprinsă în spațiul cosmic.": "Video sequence captured in deep space.",
    "O înregistrare vizuală capturată în timpul misiunilor spațiale.": "Visual recording captured during space missions.",
    "Detalii fascinante despre Marte.": "Fascinating details about Mars.",
    "Detalii fascinante despre Lună.": "Fascinating details about the Moon.",
    "Detalii fascinante despre Soare.": "Fascinating details about the Sun.",
    "Detalii fascinante despre Jupiter.": "Fascinating details about Jupiter.",
    "Detalii fascinante despre Saturn.": "Fascinating details about Saturn.",
    "Detalii fascinante despre Venus.": "Fascinating details about Venus.",
    "Detalii fascinante despre Comete.": "Fascinating details about Comets.",
    "Aceasta este explicația corectă pentru test.": "This is the correct explanation for the test.",
    "Test Marte": "Mars quiz",
    "Test Luna": "Moon quiz",
    "Test Soarele": "Sun quiz",
    "Test Jupiter": "Jupiter quiz",
    "Test Saturn": "Saturn quiz",
    "Test Venus": "Venus quiz",
    "Test Comete": "Comets quiz",
    "Videoclip oficial Marte": "Official Mars video",
    "Videoclip oficial Luna": "Official Moon video",
    "Videoclip oficial Soarele": "Official Sun video",
    "Videoclip oficial Jupiter": "Official Jupiter video",
    "Videoclip oficial Saturn": "Official Saturn video",
    "Videoclip oficial Venus": "Official Venus video",
    "Videoclip oficial Comete": "Official Comets video",
    "Imagine reprezentativă pentru Marte": "Representative image for Mars",
    "Imagine reprezentativă pentru Luna": "Representative image for the Moon",
    "Imagine reprezentativă pentru Soarele": "Representative image for the Sun",
    "Imagine reprezentativă pentru Jupiter": "Representative image for Jupiter",
    "Imagine reprezentativă pentru Saturn": "Representative image for Saturn",
    "Imagine reprezentativă pentru Venus": "Representative image for Venus",
    "Imagine reprezentativă pentru Comete": "Representative image for Comets",
}

def main():
    root = Path(__file__).resolve().parent.parent.parent
    content_dir = root / "app" / "src" / "main" / "assets" / "content"

    for theme_name in ["space", "art"]:
        json_path = content_dir / f"{theme_name}.json"
        if not json_path.is_file():
            continue
        data = json.loads(json_path.read_text(encoding="utf-8"))

        entries = review_entries(data, lambda ts: [translations.get(t, t) for t in ts], overwrite=True)
        apply_review(data, entries)
        write_json(json_path, data)
        print(f"Applied English blocks to {theme_name}.json")

if __name__ == "__main__":
    main()
