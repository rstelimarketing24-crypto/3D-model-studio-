package com.example.model

import android.net.Uri
import androidx.annotation.StringRes

enum class StudioTab(val label: String) {
  CREATE("Create"),
  MESH("Mesh & PBR"),
  RIG("Rig & Pose"),
  ANIMATE("Hologram"),
  EXPORT("Export"),
}

enum class CreateSourceMode(val label: String) {
  IMAGE_TO_3D("Image to 3D"),
  TEXT_TO_3D("Text to 3D"),
  IMPORT_GLB("Import GLB"),
}

enum class ReferenceViewSlot(val label: String, val hint: String) {
  FRONT("Front", "Full body standing, facing camera"),
  LEFT("Side", "Left or right full profile"),
  BACK("Back", "Rear outfit & hair detail"),
  RIGHT("Extra", "Optional 4th angle"),
}

enum class TripoStylePreset(val label: String, val apiValue: String?) {
  REALISTIC("Realistic", null),
  STYLIZED("Stylized", "person:person2cartoon"),
  ANIME("Anime", "person:person2cartoon"),
  CLAY("Clay Sculpt", "object:clay"),
  LOW_POLY("Low-Poly", "object:lego"),
}

enum class PoseOption(val label: String, val bridgeValue: String) {
  AUTO("Auto", "auto"),
  A_POSE("A-Pose", "A"),
  T_POSE("T-Pose", "T"),
}

enum class QualityTarget(val label: String, val decimateFactor: Float, val faceLimit: Int) {
  LOW_UNDER_15MB("Low (<15MB)", 0.45f, 12000),
  MEDIUM("Medium", 0.72f, 28000),
  HIGH("High", 1.0f, 50000),
}

enum class RenderMode(val label: String, val bridgeValue: String) {
  PBR("PBR", "pbr"),
  HOLOGRAM("Hologram", "hologram"),
  CLAY("Clay", "clay"),
  WIREFRAME("Wireframe", "wireframe"),
  NORMALS("Normals", "normals"),
}

enum class BackgroundMode(val label: String, val bridgeValue: String) {
  DARK("Obsidian", "dark"),
  HOLO("Holo Dark", "holo"),
  GREY("Studio Grey", "grey"),
  WHITE("White", "white"),
  SKY("Sky", "sky"),
  GREEN("Green Screen", "green"),
}

enum class CameraPreset(val label: String, val bridgeValue: String) {
  RESET("Reset", "reset"),
  FRONT("Front", "front"),
  SIDE("Side", "left"),
  BACK("Back", "back"),
  TOP("Top", "top"),
  ISO("3/4", "iso"),
}

enum class AnimationClipType(val label: String, val bridgeValue: String) {
  IDLE("Idle", "Idle"),
  WALK("Walk", "Walk"),
  RUN("Run", "Run"),
  WAVE("Wave", "Wave"),
  TALK("Talk", "Talk"),
  LOOK("Look", "Look"),
  JUMP("Jump", "Jump"),
  DANCE("Dance", "Dance"),
  STOP("Stop", ""),
}

enum class ExportFormat(val label: String, val ext: String, val mimeType: String) {
  GLB("GLB (Rigged)", "glb", "model/gltf-binary"),
  GLTF("GLTF (JSON)", "gltf", "model/gltf+json"),
  OBJ("OBJ Mesh", "obj", "text/plain"),
  STL("STL 3D Print", "stl", "application/sla"),
}

data class ModelStats(
  val triangles: Int = 0,
  val vertices: Int = 0,
  val meshes: Int = 0,
  val bones: Int = 0,
  val estimatedSizeMb: String = "0.00",
) {
  val isUnder15Mb: Boolean
    get() = (estimatedSizeMb.toFloatOrNull() ?: 0f) < 15.0f
}

data class BoneTransform(
  val xDeg: Float = 0f,
  val yDeg: Float = 0f,
  val zDeg: Float = 0f,
)

