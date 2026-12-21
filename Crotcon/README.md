# Crotcon

Android icon pack project based on the supplied Xiaomi `.mrc` theme.

## Project layout
- `app/`: CandyBar-powered icon-pack dashboard.
- `app/src/main/res/xml/appfilter.xml`: launcher package/component mappings.
- `app/src/main/res/drawable-nodpi/`: converted icon PNG resources (being imported from the MRC archive).

## Build
```bash
gradle -p Crotcon assembleDebug
```

Debug APK output:
`Crotcon/app/build/outputs/apk/debug/app-debug.apk`

## Base
Uses the community-maintained CandyBar dashboard library by zixpo. See https://github.com/zixpo/candybar and its Apache-2.0 license. The Xiaomi theme artwork remains subject to its original creator's rights; do not redistribute it unless you have permission.
