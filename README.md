# GrayscaleReels

An Android app that turns your screen grayscale when Instagram is open. I made this because Reels is way less addictive without color.

<img src="screenshots/Screenshot_20260813-013022.png" width="300">
<img src="screenshots/Screenshot_20260813-013043.png" width="300">

## How it works

Uses an Accessibility Service to detect when Instagram is in the foreground and flips on Android's built-in grayscale mode (same one Bedtime Mode uses). Turns back to color when you leave.

## Setup

1. Clone the repo and open it in Android Studio.

2. Build and install the app on your phone.

3. Go to Settings > Accessibility > GrayscaleReels and turn it on.

4. Run this command once from a terminal with adb set up:
   ```
   adb shell pm grant com.grayscalereels.app android.permission.WRITE_SECURE_SETTINGS
   ```
5.Open the app, there's a switch to turn the whole thing on/off whenever you want.

## Notes

Right now it goes grayscale for all of Instagram, not just the Reels tab specifically. Detecting Reels alone would mean digging into Instagram's UI to find the right elements, which could be a later update.

Took a few tries to get switching apps to feel smooth instead of flickery, ended up adding a short delay before it actually toggles.
