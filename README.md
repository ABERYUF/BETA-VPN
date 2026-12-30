# NPV VLESS Android App

## How to build your APK on GitHub (No PC needed)
1. Unzip this folder and upload all files to a new GitHub repository.
2. Go to the **Actions** tab on GitHub.
3. Click the **Build Android APK** workflow run.
4. Download **npv-vless-debug-apk** from the Artifacts section and install it on your phone.

## Next step (Android Studio)
To enable full Xray tunneling, place `libv2ray.aar` (from `2dust/AndroidLibXrayLite` releases) inside `app/libs/` and uncomment the `Libv2ray` initialization in `VlessVpnService.kt`.
