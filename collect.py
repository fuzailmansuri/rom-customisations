#!/usr/bin/env python3
"""Gathers every local change in the ROM tree into patches/, and proves each patch rebuilds the same files.
usage: collect.py [path to the lineage tree]      Reads the tree only; it never changes it."""
import collections, concurrent.futures as F, hashlib, json, os, re, shutil, subprocess, sys, tempfile
ME = os.path.dirname(os.path.abspath(__file__)); T = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else ME + "/../lineage")
SKIP = {"platform_testing": "1,096 test files are missing from the checkout; that is not a customisation",
        **{p: "has its own repository" for p in ("hardware/nothing", "hardware/dolby", "vendor/nothing/asteroids", "vendor/nothing/camera",
                                                    "kernel/nothing/sm7635", "kernel/nothing/sm7635-modules", "kernel/nothing/sm7635-devicetrees")}}
EXTRA = {"packages/services/OmniJaws": "refs/remotes/origin/17.0"}      # added by manifests/omnijaws.xml, so not in the tree's project list
IGNORE = ["art/build/soong_used_env_vars.txt"]          # written by the build
BLOBS = {}      # folder of proprietary binaries in a project: listed, never copied

LINKS = json.load(open(ME + "/links.json"))               # where each picked commit came from
CREDIT = json.load(open(ME + "/authors.json"))             # who wrote what we ported or carried over
PORTER = "fuzailmansuri"
MINE = "fuzailmansuri <mfm9875@gmail.com>"
OLD = "LovecraftianGodsKiller"          # the name this server's commits carry

def credited(p, subject):
    """The original authors of a commit that ported someone else's work, the main one first."""
    return next((a for s, a in CREDIT.get(p, {}).get("commits", {}).items() if subject.startswith(s)), None)

def source(subject): return LINKS.get(re.sub(r"\s+", " ", subject))

def credit(p, f):
    """Puts the original author on a ported patch and drops assistant trailers. The change itself is untouched."""
    raw = open(f, "rb").read(); cut = raw.index(b"\n---\n"); head = raw[:cut].decode(); rest = raw[cut:]
    head = re.sub(r"(?mi)^(co-authored-by: *claude|.*generated with .*claude).*\n?", "", head).rstrip("\n")
    m = re.search(r"^Subject: (?:\[PATCH[^\]]*\] )?((?:.+)(?:\n .+)*)", head, re.M); who = credited(p, re.sub(r"\n ", " ", m.group(1)))
    link = source(re.sub(r"\n ", " ", m.group(1)))
    if link and link not in head: head += f"\n\nSource: {link}"
    if not who: head = re.sub(rf"(?m)^From: {OLD} <.*>$", "From: " + MINE, head)
    if who:
        me = re.search(r"^From: (.*(?:\n .*)*)$", head, re.M); head = head[:me.start(1)] + who[0] + head[me.end(1):]
        if m.group(1).startswith("Carry LineageOS") and CREDIT[p].get("carries"): head += "\n\nCarries:\n" + "\n".join("- " + c for c in CREDIT[p]["carries"])
        head += f"\n\nPorted to this tree by {PORTER}.\n" + "".join(f"\nCo-authored-by: {a}" for a in who[1:])
    open(f, "wb").write(head.encode() + b"\n" + rest)

def git(p, *a, env=None, data=None, ok=True):
    r = subprocess.run(["git", "-C", f"{T}/{p}", *a], input=data, capture_output=True, env={**os.environ, **(env or {})})
    if ok and r.returncode: raise RuntimeError(f"{p}: git {a[0]}: {r.stderr.decode(errors='replace')[:300]}")
    return r.stdout

def text(p, *a, **k): return git(p, *a, **k).decode(errors="replace").strip()

FEATURES = json.load(open(ME + "/features.json"))

