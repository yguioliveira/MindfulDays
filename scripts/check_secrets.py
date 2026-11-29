"""Inspect all tracked revisions without echoing matched content."""
import re
import subprocess
import sys
from pathlib import PurePosixPath


def git(*args):
    return subprocess.check_output(["git", *args])


patterns = [rb"AIza[0-9A-Za-z_-]{35}", rb"gh[pousr]_[A-Za-z0-9]{30,}",
            rb"github_pat_[A-Za-z0-9_]{40,}", rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"]
seen = set()
for commit in git("rev-list", "--all").decode().splitlines():
    for entry in git("ls-tree", "-r", "-z", commit).split(b"\0"):
        if not entry:
            continue
        meta, raw_path = entry.split(b"\t", 1)
        path = PurePosixPath(raw_path.decode())
        oid = meta.split()[-1].decode()
        if path.name == "local.properties" or path.name.startswith(".env") or path.suffix in {".jks", ".keystore"}:
            sys.exit(f"Private file found: {path}")
        if oid not in seen:
            data = git("cat-file", "blob", oid)
            if any(re.search(pattern, data) for pattern in patterns):
                sys.exit(f"Possible secret in {path}")
            seen.add(oid)
print(f"Checked {len(seen)} unique tracked blobs.")
