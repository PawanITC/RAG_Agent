"""Validate the static course site before it is deployed.

Checks every HTML file under the site directory for:
- well-formed tag nesting for the structural elements we rely on;
- internal links (href/src) that point to files which do not exist;
- in-page anchors (#id) that do not exist in the target page;
- exactly one sidebar entry marked aria-current="page" on chapter pages;
- every code block (<pre>) explained by inline comments: at least one plain-language
  <span class="c"> comment per COMMENT_EVERY non-blank lines (a bare file-path label such as
  "# python/src/app.py" does not count).

Usage: python tools/check_site.py [site_dir]    (exit code 1 on any problem)
Standard library only, so it runs on Netlify, Amplify and CI without installing anything.
"""

from __future__ import annotations

import math
import re
import sys
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import unquote, urlparse

STRUCTURAL = {"html", "head", "body", "main", "nav", "section", "div", "table", "ul", "ol", "pre", "details"}
COMMENT_EVERY = 6
PATH_LABEL = re.compile(r"^\s*(#|//|--|<!--)?\s*[\w./\\-]+\.\w+\s*(-->)?\s*$")
VOID = {"area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "source", "track", "wbr"}


class PageParser(HTMLParser):
    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.links: list[str] = []
        self.ids: set[str] = set()
        self.stack: list[tuple[str, int]] = []
        self.errors: list[str] = []
        self.current_pages = 0
        self._in_sidebar = 0
        self.code_blocks: list[tuple[int, list[str], list[str]]] = []  # (line, text, comments)
        self._pre_depth = 0
        self._comment_depth = 0

    def handle_data(self, data: str) -> None:
        if self._pre_depth:
            block = self.code_blocks[-1]
            block[1].append(data)
            if self._comment_depth:
                block[2][-1] += data

    def handle_starttag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
        attributes = dict(attrs)
        if (element_id := attributes.get("id")) is not None:
            self.ids.add(element_id)
        for name in ("href", "src"):
            if (value := attributes.get(name)) is not None:
                self.links.append(value)
        if tag == "nav" and "sidebar" in (attributes.get("class") or ""):
            self._in_sidebar += 1
        if self._in_sidebar and attributes.get("aria-current") == "page":
            self.current_pages += 1
        if tag == "pre":
            self._pre_depth += 1
            self.code_blocks.append((self.getpos()[0], [], []))
        elif self._pre_depth and tag == "span":
            if self._comment_depth or "c" in (attributes.get("class") or "").split():
                if not self._comment_depth:
                    self.code_blocks[-1][2].append("")
                self._comment_depth += 1
        if tag in STRUCTURAL:
            self.stack.append((tag, self.getpos()[0]))

    def handle_endtag(self, tag: str) -> None:
        if tag == "pre" and self._pre_depth:
            self._pre_depth -= 1
        elif tag == "span" and self._comment_depth:
            self._comment_depth -= 1
        if tag == "nav" and self._in_sidebar and self.stack and self.stack[-1][0] == "nav":
            self._in_sidebar -= 1
        if tag not in STRUCTURAL or tag in VOID:
            return
        if not self.stack or self.stack[-1][0] != tag:
            expected = self.stack[-1] if self.stack else ("nothing", 0)
            self.errors.append(
                f"line {self.getpos()[0]}: </{tag}> closes <{expected[0]}> opened on line {expected[1]}"
            )
            # recover: pop to the matching tag if present
            for i in range(len(self.stack) - 1, -1, -1):
                if self.stack[i][0] == tag:
                    del self.stack[i:]
                    break
            return
        self.stack.pop()


def check(site: Path) -> list[str]:
    problems: list[str] = []
    pages: dict[Path, PageParser] = {}
    for page in sorted(site.rglob("*.html")):
        parser = PageParser()
        parser.feed(page.read_text(encoding="utf-8"))
        parser.close()
        pages[page.resolve()] = parser
        rel = page.relative_to(site)
        problems += [f"{rel}: {e}" for e in parser.errors]
        problems += [f"{rel}: unclosed <{t}> from line {line}" for t, line in parser.stack]
        is_chapter = page.parent.name.startswith("module-") and page.name != "index.html"
        if is_chapter and parser.current_pages != 1:
            problems.append(f"{rel}: expected 1 sidebar link with aria-current, found {parser.current_pages}")

        for line, text, comments in parser.code_blocks:
            lines = sum(1 for row in "".join(text).splitlines() if row.strip())
            explained = [c for c in comments if c.strip() and not PATH_LABEL.match(c)]
            needed = max(1, math.ceil(lines / COMMENT_EVERY))
            if len(explained) < needed:
                problems.append(
                    f"{rel}: code block on line {line} has {len(explained)} explanatory comment(s) "
                    f"for {lines} line(s); needs at least {needed}"
                )

    for page, parser in pages.items():
        rel = page.relative_to(site.resolve())
        for link in parser.links:
            url = urlparse(link)
            if url.scheme or link.startswith(("mailto:", "//")):
                continue  # external links are not checked offline
            target_path, fragment = unquote(url.path), url.fragment
            if not target_path:
                target = page
            elif target_path.startswith("/"):
                target = (site / target_path.lstrip("/")).resolve()
            else:
                target = (page.parent / target_path).resolve()
            if target.is_dir():
                target = target / "index.html"
            if not target.exists():
                problems.append(f"{rel}: broken link {link!r}")
            elif fragment and target in pages and fragment not in pages[target].ids:
                problems.append(f"{rel}: missing anchor {link!r}")
    return problems


def main() -> int:
    site = Path(sys.argv[1] if len(sys.argv) > 1 else "site")
    if not site.is_dir():
        print(f"site directory not found: {site}")
        return 1
    problems = check(site)
    count = len(list(site.rglob("*.html")))
    for problem in problems:
        print(f"ERROR {problem}")
    print(f"checked {count} pages: {'OK' if not problems else f'{len(problems)} problem(s)'}")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
