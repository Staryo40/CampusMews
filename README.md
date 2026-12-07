# CampusMews: a field journal of ITB's campus cats

<p align="center">
    <a href="https://kotlinlang.org/">
        <img src="https://img.shields.io/badge/Kotlin-2.4.20-7F52FF?style=flat&logo=kotlin&logoColor=white" alt="Kotlin"/>
    </a>
    <a href="https://www.jetbrains.com/compose-multiplatform/">
        <img src="https://img.shields.io/badge/Compose_Multiplatform-1.12.1-4285F4?style=flat&logo=jetpackcompose&logoColor=white" alt="Compose Multiplatform"/>
    </a>
    <a href="https://ktor.io/">
        <img src="https://img.shields.io/badge/Ktor-3.6.0-087CFA?style=flat&logo=ktor&logoColor=white" alt="Ktor"/>
    </a>
    <a href="https://github.com/pgvector/pgvector">
        <img src="https://img.shields.io/badge/PostgreSQL-pgvector-4169E1?style=flat&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
    </a>
    <a href="https://onnxruntime.ai/">
        <img src="https://img.shields.io/badge/ONNX_Runtime-1.31-005CED?style=flat&logo=onnx&logoColor=white" alt="ONNX Runtime"/>
    </a>
    <a href="https://cloud.google.com/run">
        <img src="https://img.shields.io/badge/Cloud_Run-Hosting-4285F4?style=flat&logo=googlecloud&logoColor=white" alt="Cloud Run"/>
    </a>
    <a href="https://www.cloudflare.com/developer-platform/products/r2/">
        <img src="https://img.shields.io/badge/Cloudflare_R2-Storage-F38020?style=flat&logo=cloudflare&logoColor=white" alt="Cloudflare R2"/>
    </a>
    <a href="LICENSE">
        <img src="https://img.shields.io/badge/License-Apache_2.0-3A332D?style=flat" alt="License"/>
    </a>
</p>

<p align="center">
    <img src="public/cover.png" alt="CampusMews on a phone, a desktop window and a browser" width="900"/>
</p>

