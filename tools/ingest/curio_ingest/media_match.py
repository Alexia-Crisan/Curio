def validate_match(candidate, page_text_content, search_results):
    warnings = []
    media_alt = candidate.get("mediaAlt", "")
    if len(media_alt) > 200:
        warnings.append("mediaAlt exceeds 200 characters")
    if any(c in media_alt for c in ["ş", "ţ", "Ş", "Ţ", "ã", "Ã", "ç", "Ç"]):
        warnings.append("mediaAlt contains cedillas or forbidden characters")

    evidence_quote = candidate.get("evidenceQuote", "")
    if evidence_quote and evidence_quote not in page_text_content:
        warnings.append("evidenceQuote not found in page text")

    nasa_id = candidate.get("nasaId", "")
    valid_ids = [item.get("nasaId") for item in search_results]
    if nasa_id and nasa_id not in valid_ids:
        warnings.append("nasaId not found in search results")

    return warnings
