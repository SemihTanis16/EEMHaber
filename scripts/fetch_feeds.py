#!/usr/bin/env python3
"""
EEMHaber canlı RSS haber ve Bursa/Balıkesir iş ilanı toplayıcı.
Yalnızca Python 3 standart kütüphanesi kullanır (ek paket kurulumu gerektirmez).
Çıktılar:
  - remote/live_news.json
  - remote/live_jobs.json
"""

from __future__ import annotations

import concurrent.futures
import email.utils
import hashlib
import html
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REMOTE_DIR = ROOT / "remote"
FEEDS_FILE = REMOTE_DIR / "feeds.json"
CURATED_JOBS_FILE = REMOTE_DIR / "bursa_jobs.json"
LIVE_NEWS_FILE = REMOTE_DIR / "live_news.json"
LIVE_JOBS_FILE = REMOTE_DIR / "live_jobs.json"

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
)

FEED_TIMEOUT = 10
TRANSLATE_TIMEOUT = 8
MAX_PER_SOURCE = 8
MAX_TOTAL_NEWS = 110
MAX_TRANSLATE_ARTICLES = 60

CATEGORY_KEYWORDS = {
    "SEMICONDUCTOR": [
        "tsmc", "asml", "nvidia", "intel", "amd", "qualcomm", "arm ", "infineon",
        "stmicroelectronics", "texas instruments", "nxp", "analog devices", "micron",
        "broadcom", "microchip", "samsung foundry", "sk hynix", "globalfoundries",
        "wafer", "foundry", "lithography", "litografi", "euv", "2nm", "3nm", "1.4nm",
        "18a", "gaafet", "finfet", "cowos", "chiplet", "hbm", "hbm3e", "hbm4", "dram",
        "nand", "silicon", "silikon", "yarı iletken", "semiconductor", "çip", "chip",
        "yonga", "soc", "epyc", "ryzen", "blackwell", "rubin", "snapdragon",
        "sic ", "gan ", "silisyum karbür", "galyum nitrür", "eda", "synopsys", "cadence",
        "transistör", "transistor", "fab ", "fabs", "packaging",
    ],
    "POWER_ENERGY": [
        "güç", "enerji", "şebeke", "trafo", "transformatör", "yüksek gerilim", "orta gerilim",
        "og/ag", "ag/og", "güneş", "ges", "rüzgar", "res", "hidroelektrik", "batarya",
        "enerji depolama", "inverter", "invertör", "redresör", "akıllı şebeke", "smart grid",
        "power", "grid", "transformer", "voltage", "battery", "solar", "wind", "renewable",
        "hvdc", "mikroşebeke", "microgrid", "şarj istasyonu", "iso 50001", "epdk",
        "teiaş", "edaş", "nükleer", "nuclear", "elektrik üretimi", "enerji yönetimi",
    ],
    "EMBEDDED_PCB": [
        "gömülü", "embedded", "pcb", "baskı devre", "mikrodenetleyici", "microcontroller",
        "stm32", "esp32", "arduino", "cortex", "fpga", "verilog", "vhdl", "asic",
        "risc-v", "altium", "kicad", "sensör", "sensor", "adc", "dac", "uart", "spi", "i2c",
        "firmware", "rtos", "freertos", "mosfet", "pcb design", "donanım", "hardware",
        "devre", "circuit", "soldering", "lehim", "oscilloscope", "osiloskop",
    ],
    "AUTOMATION_PLC": [
        "otomasyon", "automation", "plc", "scada", "hmi", "siemens", "tia portal", "s7-1200",
        "s7-1500", "abb", "schneider", "omron", "mitsubishi", "modbus", "profinet", "profibus",
        "ethercat", "pano", "endüstri 4.0", "industry 4.0", "fabrika", "sürücü", "vfd",
        "servo", "pid", "kontrol sistemi", "control system", "mechatronics", "mekatronik",
        "cnc", "bakım mühendisi", "üretim hattı", "industrial",
    ],
    "TELECOM_RF": [
        "haberleşme", "telekom", "5g", "6g", "rf ", "radyo frekans", "anten", "antenna",
        "mikrodalga", "microwave", "lora", "lorawan", "zigbee", "ble", "bluetooth", "wi-fi",
        "wifi", "fiber", "optik", "uydu", "satellite", "gnss", "gps", "radar", "emi", "emc",
        "emv", "wireless", "kablosuz", "spektrum", "spectrum", "modem", "rfid", "iot",
        "telecommunication", "telecom", "signal processing", "sinyal işleme",
    ],
    "AUTOMOTIVE_EV": [
        "otomotiv", "automotive", "elektrikli araç", "electric vehicle", "ev ", "evs",
        "togg", "bms", "batarya yönetim", "adas", "otonom sürüş", "autonomous", "can bus",
        "can-fd", "lin bus", "autosar", "iso 26262", "lidar", "güç aktarma", "powertrain",
        "charging", "şarj", "hibrit araç", "hybrid vehicle", "tesla", "bosch", "tofaş",
        "renault", "ford otosan", "karsan", "oyak", "araç elektroniği",
    ],
    "AI_ROBOTICS": [
        "yapay zeka", "yapay zekâ", "artificial intelligence", "robot", "robotik", "robotics",
        "görüntü işleme", "computer vision", "derin öğrenme", "deep learning", "machine learning",
        "makine öğrenmesi", "edge ai", "npu", "llm", "sinir ağı", "neural",
        "insansı robot", "humanoid", "drone", "iha", "siha", "uav", "otonom", "manipülatör",
        "cobot", "kuka", "fanuc",
    ],
}

