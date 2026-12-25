# Signing

Every build that leaves this repository is signed with one key, so a new version always
installs over the previous one. Two different keys make Android refuse the update with
"the package conflicts with an existing package".

- Keystore: `photobeat-release.jks`, alias `photobeat`, RSA 4096, valid until 2054.
- Certificate SHA-256:

```
20:B3:ED:54:B9:CC:33:BB:40:FD:34:60:B1:E3:B9:DE:E1:15:28:AC:02:5D:73:FE:9F:E8:4A:E2:59:E2:26:16
```

## Where the key lives

The keystore and its two passwords are not in this repository and never were part of a
commit here. GitHub Actions gets them from three repository secrets:

| Secret | What it is |
| --- | --- |
| `PB_KEYSTORE_HEX_1` … `PB_KEYSTORE_HEX_4` | `photobeat-release.jks` in hex, in four equal parts |
| `PHOTOBEAT_STORE_PASSWORD` | the keystore password |
| `PHOTOBEAT_KEY_PASSWORD` | the key password |

The keystore is split into four hex chunks: one secret holding a whole keystore comes back
empty at run time, so the chunks are concatenated and decoded to a temporary file at the start
of every job, and `keytool` proves the result before anything is built.

Each job writes the keystore into a temporary file and exports `PHOTOBEAT_KEYSTORE_FILE`, so
`app/build.gradle.kts` reads the key from the environment instead of the working tree.
`photobeat.keyAlias` stays in `gradle.properties`: an alias is not a secret.

On a machine of your own, put `photobeat-release.jks` in the repository root (or in
`keystore/`) and set `photobeat.storePassword` and `photobeat.keyPassword` in
`~/.gradle/gradle.properties`, never in the project.

The only other copy of the key is the offline backup. Losing it means no future version can
install over an existing PhotoBeat.

## The key is proven on every run

`app/build.gradle.kts` points both the `debug` and the `release` build types at this key, so a
debug APK handed to a person updates over the release one and the other way round. If no
keystore is available the build falls back to the local debug key; that APK is only for a
machine that has never installed PhotoBeat.

CI reads the certificate out of the built APK and fails the run when it is not the fingerprint
above, so a build signed with anything else cannot leave the repository:

```
APKSIGNER=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)/apksigner
"$APKSIGNER" verify --print-certs app-debug.apk
```

The old builds before 0.2.0 were signed with a throwaway debug key that no longer exists, so a
phone that still has one of them has to uninstall it once. From 0.2.0 on, updates install
normally.
