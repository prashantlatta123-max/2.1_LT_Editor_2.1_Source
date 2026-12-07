# SAROTECH LT Editor 2.1 — Development Build

**Developer:** Prashant Latta (SAROTECH)  
**Package:** `com.sarotech.lteditor`  
**Minimum Android:** 8.0 (API 26)  
**Target:** Android 14 (API 34)

## Included

### Original-resolution export
- Full-resolution source decode is retained; a separate 1280px preview is used for interactive editing.
- Export uses the original bitmap dimensions and does not intentionally downscale.
- JPEG quality 100 and lossless PNG options.
- Export checks the GPU texture limit and fails visibly rather than silently exporting a reduced image.
- Very large images can still exceed Android heap, GPU texture or render-target limits. This is hardware-dependent; test on the target phone.

### Portrait / bokeh
- 18 optical-style bokeh profiles, including creamy, Biotar/Petzval-style swirl, hexagonal, anamorphic, soap-bubble, cat-eye, petal, oval, dreamy, ring, star and soft-glow variants.
- Independent Bokeh Strength and Swirl Intensity sliders, aperture simulation, highlight intensity, bokeh vibrance, edge refinement, subject relighting and background dimming.
- AI subject segmentation using ML Kit, plus an estimated background depth falloff and adjustable focus plane.
- Vivo/OPPO-inspired styles are generic visual approximations. They are not the manufacturers' proprietary effects or algorithms.

### Looks and presets
- Eight editable Lightroom-inspired looks: Clean Natural, Warm Golden, Cinematic Teal, Moody Matte, Bright Airy, Film Fade, Deep Portrait and Crisp HDR.
- Import Lightroom Camera Raw `.xmp` presets.
- Import DNG files that contain an embedded XMP packet with supported Camera Raw develop settings.
- Export the current supported global adjustments as a Lightroom-style `.xmp` preset.
- Supported mapped XMP fields include exposure, contrast, highlights, shadows, whites, blacks, temperature, tint, saturation, vibrance, texture, clarity, vignette and grain.

### Custom theme
- Accent and main surface color accept HEX `#RRGGBB`.
- Live color swatches update while editing the HEX values; settings persist locally.

## Important limitations

- DNG import here means reading embedded XMP develop metadata as a preset. It does **not** decode a DNG RAW image into an editable photo. DNG files without an embedded XMP packet or without supported develop fields cannot be imported as presets.
- XMP preset conversion maps supported Adobe Camera Raw global sliders to LT Editor controls. Unsupported Lightroom settings, profiles, curves, calibration, masks, lens corrections, local adjustments and proprietary profiles are not converted.
- The AI portrait mask is subject/background segmentation, not a physical ToF/LiDAR depth sensor map. The focus-plane depth falloff is an estimate from image position, not recovered scene geometry.
- Bokeh profiles are approximations inspired by optical and smartphone portrait styles; exact Vivo/OPPO camera algorithms cannot be cloned from their names alone.
- Full-resolution rendering depends on device bitmap heap, GPU texture limits and render-target limits. The app does not silently reduce the export resolution.
- Source was updated and Kotlin-only preset import/export logic was compiled and round-trip tested. A complete Android Gradle/APK build and on-device GPU validation still need to run in GitHub Actions.

## Build

Push to `main` or `master`, or run **Actions → Build LT Editor 2.1 APK → Run workflow**. The workflow uses JDK 17 and Gradle 8.7 and uploads the debug APK as an artifact.