sealed interface CloudTaskState {
  data object Idle : CloudTaskState
  data class Running(val message: String, val progress: Int) : CloudTaskState
  data class Success(val message: String) : CloudTaskState
  data class Error(val message: String) : CloudTaskState
}

data class StudioUiState(
  val activeTab: StudioTab = StudioTab.CREATE,
  val isViewportExpanded: Boolean = false,
  val engineReady: Boolean = false,
  val modelName: String = "Nisha_Hologram_Base",
  val characterName: String = "Nisha",
  val characterNotes: String = "Pink traditional college outfit, long wavy dark hair, standing A-pose",
  val modelStats: ModelStats = ModelStats(),

  // Viewport
  val renderMode: RenderMode = RenderMode.PBR,
  val backgroundMode: BackgroundMode = BackgroundMode.DARK,
  val autoRotate: Boolean = true,
  val showGrid: Boolean = true,
  val showBoundingBox: Boolean = false,
  val showSkeleton: Boolean = true,
  val showShadows: Boolean = true,
  val lightIntensity: Float = 2.5f,
  val exposure: Float = 1.05f,

  // Create & Tripo3D
  val createSourceMode: CreateSourceMode = CreateSourceMode.IMAGE_TO_3D,
  val referenceImages: Map<ReferenceViewSlot, Uri> = emptyMap(),
  val textPrompt: String = "Full body portrait of Nisha, young Indian woman in pink traditional college kurti, standing straight in A-pose, clean studio lighting, detailed face",
  val negativePrompt: String = "blurry, cropped, sitting, extra limbs, low resolution",
  val stylePreset: TripoStylePreset = TripoStylePreset.REALISTIC,
  val poseOption: PoseOption = PoseOption.A_POSE,
  val qualityTarget: QualityTarget = QualityTarget.LOW_UNDER_15MB,
  val pbrEnabled: Boolean = true,
  val autoRigOnLoad: Boolean = true,
  val isTripoKeyConfigured: Boolean = false,
  val cloudTaskState: CloudTaskState = CloudTaskState.Idle,

  // Mesh & PBR
  val meshQualitySlider: Float = 1.0f,
  val flatShading: Boolean = false,
  val tintHex: String = "#ffffff",
  val roughness: Float = 0.55f,
  val metalness: Float = 0.10f,
  val emissiveIntensity: Float = 0.0f,
  val holoColorHex: String = "#38bdf8",

  // Rig & Pose
  val riggedPose: String = "A",
  val boneNames: List<String> = listOf(
    "hips", "spine", "chest", "neck", "head",
    "uarmL", "farmL", "handL", "uarmR", "farmR", "handR",
    "thighL", "shinL", "footL", "thighR", "shinR", "footR"
  ),
  val selectedBone: String = "head",
  val boneTransforms: Map<String, BoneTransform> = emptyMap(),

  // Animate & Talking Hologram
  val activeAnimation: AnimationClipType = AnimationClipType.IDLE,
  val animationSpeed: Float = 1.0f,
  val hologramSpeechText: String = "नमस्ते! मैं निशा हूँ। अब मैं चल सकती हूँ, हाथ हिला सकती हूँ और बात भी कर सकती हूँ।",
  val isSpeaking: Boolean = false,
  val ttsReady: Boolean = false,

  // 1000+ Models & Animations Catalog
  val showModelCatalogSheet: Boolean = false,
  val showAnimCatalogSheet: Boolean = false,
  val modelCatalogCategory: ModelCategory? = null,
  val animCatalogCategory: AnimationCategory? = null,
  val modelSearchQuery: String = "",
  val animSearchQuery: String = "",
  val selectedCatalogModelId: String = "mdl_character_1",
  val selectedCatalogAnimId: String = "anm_idle_1",
  val selectedCatalogAnimName: String = "Calm Idle",

  // Export & Guide
  val selectedExportFormat: ExportFormat = ExportFormat.GLB,
  val lastStatusMessage: String? = null,
  val checklistCompleted: Set<Int> = setOf(0, 2, 3),
)
