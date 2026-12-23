# Mlingui

Mlingui is an Android customization app scaffold targeting AOSP-family devices.

## Current implementation
- Dashboard with five selectable animated gradient live-wallpaper styles.
- Live wallpaper uses Android's standard WallpaperService and Android's live-wallpaper picker.
- About screen.
- Icon-pack and widget sections are marked in development; they are not implemented yet.

## Wallpaper source note
The supplied 00_CMFdynamic.zip collection contains five 1220x2656, 60 fps, HEVC Main 10 clips. The current app build uses a lightweight procedural gradient renderer instead of bundling those OEM clips. This avoids assuming every AOSP device can decode the source's 10-bit HEVC profile. The original clips still need a compatibility conversion and packaging pass before they can be used as the actual wallpaper media.

## Build
GitHub Actions runs gradle assembleDebug and publishes output/mlingui.apk as the mlingui-apk artifact.