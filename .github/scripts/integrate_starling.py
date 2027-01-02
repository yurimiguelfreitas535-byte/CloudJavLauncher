from pathlib import Path
import os
import re
import shutil

root = Path("starling-engine")
build = root / "packaging/android/build_apk.py"
source = build.read_text(encoding="utf-8")
source = source.replace('APPLICATION_ID = "io.github.juanluci.starling"', 'APPLICATION_ID = "com.cloudjavlauncher"')
source = source.replace('LABEL = "Starling"', 'LABEL = "CloudJavLauncher"')
source = source.replace('os.environ.get("SUNRISE_ANDROID_KEY_ALIAS", "horizon-debug")', 'os.environ.get("SUNRISE_ANDROID_KEY_ALIAS", "cloudjavlauncher-debug")')
source = source.replace('"-dname", "CN=Horizon Android debug"', '"-dname", "CN=CloudJavLauncher"')
source = source.replace('f"starling{kind}-{VERSION_NAME}-{args.abi}.apk"', 'f"CloudJavLauncher{kind}-{VERSION_NAME}-{args.abi}.apk"')
build.write_text(source, encoding="utf-8")

# Use the project's own icon at every launcher density and remove Starling's
# adaptive icon resource so Android cannot prefer the engine artwork.
icon_source = Path("app/src/main/res/drawable/ic_launcher.png")
if not icon_source.is_file():
    raise SystemExit("Logo CloudJavLauncher ausente: app/src/main/res/drawable/ic_launcher.png")
res = root / "packaging/android/res"
adaptive = res / "mipmap-anydpi-v26/ic_launcher.xml"
if adaptive.exists():
    adaptive.unlink()
for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
    target = res / f"mipmap-{density}/ic_launcher.png"
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(icon_source, target)

splash = res / "values-v31/themes.xml"
if splash.exists():
    theme = splash.read_text(encoding="utf-8")
    theme = theme.replace(
        '        <item name="android:windowSplashScreenAnimatedIcon">@mipmap/ic_launcher</item>\n',
        ""
    )
    splash.write_text(theme, encoding="utf-8")

home_path = Path(os.environ["RUNNER_TEMP"]) / "cloud-home/MainActivity.java"
home = home_path.read_text(encoding="utf-8")
home = home.replace("package com.cloudjavlauncher;", "package io.github.juanluci.starling;")
home = home.replace("public class MainActivity extends Activity", "public class CloudHomeActivity extends Activity")
home = home.replace('item(direita, "Baixar 26.3", this::baixar);', 'item(direita, "Baixar 26.3", this::jogar);')
home = home.replace('item(direita, "▶ Jogar", () -> avisar("Em breve"));', 'item(direita, "▶ Jogar", this::jogar);')
home = re.sub(
    r'    private void jogar\(\)\s*\{.*?\n    \}',
    '''    private void jogar() {
        try {
            startActivity(new Intent(this, LauncherActivity.class));
        } catch (Exception e) {
            avisar("Não foi possível iniciar o Minecraft: " + e.getMessage());
        }
    }''',
    home,
    count=1,
    flags=re.DOTALL,
)
# The old Baixar.cliente only copied a vanilla JAR into the home screen's private
# files; Starling never reads that folder. Route both actions into Starling's
# actual Android launcher so its installer/runtime owns the game files.
home = re.sub(
    r'    private void baixar\(\)\s*\{.*?\n    \}',
    '''    private void baixar() {
        jogar();
    }''',
    home,
    count=1,
    flags=re.DOTALL,
)
home = home.replace('item(direita, "Baixar 26.3", this::baixar);',
                    'item(direita, "Preparar Minecraft 26.3", this::baixar);')
if "private void jogar()" not in home or "private void baixar()" not in home:
    raise SystemExit("Métodos de iniciar não encontrados")
dest = root / "packaging/android/java/io/github/juanluci/starling/CloudHomeActivity.java"
dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(home, encoding="utf-8")

for name in ("Ajustes.java", "Baixar.java", "Controles.java", "Musica.java", "Ponteiro.java", "Telas.java"):
    source_file = Path(os.environ["RUNNER_TEMP"]) / "cloud-home" / name
    if not source_file.exists():
        raise SystemExit(f"Arquivo auxiliar ausente: {source_file}")
    content = source_file.read_text(encoding="utf-8")
    content = content.replace("package com.cloudjavlauncher;", "package io.github.juanluci.starling;")
    (dest.parent / name).write_text(content, encoding="utf-8")

manifest = root / "packaging/android/AndroidManifest.xml"
xml = manifest.read_text(encoding="utf-8")
old = 'android:targetActivity="io.github.juanluci.starling.LauncherActivity"'
if old not in xml:
    raise SystemExit("activity-alias do launcher não encontrado")
xml = xml.replace(old, 'android:targetActivity="io.github.juanluci.starling.CloudHomeActivity"', 1)
xml = xml.replace(
    'android:name="io.github.juanluci.starling.StarlingActivity"',
    'android:name="com.cloudjavlauncher.CloudJavLauncherActivity"',
    1,
)
# Declare CloudHomeActivity itself as the only home-screen entry point.
xml = re.sub(
    r'        <activity-alias android:name="com\.cloudjavlauncher\.CloudJavLauncherActivity".*?</activity-alias>\s*',
    "",
    xml,
    count=1,
    flags=re.DOTALL,
)
declaration = """        <activity
            android:name="io.github.juanluci.starling.CloudHomeActivity"
            android:exported="true"
            android:screenOrientation="landscape">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
"""
# Insert the home activity immediately before GameActivity, independent of whitespace.
game = re.search(r'<activity\s+android:name="io\.github\.juanluci\.starling\.GameActivity"', xml)
if not game:
    raise SystemExit("GameActivity marker não encontrado")
xml = re.sub(
    r'<activity\s+android:name="io\.github\.juanluci\.starling\.CloudHomeActivity".*?</activity>\\s*',
    "",
    xml,
    count=1,
    flags=re.DOTALL,
)
xml = xml[:game.start()] + declaration + xml[game.start():]
manifest.write_text(xml, encoding="utf-8")
