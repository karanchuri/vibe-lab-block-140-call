# Call Blocker

Android app that blocks incoming calls matching regex rules. The default rule blocks Indian **140-series** numbers, which are commonly used by telemarketers.

![App Screenshot](./demo.png)

**Download the APK:** [v1 APK release](https://github.com/karanchuri/vibe-lab-block-140-call/releases/tag/build)

> **The author takes no responsibility for this app.** Use it entirely at your own risk. Read the [Disclaimer](#disclaimer) before installing.

## Features

- Blocks incoming calls whose numbers match your regex rules
- Default rule: `^(\+91|91|0)?140\d*$`
- Restore the default 140-series rule if you delete it
- Add or remove custom regex rules
- Local log of blocked calls
- Notification when a call is blocked
- Light / dark theme
- Shortcuts to app permission and battery settings

Emergency numbers such as `112`, `100`, `101`, `102`, `108`, and `911` are never blocked.

## Requirements

- Android 10 (API 29) or newer
- Permission to install apps from unknown sources, because this APK is distributed outside the Play Store

## Install

1. Open the [build release](https://github.com/karanchuri/vibe-lab-block-140-call/releases/tag/build).
2. Download `app-release.apk`.
3. On your phone, allow installation from the browser or file manager you used to download the APK.
4. Open the APK and install Call Blocker.
5. Launch the app, read the disclaimer, and grant the requested permissions.
6. If blocking stops after the phone sleeps, open **Ignore Battery Limit** in the app and allow unrestricted battery use for Call Blocker.

Only install APKs from this repository. The author is not responsible for copies obtained elsewhere.

## Permissions

| Permission | Why it is needed |
| --- | --- |
| Phone state | Detect an incoming ringing call |
| Call log | Read the incoming number so it can be matched against your rules |
| Answer phone calls | End a matching incoming call |
| Notifications | Show a notice after a call is blocked |

The app does not send call logs, numbers, or rules to a server. Rules and blocked-call history stay on the device.

## How to use

1. Grant the permissions from the status card.
2. Keep the default 140-series rule, or add your own regex.
3. Incoming numbers are cleaned of spaces, dashes, and brackets, then matched against each rule.
4. A matching call is ended and saved in **Blocked Calls**.

Example custom rule for 160-series numbers:

```text
^(\+91|91|0)?160\d*$
```

A rule must match the **entire** cleaned number.

## Build from source

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Limitations

- Android or the phone manufacturer may hide the incoming number, delay the broadcast, or stop the app in the background.
- Dual-SIM and custom ROM behavior can differ.
- A broad regex can block wanted callers.
- This is a personal side project, not a guaranteed spam filter.

## Disclaimer

**THE AUTHOR TAKES NO RESPONSIBILITY FOR THIS APP.**

Call Blocker is provided free of charge, **"AS IS"** and **"AS AVAILABLE"**, without warranty of any kind, express or implied, including merchantability, fitness for a particular purpose, and noninfringement.

The author, contributors, and distributors are not liable for any missed calls, blocked calls, failed blocks, data loss, device damage, privacy issues, legal issues, or any other loss arising from this app, its source code, or any APK.

You are solely responsible for:

- installing the APK
- granting permissions
- the regex rules you add
- every call that is blocked or not blocked
- complying with the laws that apply to you

This project is independent and is not affiliated with TRAI, the Department of Telecommunications, Google, any phone manufacturer, or any telecom operator. It is not a replacement for official Do Not Disturb or carrier spam controls.

If you do not agree, do not download, install, or use the app.

Full notice: [DISCLAIMER.md](DISCLAIMER.md)
