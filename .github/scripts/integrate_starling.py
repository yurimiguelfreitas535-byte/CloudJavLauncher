from pathlib import Path
import os

root = Path("starling-engine")
build = root / "packaging/android/build_apk.py"
source = build.read_text(encoding="utf-8")
source = source.replace('APPLICATION_ID = "io.github.juanluci.starling"', 'APPLICATION_ID = "com.cloudjavlauncher"')
source = source.replace('LABEL = "Starling"', 'LABEL = "CloudJavLauncher"')
build.write_text(source, encoding="utf-8")

home_path = Path(os.environ["RUNNER_TEMP"]) / "cloud-home/MainActivity.java"
home = home_path.read_text(encoding="utf-8")
home = home.replace("package com.cloudjavlauncher;", "package io.github.juanluci.starling;")
home = home.replace("public class MainActivity extends Activity", "public class CloudHomeActivity extends Activity")
start = home.index("    private void play() {")
end = home.index("    private void toast(", start)
home = home[:start] + """    private void play() {
        try {
            startActivity(new Intent(this, LauncherActivity.class));
        } catch (Exception e) {
            toast("Não foi possível iniciar o Minecraft: " + e.getMessage());
        }
    }
    private void download() {
        play();
    }
""" + home[end:]
dest = root / "packaging/android/java/io/github/juanluci/starling/CloudHomeActivity.java"
dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(home, encoding="utf-8")

manifest = root / "packaging/android/AndroidManifest.xml"
xml = manifest.read_text(encoding="utf-8")
old = 'android:targetActivity="io.github.juanluci.starling.LauncherActivity"'
new = 'android:targetActivity="io.github.juanluci.starling.CloudHomeActivity"'
if old not in xml:
    raise SystemExit("activity-alias do Starling não encontrado")
xml = xml.replace(old, new, 1)
declaration = """        <activity
            android:name="io.github.juanluci.starling.CloudHomeActivity"
            android:exported="true"
            android:screenOrientation="landscape" />
"""
if 'android:name="io.github.juanluci.starling.CloudHomeActivity"' not in xml:
    xml = xml.replace("    </application>", declaration + "    </application>")
manifest.write_text(xml, encoding="utf-8")
