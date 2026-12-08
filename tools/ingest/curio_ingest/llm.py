import json
import os
import urllib.request
import urllib.error

MODEL = "claude-haiku-5-5"

def parse_json_object(text):
    start = text.find("{")
    end = text.rfind("}")
    if start < 0 or end <= start:
        return None
    try:
        return json.loads(text[start:end + 1])
    except Exception:
        return None

def complete_json(system, user, schema_check=None, opener=None):
    api_key = os.environ.get("ANTHROPIC_API_KEY")
    if not api_key:
        return None
    url = "https://api.anthropic.com/v1/messages"
    headers = {
        "x-api-key": api_key,
        "anthropic-version": "2023-06-01",
        "content-type": "application/json"
    }
    payload = {
        "model": MODEL,
        "max_tokens": 600,
        "system": system,
        "messages": [
            {"role": "user", "content": user}
        ]
    }
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers=headers, method="POST")
    fetch_fn = opener if opener is not None else urllib.request.urlopen
    try:
        with fetch_fn(req, timeout=45) as response:
            res_body = response.read().decode("utf-8")
            res_json = json.loads(res_body)
            content_list = res_json.get("content", [])
            text_content = ""
            for block in content_list:
                if block.get("type") == "text":
                    text_content += block.get("text", "")
            parsed = parse_json_object(text_content)
            if parsed is None:
                return None
            if schema_check and not schema_check(parsed):
                return None
            return parsed
    except Exception:
        return None
