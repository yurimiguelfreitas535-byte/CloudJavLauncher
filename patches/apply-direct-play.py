from pathlib import Path

p = Path("crates/horizon-client/src/android/shell.rs")
s = p.read_text()

if "use super::install;" not in s:
    anchor = "use super::launcher::Launcher;\n"
    if anchor not in s:
        raise SystemExit("Horizon launcher import not found")
    s = s.replace(anchor, "use super::install;\n" + anchor, 1)

start = s.find("    pub fn new(launcher: Launcher) -> Self {")
if start < 0:
    raise SystemExit("Horizon Shell::new signature not found")
end_marker = "\n    }\n\n    fn play("
end = s.find(end_marker, start)
if end < 0:
    raise SystemExit("Horizon Shell::new end not found")

replacement = """    pub fn new(mut launcher: Launcher) -> Self {
        // CloudJavLauncher: start directly when the game is already prepared.
        let state = if launcher.paths.prepared() {
            match install::game_args(&launcher.paths).and_then(|args| AndroidGame::start(args).map_err(|error| error.to_string())) {
                Ok(game) => State::Game(Box::new(game)),
                Err(error) => {
                    log::error!("Horizon: direct game start failed: {error}");
                    launcher.failed(error);
                    State::Launcher(Box::new(launcher))
                }
            }
        } else {
            State::Launcher(Box::new(launcher))
        };
        Self { state, error: None }
    }"""
s = s[:start] + replacement + s[end + len("\n    }"):]
p.write_text(s)
