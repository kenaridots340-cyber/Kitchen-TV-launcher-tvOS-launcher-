# Kitchen TV Launcher — tvOS Edition

This is the Kitchen TV launcher project. The Android app wraps its own local tvOS-inspired interface in WebView. It is maintained separately from the Kids Zone project.

## Interface
The home screen has seven remote-friendly sections: Favorites, Streaming Apps, Live TV & Channels, Kids & Family, Games & Apps, Continue Watching, and Recently Added. It uses a dark blue/purple neon palette and a custom tvOS-style launcher icon.

## Build
The GitHub Actions workflow **Build and attach ZIP + 2 APKs** builds a universal debug APK, an ARM64 debug APK, and a source ZIP. It attaches the outputs to the GitHub Release tagged `Beta1`.

The APKs are debug-signed test builds for local testing, not production-signed packages.

## Fire TV notes
The Android package declares HOME and Leanback launcher intents. Fire OS may still keep the stock launcher as the system default, and some Fire TV models or firmware may restrict third-party home-screen replacement. Installing this APK does not root, jailbreak, or replace Fire OS.

The Android app loads the bundled local `app/src/main/assets/index.html`; it does not need GitHub Pages to display the launcher. Most app tiles are visual shortcuts in this interface; a tile does not automatically install or launch a service unless a package or app destination is wired into the project.
