# Nexora Support — Android app

A lightweight Android wrapper around the Nexora Support Hub (https://desk.ominigrowth.com),
so the team can manage students, clients, tickets and site access from a phone.

## Download
Grab the latest **Nexora-Support.apk** from the [Releases](../../releases) page
(or from the newest run under the **Actions** tab → build artifacts).

## How it builds
Every push to `main` triggers GitHub Actions, which builds a debug APK and attaches it
to a new Release automatically — no local machine needed.

## Configure
The app opens `https://desk.ominigrowth.com/`. To change it, edit `HOME` in
`app/src/main/java/com/nexora/support/MainActivity.java`.
