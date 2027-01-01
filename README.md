<div align="center">

<br/>

<img src="assets/logo.svg" alt="Personal Trove icon" width="168" />

# Personal Trove

### Catálogo móvil offline-first de GitHub Starred Lists sincronizado vía API

<br/>

[![Release](https://img.shields.io/github/v/release/HectorZaGa/PersonalTroveApp?style=for-the-badge&label=Versi%C3%B3n&color=38BDF8&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest)
[![Descargas](https://img.shields.io/github/downloads/HectorZaGa/PersonalTroveApp/total?style=for-the-badge&label=Descargas&color=0284C7&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0d1117)](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest)
[![Licencia](https://img.shields.io/badge/Licencia-GPL--3.0-blue?style=for-the-badge&labelColor=0d1117)](LICENSE)

<br/>

[**Características**](#caracteristicas) · [**Licencia**](#licencia) · [**Descarga**](#descarga)

<br/>

</div>

> [!NOTE]
> Repositorio público de distribución de releases y actualizaciones OTA de **Personal Trove** para Android.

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
- **GitHub API + PAT cifrado** — soporta repositorios privados con `Authorization: Bearer`, Fine-Grained PAT cifrado con **AES-256-GCM en Android Keystore** y caché condicional `ETag` (`304 Not Modified`).
- **Auto-sync en segundo plano** — `WorkManager` configurable cada 6h / 12h / 24h con restricción opcional de solo Wi-Fi.

#### Diseño Material 3 y OTA
- **Base Material Design** — modo Oscuro por defecto, Claro, Sistema, Negro Puro OLED, Material You dinámico y acentos con contraste WCAG.
- **Actualizaciones OTA vía GitHub Releases** — consulta el ID numérico inmutable (`1518772951`), selecciona el APK exacto según el ABI del dispositivo e instala vía `FileProvider`.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="descarga"></a>Descarga</h1>

<a href="https://github.com/HectorZaGa/PersonalTroveApp/releases/latest" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/supported/android/cozy.svg" alt="Disponible en Android" height="56" /></a>

<br/>

Descarga el último APK firmado (`arm64-v8a`, `armeabi-v7a`, `x86_64` o universal) desde la página de [Releases](https://github.com/HectorZaGa/PersonalTroveApp/releases/latest).

Para la instalación manual (*sideload*) o actualizaciones OTA, habilita **"Instalar aplicaciones desconocidas"** en Android cuando el sistema lo solicite.

</div>

---

<div align="center">

<h1><a id="licencia"></a>Licencia</h1>

</div>

Copyright © 2027 **HectorZaGa**.

Este proyecto se distribuye bajo la licencia **GNU General Public License v3.0 (GPL-3.0)**. Consulta el archivo [`LICENSE`](LICENSE) para los términos completos y [`NOTICE`](NOTICE) para las atribuciones de librerías de terceros.
