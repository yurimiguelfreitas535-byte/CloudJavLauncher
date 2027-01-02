from pathlib import Path
import os

root = Path("starling-engine")
build = root / "packaging/android/build_apk.py"
source = build.read_text(encoding="utf-8")
source = source.replace('APPLICATION_ID = "io.github.juanluci.starling"', 'APPLICATION_ID = "com.cloudjavlauncher"')
source = source.replace('LABEL = "Starling"', 'LABEL = "CloudJavLauncher"')
# Remove Horizon branding from the APK signer and output filename as well.
source = source.replace('os.environ.get("SUNRISE_ANDROID_KEY_ALIAS", "horizon-debug")', 'os.environ.get("SUNRISE_ANDROID_KEY_ALIAS", "cloudjavlauncher-debug")')
source = source.replace('"-dname", "CN=Horizon Android debug"', '"-dname", "CN=CloudJavLauncher"')
source = source.replace('f"starling{kind}-{VERSION_NAME}-{args.abi}.apk"', 'f"CloudJavLauncher{kind}-{VERSION_NAME}-{args.abi}.apk"')
build.write_text(source, encoding="utf-8")


# Android 12+ shows the engine's branded icon on the launch splash. Keep the
# dark native splash, but remove that icon so the Starling wordmark is not shown.
splash = root / "packaging/android/res/values-v31/themes.xml"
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
home = home.replace('    private void baixar() {', '''    private void jogar() {
        try {
            startActivity(new Intent(this, LauncherActivity.class));
        } catch (Exception e) {
            avisar("Não foi possível iniciar: " + e.getMessage());
        }
    }

    private void baixar() {''')
# Keep the existing CloudJavLauncher screen and its helper classes; route JOGAR
# and the version button to Starling's launcher bootstrap.
dest = root / "packaging/android/java/io/github/juanluci/starling/CloudHomeActivity.java"
dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(home, encoding="utf-8")

# The Cloud home screen uses these existing project helpers. Compile them into
# the same package as the integrated activity instead of dropping their code.
for name in ("Ajustes.java", "Baixar.java", "Controles.java", "Musica.java", "Ponteiro.java", "Telas.java"):
    original = Path("app/src/main/java/comcloudjavlauncher") / name
    # They are fetched from the CloudJavLauncher checkout in the next workflow step.
    source_file = Path(os.environ["RUNNER_TEMP"]) / "cloud-home" / name
    if not source_file.exists():
        raise SystemExit(f"Arquivo auxiliar ausente: {source_file}")
    content = source_file.read_text(encoding="utf-8")
    content = content.replace("package com.cloudjavlauncher;", "package io.github.juanluci.starling;")
    (dest.parent / name).write_text(content, encoding="utf-8")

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
