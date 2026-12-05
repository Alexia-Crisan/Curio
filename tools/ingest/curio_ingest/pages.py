import hashlib
import json
import os
import time
import urllib.request
import urllib.robotparser
import urllib.parse
from html.parser import HTMLParser
from pathlib import Path
from .http import FetchError

class HTMLStripper(HTMLParser):
    def __init__(self):
        super().__init__()
        self.reset()
        self.strict = False
        self.convert_charrefs = True
        self.text = []
        self.skip_tags = {"script", "style", "nav", "header", "footer"}
        self.current_tag = None

    def handle_starttag(self, tag, attrs):
        self.current_tag = tag.lower()

    def handle_endtag(self, tag):
        self.current_tag = None

    def handle_data(self, d):
        if self.current_tag not in self.skip_tags:
            self.text.append(d)

    def get_data(self):
        return "".join(self.text)

def page_text(url, cache_dir=".cache/pages", contact=None):
    cache_path = Path(cache_dir)
    cache_path.mkdir(parents=True, exist_ok=True)
    digest = hashlib.sha256(url.encode("utf-8")).hexdigest()
    file_path = cache_path / (digest + ".json")
    if file_path.is_file():
        return json.loads(file_path.read_text(encoding="utf-8"))

    parsed_url = urllib.parse.urlparse(url)
    robots_url = f"{parsed_url.scheme}://{parsed_url.netloc}/robots.txt"
    rp = urllib.robotparser.RobotFileParser()
    rp.set_url(robots_url)
    try:
        rp.read()
    except Exception:
        pass

    agent = "CurioIngest/1.0"
    if rp.can_fetch(agent, url) is False:
        raise FetchError(f"Blocked by robots.txt: {url}")

    time.sleep(1.0)
    req = urllib.request.Request(url, headers={"User-Agent": agent})
    try:
        with urllib.request.urlopen(req, timeout=30) as response:
            html_content = response.read().decode("utf-8", errors="ignore")
    except Exception as e:
        raise FetchError(f"Failed to fetch {url}: {e}")

    stripper = HTMLStripper()
    stripper.feed(html_content)
    raw_text = stripper.get_data()
    cleaned = " ".join(raw_text.split())
    if len(cleaned) > 20000:
        cleaned = cleaned[:20000]

    file_path.write_text(json.dumps(cleaned, ensure_ascii=False), encoding="utf-8")
    return cleaned
