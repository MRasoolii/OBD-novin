# OBD Novin

**Smart Vehicle Diagnostics**  
Persian: عیب‌یاب هوشمند خودرو

A Kotlin and Jetpack Compose Android application starter for connecting to ELM327-compatible OBD-II adapters over Bluetooth Classic and BLE.

## Current status

This repository currently contains the starter application structure and UI scaffolding. It is not yet a complete diagnostic tool. Actual ELM327 command exchange, live PID polling, DTC reading/clearing, and manufacturer-specific module diagnostics still need implementation and testing.

## Features in the starter

- Kotlin + Jetpack Compose
- Teal Harmony visual theme
- English and Persian UI toggle
- Light, dark, and system theme options
- Bluetooth Classic and BLE discovery scaffolding
- Home, connection, live data, fault codes, modules, and settings screens

## Important hardware note

A basic ELM327 adapter generally supports standard OBD-II powertrain/emissions diagnostics. Access to ABS, SRS/airbag, transmission, BCM, TPMS, EPS, and other manufacturer-specific modules depends on the vehicle, adapter hardware, and protocol support. The app must report unsupported modules honestly rather than presenting fabricated scan results.

## Build

Open this project in a recent Android Studio version with Android SDK installed, then allow Gradle sync. Build the `app` module.

## Application identity

- App name: OBD Novin
- Subtitle: Smart Vehicle Diagnostics
- Package: `com.mrasooli.obddiagnosticpro`
