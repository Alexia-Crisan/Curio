import json
import os
import urllib.request
import urllib.error

def complete_json(system, user, schema_check=None):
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
        "model": "claude-3-5-haiku-20241022",
        "max_tokens": 600,
        "system": system,
        "messages": [
            {"role": "user", "content": user}
        ]
    }
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers=headers, method="POST")
    try:
        with urllib.request.urlopen(req, timeout=45) as response:
            res_body = response.read().decode("utf-8")
            res_json = json.loads(res_body)
            content_list = res_json.get("content", [])
            text_content = ""
            for block in content_list:
                if block.get("type") == "text":
                    text_content += block.get("text", "")
            parsed = json.loads(text_content)
            if schema_check and not schema_check(parsed):
                return None
            return parsed
    except Exception:
        return None
