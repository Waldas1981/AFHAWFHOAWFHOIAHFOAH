# Testing status

## Executed in this workspace

- **Python static project checks:** `python3 scripts/validate_project.py` — passed all 13 checks: metadata JSON/entrypoint, keybindings, controller/UI wiring, input release, session-only permission, attack-hold behavior, 26.3 screen/widget API usage, inventory wiring, and documentation presence.
- **Git whitespace check:** `git diff --check` — passed before the latest commit.
- **Local Gradle compile/build:** attempted `gradle build` — unavailable (`gradle: command not found`, exit 127). `java -version` likewise reported `java: command not found`; this workspace has no wrapper.
- **Remote Gradle compile/build:** GitHub Actions run [49335724533](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/actions/runs/49335724533) succeeded on commit `43d013e` using Java 25 and Gradle 9.6.0. `clean build` completed successfully, including client compilation and jar packaging; the release-publish step was correctly skipped for this manual branch validation.
- **Tagged release build:** GitHub Actions run [49335993987](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/actions/runs/49335993987) succeeded on tag `v0.1.1` and published [`adaptive-pvp-assistant-0.1.1.jar`](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/releases/download/v0.1.1/adaptive-pvp-assistant-0.1.1.jar) to [GitHub Releases](https://github.com/Waldas1981/AFHAWFHOAWFHOIAHFOAH/releases/tag/v0.1.1).
- **Previous release:** the `v0.1.0` tag build also completed successfully after a rerun following a transient Maven Central HTTP 429 response.
- **Minecraft client/gameplay:** not run. A successful compile/package is not a Minecraft launch or gameplay test.
- **GitHub release build:** `.github/workflows/release.yml` builds tagged sources and publishes the runtime jar only after a successful build. A tag-based run must complete before claiming the release asset exists.

## Repeatable manual test matrix (required before calling gameplay verified)

| Feature | Setup / action | Expected result | Actual result here |
|---|---|---|---|
| Build | JDK 25 + Gradle 9.6.0; run `gradle build` | Dependency resolution and compile succeed; jar is produced | Passed remotely in GitHub Actions; local build not run (missing Java and Gradle) |
| Fabric metadata | Launch Fabric 26.3 with matching API | Client entrypoint loads without errors | Not run |
| Menu key | Enter a world, press `[`, rebind under Controls, try configured key | Dashboard opens from current mapping | Not run |
| Buttons | Click all four tabs and each enabled button; tab through keyboard | Actions update state/settings; no dead hitboxes | Not run |
| Permission guard | Start without confirmation, then confirm and Start | First start is blocked; explicit confirm permits it for this session | Not run |
| Session consent | Confirm, quit/relaunch | Confirmation is reset to false | Not run |
| Stop safety | Start permitted test, then Stop / Emergency Stop / End | Controller stops and releases movement, attack and use key mappings | Not run |
| World lifecycle | Disconnect, die, or change world while running | Controller stops; no stale target or held input remains | Not run |
| Screen pause | Open any screen while running, then close | Inputs release while screen is open; controller resumes on close | Not run |
| Targeting | Use a permitted test world with a second player in range and visible | Nearest living non-spectator player selected; approach and attack logic are visible | Not run |
| No target / blocked view | Remove target or block line of sight | Inputs release; controller reports no target / no line of sight | Not run |
| Inventory | Vary hotbar, armor, offhand, item count; use Rescan | Visible items are summarized and capability indicators update | Not run |
| Resize / scaling | Resize window and vary GUI scale | Buttons remain visible/clickable and text remains usable | Not run |

## Results record

- **Static script:** run result recorded in the task completion response.
- **Compilation / jar packaging:** passed on the tagged CI build; not performed locally.
- **Automated tests:** no Java test suite exists yet; static Python validation is not a behavior test.
- **Manual / in-game tests:** none performed.
