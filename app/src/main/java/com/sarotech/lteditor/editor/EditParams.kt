package com.sarotech.lteditor.editor

object MaskType {
    const val OFF = 0
    const val RADIAL = 1
    const val LINEAR = 2
    const val SUBJECT = 3
    const val BACKGROUND = 4
}

data class MaskLayer(
    var type: Int = MaskType.OFF,
    var centerX: Float = 0.5f,      // 0.0 to 1.0 (touch draggable)
    var centerY: Float = 0.5f,      // 0.0 to 1.0 (touch draggable)
    var radiusX: Float = 0.30f,     // 0.05 to 0.90 (radial width / linear span)
    var radiusY: Float = 0.30f,     // 0.05 to 0.90 (radial height)
    var angleDeg: Float = 90f,      // 0 to 360 (90 = top-down, 270 = bottom-up)
    var feather: Float = 0.45f,     // 0.05 to 1.0 (softness)
    var invert: Boolean = false,

    // Lightroom Local Color & Light Grading inside this Mask
    var exposure: Float = 0f,       // -1.5 to 1.5
    var contrast: Float = 0f,       // -0.5 to 0.5
    var highlights: Float = 0f,     // -1.0 to 1.0
    var shadows: Float = 0f,        // -1.0 to 1.0
    var warmth: Float = 0f,         // -0.5 to 0.5
    var tint: Float = 0f,           // -0.5 to 0.5
    var saturation: Float = 0f,     // -1.0 to 1.0
    var clarity: Float = 0f         // 0.0 to 1.0
) {
    fun resetAdjustments() {
        exposure = 0f; contrast = 0f; highlights = 0f; shadows = 0f
        warmth = 0f; tint = 0f; saturation = 0f; clarity = 0f
    }

    fun resetAll() {
        type = MaskType.OFF
        centerX = 0.5f; centerY = 0.5f
        radiusX = 0.30f; radiusY = 0.30f
        angleDeg = 90f; feather = 0.45f
        invert = false
        resetAdjustments()
    }
}