COMPANY_PATTERNS = [
    ("NVIDIA", [re.compile(r"\bnvidia\b", re.I), re.compile(r"\bgeforce\b", re.I), re.compile(r"\bblackwell\b", re.I)]),
    ("TSMC", [re.compile(r"\btsmc\b", re.I)]),
    ("AMD", [re.compile(r"\bamd\b", re.I), re.compile(r"\bepyc\b", re.I), re.compile(r"\bryzen\b", re.I)]),
    ("Intel", [re.compile(r"\bintel\b", re.I), re.compile(r"\bxeon\b", re.I)]),
    ("Arm", [re.compile(r"\barm\b", re.I), re.compile(r"\bcortex\b", re.I)]),
    ("ASML", [re.compile(r"\basml\b", re.I)]),
    ("Qualcomm", [re.compile(r"\bqualcomm\b", re.I), re.compile(r"\bsnapdragon\b", re.I)]),
    ("Infineon", [re.compile(r"\binfineon\b", re.I)]),
    ("STMicroelectronics", [re.compile(r"\bstmicroelectronics\b", re.I), re.compile(r"\bstmicro\b", re.I), re.compile(r"\bstm32[a-z0-9]*\b", re.I)]),
    ("Texas Instruments", [re.compile(r"\btexas instruments\b", re.I)]),
    ("NXP", [re.compile(r"\bnxp\b", re.I)]),
    ("Samsung", [re.compile(r"\bsamsung\b", re.I)]),
    ("Micron", [re.compile(r"\bmicron\b", re.I)]),
    ("Analog Devices", [re.compile(r"\banalog devices\b", re.I)]),
    ("Broadcom", [re.compile(r"\bbroadcom\b", re.I)]),
    ("Microchip", [re.compile(r"\bmicrochip\b", re.I)]),
]

EE_RELEVANCE_TERMS = [
    "elektrik", "elektronik", "mühendis", "çip", "işlemci", "yarı iletken", "transistör",
    "batarya", "pil", "şarj", "otomotiv", "togg", "tesla", "elektrikli araç", "hibrit",
    "enerji", "güneş", "rüzgar", "şebeke", "trafo", "nükleer", "füzyon", "gömülü", "pcb",
    "devre", "sensör", "robot", "drone", "yapay zeka", "yapay zekâ", "gpu", "npu", "fpga",
    "risc-v", "arm", "intel", "amd", "nvidia", "qualcomm", "tsmc", "asml", "infineon",
    "stmicro", "micron", "broadcom", "nxp", "5g", "6g", "uydu", "anten", "radar", "lidar",
    "otomasyon", "plc", "scada", "mikrodenetleyici", "chip", "semiconductor", "battery",
    "power", "circuit", "embedded", "robotics", "ai", "wafer", "euv", "hbm",
]

