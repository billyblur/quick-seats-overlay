# Building it yourself

You don't need this to use the app. The ready file is under [Releases](../../releases).

This is for making the package from the code. You need JDK 17, the Android SDK (platform 30, `aapt`, `zipalign`) and [D8](https://developer.android.com/tools/d8).

```sh
ANDROID_JAR=/path/to/android-30/android.jar D8_JAR=/path/to/d8.jar ./build.sh
```

The package and a ready USB zip end up in `dist/`. Without `KEYSTORE`, `KEY_ALIAS` and `KEY_PASS` it signs with a throwaway key.
