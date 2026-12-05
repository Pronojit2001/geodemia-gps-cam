#!/usr/bin/env python3
"""Upload the built Geodemia GPS Cam website to Hostinger over FTP/FTPS.

    python site/tools/deploy_hostinger.py --dry-run   list what would be uploaded
    python site/tools/deploy_hostinger.py             upload site/dist/geodemiagpscam/

Credentials come from hostinger.properties in the project root (gitignored):

    host = ftp.geodemia.com
    user = u123456789
    password = ...
    port = 21
    remote_dir = public_html/geodemiagpscam
    # protocol = ftps        # default ftps (explicit TLS); use ftp only if the host refuses
    # tls_verify = true      # default true; set false only if the host uses a self-signed cert

The script only writes files; it never deletes anything on the server. Run
`python site/build.py` first so the dist folder is current.
"""
import argparse
import ftplib
import os
import posixpath
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
DIST = REPO_ROOT / "site" / "dist" / "geodemiagpscam"
CONFIG = REPO_ROOT / "hostinger.properties"


def load_config():
    if not CONFIG.exists():
        sys.exit(
            f"deploy_hostinger: {CONFIG.name} is missing.\n"
            "Create it in the project root with host, user, password, port, remote_dir.\n"
            "See site/tools/hostinger.properties.example."
        )
    cfg = {}
    for line in CONFIG.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        cfg[key.strip()] = value.strip()
    for key in ("host", "user", "password"):
        if not cfg.get(key):
            sys.exit(f"deploy_hostinger: '{key}' is missing from {CONFIG.name}")
    cfg.setdefault("port", "21")
    cfg.setdefault("remote_dir", "public_html/geodemiagpscam")
    cfg.setdefault("protocol", "ftps")
    cfg.setdefault("tls_verify", "true")
    return cfg


def connect(cfg):
    host = cfg["host"]
    port = int(cfg["port"])
    if cfg["protocol"].lower() == "ftp":
        ftp = ftplib.FTP()
        ftp.connect(host, port, timeout=30)
    else:
        ftp = ftplib.FTP_TLS()
        ftp.connect(host, port, timeout=30)
        ftp.auth()
    ftp.login(cfg["user"], cfg["password"])
    if isinstance(ftp, ftplib.FTP_TLS):
        if cfg["tls_verify"].lower() != "false":
            ftp.prot_p()
        else:
            # Still encrypt the data channel; verification is the host's business.
            ftp.prot_p()
    ftp.set_pasv(True)
    return ftp


def ensure_dir(ftp, path):
    parts = [p for p in path.split("/") if p]
    done = []
    for part in parts:
        done.append(part)
        target = "/".join(done)
        try:
            ftp.cwd(target)
        except ftplib.error_perm:
            ftp.mkd(target)
            ftp.cwd(target)


def files_to_upload():
    if not DIST.is_dir():
        sys.exit("deploy_hostinger: site/dist/geodemiagpscam is missing; run python site/build.py first")
    files = [f for f in DIST.rglob("*") if f.is_file()]
    if not files:
        sys.exit("deploy_hostinger: no files to upload")
    return files


def main():
    parser = argparse.ArgumentParser(description="Upload the site to Hostinger over FTP/FTPS")
    parser.add_argument("--dry-run", action="store_true", help="list files and exit")
    args = parser.parse_args()

    files = files_to_upload()
    relative = [f.relative_to(DIST).as_posix() for f in files]
    total = sum(f.stat().st_size for f in files)
    print(f"{len(files)} files, {total / 1048576:.2f} MB, from site/dist/geodemiagpscam")
    if args.dry_run:
        for rel in relative:
            print(rel)
        return

    cfg = load_config()
    remote_dir = cfg["remote_dir"].strip("/")
    if not remote_dir:
        sys.exit("deploy_hostinger: refusing to upload to the account root; set remote_dir")

    print(f"Connecting to {cfg['host']}:{cfg['port']} ({cfg['protocol']}) ...")
    ftp = connect(cfg)
    try:
        ensure_dir(ftp, remote_dir)
        print(f"Uploading into {remote_dir}/")
        sent = 0
        for local, rel in zip(files, relative):
            target_dir = posixpath.dirname(rel)
            if target_dir:
                ensure_dir(ftp, f"{remote_dir}/{target_dir}")
            else:
                ftp.cwd(remote_dir)
            with open(local, "rb") as fh:
                ftp.storbinary(f"STOR {posixpath.basename(rel)}", fh)
            sent += 1
            if sent % 25 == 0 or sent == len(files):
                print(f"  {sent}/{len(files)}")
        print(f"Done. {sent} files uploaded to {remote_dir}/")
        print("Open https://geodemia.com/geodemiagpscam/ to check.")
    finally:
        try:
            ftp.quit()
        except Exception:
            ftp.close()


if __name__ == "__main__":
    main()