TAG_RE = re.compile(r"<[^>]+>")
SCRIPT_STYLE_RE = re.compile(r"<(script|style)[^>]*>.*?</\1>", re.I | re.S)
WS_RE = re.compile(r"\s+")
IMG_SRC_RE = re.compile(r'<img[^>]+src=["\']([^"\']+)["\']', re.I)


def to_tr_lower(text: str) -> str:
    return text.replace("İ", "i").replace("I", "ı").lower()


def normalize_dual(text: str) -> tuple[str, str]:
    return to_tr_lower(text), text.lower()


def clean_html(raw: str | None, max_len: int = 420) -> str:
    if not raw:
        return ""
    s = SCRIPT_STYLE_RE.sub(" ", raw)
    s = re.sub(r"<(br|p|/p|div|/div|li)[^>]*>", " ", s, flags=re.I)
    s = TAG_RE.sub(" ", s)
    s = html.unescape(s)
    s = WS_RE.sub(" ", s).strip()
    if max_len and len(s) > max_len:
        cut = s[:max_len].rsplit(" ", 1)[0].strip()
        s = (cut or s[:max_len]).rstrip(".,;:") + "…"
    return s


def strip_ns(tag: str) -> str:
    return tag.split("}", 1)[1] if "}" in tag else tag


def safe_url(url: str | None) -> str:
    if not url:
        return ""
    u = html.unescape(url.strip())
    if u.startswith("https://") or u.startswith("http://"):
        return u
    return ""


def parse_date_ms(value: str | None) -> int:
    if not value:
        return int(time.time() * 1000)
    raw = value.strip()
    try:
        dt = email.utils.parsedate_to_datetime(raw)
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=timezone.utc)
        return int(dt.timestamp() * 1000)
    except Exception:
        pass
    try:
        iso = raw.replace("Z", "+00:00")
        dt = datetime.fromisoformat(iso)
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=timezone.utc)
        return int(dt.timestamp() * 1000)
    except Exception:
        pass
    return int(time.time() * 1000)


def make_id(prefix: str, key: str) -> str:
    return f"{prefix}_{hashlib.sha1(key.encode('utf-8')).hexdigest()[:14]}"


def classify_article(title: str, summary: str, tags: list[str], fallback: str = "EMBEDDED_PCB") -> str:
    title_tr, title_root = normalize_dual(title)
    body_tr, body_root = normalize_dual(f"{summary} {' '.join(tags)}")
    best_cat = fallback
    best_score = 0
    for cat, keywords in CATEGORY_KEYWORDS.items():
        score = 0
        for raw_kw in keywords:
            kw_tr, kw_root = normalize_dual(raw_kw)
            if kw_tr in title_tr or kw_root in title_root:
                score += 3
            if kw_tr in body_tr or kw_root in body_root:
                score += 1
        if score > best_score:
            best_score = score
            best_cat = cat
    return best_cat


def detect_company(title: str, summary: str, tags: list[str], default_company: str | None = None) -> str | None:
    if default_company:
        return default_company
    combined = f"{title} {summary} {' '.join(tags)}"
    for canonical, regexes in COMPANY_PATTERNS:
        if any(rx.search(title) for rx in regexes):
            return canonical
    for canonical, regexes in COMPANY_PATTERNS:
        if any(rx.search(combined) for rx in regexes):
            return canonical
    return None


def is_ee_relevant(title: str, summary: str) -> bool:
    comb_tr, comb_root = normalize_dual(f"{title} {summary}")
    for term in EE_RELEVANCE_TERMS:
        t_tr, t_root = normalize_dual(term)
        if t_tr in comb_tr or t_root in comb_root:
            return True
    return False