START = re.compile(r"^\+\s*(<!--|<(string|integer|color|dimen|bool|item type|[a-z-]+-array)[ >]|QsPanelStyle\.\w+ ->|case |\w+Overlay \\)")
SHARED = re.compile(r"/res/|^res/|\.mk$|(QsPanelStyle|StyledQuickSettingsContent|PenguinHooksModule)\.kt$|LiquidGlassSettings\.java$")

def pieces(path, hunk):
    """Cuts one hunk of a file that several features share into entries, so each can go to its own feature."""
    s, n, h = hunk
    if not SHARED.search(path): return [hunk]
    lines = h.decode(errors="surrogateescape").split("\n")[:-1]; out = [[l for l in lines if l[:1] == "-"]]; last = ""
    for l in lines[len(out[0]):]:
        if out[-1] and any(x[:1] == "+" for x in out[-1]) and (l == "+" or (START.match(l) and last != "+" and "-->" not in last)): out.append([])
        out[-1].append(l); last = l
    enc = lambda x: "".join(l + "\n" for l in x).encode(errors="surrogateescape")
    return [(s, n, enc(out[0]))] + [(s + n - 1 if n else s, 0, enc(x)) for x in out[1:]]

def feature(p, path, hunk):
    """Which feature an uncommitted change belongs to: an index into features.json."""
    for by_text in (True, False):          # what a change says decides before the file it is in
        for i, f in enumerate(FEATURES):
            if any(re.fullmatch(r, p) and re.search(q, path) and (h is not None) == by_text and (h is None or (hunk is not None and re.search(h, hunk))) for r, q, h in f["local"]): return i
    for i, f in enumerate(FEATURES):
        if f.get("rest") == p: return i
    raise RuntimeError(f"{p}: {path} belongs to no feature; add it to features.json")

def split(p, env, want, out):
    """Writes the uncommitted changes as one patch per feature. Files that several features touch are split by hunk."""
    files = text(p, "diff", "--no-renames", "--name-status", "HEAD", want, env=env).split("\n"); todo = collections.defaultdict(dict)
    show = lambda rev, f: git(p, "show", f"{rev}:{f}", env=env)
    for l in files:
        st, f = l.split("\t", 1); hunks = []
        if st == "M":
            d = git(p, "diff", "-U0", "HEAD", want, "--", f, env=env)
            hunks = [(int(m[1]), int(m[2] or 1), m[5]) for m in re.finditer(rb"^@@ -(\d+)(?:,(\d+))? \+(\d+)(?:,(\d+))? @@[^\n]*\n((?:[-+\\][^\n]*\n)*)", d, re.M)]
            hunks = [x for h in hunks for x in pieces(f, h)]
        owner = [feature(p, f, h.decode(errors="replace")) for _, _, h in hunks] or [feature(p, f, None)]
        mode = text(p, "ls-tree", want if st != "D" else "HEAD", "--", f, env=env).split()[0]
        if len(set(owner)) == 1: todo[owner[0]][f] = (mode, None if st == "D" else show(want, f)); continue
        old = show("HEAD", f).splitlines(keepends=True)
        for i in sorted(set(owner)):
            new, at = [], 0
            for (s, n, h), o in zip(hunks, owner):
                s -= 1 if n else 0; new += old[at:s]; at = s + n
                new += [x[1:] + b"\n" for x in h.split(b"\n") if x[:1] == b"+"] if o <= i else old[s:at]
            todo[i][f] = (mode, b"".join(new + old[at:]))
        last = max(owner); assert todo[last][f][1].rstrip(b"\n") == show(want, f).rstrip(b"\n"), f; todo[last][f] = (mode, show(want, f))
    git(p, "read-tree", "HEAD", env=env); before = text(p, "rev-parse", "HEAD^{tree}")
    for i in sorted(todo):
        for f, (mode, data) in todo[i].items():
            if data is None: git(p, "update-index", "--force-remove", "--", f, env=env)
            else: git(p, "update-index", "--add", "--cacheinfo", f"{mode},{git(p, 'hash-object', '-w', '--stdin', data=data, env=env).decode().strip()},{f}", env=env)
        after = text(p, "write-tree", env=env); x = FEATURES[i]; who = [w for w in x["authors"] if "@" in w] or [MINE]; who += x.get("co", [])
        mail = f"From {'0' * 40} Mon Sep 17 00:00:00 2001\nFrom: {who[0]}\nDate: Sun, 20 Dec 2026 12:00:00 +0000\nSubject: [PATCH] {x['title']}\n\n{x['body']}\n" + (f"\nPorted to this tree by {PORTER}.\n" if who[0] != MINE else "") + "".join(f"\nCo-authored-by: {w}" for w in who[1:]) + "\n---\n\n"
        mail = mail.replace("\n---\n\n", "".join(f"\nSource: {u}" for u in x.get("sources", [])) + "\n---\n\n", 1)
        slug = re.sub(r"[^A-Za-z0-9]+", "-", x["title"]).strip("-")[:50]
        open(f"{out}/{900 + i:04}-{slug}.patch", "wb").write(mail.encode() + git(p, "diff", "--binary", "--full-index", before, after, env=env)); before = after

