#!/usr/bin/env python3
from __future__ import annotations
import json, os, sys, urllib.error, urllib.request
from datetime import datetime, timezone
from pathlib import Path
START="<!-- SYSTEM-MONITOR-DASHBOARD:START -->"
END="<!-- SYSTEM-MONITOR-DASHBOARD:END -->"
API="https://api.github.com"
def replace_dashboard(readme: str, dashboard: str) -> str:
    if readme.count(START)!=1 or readme.count(END)!=1: raise ValueError("README must contain exactly one dashboard marker pair")
    start,end=readme.index(START)+len(START),readme.index(END)
    if end<=start: raise ValueError("README dashboard markers are out of order")
    return readme[:start]+"\n"+dashboard.rstrip()+"\n"+readme[end:]
def request_json(url: str, token: str):
    req=urllib.request.Request(url,headers={"Accept":"application/vnd.github+json","Authorization":f"Bearer {token}","X-GitHub-Api-Version":"2022-11-28","User-Agent":"system-monitor-readme-dashboard"})
    try:
        with urllib.request.urlopen(req,timeout=20) as response: return json.loads(response.read().decode("utf-8"))
    except (urllib.error.URLError,TimeoutError,json.JSONDecodeError) as error: raise RuntimeError(f"GitHub API request failed: {error}") from error
def cell(value: object) -> str: return str(value if value is not None else "—").replace("|","\\|").replace("\n"," ")
def render_dashboard(run: dict,jobs: list[dict]) -> str:
    conclusion=run.get("conclusion") or run.get("status") or "unknown"
    symbol={"success":"🟢","failure":"🔴","cancelled":"⚪","in_progress":"🟡","queued":"🟡"}.get(conclusion,"⚪")
    url=run.get("html_url","https://github.com")
    rows=["## GitHub Actions dashboard","",f"{symbol} **Latest build:** [{conclusion} — run #{run.get('run_number','?')}]({url})","",f"- **Branch:** {cell(run.get('head_branch','main'))}",f"- **Commit:** \`{(run.get('head_sha') or 'unknown')[:7]}\`",f"- **Last update:** {run.get('updated_at') or run.get('created_at') or 'unknown'}","","| Job | Status | Details |","|---|---|---|"]
    if jobs:
        for job in jobs:
            status=job.get("conclusion") or job.get("status") or "unknown"
            rows.append(f"| {cell(job.get('name','Unnamed job'))} | {cell(status)} | [Logs]({cell(job.get('html_url',url))}) |")
    else: rows.append("| Jobs not returned by GitHub API | unknown | — |")
    rows.extend(["",f"_Dashboard refreshed: {datetime.now(timezone.utc).isoformat(timespec='seconds')}_"])
    return "\n".join(rows)
def main() -> int:
    repo,token=os.environ.get("GITHUB_REPOSITORY",""),os.environ.get("GITHUB_TOKEN","")
    if not repo or not token: raise RuntimeError("GITHUB_REPOSITORY and GITHUB_TOKEN are required")
    runs=request_json(f"{API}/repos/{repo}/actions/workflows/build.yml/runs?branch=main&per_page=1",token).get("workflow_runs",[])
    if not runs: raise RuntimeError("No build runs returned; README was not changed")
    run=runs[0]
    jobs=request_json(f"{API}/repos/{repo}/actions/runs/{run['id']}/jobs?per_page=100",token).get("jobs",[])
    path=Path("README.md"); original=path.read_text(encoding="utf-8")
    updated=replace_dashboard(original,render_dashboard(run,jobs))
    if updated!=original: path.write_text(updated,encoding="utf-8"); print("README dashboard updated.")
    else: print("README dashboard is already current.")
    return 0
if __name__=="__main__":
    try: raise SystemExit(main())
    except Exception as error:
        print(f"dashboard update failed: {error}",file=sys.stderr); raise SystemExit(1)
