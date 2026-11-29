"""Verify the demo archive before release. Never prints matched bytes."""
import re
import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as apk:
    for name in apk.namelist():
        if name.endswith((".keystore", ".jks", "local.properties", ".env")):
            sys.exit("Private configuration in APK")
        data = apk.read(name)
        if re.search(rb"AIza[0-9A-Za-z_-]{35}|gh[pousr]_[A-Za-z0-9]{30,}|-----BEGIN (?:RSA |EC )?PRIVATE KEY-----", data):
            sys.exit("Possible secret in APK member: " + name)
print("Demo APK checked.")