data class EditParams(
    // GCam HDR+ & Snapseed Ambiance
    var gcamHdr: Float = 0f,
    var ambiance: Float = 0f,

    // Light Controls
    var exposure: Float = 0f,
    var contrast: Float = 0f,
    var highlights: Float = 0f,
    var shadows: Float = 0f,
    var whites: Float = 0f,
    var blacks: Float = 0f,

    // Color Controls
    var warmth: Float = 0f,
    var tint: Float = 0f,
    var saturation: Float = 0f,
    var vibrance: Float = 0f,

    // Details & Film
    var popStructure: Float = 0f,
    var vignette: Float = 0f,
    var grain: Float = 0f,

    // Enhanced Pro DSLR Portrait Engine
    var portraitEnabled: Boolean = false,
    var apertureFStop: Float = 1.8f,    // f/1.2 (ultra creamy) to f/16.0 (subtle)
    var bokehShape: Int = 0,            // 0=Creamy, 1=Swirly, 2=Hex, 3=Anamorphic, 4=SoapBubble, 5=CatEye, 6=Petal, 7=Oval, 8=Dreamy, 9=Vintage Swirl
    var bokehStrength: Float = 1.0f,   // independent background blur intensity
    var swirlAmount: Float = 0.85f,    // Biotar swirl intensity
    var bokehHighlight: Float = 0.45f,  // DSLR specular bokeh balls
    var bokehVibrance: Float = 0.15f,   // Richer background bokeh colors
    var edgeRefine: Float = 0.72f,      // Multi-scale edge-to-edge bilateral refinement
    var depthFalloff: Float = 0.55f,    // Realistic progressive lens depth falloff
    var depthFocusY: Float = 0.50f,     // Estimated focus plane along image vertical axis
    var subjectRelight: Float = 0.08f,  // Studio face/subject pop light (-0.4 to 0.5)
    var bgDimming: Float = 0.08f,       // Subtle background darkening (0.0 to 0.55)
    var invertFocus: Boolean = false,

    // Lightroom Offline Manual Masking (3 Independent Layers)
    var masks: List<MaskLayer> = listOf(MaskLayer(), MaskLayer(), MaskLayer()),
    var activeMaskIndex: Int = 0,
    var showMaskOverlay: Boolean = false,

    // Geometry
    var rotationDegrees: Int = 0,
    var flipHorizontal: Boolean = false
) {
    fun deepCopy(): EditParams = copy(
        masks = masks.map { it.copy() }
    )

    fun applyGCamAutoPreset() {
        gcamHdr = 0.65f
        ambiance = 0.22f
        shadows = 0.24f
        highlights = -0.22f
        contrast = 0.12f
        vibrance = 0.18f
        popStructure = 0.26f
    }

    fun applyProPortraitPreset() {
        portraitEnabled = true
        apertureFStop = 1.6f
        bokehShape = 0
        bokehStrength = 1.0f; swirlAmount = 0.85f
        bokehHighlight = 0.55f
        bokehVibrance = 0.20f
        edgeRefine = 0.78f
        depthFalloff = 0.60f
        subjectRelight = 0.14f
        bgDimming = 0.15f
    }


    fun applyLook(index: Int) {
        // Eight original Lightroom-inspired looks; all remain fully editable.
        reset()
        when (index) {
            0 -> { // Clean Natural
                exposure = 0.10f; highlights = -0.22f; shadows = 0.20f
                contrast = 0.06f; vibrance = 0.12f; saturation = -0.02f
            }
            1 -> { // Warm Golden
                warmth = 0.24f; tint = 0.03f; highlights = -0.18f
                shadows = 0.12f; vibrance = 0.22f; contrast = 0.08f
            }
            2 -> { // Cinematic Teal
                warmth = -0.12f; tint = -0.04f; contrast = 0.24f
                shadows = -0.08f; vibrance = 0.18f; vignette = 0.22f
            }
            3 -> { // Moody Matte
                exposure = -0.12f; contrast = 0.18f; blacks = 0.18f
                shadows = 0.10f; saturation = -0.16f; vignette = 0.28f
            }
            4 -> { // Bright Airy
                exposure = 0.28f; highlights = -0.14f; shadows = 0.30f
                contrast = -0.10f; vibrance = 0.08f
            }
            5 -> { // Film Fade
                contrast = -0.08f; blacks = 0.24f; warmth = 0.08f
                saturation = -0.12f; grain = 0.18f; vignette = 0.12f
            }
            6 -> { // Deep Portrait
                contrast = 0.18f; shadows = 0.12f; vibrance = 0.16f
                warmth = 0.06f; popStructure = 0.12f; vignette = 0.18f
            }
            7 -> { // Crisp HDR
                gcamHdr = 0.42f; highlights = -0.28f; shadows = 0.30f
                whites = 0.10f; blacks = -0.08f; vibrance = 0.14f
                popStructure = 0.20f
            }
        }
    }

    fun reset() {
        gcamHdr = 0f; ambiance = 0f; exposure = 0f; contrast = 0f
        highlights = 0f; shadows = 0f; whites = 0f; blacks = 0f
        warmth = 0f; tint = 0f; saturation = 0f; vibrance = 0f
        popStructure = 0f; vignette = 0f; grain = 0f
        portraitEnabled = false; apertureFStop = 1.8f; bokehShape = 0
        bokehStrength = 1.0f; swirlAmount = 0.85f
        bokehHighlight = 0.45f; bokehVibrance = 0.15f; edgeRefine = 0.72f
        depthFalloff = 0.55f; depthFocusY = 0.50f; subjectRelight = 0.08f; bgDimming = 0.08f
        invertFocus = false
        masks.forEach { it.resetAll() }
        activeMaskIndex = 0
        showMaskOverlay = false
        rotationDegrees = 0
        flipHorizontal = false
    }
}