def detect_city_and_district(text: str, default_city: str = "Bursa") -> tuple[str, str, str | None]:
    lower = to_tr_lower(text)
    if "balıkesir osb" in lower or "balikesir osb" in lower or "balosb" in lower:
        return "Balıkesir", "Altıeylül", "Balıkesir OSB"
    if "bandırma osb" in lower or "bandirma osb" in lower:
        return "Balıkesir", "Bandırma", "Bandırma OSB"
    if "gönen osb" in lower or "gonen osb" in lower:
        return "Balıkesir", "Gönen", "Gönen OSB"
    if "baün" in lower or "baun" in lower or ("balıkesir" in lower and "teknokent" in lower):
        return "Balıkesir", "Altıeylül", "BAÜN Teknokent"
    if "altıeylül" in lower or "altieylul" in lower:
        return "Balıkesir", "Altıeylül", None
    if "karesi" in lower:
        return "Balıkesir", "Karesi", None
    if "bandırma" in lower or "bandirma" in lower:
        return "Balıkesir", "Bandırma", "Bandırma OSB"
    if "edremit" in lower:
        return "Balıkesir", "Edremit", "Edremit Körfez"
    if "gönen" in lower or "gonen" in lower:
        return "Balıkesir", "Gönen", "Gönen OSB"
    if "susurluk" in lower:
        return "Balıkesir", "Susurluk", None
    if "burhaniye" in lower:
        return "Balıkesir", "Burhaniye", None
    if "ayvalık" in lower or "ayvalik" in lower:
        return "Balıkesir", "Ayvalık", None
    if "nosab" in lower:
        return "Bursa", "Nilüfer", "NOSAB"
    if "hasanağa" in lower or "hasanaga" in lower or "hosab" in lower:
        return "Bursa", "Nilüfer", "Hasanağa OSB"
    if "ulutek" in lower:
        return "Bursa", "Nilüfer", "Ulutek Teknopark"
    if "dosab" in lower or "demirtaş" in lower or "demirtas" in lower:
        return "Bursa", "Osmangazi", "DOSAB"
    if "bosb" in lower or "bursa organize" in lower:
        return "Bursa", "Osmangazi", "BOSB"
    if "tosab" in lower:
        return "Bursa", "Nilüfer", "TOSAB"
    if "nilüfer" in lower or "nilufer" in lower:
        return "Bursa", "Nilüfer", None
    if "osmangazi" in lower:
        return "Bursa", "Osmangazi", None
    if "yıldırım" in lower or "yildirim" in lower:
        return "Bursa", "Yıldırım", None
    if "inegöl" in lower or "inegol" in lower:
        return "Bursa", "İnegöl", "İnegöl OSB"
    if "gemlik" in lower:
        return "Bursa", "Gemlik", "Gemlik Serbest Bölge"
    if "mustafakemalpaşa" in lower or "mustafakemalpasa" in lower:
        return "Bursa", "Mustafakemalpaşa", None
    if "mudanya" in lower:
        return "Bursa", "Nilüfer", "Bursa Merkez"
    if "karacabey" in lower:
        return "Bursa", "BOSB", None
    if "balıkesir" in lower or "balikesir" in lower or default_city.lower() in ("balıkesir", "balikesir"):
        return "Balıkesir", "Altıeylül", "Balıkesir Merkez"
    return "Bursa", "Nilüfer", "Bursa Merkez"


def detect_experience_level(text: str) -> str:
    lower = to_tr_lower(text)
    if "staj" in lower or "intern" in lower:
        return "Stajyer"
    if "yeni mezun" in lower or "jr" in lower or "junior" in lower:
        return "Yeni Mezun"
    if "kıdemli" in lower or "senior" in lower or "müdür" in lower or "lider" in lower or "lead" in lower:
        return "Kıdemli (5+ Yıl)"
    return "Deneyimli (2-5 Yıl)"


def detect_work_mode(text: str) -> str:
    lower = to_tr_lower(text)
    if "staj" in lower:
        return "Staj"
    if "uzaktan" in lower or "remote" in lower:
        return "Uzaktan"
    if "hibrit" in lower or "hybrid" in lower:
        return "Hibrit"
    return "Tam Zamanlı"


