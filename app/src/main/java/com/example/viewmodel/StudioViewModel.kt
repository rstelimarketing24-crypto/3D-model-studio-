package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.TripoApiClient
import com.example.data.TripoCreateTaskRequest
import com.example.data.TripoFileSpec
import com.example.model.AnimationCatalogEntry
import com.example.model.AnimationCategory
import com.example.model.AnimationClipType
import com.example.model.BackgroundMode
import com.example.model.BoneTransform
import com.example.model.CameraPreset
import com.example.model.CloudTaskState
import com.example.model.CreateSourceMode
import com.example.model.ExportFormat
import com.example.model.ModelCatalogEntry
import com.example.model.ModelCategory
import com.example.model.ModelStats
import com.example.model.PoseOption
import com.example.model.QualityTarget
import com.example.model.ReferenceViewSlot
import com.example.model.RenderMode
import com.example.model.StudioTab
import com.example.model.StudioUiState
import com.example.model.TripoStylePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import java.io.File
import java.util.Locale

class StudioViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

  private val _uiState = MutableStateFlow(
    StudioUiState(
      isTripoKeyConfigured = isTripoApiKeyValid()
    )
  )
  val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

  private var webViewRef: WebView? = null
  private var tts: TextToSpeech? = null
  private var pendingShareAfterExport = false
  private var pendingSaveUri: Uri? = null

  init {
    tts = TextToSpeech(application, this)
  }

  private fun isTripoApiKeyValid(): Boolean {
    val key = BuildConfig.TRIPO_API_KEY
    return key.isNotBlank() && key != "MY_TRIPO_API_KEY"
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val hiLocale = Locale.forLanguageTag("hi-IN")
      val res = tts?.setLanguage(hiLocale)
      if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
        tts?.setLanguage(Locale.US)
      }
      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          viewModelScope.launch(Dispatchers.Main) {
            _uiState.update { it.copy(isSpeaking = true) }
            evalJs("window.StudioBridge && window.StudioBridge.setTalkingState(true, 0.85);")
          }
        }

        override fun onDone(utteranceId: String?) {
          viewModelScope.launch(Dispatchers.Main) {
            _uiState.update { it.copy(isSpeaking = false) }
            evalJs("window.StudioBridge && window.StudioBridge.setTalkingState(false, 0);")
          }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          onDone(utteranceId)
        }
      })
      _uiState.update { it.copy(ttsReady = true) }
    }
  }

  fun attachWebView(webView: WebView) {
    webViewRef = webView
  }

  private fun evalJs(script: String) {
    val wv = webViewRef ?: return
    wv.post { wv.evaluateJavascript(script, null) }
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun toggleViewportExpanded() {
    _uiState.update { it.copy(isViewportExpanded = !it.isViewportExpanded) }
  }

  fun setCreateSourceMode(mode: CreateSourceMode) {
    _uiState.update { it.copy(createSourceMode = mode) }
  }

  fun setReferenceImage(slot: ReferenceViewSlot, uri: Uri?) {
    _uiState.update { state ->
      val updated = state.referenceImages.toMutableMap()
      if (uri == null) updated.remove(slot) else updated[slot] = uri
      state.copy(referenceImages = updated)
    }
  }

  fun setMultipleReferenceImages(uris: List<Uri>) {
    val slots = listOf(ReferenceViewSlot.FRONT, ReferenceViewSlot.LEFT, ReferenceViewSlot.BACK, ReferenceViewSlot.RIGHT)
    _uiState.update { state ->
      val updated = state.referenceImages.toMutableMap()
      uris.take(4).forEachIndexed { idx, uri ->
        updated[slots[idx]] = uri
      }
      state.copy(referenceImages = updated)
    }
  }

  fun clearReferenceImages() {
    _uiState.update { it.copy(referenceImages = emptyMap()) }
  }

  fun updateTextPrompt(prompt: String) {
    _uiState.update { it.copy(textPrompt = prompt) }
  }

  fun updateNegativePrompt(neg: String) {
    _uiState.update { it.copy(negativePrompt = neg) }
  }

  fun setStylePreset(preset: TripoStylePreset) {
    _uiState.update { it.copy(stylePreset = preset) }
  }

  fun setPoseOption(pose: PoseOption) {
    _uiState.update { it.copy(poseOption = pose) }
  }

  fun setQualityTarget(target: QualityTarget) {
    _uiState.update { it.copy(qualityTarget = target) }
  }

  fun setPbrEnabled(enabled: Boolean) {
    _uiState.update { it.copy(pbrEnabled = enabled) }
  }

  fun setAutoRigOnLoad(enabled: Boolean) {
    _uiState.update { it.copy(autoRigOnLoad = enabled) }
  }

  fun updateCharacterName(name: String) {
    _uiState.update { it.copy(characterName = name) }
  }

  fun updateCharacterNotes(notes: String) {
    _uiState.update { it.copy(characterNotes = notes) }
  }

  fun loadProceduralCharacter(presetName: String) {
    val autoRig = _uiState.value.autoRigOnLoad
    _uiState.update { it.copy(modelName = presetName, lastStatusMessage = "Loaded $presetName in 3D Studio") }
    evalJs("window.StudioBridge && window.StudioBridge.loadProceduralCharacter('$presetName', $autoRig);")
  }

  fun openModelCatalog(category: ModelCategory? = null) {
    _uiState.update { it.copy(showModelCatalogSheet = true, modelCatalogCategory = category) }
  }

  fun closeModelCatalog() {
    _uiState.update { it.copy(showModelCatalogSheet = false) }
  }

  fun setModelCatalogCategory(category: ModelCategory?) {
    _uiState.update { it.copy(modelCatalogCategory = category) }
  }

  fun setModelSearchQuery(query: String) {
    _uiState.update { it.copy(modelSearchQuery = query) }
  }

  fun loadCatalogModel(entry: ModelCatalogEntry) {
    val autoRig = _uiState.value.autoRigOnLoad
    val safeName = entry.name.replace("'", "")
    _uiState.update {
      it.copy(
        modelName = entry.name,
        characterName = entry.name.substringBefore(" "),
        selectedCatalogModelId = entry.id,
        showModelCatalogSheet = false,
        lastStatusMessage = "Loaded ${entry.name} (${entry.category.label})"
      )
    }
    evalJs(
      "window.StudioBridge && window.StudioBridge.loadCatalogModel('${entry.id}', '${entry.category.bridgeKey}', '${entry.subType}', '$safeName', ${entry.seed}, $autoRig);"
    )
  }

  fun openAnimCatalog(category: AnimationCategory? = null) {
    _uiState.update { it.copy(showAnimCatalogSheet = true, animCatalogCategory = category) }
  }

  fun closeAnimCatalog() {
    _uiState.update { it.copy(showAnimCatalogSheet = false) }
  }

  fun setAnimCatalogCategory(category: AnimationCategory?) {
    _uiState.update { it.copy(animCatalogCategory = category) }
  }

  fun setAnimSearchQuery(query: String) {
    _uiState.update { it.copy(animSearchQuery = query) }
  }

  fun playCatalogAnimation(entry: AnimationCatalogEntry) {
    val safeName = entry.name.replace("'", "")
    _uiState.update {
      it.copy(
        selectedCatalogAnimId = entry.id,
        selectedCatalogAnimName = entry.name,
        showAnimCatalogSheet = false,
        lastStatusMessage = "Playing ${entry.name} (${entry.category.label})"
      )
    }
    evalJs(
      "window.StudioBridge && window.StudioBridge.playCatalogAnimation('${entry.id}', '${entry.category.familyKey}', '${entry.motionFamily}', '$safeName', ${entry.speed}, ${entry.amplitude}, ${entry.bounce}, ${entry.armLift}, ${entry.legStride}, ${entry.twist}, ${entry.seed});"
    )
  }

  fun importModelUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val ctx = getApplication<Application>()
        val fileName = resolveFileName(ctx, uri) ?: "imported_model.glb"
        val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
          ?: error("Unable to read selected file")
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val safeName = fileName.replace("'", "")
        val autoRig = _uiState.value.autoRigOnLoad
        withContext(Dispatchers.Main) {
          _uiState.update {
            it.copy(
              modelName = fileName,
              lastStatusMessage = "Loaded $fileName (${String.format(Locale.US, "%.2f", bytes.size / 1048576.0)} MB)"
            )
          }
          evalJs("window.StudioBridge && window.StudioBridge.loadModelFromBase64('$b64', '$safeName', $autoRig);")
        }
      } catch (e: Exception) {
        _uiState.update { it.copy(lastStatusMessage = "Import failed: ${e.message}") }
      }
    }
  }

  fun generateWithTripoCloud() {
    val state = _uiState.value
    if (!state.isTripoKeyConfigured) {
      _uiState.update {
        it.copy(
          cloudTaskState = CloudTaskState.Error(
            "Configure TRIPO_API_KEY in AI Studio Secrets for cloud 3D generation. You can still test with Nisha Hologram Base or import a .glb file."
          )
        )
      }
      return
    }

    if (state.createSourceMode == CreateSourceMode.IMAGE_TO_3D && state.referenceImages.isEmpty()) {
      _uiState.update {
        it.copy(cloudTaskState = CloudTaskState.Error("Please select at least a Front character photo first."))
      }
      return
    }
    if (state.createSourceMode == CreateSourceMode.TEXT_TO_3D && state.textPrompt.isBlank()) {
      _uiState.update {
        it.copy(cloudTaskState = CloudTaskState.Error("Please enter a 3D generation prompt."))
      }
      return
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val auth = "Bearer ${BuildConfig.TRIPO_API_KEY}"
        val ctx = getApplication<Application>()
        val request: TripoCreateTaskRequest

        if (state.createSourceMode == CreateSourceMode.IMAGE_TO_3D) {
          val orderedSlots = listOf(
            ReferenceViewSlot.FRONT,
            ReferenceViewSlot.LEFT,
            ReferenceViewSlot.BACK,
            ReferenceViewSlot.RIGHT
          ).filter { state.referenceImages.containsKey(it) }

          val uploadedTokens = mutableListOf<TripoFileSpec>()
          orderedSlots.forEachIndexed { idx, slot ->
            _uiState.update {
              it.copy(cloudTaskState = CloudTaskState.Running("Uploading ${slot.label} photo (${idx + 1}/${orderedSlots.size})…", 10 + idx * 5))
            }
            val uri = state.referenceImages[slot]!!
            val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
              ?: error("Cannot read ${slot.label} image")
            val body = bytes.toRequestBody("image/png".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", "${slot.name.lowercase()}.png", body)
            val upResp = TripoApiClient.api.uploadImage(auth, part)
            val token = upResp.data?.imageToken ?: error(upResp.message ?: "Upload failed")
            uploadedTokens.add(TripoFileSpec(type = "png", fileToken = token))
          }

          request = if (uploadedTokens.size > 1) {
            TripoCreateTaskRequest(
              type = "multiview_to_model",
              files = uploadedTokens,
              texture = state.pbrEnabled,
              pbr = state.pbrEnabled,
              faceLimit = state.qualityTarget.faceLimit,
            )
          } else {
            TripoCreateTaskRequest(
              type = "image_to_model",
              file = uploadedTokens.first(),
              texture = state.pbrEnabled,
              pbr = state.pbrEnabled,
              faceLimit = state.qualityTarget.faceLimit,
              style = state.stylePreset.apiValue,
            )
          }
        } else {
          _uiState.update {
            it.copy(cloudTaskState = CloudTaskState.Running("Submitting Text-to-3D task to Tripo…", 15))
          }
          val poseHint = when (state.poseOption) {
            PoseOption.A_POSE -> ", standing straight in A-pose"
            PoseOption.T_POSE -> ", standing straight in T-pose"
            PoseOption.AUTO -> ""
          }
          request = TripoCreateTaskRequest(
            type = "text_to_model",
            prompt = state.textPrompt + poseHint,
            negativePrompt = state.negativePrompt.ifBlank { null },
            texture = state.pbrEnabled,
            pbr = state.pbrEnabled,
            faceLimit = state.qualityTarget.faceLimit,
            style = state.stylePreset.apiValue,
          )
        }

        val createResp = TripoApiClient.api.createTask(auth, request)
        val taskId = createResp.data?.taskId?.takeIf { it.isNotBlank() }
          ?: error(createResp.message ?: "Tripo task creation failed")

        var modelUrl: String? = null
        for (attempt in 1..90) {
          delay(2500)
          val statusResp = TripoApiClient.api.getTask(auth, taskId)
          val data = statusResp.data ?: continue
          val pct = data.progress.coerceIn(15, 95)
          _uiState.update {
            it.copy(cloudTaskState = CloudTaskState.Running("Generating 3D mesh (${data.status})… $pct%", pct))
          }
          if (data.status.equals("success", ignoreCase = true)) {
            modelUrl = data.output?.pbrModel ?: data.output?.model ?: data.output?.baseModel
            break
          }
          if (data.status.equals("failed", ignoreCase = true) || data.status.equals("cancelled", ignoreCase = true)) {
            error("Tripo generation ${data.status}")
          }
        }

        val finalUrl = modelUrl ?: error("Timed out waiting for 3D model output")
        _uiState.update {
          it.copy(cloudTaskState = CloudTaskState.Running("Downloading GLB into Studio Viewport…", 97))
        }
        val glbBytes = TripoApiClient.downloadBytes(finalUrl)
        val b64 = Base64.encodeToString(glbBytes, Base64.NO_WRAP)
        val outName = "${state.characterName.ifBlank { "character" }}_tripo.glb"
        val autoRig = state.autoRigOnLoad

        withContext(Dispatchers.Main) {
          _uiState.update {
            it.copy(
              modelName = outName,
              cloudTaskState = CloudTaskState.Success("Generated & loaded $outName"),
              lastStatusMessage = "Tripo3D GLB ready (${String.format(Locale.US, "%.2f", glbBytes.size / 1048576.0)} MB)"
            )
          }
          evalJs("window.StudioBridge && window.StudioBridge.loadModelFromBase64('$b64', '$outName', $autoRig);")
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(cloudTaskState = CloudTaskState.Error(e.message ?: "Tripo3D generation failed"))
        }
      }
    }
  }

  fun setCameraPreset(preset: CameraPreset) {
    evalJs("window.StudioBridge && window.StudioBridge.setCameraPreset('${preset.bridgeValue}');")
  }

  fun toggleAutoRotate() {
    val next = !_uiState.value.autoRotate
    _uiState.update { it.copy(autoRotate = next) }
    evalJs("window.StudioBridge && window.StudioBridge.setAutoRotate($next);")
  }

  fun setRenderMode(mode: RenderMode) {
    _uiState.update { it.copy(renderMode = mode) }
    evalJs("window.StudioBridge && window.StudioBridge.setRenderMode('${mode.bridgeValue}');")
  }

  fun setBackgroundMode(mode: BackgroundMode) {
    _uiState.update { it.copy(backgroundMode = mode) }
    evalJs("window.StudioBridge && window.StudioBridge.setBackground('${mode.bridgeValue}');")
  }

  fun updateLighting(intensity: Float, exposure: Float, shadows: Boolean) {
    _uiState.update { it.copy(lightIntensity = intensity, exposure = exposure, showShadows = shadows) }
    evalJs("window.StudioBridge && window.StudioBridge.setLighting($intensity, $exposure, $shadows);")
  }

  fun updateHelpers(grid: Boolean, box: Boolean, skel: Boolean) {
    _uiState.update { it.copy(showGrid = grid, showBoundingBox = box, showSkeleton = skel) }
    evalJs("window.StudioBridge && window.StudioBridge.setHelpers($grid, $box, $skel);")
  }

  fun updatePbr(
    tintHex: String = _uiState.value.tintHex,
    roughness: Float = _uiState.value.roughness,
    metalness: Float = _uiState.value.metalness,
    emissive: Float = _uiState.value.emissiveIntensity,
    holoHex: String = _uiState.value.holoColorHex,
  ) {
    _uiState.update {
      it.copy(
        tintHex = tintHex,
        roughness = roughness,
        metalness = metalness,
        emissiveIntensity = emissive,
        holoColorHex = holoHex
      )
    }
    evalJs("window.StudioBridge && window.StudioBridge.updatePbrMaterial('$tintHex', $roughness, $metalness, $emissive, '$holoHex');")
  }

  fun setFlatShading(flat: Boolean) {
    _uiState.update { it.copy(flatShading = flat) }
    evalJs("window.StudioBridge && window.StudioBridge.setFlatShading($flat);")
  }

  fun applyDecimate(qualityFactor: Float) {
    _uiState.update { it.copy(meshQualitySlider = qualityFactor, lastStatusMessage = "Mesh simplified to ${(qualityFactor * 100).toInt()}% density") }
    evalJs("window.StudioBridge && window.StudioBridge.applyDecimate($qualityFactor);")
  }

  fun centerAndGroundModel() {
    evalJs("window.StudioBridge && window.StudioBridge.centerAndGroundModel();")
    _uiState.update { it.copy(lastStatusMessage = "Model centered at origin (Y=0)") }
  }

  fun runAutoRig(pose: PoseOption = _uiState.value.poseOption) {
    _uiState.update { it.copy(poseOption = pose, lastStatusMessage = "Running 17-bone Auto-Rig (${pose.label})…") }
    evalJs("window.StudioBridge && window.StudioBridge.runAutoRig('${pose.bridgeValue}');")
  }

  fun selectBone(boneName: String) {
    _uiState.update { it.copy(selectedBone = boneName) }
  }

  fun updateBoneRotation(xDeg: Float, yDeg: Float, zDeg: Float) {
    val bone = _uiState.value.selectedBone
    _uiState.update { state ->
      val updated = state.boneTransforms.toMutableMap()
      updated[bone] = BoneTransform(xDeg, yDeg, zDeg)
      state.copy(boneTransforms = updated, activeAnimation = AnimationClipType.STOP)
    }
    evalJs("window.StudioBridge && window.StudioBridge.setBoneRotation('$bone', $xDeg, $yDeg, $zDeg);")
  }

  fun resetSelectedBone() {
    val bone = _uiState.value.selectedBone
    _uiState.update { state ->
      val updated = state.boneTransforms.toMutableMap()
      updated[bone] = BoneTransform()
      state.copy(boneTransforms = updated)
    }
    evalJs("window.StudioBridge && window.StudioBridge.resetBone('$bone');")
  }

  fun resetAllPose() {
    _uiState.update { it.copy(boneTransforms = emptyMap(), activeAnimation = AnimationClipType.STOP) }
    evalJs("window.StudioBridge && window.StudioBridge.resetAllPose();")
  }

  fun playAnimation(clip: AnimationClipType) {
    _uiState.update { it.copy(activeAnimation = clip) }
    evalJs("window.StudioBridge && window.StudioBridge.playAnimation('${clip.bridgeValue}');")
  }

  fun setAnimationSpeed(speed: Float) {
    _uiState.update { it.copy(animationSpeed = speed) }
    evalJs("window.StudioBridge && window.StudioBridge.setAnimationSpeed($speed);")
  }

  fun updateSpeechText(text: String) {
    _uiState.update { it.copy(hologramSpeechText = text) }
  }

  fun speakHologram() {
    val text = _uiState.value.hologramSpeechText.trim()
    if (text.isEmpty()) return
    // Switch to Hologram + Talk clip if user wants full holographic delivery
    if (_uiState.value.activeAnimation == AnimationClipType.STOP || _uiState.value.activeAnimation == AnimationClipType.IDLE) {
      playAnimation(AnimationClipType.TALK)
    }
    if (_uiState.value.ttsReady) {
      tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nisha_holo_utterance")
    } else {
      // Fallback jaw animation simulation for 3 seconds if device TTS engine isn't initialized
      viewModelScope.launch {
        _uiState.update { it.copy(isSpeaking = true) }
        evalJs("window.StudioBridge && window.StudioBridge.setTalkingState(true, 0.85);")
        delay(3000)
        _uiState.update { it.copy(isSpeaking = false) }
        evalJs("window.StudioBridge && window.StudioBridge.setTalkingState(false, 0);")
      }
    }
  }

  fun stopSpeaking() {
    tts?.stop()
    _uiState.update { it.copy(isSpeaking = false) }
    evalJs("window.StudioBridge && window.StudioBridge.setTalkingState(false, 0);")
  }

  fun captureScreenshot() {
    evalJs("window.StudioBridge && window.StudioBridge.captureScreenshot();")
  }

  fun setExportFormat(format: ExportFormat) {
    _uiState.update { it.copy(selectedExportFormat = format) }
  }

  fun shareExportedModel() {
    pendingShareAfterExport = true
    pendingSaveUri = null
    val fmt = _uiState.value.selectedExportFormat
    _uiState.update { it.copy(lastStatusMessage = "Preparing ${fmt.label} export…") }
    evalJs("window.StudioBridge && window.StudioBridge.exportModel('${fmt.ext}');")
  }

  fun saveExportedModelToUri(uri: Uri) {
    pendingShareAfterExport = false
    pendingSaveUri = uri
    val fmt = _uiState.value.selectedExportFormat
    _uiState.update { it.copy(lastStatusMessage = "Building ${fmt.label} file…") }
    evalJs("window.StudioBridge && window.StudioBridge.exportModel('${fmt.ext}');")
  }

  fun toggleChecklistStep(index: Int) {
    _uiState.update { state ->
      val next = state.checklistCompleted.toMutableSet()
      if (!next.add(index)) next.remove(index)
      state.copy(checklistCompleted = next)
    }
  }

  fun copyTextToClipboard(label: String, text: String) {
    val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    _uiState.update { it.copy(lastStatusMessage = "Copied $label to clipboard") }
  }

  fun openExternalUrl(url: String) {
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      getApplication<Application>().startActivity(intent)
    } catch (e: Exception) {
      _uiState.update { it.copy(lastStatusMessage = "Unable to open browser: ${e.message}") }
    }
  }

  fun clearStatusMessage() {
    _uiState.update { it.copy(lastStatusMessage = null) }
  }

  private fun resolveFileName(context: Context, uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
      val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      if (idx >= 0 && cursor.moveToFirst()) return cursor.getString(idx)
    }
    return uri.lastPathSegment
  }

  inner class StudioJsBridge {
    @JavascriptInterface
    fun onEngineReady() {
      viewModelScope.launch(Dispatchers.Main) {
        _uiState.update { it.copy(engineReady = true) }
      }
    }

    @JavascriptInterface
    fun onModelLoaded(name: String) {
      viewModelScope.launch(Dispatchers.Main) {
        _uiState.update { it.copy(modelName = name) }
      }
    }

    @JavascriptInterface
    fun onModelStats(tris: Int, verts: Int, meshes: Int, bones: Int, estMb: String) {
      viewModelScope.launch(Dispatchers.Main) {
        _uiState.update {
          it.copy(modelStats = ModelStats(tris, verts, meshes, bones, estMb))
        }
      }
    }

    @JavascriptInterface
    fun onRigReady(pose: String, bonesJson: String) {
      val list = mutableListOf<String>()
      try {
        val arr = JSONArray(bonesJson)
        for (i in 0 until arr.length()) list.add(arr.getString(i))
      } catch (_: Exception) {
      }
      viewModelScope.launch(Dispatchers.Main) {
        _uiState.update {
          it.copy(
            riggedPose = pose,
            boneNames = if (list.isNotEmpty()) list else it.boneNames,
            lastStatusMessage = "Auto-Rig complete ($pose-pose, ${list.size} bones)"
          )
        }
      }
    }

    @JavascriptInterface
    fun onEngineError(message: String) {
      viewModelScope.launch(Dispatchers.Main) {
        _uiState.update { it.copy(lastStatusMessage = message) }
      }
    }

    @JavascriptInterface
    fun onScreenshotReady(base64Png: String) {
      viewModelScope.launch(Dispatchers.IO) {
        try {
          val ctx = getApplication<Application>()
          val dir = File(ctx.cacheDir, "exports").apply { mkdirs() }
          val cleanName = _uiState.value.characterName.ifBlank { "model" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
          val file = File(dir, "${cleanName}_view.png")
          file.writeBytes(Base64.decode(base64Png, Base64.DEFAULT))
          val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
          val share = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          ctx.startActivity(Intent.createChooser(share, "Share 3D Render").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
          _uiState.update { it.copy(lastStatusMessage = "Screenshot failed: ${e.message}") }
        }
      }
    }

    @JavascriptInterface
    fun onExportReady(base64Data: String, ext: String, byteLength: Int) {
      viewModelScope.launch(Dispatchers.IO) {
        try {
          val ctx = getApplication<Application>()
          val bytes = Base64.decode(base64Data, Base64.DEFAULT)
          val saveUri = pendingSaveUri
          val doShare = pendingShareAfterExport
          pendingSaveUri = null
          pendingShareAfterExport = false

          if (saveUri != null) {
            ctx.contentResolver.openOutputStream(saveUri)?.use { it.write(bytes) }
            _uiState.update {
              it.copy(
                lastStatusMessage = "Saved .$ext (${String.format(Locale.US, "%.2f", bytes.size / 1048576.0)} MB)"
              )
            }
            return@launch
          }

          if (doShare) {
            val dir = File(ctx.cacheDir, "exports").apply { mkdirs() }
            val cleanName = _uiState.value.characterName.ifBlank { "model" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(dir, "${cleanName}_rigged.$ext")
            file.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
            val mime = when (ext) {
              "glb" -> "model/gltf-binary"
              "gltf" -> "model/gltf+json"
              else -> "application/octet-stream"
            }
            val share = Intent(Intent.ACTION_SEND).apply {
              type = mime
              putExtra(Intent.EXTRA_STREAM, uri)
              putExtra(Intent.EXTRA_SUBJECT, "${_uiState.value.characterName} 3D Model")
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(Intent.createChooser(share, "Share 3D Model").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            _uiState.update {
              it.copy(
                lastStatusMessage = "Exported .$ext (${String.format(Locale.US, "%.2f", bytes.size / 1048576.0)} MB)"
              )
            }
          }
        } catch (e: Exception) {
          _uiState.update { it.copy(lastStatusMessage = "Export write error: ${e.message}") }
        }
      }
    }
  }

  override fun onCleared() {
    tts?.stop()
    tts?.shutdown()
    super.onCleared()
  }
}
