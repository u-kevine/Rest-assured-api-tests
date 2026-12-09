#!/usr/bin/env python3

import html
import json
import os
import xml.etree.ElementTree as ET
from pathlib import Path

RESULTS_FILE = Path(os.environ.get("RESULTS_FILE", "surefire-reports/testng-results.xml"))
OUT_DIR = Path(os.environ.get("OUT_DIR", "notification"))

# Slack refuses a block of text longer than 3000 characters, so long lists are cut short.
SLACK_TEXT_LIMIT = 2900


def env(name, default=""):
    return os.environ.get(name, default) or default


def read_tests():
    """Returns a list of tests, or None if there is no result file (the tests did not run)."""
    if not RESULTS_FILE.exists():
        return None

    root = ET.parse(RESULTS_FILE).getroot()
    tests = []
    for test_class in root.iter("class"):
        class_name = test_class.get("name", "").split(".")[-1]          # e.g. GetPostsTest
        for method in test_class.findall("test-method"):
            if method.get("is-config") == "true":                       # skip @BeforeSuite etc.
                continue

            name = f"{class_name}.{method.get('name')}"
            # Data-driven tests run several times: show the data so each run is different.
            params = [(value.text or "").strip() for value in method.findall("./params/param/value")]
            if params:
                name += "(" + ", ".join(p[:25] for p in params) + ")"

            # Failure reason: first 200 characters of the message, on one line.
            message = " ".join((method.findtext("./exception/message") or "").split())[:200]

            tests.append({
                "name": name,
                "status": method.get("status", "UNKNOWN"),   # PASS / FAIL / SKIP
                "message": message,
            })
    return sorted(tests, key=lambda t: t["name"])


def slack_escape(text):
    """Slack needs &, < and > written as codes."""
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def slack_list(title, lines):
    """One Slack text block with a title and a bullet list, cut short if it is too long."""
    text = f"*{title}*"
    for i, line in enumerate(lines):
        if len(text) + len(line) + 1 > SLACK_TEXT_LIMIT:
            text += f"\n…and {len(lines) - i} more (see the Allure report)"
            break
        text += "\n" + line
    return {"type": "section", "text": {"type": "mrkdwn", "text": text}}


def main():
    tests = read_tests()

    test_result = env("TEST_RESULT")            # result of the "test" job
    docker_result = env("DOCKER_RESULT", "not run")
    perf_ok = env("PERF_OUTCOME") == "success"
    run_url = env("RUN_URL")
    report_url = env("PAGE_URL") or run_url     # Pages link on main, otherwise the run page
    repo, branch = env("REPO"), env("BRANCH")

    passed = [t for t in tests or [] if t["status"] == "PASS"]
    failed = [t for t in tests or [] if t["status"] == "FAIL"]
    skipped = [t for t in tests or [] if t["status"] == "SKIP"]
    total = len(tests or [])


    if test_result != "success" or tests is None:
        icon, headline, all_good = "❌", "Pipeline error – the tests could not run", False
    elif total == 0:
        icon, headline, all_good = "❌", "No tests ran", False
    elif failed or skipped:
        parts = [f"{len(failed)} failed"] + ([f"{len(skipped)} skipped"] if skipped else [])
        icon, headline, all_good = "⚠️", f"{', '.join(parts)} of {total} tests", False
    else:
        icon, headline, all_good = "✅", f"All {total} tests passed", True

    perf_text = "within limit" if perf_ok else "too slow or not run (information only)"
    counts = f"{total} run · {len(passed)} passed · {len(failed)} failed · {len(skipped)} skipped"
    subject = f"{icon} API tests: {headline} – {repo} ({branch})"

    # Send a message?  NOTIFY_ON = "always" -> every run;  "failure" -> only when not all passed.
    send = env("NOTIFY_ON", "always") == "always" or not all_good

    OUT_DIR.mkdir(parents=True, exist_ok=True)

    # ---------- Slack message ----------
    details = [
        ("Repository", repo), ("Branch", branch), ("Suite", env("SUITE", "testng.xml")),
        ("Triggered by", f"{env('ACTOR')} ({env('EVENT')})"), ("Tests", counts),
        ("Docker smoke run", docker_result), ("Response time", perf_text),
    ]
    blocks = [
        {"type": "header", "text": {"type": "plain_text", "text": f"{icon} API tests: {headline}"[:150]}},
        {"type": "section", "fields": [
            {"type": "mrkdwn", "text": f"*{label}:*\n{slack_escape(value)}"} for label, value in details
        ]},
    ]
    if failed:
        blocks.append(slack_list(f"❌ Failed tests ({len(failed)})", [
            f"• `{slack_escape(t['name'])}` – {slack_escape(t['message'] or 'no message')}" for t in failed
        ]))
    if skipped:
        blocks.append(slack_list(f"⏭️ Skipped tests ({len(skipped)})", [
            f"• `{slack_escape(t['name'])}`" for t in skipped
        ]))
    if passed:
        blocks.append(slack_list(f"✅ Passed tests ({len(passed)})", [
            f"• {slack_escape(t['name'])}" for t in passed
        ]))
    blocks.append({"type": "section", "text": {"type": "mrkdwn",
        "text": f"<{report_url}|Open the Allure report>  ·  <{run_url}|Open the pipeline run>"}})

    slack = {"text": subject, "blocks": blocks}
    (OUT_DIR / "slack.json").write_text(json.dumps(slack, ensure_ascii=False, indent=2), encoding="utf-8")

    # ---------- Email ----------
    e = html.escape
    rows = "".join(f"<tr><td><b>{e(label)}</b></td><td>{e(value)}</td></tr>" for label, value in details)

    def html_list(title, colour, items):
        if not items:
            return ""
        lis = "".join(items)
        return f'<h3 style="color:{colour}">{e(title)}</h3><ul>{lis}</ul>'

    email = f"""<html><body style="font-family:Arial,sans-serif">
<h2>{icon} API tests: {e(headline)}</h2>
<table cellpadding="4">{rows}</table>
{html_list(f"Failed tests ({len(failed)})", "#c0392b",
           [f"<li><code>{e(t['name'])}</code><br><small>{e(t['message'] or 'no message')}</small></li>" for t in failed])}
{html_list(f"Skipped tests ({len(skipped)})", "#7f8c8d", [f"<li><code>{e(t['name'])}</code></li>" for t in skipped])}
{html_list(f"Passed tests ({len(passed)})", "#27ae60", [f"<li>{e(t['name'])}</li>" for t in passed])}
<p><a href="{e(report_url)}">Open the Allure report</a> · <a href="{e(run_url)}">Open the pipeline run</a></p>
</body></html>"""
    (OUT_DIR / "email.html").write_text(email, encoding="utf-8")

    # ---------- Outputs for the next steps ----------
    if "GITHUB_OUTPUT" in os.environ:
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as out:
            out.write(f"subject={subject}\n")
            out.write(f"send={'true' if send else 'false'}\n")

    # ---------- Summary on the run's page ----------
    if "GITHUB_STEP_SUMMARY" in os.environ:
        lines = [f"## {icon} API tests: {headline}", "", f"**Tests:** {counts}", ""]
        if failed:
            lines += ["### Failed tests", "| Test | Reason |", "|---|---|"]
            lines += [f"| `{t['name']}` | {t['message'].replace('|', '/') or 'no message'} |" for t in failed]
            lines.append("")
        lines += [f"[Open the Allure report]({report_url})"]
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as summary:
            summary.write("\n".join(lines) + "\n")

    print(subject)
    print(f"Send message: {send}")


if __name__ == "__main__":
    main()