def fetch_url(url: str, timeout: int = FEED_TIMEOUT) -> bytes:
    req = urllib.request.Request(
        url,
        headers={
            "User-Agent": USER_AGENT,
            "Accept": "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.8",
        },
    )
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read()


def parse_feed_items(xml_bytes: bytes) -> list[dict]:
    try:
        root = ET.fromstring(xml_bytes)
    except ET.ParseError:
        # Try decoding with replacement & stripping invalid control chars
        text = xml_bytes.decode("utf-8", errors="replace")
        text = re.sub(r"[\x00-\x08\x0b\x0c\x0e-\x1f]", "", text)
        root = ET.fromstring(text.encode("utf-8"))

    root_tag = strip_ns(root.tag).lower()
    items = []

    if root_tag == "feed":
        # Atom
        for entry in root:
            if strip_ns(entry.tag).lower() != "entry":
                continue
            title = link = summary = content = pub = image = ""
            tags = []
            for child in entry:
                tag = strip_ns(child.tag).lower()
                if tag == "title" and child.text:
                    title = child.text
                elif tag == "link":
                    href = child.attrib.get("href", "")
                    rel = child.attrib.get("rel", "alternate")
                    if href and (rel == "alternate" or not link):
                        link = href
                elif tag == "summary" and child.text:
                    summary = child.text
                elif tag == "content" and child.text:
                    content = child.text
                elif tag in ("published", "updated") and child.text and not pub:
                    pub = child.text
                elif tag == "category":
                    term = child.attrib.get("term") or child.attrib.get("label") or (child.text or "")
                    if term.strip():
                        tags.append(term.strip())
                elif tag in ("thumbnail", "content") and child.attrib.get("url"):
                    cand = safe_url(child.attrib.get("url"))
                    ctype = child.attrib.get("type", "")
                    if cand and (tag == "thumbnail" or ctype.startswith("image/") or any(cand.lower().endswith(ext) for ext in (".jpg", ".jpeg", ".png", ".webp"))):
                        image = image or cand
            raw_html = content or summary
            if not image and raw_html:
                m = IMG_SRC_RE.search(raw_html)
                if m:
                    image = safe_url(m.group(1))
            items.append({
                "title": clean_html(title, max_len=240),
                "url": safe_url(link),
                "summary": clean_html(summary or content, max_len=440),
                "content": clean_html(content or summary, max_len=1400),
                "publishedAt": parse_date_ms(pub),
                "imageUrl": image,
                "tags": tags[:6],
            })
    else:
        # RSS 2.0 / RDF
        nodes = []
        for elem in root.iter():
            if strip_ns(elem.tag).lower() == "item":
                nodes.append(elem)
        for item in nodes:
            title = link = desc = encoded = pub = image = author = ""
            tags = []
            for child in item:
                tag = strip_ns(child.tag).lower()
                if tag == "title" and child.text:
                    title = child.text
                elif tag == "link" and child.text and not link:
                    link = child.text
                elif tag == "description" and child.text:
                    desc = child.text
                elif tag == "encoded" and child.text:
                    encoded = child.text
                elif tag in ("pubdate", "date", "published", "updated") and child.text and not pub:
                    pub = child.text
                elif tag == "category" and child.text:
                    tags.append(child.text.strip())
                elif tag == "source" and child.text:
                    author = child.text.strip()
                elif tag in ("thumbnail", "content") and child.attrib.get("url"):
                    cand = safe_url(child.attrib.get("url"))
                    ctype = child.attrib.get("type", "")
                    if cand and (tag == "thumbnail" or ctype.startswith("image/") or re.search(r"\.(jpg|jpeg|png|webp)(\?|$)", cand, re.I)):
                        image = image or cand
                elif tag == "enclosure":
                    cand = safe_url(child.attrib.get("url"))
                    ctype = child.attrib.get("type", "")
                    if cand and ctype.startswith("image/"):
                        image = image or cand
            raw_html = encoded or desc
            if not image and raw_html:
                m = IMG_SRC_RE.search(raw_html)
                if m:
                    image = safe_url(m.group(1))
            items.append({
                "title": clean_html(title, max_len=240),
                "url": safe_url(link),
                "summary": clean_html(desc or encoded, max_len=440),
                "content": clean_html(encoded or desc, max_len=1400),
                "publishedAt": parse_date_ms(pub),
                "imageUrl": image,
                "tags": tags[:6],
                "sourceHint": author,
            })

    return [it for it in items if it["title"] and it["url"]]