def one(p):
    if p in SKIP or not os.path.isdir(f"{T}/{p}"): return
    refs = text(p, "for-each-ref", "--format=%(refname)", EXTRA.get(p, "refs/remotes/m"), ok=False).split()
    if not refs: return
    moved = text(p, "rev-parse", "-q", "--verify", "refs/r2/base^{commit}", ok=False)   # moved to the December release
    base = moved or text(p, "merge-base", refs[0], "HEAD", ok=False) or text(p, "rev-parse", "HEAD")   # shallow copy: its one commit came from upstream
    log = [l.split("\x1f") for l in text(p, "log", "--no-merges", "--reverse", "--format=%h%x1f%an%x1f%s", base + "..HEAD").split("\n") if l]
    changed = text(p, "status", "--porcelain")
    if not log and not changed and not moved: return
    out = f"{ME}/patches/{p}"; os.makedirs(out, exist_ok=True)
    with tempfile.TemporaryDirectory() as d:
        objs = os.path.join(text(p, "rev-parse", "--path-format=absolute", "--git-common-dir"), "objects")
        # Scratch index and object store, so the project's own repository is left alone.
        env = {"GIT_INDEX_FILE": d + "/i", "GIT_OBJECT_DIRECTORY": d + "/o", "GIT_ALTERNATE_OBJECT_DIRECTORIES": objs}; os.mkdir(d + "/o")
        blob = BLOBS.get(p); no = [f":(exclude){i[len(p) + 1:]}" for i in IGNORE if i.startswith(p + "/")] + ([f":(exclude){blob}"] if blob else [])
        if log: git(p, "format-patch", "-q", "--binary", "--no-signature", "--zero-commit", "-o", out, base + "..HEAD")
        for f in os.listdir(out): credit(p, f"{out}/{f}")
        # Git's own index already knows which files are unchanged, which saves re-reading all of them.
        if blob: git(p, "read-tree", "HEAD", env=env)
        else: shutil.copy(text(p, "rev-parse", "--path-format=absolute", "--git-path", "index"), d + "/i")
        git(p, "add", "-A", "--", ".", *no, env=env)
        want = text(p, "write-tree", env=env)
        local = git(p, "diff", "--binary", "--full-index", "HEAD", want, env=env)
        if local: split(p, env, want, out)
        blobs = []
        if blob:
            for f in text(p, "diff", "--name-only", "HEAD", "--", blob).split():
                fp = f"{T}/{p}/{f}"; blobs.append((hashlib.sha256(open(fp, "rb").read()).hexdigest() if os.path.exists(fp) else "deleted", f))
            if blobs: open(out + "/changed-blobs.sha256", "w").write("".join(f"{h}  {f}\n" for h, f in blobs))
        # Rebuild from the base with only the patches and compare.
        git(p, "read-tree", base, env=env)
        for f in sorted(x for x in os.listdir(out) if x.endswith(".patch")):
            git(p, "apply", "--cached", "--whitespace=nowarn", f"{out}/{f}", env=env)
        same = text(p, "write-tree", env=env) == want
        added = text(p, "diff", "--name-only", "--diff-filter=A", base, want, env=env).split("\n")
        who = collections.Counter()
        for f in added:
            if f.endswith((".kt", ".java", ".xml", ".cpp", ".h")):
                for m in re.findall(r"(?:Copyright(?:Text:)?\s*(?:\(C\)|©)?)\s*(?:[\d, -]+)\s*([^\n*<]+)", git(p, "show", f"{want}:{f}", env=env)[:1500].decode(errors="replace")): who[m.strip(" .-/")] += 1
    return dict(path=p, base=base, log=log, local=len(local), files=len([a for a in text(p, "diff", "--name-only", base, "HEAD").split("\n") if a]), blobs=len(blobs), moved=bool(moved), same=same, who=who)

