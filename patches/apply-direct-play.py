from pathlib import Path
import textwrap

path = Path("crates/horizon-client/src/android/shell.rs")
source = path.read_text()

import_line = "use super::launcher::Launcher;"
if "use super::install;" not in source:
    if import_line not in source:
        raise SystemExit("Horizon import layout changed")
    source = source.replace(import_line, "use super::install;\n" + import_line, 1)

old = textwrap.dedent("""\
    pub fn new(launcher: Launcher) -> Self {
        Self {
            state: State::Launcher(Box::new(launcher)),
            error: None,
        }
    }""")
new = textwrap.dedent("""\
    pub fn new(mut launcher: Launcher) -> Self {
        // CloudJavLauncher: start the game directly when its resources are prepared.
        let state = if launcher.paths.prepared() {
            match install::game_args(&launcher.paths).and_then(AndroidGame::start) {
                Ok(game) => State::Game(Box::new(game)),
                Err(error) => {
                    log::error!("Horizon: direct game start failed: {error}");
                    launcher.failed(error.to_string());
                    State::Launcher(Box::new(launcher))
                }
            }
        } else {
            State::Launcher(Box::new(launcher))
        };
        Self { state, error: None }
    }""")

if old not in source:
    raise SystemExit("Horizon Shell::new implementation changed")
path.write_text(source.replace(old, new, 1))