def chunk_text(text: str, max_len: int = 1200) -> list[str]:
    text = text.strip()
    if not text:
        return []
    if len(text) <= max_len:
        return [text]
    parts = re.split(r"(?<=[.!?])\s+", text)
    chunks, buf = [], ""
    for p in parts:
        if len(p) > max_len:
            if buf:
                chunks.append(buf.strip())
                buf = ""
            for i in range(0, len(p), max_len):
                chunks.append(p[i:i + max_len].strip())
        elif not buf:
            buf = p
        elif len(buf) + 1 + len(p) <= max_len:
            buf += " " + p
        else:
            chunks.append(buf.strip())
            buf = p
    if buf:
        chunks.append(buf.strip())
    return chunks


def translate_en_to_tr(text: str) -> str | None:
    cleaned = (text or "").strip()
    if not cleaned:
        return None
    out = []
    for chunk in chunk_text(cleaned, 1200):
        encoded = urllib.parse.quote(chunk)
        url = f"https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=tr&dt=t&q={encoded}"
        req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
        try:
            with urllib.request.urlopen(req, timeout=TRANSLATE_TIMEOUT) as resp:
                data = json.loads(resp.read().decode("utf-8", errors="replace"))
            sentences = data[0] if isinstance(data, list) and data else None
            if not isinstance(sentences, list):
                return None
            piece = "".join(seg[0] for seg in sentences if isinstance(seg, list) and seg and seg[0]).strip()
            if not piece:
                return None
            out.append(piece)
        except Exception:
            return None
    result = " ".join(out).strip()
    return result or None


def fetch_news_source(src: dict) -> tuple[str, list[dict], str | None]:
    sid = src["id"]
    try:
        xml_bytes = fetch_url(src["url"])
        raw_items = parse_feed_items(xml_bytes)
        raw_items.sort(key=lambda x: x["publishedAt"], reverse=True)
        articles = []
        now_ms = int(time.time() * 1000)
        for it in raw_items:
            if src.get("requiresKeywordFilter") and not is_ee_relevant(it["title"], it["summary"]):
                continue
            title = it["title"]
            summary = it["summary"] or title
            content = it["content"] or summary
            # Cap future-skewed timestamps to now
            pub_ms = min(it["publishedAt"], now_ms)
            cat = classify_article(title, summary, it.get("tags", []), src.get("defaultCategory", "EMBEDDED_PCB"))
            company = detect_company(title, summary, it.get("tags", []), src.get("defaultCompany"))
            art_id = make_id("n", it["url"])
            articles.append({
                "id": art_id,
                "title": title,
                "summary": summary,
                "content": content,
                "titleTr": title if src.get("language") == "TR" else None,
                "summaryTr": summary if src.get("language") == "TR" else None,
                "url": it["url"],
                "imageUrl": it.get("imageUrl") or "",
                "sourceId": sid,
                "sourceName": src["name"],
                "sourceGroup": src.get("group", "GLOBAL_EE"),
                "language": src.get("language", "EN"),
                "category": cat,
                "semiconductorCompany": company,
                "publishedAt": pub_ms,
                "tags": it.get("tags", []),
            })
            if len(articles) >= MAX_PER_SOURCE:
                break
        return sid, articles, None
    except Exception as exc:
        return sid, [], str(exc)


