import urllib.parse
from .http import FetchError

def search(client, query, media_type="image"):
    encoded = urllib.parse.quote(query)
    url = f"https://images-api.nasa.gov/search?q={encoded}&media_type={media_type}"
    data = client.get_json(url)
    collection = data.get("collection", {})
    items = collection.get("items", [])
    results = []
    for item in items:
        data_list = item.get("data", [])
        if not data_list:
            continue
        item_data = data_list[0]
        links = item.get("links", [])
        href = links[0].get("href") if links else None
        copyright_text = item_data.get("copyright", "")
        description = item_data.get("description", "")
        photographer = item_data.get("photographer", "")
        secondary_creator = item_data.get("secondary_creator", "")
        combined_text = f"{copyright_text} {description} {photographer} {secondary_creator}".lower()
        if any(term in combined_text for term in ["©", "copyright", "courtesy of"]):
            continue
        if photographer and not any(n in photographer.lower() for n in ["nasa", "jpl", "gsfc", "hq"]):
            continue
        results.append({
            "nasaId": item_data.get("nasa_id"),
            "title": item_data.get("title"),
            "description": description,
            "mediaType": item_data.get("media_type"),
            "href": href,
            "photographer": photographer,
            "copyright": copyright_text
        })
    return results
