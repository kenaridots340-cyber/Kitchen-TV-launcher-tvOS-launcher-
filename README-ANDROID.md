# Kitchen TV Launcher — tvOS Edition

This repository contains the web launcher and an Android TV/WebView wrapper.

## Build
The GitHub Actions workflow **Build and attach ZIP + APK** builds a debug-signed APK and a project ZIP, then attaches both to the selected GitHub Release.

The APK is a test build signed with Android's standard debug key. It is suitable for local installation/testing, not production distribution.

## Fire TV notes
The Android package registers HOME and Leanback launcher intents. Fire OS may still keep the stock launcher as the system default, and some Fire TV models/firmware may restrict third-party home-screen replacement. Installing this APK does not root or jailbreak the television and does not bypass those restrictions.

The app loads the hosted launcher page from GitHub Pages. Enable GitHub Pages for the repository (Settings → Pages → Deploy from branch → main / root) before installing if the hosted page is not already live.