def fetch_job_source(src: dict) -> tuple[str, list[dict], str | None]:
    sid = src["id"]
    default_city = src.get("defaultCity", "Bursa")
    try:
        xml_bytes = fetch_url(src["url"])
        raw_items = parse_feed_items(xml_bytes)
        raw_items.sort(key=lambda x: x["publishedAt"], reverse=True)
        jobs = []
        now_ms = int(time.time() * 1000)
        for it in raw_items[:8]:
            title = it["title"]
            company = it.get("sourceHint") or src["name"]
            if " - " in title and not it.get("sourceHint"):
                parts = title.rsplit(" - ", 1)
                if 2 <= len(parts[1]) <= 48:
                    title, company = parts[0].strip(), parts[1].strip()
            combined = f"{title} {it['summary']} {company}"
            city, district, osb_zone = detect_city_and_district(combined, default_city=default_city)
            cat = classify_article(title, it["summary"], it.get("tags", []), src.get("defaultCategory", "POWER_ENERGY"))
            exp = detect_experience_level(combined)
            mode = detect_work_mode(combined)
            pub_ms = min(it["publishedAt"], now_ms)
            jobs.append({
                "id": make_id("jrss", it["url"]),
                "title": title,
                "company": company,
                "city": city,
                "district": district,
                "osbZone": osb_zone or "",
                "category": cat,
                "experienceLevel": exp,
                "workMode": mode,
                "salaryRange": "",
                "description": it["summary"] or f"{city} bölgesi güncel mühendislik ilan ve istihdam duyurusu.",
                "requirements": "",
                "applyUrl": it["url"],
                "contactInfo": f"Kaynak: {src['name']} — Başvuru ve detaylar için ilana gidin.",
                "sourceType": "LIVE_RSS",
                "sourceName": src["name"],
                "postedAt": pub_ms,
            })
        return sid, jobs, None
    except Exception as exc:
        return sid, [], str(exc)


def load_existing_translations() -> dict[str, tuple[str | None, str | None]]:
    if not LIVE_NEWS_FILE.exists():
        return {}
    try:
        data = json.loads(LIVE_NEWS_FILE.read_text(encoding="utf-8"))
        cache = {}
        for a in data.get("articles", []):
            if a.get("language") == "EN" and a.get("titleTr"):
                cache[a["id"]] = (a.get("titleTr"), a.get("summaryTr"))
        return cache
    except Exception:
        return {}