def main():
    shutil.rmtree(ME + "/patches", ignore_errors=True)
    ps = [l.strip() for l in open(T + "/.repo/project.list") if l.strip()] + list(EXTRA)
    with F.ThreadPoolExecutor(8) as ex: rows = sorted((r for r in ex.map(one, ps) if r), key=lambda r: r["path"])
    open(ME + "/base.txt", "w").write("".join(f"{r['base']} {r['path']}\n" for r in rows))
    shutil.rmtree(ME + "/manifests", ignore_errors=True); shutil.copytree(T + "/.repo/local_manifests", ME + "/manifests")
    open(ME + "/manifests/omnijaws.xml", "w").write('<?xml version="1.0" encoding="UTF-8"?>\n<manifest>\n    <!-- Weather for At a Glance -->\n    <project path="packages/services/OmniJaws" name="crdroidandroid/android_packages_services_OmniJaws" remote="github" revision="17.0" />\n</manifest>\n')
    with open(ME + "/PATCHES.md", "w") as o:
        o.write("# What is in patches/\n\nWritten by collect.py. Every commit keeps its author inside its patch file.\n")
        for r in rows:
            o.write(f"\n## {r['path']}\n\n" + "".join(f"- {s} ({', '.join(x.split(' <')[0] for x in credited(r['path'], s) or [a.replace(OLD, PORTER)])})\n" for _, a, s in r["log"]))
            if r["moved"]: o.write("- Base moved from June to the December release (android-17.0.0_r2)\n")
            if r["local"]: o.write("- 09xx patches: changes made directly in the tree, one per feature\n")
            if r["blobs"]: o.write(f"- {r['blobs']} changed proprietary files, listed by checksum only\n")
    authors = collections.defaultdict(list); holders = collections.Counter()
    for r in rows:
        holders += r["who"]
        for _, a, s in r["log"]:
            for w in [x.split(" <")[0] for x in credited(r["path"], s) or [a.replace(OLD, PORTER)]]: authors[w].append(f"{s} ({r['path']})")
    head = open(ME + "/credits-sources.md").read()
    with open(ME + "/CREDITS.md", "w") as o:
        o.write(head + "\n## Commit authors\n\n" + "".join(f"- **{a}**: {len(v)} commits\n" if len(v) > 4 else f"- **{a}**: {'; '.join(v)}\n" for a, v in sorted(authors.items(), key=lambda x: -len(x[1]))))
        o.write("\n## Copyright holders named in the files we added\n\n" + "".join(f"- {h}: {n} files\n" for h, n in holders.most_common()))
    for r in rows: print(f"{'ok ' if r['same'] else 'BAD'} {r['path']:40} commits={len(r['log'])} local={r['local']} blobs={r['blobs']}")
    print("skipped:", SKIP)
    if not all(r["same"] for r in rows): sys.exit("some patches do not rebuild the tree")

if __name__ == "__main__": main()
