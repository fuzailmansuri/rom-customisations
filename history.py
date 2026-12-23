#!/usr/bin/env python3
"""Rebuilds this repository's history as one commit per feature, in features.json's order, each under its main author.
Fixes picked from other projects get a commit each, with the original author, date and a link.
Run it after collect.py. It replaces the current branch's history; the files end up exactly as they are now."""
import email, email.policy, json, os, re, subprocess, sys
os.chdir(os.path.dirname(os.path.abspath(__file__)))
def git(*a, data=None, **env): return subprocess.run(["git", *a], input=data, text=True, check=True, stdout=subprocess.PIPE, env={**os.environ, **env}).stdout.strip()
ME = f"{git('config', 'user.name')} <{git('config', 'user.email')}>"; F = json.load(open("features.json"))
patches = {}                                  # feature -> [(file, author, co-authors)]
for d, _, fs in sorted(os.walk("patches")):
    for f in sorted(x for x in fs if x.endswith(".patch")):
        p = d[8:]; head = open(f"{d}/{f}", "rb").read(60000).split(b"\n---\n")[0]; m = email.message_from_bytes(head, policy=email.policy.default)
        subject = re.sub(r"^\[PATCH[^\]]*\] ", "", re.sub(r"\s*\n\s*", " ", str(m["Subject"]))); body = head.decode(errors="replace")
        if f.startswith("09"): i = int(f[:4]) - 900
        else: i = next((i for i, x in enumerate(F) if any(re.search(f"^({r})" if r else "", p) and re.search(s, subject) for r, s in x["commits"])), None)
        if i is None: sys.exit(f"{d}/{f}: no feature takes \"{subject}\"; add it to features.json")
        patches.setdefault(i, []).append((f"{d}/{f}", str(m["From"]), re.findall(r"(?mi)^co-authored-by: (.+)$", body), str(m["Date"]), subject, body.split("\n\n", 1)[1].strip() if "\n\n" in body else ""))
git("add", "-A"); want = git("write-tree"); every = git("ls-tree", "-r", "--name-only", want).split("\n"); parent = None
def commit(message, author, date=None):
    global parent
    n, e = re.match(r'"?(.*?)"? <(.*)>', author).groups()
    parent = git("commit-tree", git("write-tree"), *(["-p", parent] if parent else []), data=message, GIT_AUTHOR_NAME=n, GIT_AUTHOR_EMAIL=e, **({"GIT_AUTHOR_DATE": date} if date else {}))
late = [f for x in F for f in x["files"]]; mine = lambda f: not f.startswith("patches/") and not any(f == l or f.startswith(l + "/") for l in late)
git("read-tree", "--empty"); tree = {l.split("\t", 1)[1]: l.split("\t")[0].split() for l in git("ls-tree", "-r", want).split("\n")}
def add(fs): git("update-index", "--add", "--index-info", data="".join(f"{tree[f][0]} {tree[f][2]}\t{f}\n" for f in fs))
add([f for f in every if mine(f)]); commit("Add the manifests and the tools that apply these patches\n\nbase.txt holds the commit each project's patches start from.", ME)
for i, x in enumerate(F):
    ps = patches.get(i, [])
    if x.get("each"):                         # picked from other projects: each keeps its own commit, author and date
        for f, a, _, date, subject, body in ps: add([f]); commit(subject + (f"\n\n{body}" if body else ""), a, date)
        continue
    fs = [p[0] for p in ps] + [f for f in every if any(f == l or f.startswith(l + "/") for l in x["files"])]
    fs += [f for f in every if f.endswith(".sha256") and x["id"] == "vendor"]
    if not fs: continue
    people = list(dict.fromkeys([w for _, a, c, *_ in ps for w in [a, *c]])); main = x["authors"][0] if x["authors"] else ME
    author = next((w for w in people if main.split(" <")[0] in w), ME); co = [w for w in people if w != author and w != ME]
    add(fs); commit(x["title"] + (f"\n\n{x['body']}" if x["body"] else "") + ("\n\n" + "\n".join(["Source: " + u for u in x.get("sources", [])] + ["Co-authored-by: " + w for w in co]) if co or x.get("sources") else ""), author)
left = set(every) - set(git("ls-files").split("\n"))
if left or git("write-tree") != want: sys.exit(f"left out: {sorted(left)[:5]}")
git("update-ref", "HEAD", parent); print(git("log", "--reverse", "--format=%h %an | %s"))