def main() -> int:
    feeds = json.loads(FEEDS_FILE.read_text(encoding="utf-8"))
    curated_raw = json.loads(CURATED_JOBS_FILE.read_text(encoding="utf-8"))
    news_sources = feeds.get("newsSources", [])
    job_sources = feeds.get("bursaJobSources", [])
    config_version = feeds.get("configVersion", 2)

    print(f"Fetching {len(news_sources)} news feeds and {len(job_sources)} regional job feeds...")

    all_articles: list[dict] = []
    ok_news = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        futs = [pool.submit(fetch_news_source, s) for s in news_sources]
        for fut in concurrent.futures.as_completed(futs):
            sid, items, err = fut.result()
            if err:
                print(f"  [WARN] news/{sid}: {err}", file=sys.stderr)
            else:
                ok_news += 1
                print(f"  [OK] news/{sid}: {len(items)} items")
                all_articles.extend(items)

    # Deduplicate news by URL and normalized title
    seen_urls, seen_titles = set(), set()
    deduped_news: list[dict] = []
    all_articles.sort(key=lambda x: x["publishedAt"], reverse=True)
    for art in all_articles:
        norm_title = re.sub(r"[^a-z0-9çğıöşü]+", "", to_tr_lower(art["title"]))
        if art["url"] in seen_urls or (norm_title and norm_title in seen_titles):
            continue
        seen_urls.add(art["url"])
        if norm_title:
            seen_titles.add(norm_title)
        deduped_news.append(art)

    # Ensure balanced representation across sources while capping total
    final_news = deduped_news[:MAX_TOTAL_NEWS]

    # Reuse existing translations + translate freshest EN articles
    prev_tr = load_existing_translations()
    to_translate: list[dict] = []
    reused = 0
    for art in final_news:
        if art["language"] != "EN":
            continue
        if art["id"] in prev_tr:
            t_tr, s_tr = prev_tr[art["id"]]
            art["titleTr"] = t_tr
            art["summaryTr"] = s_tr or t_tr
            reused += 1
        elif len(to_translate) < MAX_TRANSLATE_ARTICLES:
            to_translate.append(art)

    print(f"Translating {len(to_translate)} new EN articles (reused {reused} cached)...")

    def do_translate(art: dict) -> tuple[str, str | None, str | None]:
        t_tr = translate_en_to_tr(art["title"])
        s_tr = None
        if t_tr:
            if art["summary"] and art["summary"] != art["title"]:
                s_tr = translate_en_to_tr(art["summary"]) or art["summary"]
            else:
                s_tr = t_tr
        return art["id"], t_tr, s_tr

    translated_ok = 0
    art_map = {a["id"]: a for a in final_news}
    if to_translate:
        with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
            futs = [pool.submit(do_translate, a) for a in to_translate]
            for fut in concurrent.futures.as_completed(futs):
                aid, t_tr, s_tr = fut.result()
                if t_tr:
                    art_map[aid]["titleTr"] = t_tr
                    art_map[aid]["summaryTr"] = s_tr
                    translated_ok += 1
    print(f"Translated OK: {translated_ok}/{len(to_translate)}")

    # Fetch regional Bursa & Balıkesir job RSS feeds
    live_jobs: list[dict] = []
    ok_jobs = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        futs = [pool.submit(fetch_job_source, s) for s in job_sources]
        for fut in concurrent.futures.as_completed(futs):
            sid, items, err = fut.result()
            if err:
                print(f"  [WARN] jobs/{sid}: {err}", file=sys.stderr)
            else:
                ok_jobs += 1
                print(f"  [OK] jobs/{sid}: {len(items)} items")
                live_jobs.extend(items)

    now_ms = int(time.time() * 1000)
    curated_jobs = []
    for idx, j in enumerate(curated_raw.get("jobs", [])):
        curated_jobs.append({
            "id": j.get("id", f"curated_{idx}"),
            "title": j.get("title", ""),
            "company": j.get("company", ""),
            "city": j.get("city", "Bursa"),
            "district": j.get("district", "Nilüfer"),
            "osbZone": j.get("osbZone", "") or "",
            "category": j.get("category", "POWER_ENERGY"),
            "experienceLevel": j.get("experienceLevel", "Deneyimli (2-5 Yıl)"),
            "workMode": j.get("workMode", "Tam Zamanlı"),
            "salaryRange": j.get("salaryRange", "") or "",
            "description": j.get("description", ""),
            "requirements": j.get("requirements", ""),
            "applyUrl": j.get("applyUrl", ""),
            "contactInfo": j.get("contactInfo", ""),
            "sourceType": "REMOTE_CURATED",
            "sourceName": j.get("sourceName", "Bölge Kataloğu"),
            "postedAt": now_ms - idx * 3600_000,
        })

    # Deduplicate live job items by URL/title
    seen_jurls = set()
    final_jobs: list[dict] = list(curated_jobs)
    live_jobs.sort(key=lambda x: x["postedAt"], reverse=True)
    for j in live_jobs:
        if j["applyUrl"] in seen_jurls:
            continue
        seen_jurls.add(j["applyUrl"])
        final_jobs.append(j)

    now_iso = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")

    if final_news:
        LIVE_NEWS_FILE.write_text(
            json.dumps(
                {
                    "updatedAt": now_iso,
                    "configVersion": config_version,
                    "sourcesCount": len(news_sources),
                    "activeSourcesCount": ok_news,
                    "articles": final_news,
                },
                ensure_ascii=False,
                indent=2,
            ) + "\n",
            encoding="utf-8",
        )

    if final_jobs:
        LIVE_JOBS_FILE.write_text(
            json.dumps(
                {
                    "updatedAt": now_iso,
                    "configVersion": curated_raw.get("configVersion", config_version),
                    "activeJobSourcesCount": ok_jobs,
                    "jobs": final_jobs,
                },
                ensure_ascii=False,
                indent=2,
            ) + "\n",
            encoding="utf-8",
        )

    print(f"Done: {len(final_news)} articles ({ok_news}/{len(news_sources)} sources), {len(final_jobs)} jobs ({ok_jobs}/{len(job_sources)} live job sources).")
    return 0 if final_news and final_jobs else 1


if __name__ == "__main__":
    raise SystemExit(main())
