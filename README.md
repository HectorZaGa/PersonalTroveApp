<div align="center">

<br/>

<img src="assets/logo.svg" alt="Personal Trove icon" width="168" />

# Personal Trove

### Catálogo móvil offline-first de GitHub Starred Lists sincronizado vía API

<br/>

[![Release](https://img.shields.io/github/v/release/HectorZaGa/PersonalTroveApp?style=for-the-badge&label=Versi%C3%B3n&color=38BDF8&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/HectorZaGa/PersonalTroveApp-Dev/release.yml?branch=main&style=for-the-badge&label=Release%20APK&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp-Dev/actions/workflows/release.yml)
[![Descargas](https://img.shields.io/github/downloads/HectorZaGa/PersonalTroveApp/total?style=for-the-badge&label=Descargas&color=0284C7&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest)

<br/>

[**Descarga**](#descarga) · [**Características**](#caracteristicas) · [**Compilación**](#compilacion) · [**Releases**](#releases)

<br/>

</div>

> [!NOTE]
> Personal Trove funciona 100 % offline con caché local y sincroniza `starred-lists/data.json` desde GitHub usando un **Fine-Grained PAT** de solo lectura (`Contents: Read`) cifrado con **AES-256-GCM en Android Keystore**.

---

<div align="center">

<h1><a id="caracteristicas"></a>Características</h1>

<table>
  <tr>
    <td width="50%" valign="top">

#### Exploración y Búsqueda
- **Búsqueda flexible** — ignora acentos, unifica separadores y soporta tokens múltiples y búsqueda compacta.
- **Filtros combinables** — selector de colecciones y panel colapsable para filtrar por alternativas comerciales o etiquetas de función.

#### Directorios Dedicados
- **Colecciones** — vista completa de las categorías con emoji, descripción y contador.
- **Alternativas Open Source** — índice buscable por software comercial (Photoshop, Notion, Acrobat, Spotify, etc.).

    </td>
    <td width="50%" valign="top">

#### Sincronización Segura
- **GitHub API + PAT cifrado** — soporta repositorios privados con `Authorization: Bearer` y caché condicional `ETag` (`304 Not Modified`).
- **Auto-sync en segundo plano** — `WorkManager` configurable cada 6h / 12h / 24h con restricción opcional de solo Wi-Fi.

#### Diseño Material 3
- **Base Material Design** — modo Oscuro por defecto, Claro, Sistema, Negro Puro OLED, Material You dinámico y acentos con contraste WCAG.
- **Actualizador integrado** — detecta nuevos APKs por ABI en GitHub Releases y los instala vía `FileProvider`.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="descarga"></a>Descarga</h1>

[![Descargar APK](https://img.shields.io/github/v/release/HectorZaGa/PersonalTroveApp?style=for-the-badge&label=Descargar%20APK&color=38BDF8&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest)

Descarga el APK correspondiente a tu arquitectura (`arm64-v8a` para la mayoría de teléfonos modernos, o el APK universal) desde [Releases](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest).

</div>

---

<div align="center">

<h1><a id="compilacion"></a>Compilación</h1>

</div>

Requisitos: **JDK 17 / 21** y **Android SDK (API 35)**.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Los APKs compilados se generan en `app/build/outputs/apk/debug/` (`PersonalTrove-<version>-<abi>-debug.apk` y universal).

---

<div align="center">

<h1><a id="releases"></a>Releases y Firma</h1>

</div>

El versionado SemVer, los tags `vX.Y.Z`, la firma de APKs y la publicación en `HectorZaGa/PersonalTroveApp` se gestionan mediante GitHub Actions (`.github/workflows/release.yml` invocando `Frankie-Development/workflows/.github/workflows/android-release.yml@main` con pipeline de 4 etapas y respaldo local). El repositorio utiliza `.githooks/post-commit` (`core.hooksPath = .githooks`) para excluir el hook global local.

Secrets requeridos en el repositorio privado de código:
`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` y `RELEASES_REPO_TOKEN`.
