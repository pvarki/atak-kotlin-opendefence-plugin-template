# OpenDefence ATAK plugin template (Kotlin)

[![Release](https://github.com/pvarki/atak-kotlin-opendefence-plugin-template/actions/workflows/push_to_main.yml/badge.svg)](https://github.com/pvarki/atak-kotlin-opendefence-plugin-template/actions/workflows/push_to_main.yml)
[![Vulnerabilities](https://github.com/pvarki/atak-kotlin-opendefence-plugin-template/actions/workflows/vulnerabilities.yml/badge.svg)](https://github.com/pvarki/atak-kotlin-opendefence-plugin-template/actions/workflows/vulnerabilities.yml)
[![Version 1.8.0+261231](https://img.shields.io/badge/version-1.8.0+261231-0969da?labelColor=24292e)](https://github.com/pvarki/atak-kotlin-opendefence-plugin-template/releases)
[![ATAK 5.6 to 5.9](https://img.shields.io/badge/ATAK-5.6%20to%205.9-5b6b2e?labelColor=24292e)](#support)
[![Licence MIT](https://img.shields.io/badge/licence-MIT-6e7781?labelColor=24292e)](LICENSE)

A small, working ATAK plugin to start new OpenDefence plugins from. It builds for the newest ATAK lines
([ATAK lines](#atak-lines)).

### Features

- A toolbar icon that opens a plain-text pane, with a gear in its title row that opens the plugin's settings page.
- A page in ATAK's Settings with one setting, the pane width (half the screen or the full screen), and a row that
  opens the user manual.
- English and Finnish texts, shown in the phone's language.
- A user manual outline in Typst. The release builds it into a PDF inside each TPP zip.
- One APK and one TPP zip per ATAK line in `gradle/atak-lines.txt`.
- Checks on every pull request: unit tests with a coverage floor, a scan of the compiled classes for denied APIs, a
  lock on the external classes the plugin uses, and strict dependency verification.
- Release automation: a tag, an SBOM, a check of TPP's signed APKs, and a daily vulnerability scan.

### Availability

The plugin runs in ATAK CIV, on the lines in [Support](#support). It needs no TAK server, no OpenDefence platform and no
Android permission. Its one setting is on its page in ATAK's Settings, and ATAK stores it.

### Built upon

- ATAK: the SDK's current plugin pattern (`IPlugin`, `IHostUIService`, `Pane`, `ToolbarItem`). ATAK's `main.jar` is
  compile-only, and no library that ATAK ships is bundled.
- Kotlin, compiled at ATAK's Kotlin level, with the Android Gradle Plugin, Gradle and TAK.gov's takdev Gradle plugin.
  Their versions are in `gradle/` (`libs.versions.toml`, the wrapper and `atak-lines.txt`).
- `:core` is plain Kotlin with no SDK, so public CI can build, test and measure it. `:app` is the ATAK edge. It needs
  the ATAK SDK, which may not be redistributed.
- [ATAK-NOTES.md](ATAK-NOTES.md) lists what ATAK and TAK.gov's Third-Party Pipeline do that a plugin has to work
  around.

## Create a plugin

1. Create the repo from this template (an owner action), then set the rulesets below:
   `gh repo create pvarki/<name> --template pvarki/atak-kotlin-opendefence-plugin-template --private`
2. In the first PR:
   - Rename `rootProject.name`, `android.namespace`, the package folders in both modules and the `impl` in `plugin.xml`.
   - Rename the `TemplatePlugin` class, `-repackageclasses atakplugin.<Name>` and `TAG`.
   - Set `ROOT` in `.github/workflows/push_to_main.yml`. It is the TPP zip's root folder, and it names the signed APK.
   - Set `app_name` and the one-line `app_desc` in `values/` and `values-fi/`, and replace the icon (`ic_plugin.xml`),
     so plugins differ on the toolbar.
   - Set `prefs_title`, `OD <Plugin> Preferences`, in both, and change the Settings page's rows in `TemplatePreferences`
     and `res/xml/preferences.xml`.
   - Set `plugin-name` in `docs/user_manual/usermanual.typ` and write the manual's content
     (`docs/user_manual/README.md`).
   - Rewrite this README's title, badge links, introduction, Features, Availability and Built upon, and drop this
     section.
   - In AGENTS.md, rewrite the title and the first paragraph, and delete crown jewel J0. Then fill in the crown jewels
     and gotchas for the plugin.
3. These must then print nothing:
   - `git grep -n -i -e plugintemplate -e plugin-template -e 'plugin template' -e TemplatePlugin`
   - `git ls-files | grep -i -e plugintemplate -e templateplugin`
4. Record the origin without the template's name: `Created from the template at v<tag> (<sha>)` in the
   commit body, and the line `Origin: template v<tag> (<sha>)` under the support table.
5. Reset the version: `bump-my-version bump --new-version 1.0.0+<yymmdd>`.
6. Once the plugin has a TPP-signed release, add this badge between the ATAK and licence badges, with the plugin's repo:

   ```markdown
   [![TAK.gov TPP signed releases](https://img.shields.io/badge/TAK.gov%20TPP-signed%20releases-2da44e?labelColor=24292e)](https://github.com/pvarki/<repo>/releases/latest)
   ```

7. The plugin keeps the template's MIT licence. For another licence, replace `LICENSE`, the licence badge and
   [Licence](#licence). A space in the badge URL is `%20`, as in `MPL%202.0`.

## Keep plugins level with the template

Each template release is carried into every plugin made from it, so the plugins stay on one level:

1. In the plugin, read its `Origin: template v<tag> (<sha>)` line, then in the template list what changed since:
   `git log --reverse v<that tag>..v<new tag>` and `git diff v<that tag> v<new tag>`. The release notes name what a
   plugin has to do.
2. Bring each change over in one pull request on the plugin, a commit per template change with the template commit's
   subject, renamed for the plugin. Leave out what the plugin has already, and say so in the description.
3. Move the `Origin:` line to the new tag, and bump the plugin's version.

## Prerequisites

- A JDK 17 to 24: Gradle 8.14 does not run on JDK 25. Android Studio's bundled JDK 21 works. CI and TPP use JDK 17.
- The Android SDK with `platforms;android-36` and `build-tools;35.0.0` (AGP 8.13's default). AGP installs a missing one
  from Google, as on TPP's build hosts. Only Maven dependencies are hash-verified.
- The ATAK CIV SDK from TAK.gov for each ATAK line you build, in the release that `gradle/atak-lines.txt` names
  ([ATAK lines](#atak-lines)). It may not be redistributed, so it is never in this repo.
- prek and bump-my-version, per user (`uv tool install prek`, `uv tool install bump-my-version`), and for the
  release checks the SDK's `cmdline-tools;latest` (apkanalyzer).
- `local.properties` (gitignored), with the SDK's own development key for debug builds:

  ```properties
  sdk.dir=<Android SDK>
  sdk.path=<ATAK SDK folder>
  takDebugKeyFile=<ATAK SDK folder>/android_keystore
  takDebugKeyFilePassword=<signingConfigs.debug in the SDK's samples/helloworld/app/build.gradle>
  takDebugKeyAlias=<the same place>
  takDebugKeyPassword=<the same place>
  ```

  To build every line from one checkout, replace `sdk.path` with one `sdk.path.<line>=<that line's SDK folder>` per line
  (`sdk.path.5.7=…`). takdev reads a plain `sdk.path` before anything else, so it would build every line against that
  SDK, and the build refuses that. The SDKs ship the same development key.

  A build uses one SDK folder for takdev and `main.jar`, and fails unless that folder holds the line's SDK release
  (`gradle/atak-lines.txt`). With no `sdk.path` set, a checkout in an SDK's `samples/` folder uses that SDK. A checkout
  inside another SDK or an ATAK source tree fails, because takdev would take that `main.jar`.

  Do not copy the SDK guide's `local.properties`. Its `takrepo.*` settings switch takdev to devkit mode, TPP's build
  from artifacts.tak.gov ([Release](#release)), and the build refuses its `takdev.plugin`: takdev comes from the SDK
  folder.

## Commands

See [AGENTS.md](AGENTS.md#commands).

## ATAK lines

The plugin ships one APK per ATAK line (major.minor), every line from `main`. The lines are the newest ones TAK.gov
publishes. `gradle/atak-lines.txt` is the only list of them, oldest first, with each line's SDK release and the sha256
of its `main.jar` and takdev jar. The build reads its pins from that file, and CI bakes one TPP zip for each line in the
tag's list (`push_to_main.yml`). `checkAtakLines`, part of `check` and the sdk-free job, fails while a line lacks its
trust lines or its sweep record, or while a retired line leaves either behind. TPP builds the line that `atakVersion` in
`gradle.properties` names, so each zip differs only by `atakVersion`. `main` names the oldest line, which Google Play
ships. Code that only one line needs goes in `app/src/atak<major.minor>/kotlin` (AGENTS.md, Gotchas).

When TAK.gov publishes a new line, add it in one pull request, with a minor version bump. Retiring the oldest line is a
separate decision and pull request.

Add a line, with its SDK zip unpacked:

1. Add a row to `gradle/atak-lines.txt` with the SDK release, `sha256sum <SDK>/main.jar`, the takdev version and
   `sha256sum <SDK>/atak-gradle-takdev.jar`. The takdev version is `takdevVersion` in
   `unzip -p <SDK>/atak-gradle-takdev.jar META-INF/MANIFEST.MF`, because the samples name only `3.+`.
2. Copy the newest line's block of trust lines in `gradle/verification-metadata.xml` and change it to the new line's
   numbers: `atak-connected-test` at the SDK release, the SDK's artifacts at the line's patch releases, and takdev when
   its version is new. `checkAtakLines` names what is missing.
3. Sweep its `main.jar` into `gradle/class-scan-rules.txt` (AGENTS.md, Gotchas), and record it in that file's header:
   `# Swept: ATAK <line>, main.jar <SDK release>, security review pending.` Once someone has reviewed it, replace
   "security review pending" with who reviewed it and when. Until then the release is blocked (step 1 of
   [Release](#release)).
4. Keep `kotlinStdlib` and every compileOnly version at or below what the oldest line ships (its SDK's
   `docs/dependencies.txt`).
5. Add `sdk.path.<line>` to `local.properties`, then run `./gradlew -PatakVersion=<line>.0 writeClassSurface`, review
   the diff and run the full gate on every line.
6. Add a row to the support table below, update the ATAK badge at the top of this README, and add the line to the
   manual's and the plugin's own texts where they name lines.

Retire the oldest line:

1. Remove its row in `gradle/atak-lines.txt`, its trust lines (`checkAtakLines` names them), its sweep record and its
   row in the support table. Update the ATAK badge at the top of this README.
2. Set `atakVersion` in `gradle.properties` to the new oldest line. Delete `app/src/atak<line>/kotlin`, if any.
3. Optionally move the deny rules and `kotlinStdlib` to the new oldest line, and run `writeClassSurface`, which may
   shrink the surface lock.

## Release

TPP fetches takdev and the SDK from artifacts.tak.gov, which is not open to the public, so their hashes cannot be
recorded in advance. `gradle/verification-metadata.xml` trusts exactly those coordinates instead, takdev at its pinned
version and the SDK at the line's patch releases (`5.6.0.<n>`, as takdev picks the newest there), and the build takes
`com.atakmap` from the TAK repo only. TAK's mirror also rewrites some parent POMs, which are trusted one file each by
exact coordinates. Everything else stays hash-verified. A new SDK release or takdev moves its trust lines with it. The
`gradle-verification-strict` hook accepts no other trust. AGP may install a missing Android platform or build-tools from
Google, as TPP's build hosts need.

1. Check that nothing in `gradle/class-scan-*.txt` says "security review pending", neither in a heading nor in a line's
   sweep record. Each one blocks the release until it names who reviewed it and when.
2. Merge to `main` with the version bumped ([Versioning](#versioning)). CI tags `v<version>`, writes the release notes
   and attaches one TPP submission per line, `<ROOT>-<version>-atak<line>.zip`. Each zip is a `git archive` of the tag
   under one root folder, `<ROOT>/`, with `atakVersion` set to the line and without the deny scanner's probes
   (`.gitattributes`). It also holds `POINT_OF_CONTACT.txt` (contact@opendefence.fi) and the user manual. Before the
   zips are uploaded, the `tpp-manual` action from python-tpp-preflight builds the PDF from each zip's own
   `docs/user_manual/` with OpenDefence's template and adds it as `app/src/main/assets/usermanual.pdf`
   (`docs/user_manual/README.md`). The release also gets the newest line's PDF as `<ROOT>-<version>-usermanual.pdf`, so
   its manual opens without a zip. One PDF serves every line, because the lines share their features. CI also attaches
   `<ROOT>-<version>-sbom.cdx.json`, a CycloneDX list of the libraries the APK ships (`app/gradle.lockfile`), and marks
   the release a pre-release because it has no signed APK yet. If the run warns that the version was already released,
   stop: the tag was not made by CI.
3. The named TAK.gov account holder downloads each zip from the `v<version>` release and submits it to the Third-Party
   Pipeline as it is. Before submitting, run `tpp-check` (0.5.0 or later) on the checkout: it lists any POM trust line
   TPP would miss and the lines its Fortify scan reports as passwords.

   TPP builds each zip in devkit mode (AGENTS.md, Gotchas) and signs it. It names the APK after the root folder. It
   returns `app-civ-release-unsigned.apk`, signed despite its name by
   `CN=TAK Product Center ATAK Untrusted Plugin Release, OU=Product Center, O=TAK` (certificate SHA-256
   `f24a38057275fcecf67be975ab803d12f75dc23581bef69cba9eb03a15bb8c17`), with `app-civ-release.aab` and
   `civRelease-app-mapping.txt`.

4. `tpp-result` (0.5.0 or later) reads TPP's downloads: each line's build, the APK's signer, Fortify's findings and
   dependency-check's CVEs. Attach each line's APK to the same release as `<ROOT>-<version>-atak<line>.apk`, then run
   the Signed build workflow for the tag. `tpp-upload` (python-tpp-preflight) does both from TPP's downloads,
   naming each APK from its manifest. The workflow accepts only that name: a TAK.gov-style name such as
   `ATAK-Plugin-<Name>-<version>-<commit>-<line>-civ-release.apk` is refused, so keep that name everywhere. By hand:

   ```sh
   gh release upload v<version> <ROOT>-<version>-atak*.apk
   gh workflow run signed_build.yml -f tag=v<version>
   ```

   It checks each APK against the tag and removes one that fails. Once every line's APK has passed, it publishes the
   release (python-tpp-preflight's `docs/ci.md`, Signed build). Testers take the APKs from the latest release.

5. Optionally, before submitting, test each zip. On JDK 17, unpack a copy, add `local.properties` with that line's SDK
   as `sdk.path` and build `./gradlew assembleCivRelease`. Check the APK for one exported component and no permissions
   (`apkanalyzer manifest print`) and no `kotlin` package (`apkanalyzer dex packages --defined-only`).

Debug builds carry the SDK development key and load only in developer ATAK. Never put one on an operational
device. TPP's signed APKs load only in Play or TAK.gov ATAK, so test a release there.

## Vulnerabilities

`vulnerabilities.yml` runs python-tpp-preflight's shared scan daily, on pull requests that change dependencies, and
by hand (that repository's `docs/ci.md`). A known vulnerability in what the APK ships, `app/gradle.lockfile`, fails the
run. Update the library, or accept the advisory in `osv-scanner.toml` with an end date and a reason. Either way it is a
pull request, so a release.

## TPP preflight

Each pull request from a branch of this repository replays TPP's build of every ATAK line (`tpp_preflight.yml`), with
python-tpp-preflight's action (that repository's `docs/ci.md`). The job reads each line's ATAK SDK from an internal
package, `ghcr.io/pvarki/atak-civ-sdk-<line>`, so everyone who can push a branch here can read the SDK. Write access is
only for people who may hold it. Dependabot's pull requests are skipped: run the workflow by hand on that branch, after
reading the change. A fork's pull request would run its own copy of the workflow, so "Run workflows from fork pull
requests" stays off (Settings, Actions, General). The check is not required.

## Support

| ATAK        | minSdk |
| ----------- | ------ |
| 5.6.0 (CIV) | 21     |
| 5.7.0 (CIV) | 21     |
| 5.8.0 (CIV) | 21     |
| 5.9.0 (CIV) | 21     |

## Versioning

`X.Y.Z+YYMMDD` in `.bumpversion.toml`, written into `gradle.properties` by `bump-my-version`. It also moves the
version badge at the top of this README. The Android versionCode puts the ATAK baseline first (ATAK 5.6 with 1.2.3
gives `506010203`), so moving to a newer ATAK always upgrades.

## Rulesets

Set these by hand. Templates do not copy them.

- `main`: a PR with one approval and last-push approval, linear history, rebase merging only (turn off squash
  and merge commits in the repo settings), no force-push, deletion or bypass, and these required checks:
  `general-check / Run Pre-Commit Checks using Prek`, `general-check / Validate .bumpversion.toml` and
  `sdk-free`. Require code-owner review once CODEOWNERS exists.
- `refs/tags/v*`: block updates and deletions, with no bypass. Creation stays open, so the release job can tag.

## Cut on purpose, and when to add it

| Cut                                                  | Add when                                                             |
| ---------------------------------------------------- | -------------------------------------------------------------------- |
| `gradlew.bat`                                        | Never. CRLF conflicts with `forbid-crlf`. Windows works through WSL2 |
| build-logic, convention plugins                      | Four or more modules                                                 |
| detekt, Spotless, Kover, JUnit 5, MockK, Robolectric | Not in the template. A plugin adds one only with a proof it can fail |
| androidx.test, Espresso in ATAK                      | Android logic that unit tests cannot reach                           |
| Compose, more styles or widgets                      | The first custom widget, or an owner decision on Compose             |
| Native code, non-CIV flavors, App Bundle files       | The first native library, a non-CIV order, AAB distribution          |
| CI cache, PGP verification                           | CI time hurts, or TPP or a customer asks                             |
| CODEOWNERS                                           | The repo has named reviewers. Then require code-owner review         |
| A styles repository                                  | Two shipped plugins share real UI code beyond one theme              |

## Licence

MIT License ([LICENSE](LICENSE)), except Gradle's wrapper (`gradlew` and `gradle/wrapper/gradle-wrapper.jar`), which
is Apache-2.0. The ATAK SDK is TAK.gov's and may not be redistributed, so it is never in this repository.
