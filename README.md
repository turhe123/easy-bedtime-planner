# Bedtime Calculator

Pick a wake-up time to see good bedtimes, or a bedtime to see good wake-up times, based on sleep cycles.

Free · Open source (MIT) · No ads · No trackers · No internet permission

<p align="center">
  <img src="docs/screenshots/01-wake-results.png" width="220" alt="Wake-up time with suggested bedtimes">
  <img src="docs/screenshots/02-bed-results.png" width="220" alt="Bedtime with suggested wake-up times">
  <img src="docs/screenshots/03-how-it-works.png" width="220" alt="How It Works screen">
  <img src="docs/screenshots/04-validation.png" width="220" alt="Fall-asleep input validation">
</p>

## What it does

- Set a wake-up time and see bedtimes for 3, 4, 5 and 6 sleep cycles.
- Set a bedtime and see wake-up times for the same cycle counts. The "Now" button fills in the current time.
- Marks 5 and 6 cycles (7.5 to 9 hours of sleep) as "Recommended".
- Change the chosen time with a picker: buttons move it by 1 hour, 15 minutes or 1 minute, and it wraps past midnight.
- Set the minutes it usually takes you to fall asleep (0 to 60, default 15). The suggested times move with it.
- Remembers your last tab, chosen times and fall-asleep setting between launches.
- Follows your phone's 12- or 24-hour clock setting and light or dark theme. On Android 12 and newer it uses your system colors.

## Install

Download the APK from the [latest release](https://github.com/turhe123/easy-bedtime-planner/releases/latest) and open it on your phone.

- Android will ask you to allow installing from your browser the first time. Allow it, then install.
- To get updates automatically, you can track this repository with [Obtainium](https://obtainium.imranr.dev/).
- Requires Android 8 or newer.

## Why this exists

Many sleep calculator apps, including Sleep Time and Sleep Calculator, show banner and full-screen ads or put basic features behind a premium plan. This app is a free alternative that does the same job without ads or a paywall.

## Privacy

The app requests no internet permission, so the data you enter cannot leave the phone.

It requests no permissions at all. Android's own backup may still copy the app's saved settings to your Google account backup, as it does for most apps.

## Built with AI

This app was written by [Claude Code](https://claude.com/claude-code) inside an automated pipeline, from a plain-English spec, as a clean-room implementation: no code or assets from any other app. Before release it had to pass unit tests, Android Lint and scripted taps, rotation and random-tap tests on Android 8 and Android 16 emulators. It has had less human review than hand-written software, so please [report problems](https://github.com/turhe123/android-apps/issues/new?template=bug.yml).

## Support

If the app helps you, you can [support it on Ko-fi](https://ko-fi.com/leodavidai).

More free apps are at [turhe123.github.io/android-apps](https://turhe123.github.io/android-apps/).

## License

MIT © Or Davidai Bachar

More from the same author: [github.com/turhe123](https://github.com/turhe123)