CampusMews is a shared field journal of the cats of **ITB Ganesha**, the main campus of
Institut Teknologi Bandung (Bandung Institute of Technology), a university in Bandung,
Indonesia. Dozens of cats live on the campus, and most students walk past them every day
without knowing who they are. Point your phone at one and the app spots it live, tells you
which cat it is (or that you've just met a new one), adds it to your journal and pins the
sighting on a shared campus map.

The recognition runs on a Kotlin server: a detector finds the cats in the photo, an
embedding model compares each one with the 164 cats already known, and where the photo was
taken narrows it down. The whole app (Android, desktop and web) is one Kotlin Multiplatform
codebase with a shared Compose UI.

<h3>Try it: <a href="https://campusmews.aryowisanggeni.com">campusmews.aryowisanggeni.com</a></h3>
<h3>Screencast: <a href="https://youtu.be/AZdgOrfxRhs">youtu.be/AZdgOrfxRhs</a></h3>
<h3>Pitch: <a href="https://youtu.be/TrP9krXejSA">youtu.be/TrP9krXejSA</a></h3>

---

## Table of Contents

- [Features](#features)
- [Screens](#screens)
- [Program Structure](#program-structure)
- [Technology and Frameworks](#technology-and-frameworks)
- [Program Requirements](#program-requirements)
- [Running the Program](#running-the-program)
- [How Recognition Works](#how-recognition-works)
- [Code Conventions](#code-conventions)
- [Creator](#creator)
- [License and Credits](#license-and-credits)

---

## Features

The main flow, which is what happens most of the time:

<p align="center">
    <img src="public/flow.png" alt="Camera opens, cat spotted, snap, developing, reveal, summary; the capture lands in the collection, the map and the cat page" width="900"/>
</p>

1. **Capture**
   - Live cat detection in the camera on Android, running on the phone
   - A reveal for every cat in the photo: a known cat by name ("It's Lydia!"), a
     "looks like…?" guess, or a new cat that gets its own number
   - Captures count only on campus (the location is checked against the campus zones)
2. **Collection**: every campus cat or only the ones you've met, filtered by campus zone
3. **Cat page**: each cat's photos, when it was last seen and where it's usually found
4. **Map**: the campus map with every cat pinned, zone sheets and the zones you've walked
5. **Profile**: your stats, your photo history, edit your name and picture, delete a photo
   or the whole account
6. **Every platform**: Android, desktop and web, in portrait, landscape and wide layouts

---

## Screens

The fastest way to see the app is the screencast YouTube video (https://youtu.be/AZdgOrfxRhs).

For every screen on every platform, see the [screen catalogue](docs/screen_catalogue.pdf) (PDF), and the [style sheet](docs/stylesheet.png) for the look.

To get started, here are the key screens:

<table>
    <tr>
        <td align="center" width="25%"><img src="public/screens/01_camera.png" width="180" alt="Camera"/></td>
        <td align="center" width="25%"><img src="public/screens/02_reveal.png" width="180" alt="Reveal"/></td>
        <td align="center" width="25%"><img src="public/screens/03_summary.png" width="180" alt="Summary"/></td>
        <td align="center" width="25%"><img src="public/screens/04_collection.png" width="180" alt="Collection"/></td>
    </tr>
    <tr>
        <td><b>Camera</b>: the phone boxes cats live while you aim.</td>
        <td><b>Reveal</b>: the photo develops into the cat's name.</td>
        <td><b>Summary</b>: where and when, plus a crop of every cat in the photo.</td>
        <td><b>Collection</b>: all campus cats, or only yours, by zone.</td>
    </tr>
    <tr>
        <td align="center"><img src="public/screens/05_cat_page.png" width="180" alt="Cat page"/></td>
        <td align="center"><img src="public/screens/06_map.png" width="180" alt="Map"/></td>
        <td align="center"><img src="public/screens/07_profile.png" width="180" alt="Profile"/></td>
        <td></td>
    </tr>
    <tr>
        <td><b>Cat page</b>: photos, last seen and usual spots.</td>
        <td><b>Map</b>: every cat pinned; tap one for its card.</td>
        <td><b>Profile</b>: your journal, stats and history.</td>
        <td></td>
    </tr>
</table>

<table>
    <tr>
        <td align="center" width="50%"><img src="public/screens/08_landscape.png" width="400" alt="Landscape reveal"/></td>
        <td><b>Landscape</b>: the phone on its side gets a side rail and a two-pane layout.</td>
    </tr>
    <tr>
        <td align="center"><img src="public/screens/09_desktop.png" width="400" alt="Desktop collection"/></td>
        <td><b>Desktop (JVM)</b>: the same app in a window, reflowing as it resizes. Capturing needs a phone.</td>
    </tr>
    <tr>
        <td align="center"><img src="public/screens/10_web.png" width="400" alt="Web cat page"/></td>
        <td><b>Web (Kotlin/Wasm)</b>: the same app in the browser, live at
            <a href="https://campusmews.aryowisanggeni.com">campusmews.aryowisanggeni.com</a>.</td>
    </tr>
</table>

---

## Program Structure

<p align="center">
    <img src="public/architecture.png" alt="Android, desktop and web clients share app/shared; they call the Ktor server, which runs D-FINE-N and DINOv2 and uses PostgreSQL and Cloudflare R2; core is shared by the apps and the server" width="800"/>
</p>

**What runs where.** The three clients share one Compose UI and call the Ktor server over
HTTPS. Only Android runs a model itself (D-FINE-N, for the live boxes). The server finds and
identifies the cats, keeps the data in PostgreSQL and the photos in Cloudflare R2.

**How much is shared.** Kotlin lines per source set:

| Module | Source set | Lines | Runs on |
|---|---|---:|---|
| `app/shared` | `commonMain` | 17,035 | Android, desktop, web |
| `app/shared` | `androidMain` | 730 | Android: camera, on-device detector, location |
| `app/shared` | `jvmMain` | 534 | desktop |
| `app/shared` | `webMain` + `wasmJsMain` + `jsMain` | 377 | browser |
| `app/*App` | entry points | 201 | one per platform |
| `core` | `commonMain` | 1,105 | the apps **and** the server |
| `server` | `main` | 5,577 | JVM |

About **90% of the client code is in `commonMain`**. The platform source sets hold only what
a platform has to do differently (camera, location, sign-in, storage). `core` holds the
models, the API protocol and the rules, so the apps and the server agree on them by
construction. The detection rules in `core`, for example, are used both by the phone's live
detector and by the server.

**Directories:**

1. `app/shared`: the whole client: Compose UI, view models, data, by feature
   (`account`, `capture`, `cat`, `collection`, `map`)
2. `app/androidApp`, `app/desktopApp`, `app/webApp`: thin entry points per platform
3. `core`: shared models, API protocol and rules (detection, geo, map, username)
4. `server`: the Ktor server, by feature, with the identifier, the database and storage
5. `deploy`: the container image script and the production env template
6. `docs`: the screen catalogue and the style sheet
7. `public`: the images in this README

---

## Technology and Frameworks

- **Kotlin Multiplatform + Compose Multiplatform** – one codebase and one UI for Android, desktop (JVM) and web (Kotlin/Wasm, with a JS fallback)
- **Navigation 3, Koin, Coil, CameraX** – client navigation, dependency injection, image loading, the Android camera
- **Ktor** – the server, and the clients' HTTP calls
- **ONNX Runtime** – runs D-FINE-N (detection) on the phone and the server, and DINOv2-large (embeddings) on the server
- **PostgreSQL + pgvector, Exposed, Flyway** – the data and embeddings (Neon in production), database access, migrations
- **Cloudflare R2** – photos and crops
- **Google Cloud Run** – hosts the server, which also serves the web app
- **Spotless (ktlint + Compose Rules), GitHub Actions** – formatting, lint and CI

---

## Program Requirements

- **JDK 21** – to build and run everything
- **Docker** – only for the local PostgreSQL (with pgvector)
- **Android SDK** (and an emulator or a phone on USB) – only for the Android app
- **A modern browser with WebGL 2** – for the web app (Firefox with WebGL 2 turned off shows
  a blank page)

---

## Running the Program

### Try It Without Setup

These use the live server.

- **Web:** open [campusmews.aryowisanggeni.com](https://campusmews.aryowisanggeni.com). On a
  phone browser you can also capture.
- **Android and desktop:** download the APK or the desktop installer (msi, dmg, deb, rpm)
  from the [latest release](https://github.com/Staryo40/CampusMews/releases/latest). The
  installers are unsigned: on macOS right-click → Open, on Windows SmartScreen → More
  info → Run anyway.

Browsing (collection, cat pages, map) needs no account; sign in with Google or GitHub to keep
a journal. The live server only accepts captures made on the ITB campus, so to try the
capture flow from anywhere, run the mock below: it adds demo photos to the camera.

### Run Locally (Mock)

The mock runs the whole stack on your machine with no accounts, keys or models. Sign-in
takes a username only, and the identifier is a stand-in: it recognises the five bundled demo
photos and treats anything else as a new cat. A sample journal is added on first start.
On Windows, use `gradlew.bat` instead of `./gradlew`.

1. Start PostgreSQL. Port 5432 must be free.
```bash
docker compose -p campusmews-mock --env-file .env.mock up -d
```

2. Start the server. It's ready when the log says it is listening on port 8080, with a
   `MOCK_AUTH is on` warning.
```bash
./gradlew :server:runMock
```

3. Start a client:

| Client | Command | Then |
|---|---|---|
| Desktop | `./gradlew :app:desktopApp:run` | connects to `localhost:8080` |
| Web | `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun` | open `http://localhost:8081/?fixedLocation` |
| Web (JS fallback) | `./gradlew :app:webApp:jsBrowserDevelopmentRun` | the same URL, for browsers without Wasm |
| Android | see below | run `androidApp` from Android Studio |

   For Android, add these two lines to `local.properties`, forward the port (again after
   every emulator boot or cable replug), then install:
```properties
campusmews.serverUrl=http://localhost:8080
campusmews.fixedLocation=true
```
```bash
adb reverse tcp:8080 tcp:8080
./gradlew :app:androidApp:installDebug
```

4. Sign in with the username `sample` to get a filled journal, or any other name for a new
   one. `fixedLocation` puts you beside Labtek V on campus, wherever you are.

5. Try a capture: on the camera, pick one of the five demo photos (`siti`, `calico`,
   `look-alike`, `new-cat`, `family`). Each one shows a different outcome.

To stop: stop the server and the client (Ctrl+C), then
```bash
docker compose -p campusmews-mock down
```
Add `-v` to also delete the database, and `rm -rf images` for a fresh sample next time.

### Using the Real Model (Optional)

The detector and embedder are on Hugging Face at
[Staryo40/itbcatproject-identifier](https://huggingface.co/Staryo40/itbcatproject-identifier)
(1.2 GB). Download them into `artifact/` with the Hugging Face CLI, set `IDENTIFIER=ONNX` in `.env.mock` and restart the
server (it needs about 4 GB of free memory):
```bash
hf download Staryo40/itbcatproject-identifier --local-dir artifact
```
The sample cats have stand-in embeddings, so the real model only recognises cats captured
with it. The live server's catalogue was built from photos that aren't public.

For a real deployment (OAuth, R2, Neon), see `.env.example`, `deploy/build-image.sh` and
`deploy/env.prod.example.yaml`.

### Running Tests

```bash
./gradlew :app:shared:jvmTest :core:allTests :server:test
./gradlew spotlessCheck
```
The server tests start PostgreSQL with Testcontainers, so Docker must be running. More
targets: `:app:shared:testAndroidHostTest` and `:app:shared:wasmJsTest`.

---

## How Recognition Works

On Android, D-FINE-N (a small object detector) boxes cats live in the camera, so you know the
shot will work before you take it. The server runs D-FINE-N again on the uploaded photo, crops
every cat and embeds each crop with DINOv2-large. pgvector finds the nearest known cats, and
how far the photo was taken from where each cat has been seen weighs the candidates. The result is a **match** ("It's
Lydia!"), a **suspected** match ("looks like…?") or a **new** cat ("Cat 36 · Labtek V"). The
rules for which boxes count as a cat live in `core`, so the phone and the server apply the
same ones.

---

## Code Conventions

The code follows the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html),
enforced by **ktlint** (`ktlint_official`) plus **Compose Rules**, through Spotless:

```bash
./gradlew spotlessCheck
```

The [Checks](https://github.com/Staryo40/CampusMews/actions/workflows/checks.yml) workflow
runs it on every push, along with the tests (about 12,000 lines of them across the app,
`core` and the server) and the Android, desktop and web builds.

---

## Creator

| **Name**     | Aryo Wisanggeni |
|--------------|-----------------|
| **GitHub**   | [![GitHub](https://img.shields.io/badge/GitHub-@Staryo40-181717?style=flat&logo=github)](https://github.com/Staryo40) |
| **LinkedIn** | [![LinkedIn](https://img.shields.io/badge/LinkedIn-Aryo_Wisanggeni-0A66C2?style=flat&logo=linkedin)](https://www.linkedin.com/in/aryo-wisanggeni-5500b8283) |
| **Website**  | [aryowisanggeni.com](https://aryowisanggeni.com) |

Made for the Kotlin Multiplatform Contest. The story behind it is in [ESSAY.md](ESSAY.md).

---

## License and Credits

CampusMews is licensed under the [Apache License 2.0](LICENSE).

- **D-FINE-N** ([ustc-community/dfine-nano-coco](https://huggingface.co/ustc-community/dfine-nano-coco)),
  Apache 2.0, trained on COCO
- **DINOv2** ([facebook/dinov2-large](https://huggingface.co/facebook/dinov2-large)), Apache 2.0
- **Map data** © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors
- **Fonts**: Fraunces, Gaegu and Zen Maru Gothic, SIL Open Font License 1.1 (see [licenses/OFL.txt](licenses/OFL.txt))
- The cat photos are the creator's own, taken on the ITB Ganesha campus
