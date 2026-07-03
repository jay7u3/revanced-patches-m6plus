# M6+ — ReVanced Patches

Patches [ReVanced](https://revanced.app/) pour supprimer les publicités de l'application **M6+** (`fr.m6.m6replay`).

Vérifiés sur la version **5.104.14** (versionCode 1696).

## 🧩 Patches inclus

| Patch | Effet |
|---|---|
| `Disable video ads` | Désactive les publicités vidéo pré-roll et mid-roll (replay et direct) |
| `Hide display ads` | Masque les bannières image (LBanner) affichées pendant la lecture |

## 📋 Prérequis

- JDK 17+
- [Android SDK](https://developer.android.com/studio) (variable d'environnement `ANDROID_HOME`, ou un fichier `local.properties` à la racine avec `sdk.dir=/chemin/vers/le/sdk`)
- Un APK de M6+ correspondant à la version ci-dessus (par exemple depuis [APKMirror](https://www.apkmirror.com/))
- [revanced-cli](https://github.com/ReVanced/revanced-cli) — utilisez une version compatible avec la version de `revanced-patcher` fixée dans [gradle/libs.versions.toml](gradle/libs.versions.toml) (actuellement `21.0.0`, ce qui correspond à **revanced-cli v5.0.0**)
- [ADB](https://developer.android.com/tools/adb) pour installer l'APK patché sur un appareil
- (Optionnel) [APKEditor](https://github.com/REAndroid/APKEditor) si l'APK téléchargé est fourni sous forme de splits (`.apkm`/`.xapk`)

## 🔨 1. Construire le bundle de patches

```sh
./gradlew :patches:buildAndroid
```

Le fichier de patches est généré dans `patches/build/libs/patches-<version>.rvp`.

## 📦 2. Préparer l'APK à patcher

Si le fichier téléchargé est un bundle de splits (`.apkm`/`.xapk`), il faut d'abord fusionner le `base.apk` avec le split d'architecture et le split de densité correspondant à l'appareil cible, car `revanced-cli` ne patche qu'un seul APK à la fois :

```sh
mkdir splits && cd splits
unzip -j m6replay.apkm base.apk split_config.arm64_v8a.apk split_config.xxhdpi.apk
java -jar APKEditor.jar m -i . -o ../m6plus-merged.apk
```

Adaptez l'architecture (`arm64_v8a`, `armeabi_v7a`, `x86`, `x86_64`) et la densité (`ldpi` à `xxxhdpi`) à l'appareil visé. Si l'APK téléchargé est déjà un fichier unique (non-split), cette étape n'est pas nécessaire.

## 🩹 3. Appliquer les patches

```sh
java -jar revanced-cli.jar patch \
  -p patches/build/libs/patches-<version>.rvp \
  -o m6plus-patched.apk \
  m6plus-merged.apk
```

`revanced-cli` génère (ou réutilise) un keystore local pour signer l'APK patché. Conservez-le si vous comptez mettre à jour l'APK plus tard, afin de garder la même signature.

## 📲 4. Installer sur l'appareil

```sh
adb install m6plus-patched.apk
```

Si l'application officielle M6+ est déjà installée, désinstallez-la d'abord — elle n'a pas la même signature que l'APK patché :

```sh
adb uninstall fr.m6.m6replay
```

Sur les téléphones **Xiaomi / MIUI**, en plus du débogage USB, activez aussi **Options pour les développeurs → Installation via USB**, sinon l'installation échoue avec `INSTALL_FAILED_USER_RESTRICTED`.

## 📜 Licence

Ce projet est sous licence GPLv3. Voir le fichier [LICENSE](LICENSE) pour plus de détails.
[tl;dr](https://www.tldrlegal.com/license/gnu-general-public-license-v3-gpl-3) : vous pouvez copier, distribuer et
modifier ce projet tant que les changements sont documentés dans les fichiers sources. Toute modification doit
également être publiée sous GPL, avec les instructions de build et d'installation.
