package dev.sabkit.sabprompter.camera

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.text.SimpleDateFormat
import java.util.Locale

class CameraManager(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var currentRecording: Recording? = null

    var isFrontCamera: Boolean = true
        private set

    var isRecording: Boolean = false
        private set

    var isPaused: Boolean = false
        private set

    fun startCamera(
        previewView: PreviewView,
        useFrontCamera: Boolean = true,
        onError: (String) -> Unit = {}
    ) {
        this.isFrontCamera = useFrontCamera
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()

                val qualitySelector = QualitySelector.fromOrderedList(
                    listOf(Quality.FHD, Quality.HD, Quality.SD),
                    FallbackStrategy.lowerQualityOrHigherThan(Quality.HD)
                )

                val recorder = Recorder.Builder()
                    .setQualitySelector(qualitySelector)
                    .build()

                videoCapture = VideoCapture.withOutput(recorder)

                val cameraSelector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    videoCapture
                )
            } catch (e: Exception) {
                Log.e("CameraManager", "Failed to bind camera: ${e.message}", e)
                onError(e.message ?: "Erreur d'initialisation de la caméra")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun toggleCamera(previewView: PreviewView, onError: (String) -> Unit = {}) {
        isFrontCamera = !isFrontCamera
        startCamera(previewView, isFrontCamera, onError)
    }

    fun startRecording(
        onDurationUpdate: (Long) -> Unit,
        onRecordingFinished: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        val capture = videoCapture ?: run {
            onError("La caméra n'est pas prête")
            return
        }

        val name = "SABPROMPTER_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.FRANCE).format(System.currentTimeMillis())
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/SABPROMPTER")
        }

        val mediaStoreOutputOptions = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(contentValues).build()

        val pendingRecording = capture.output.prepareRecording(context, mediaStoreOutputOptions)

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            pendingRecording.withAudioEnabled()
        }

        isRecording = true
        isPaused = false

        currentRecording = pendingRecording.start(ContextCompat.getMainExecutor(context)) { recordEvent ->
            when (recordEvent) {
                is VideoRecordEvent.Status -> {
                    val durationNanos = recordEvent.recordingStats.recordedDurationNanos
                    onDurationUpdate(durationNanos / 1_000_000)
                }
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    isPaused = false
                    if (!recordEvent.hasError()) {
                        val outputUri = recordEvent.outputResults.outputUri
                        onRecordingFinished(outputUri)
                    } else {
                        currentRecording?.close()
                        currentRecording = null
                        val errorMsg = "Erreur d'enregistrement code: ${recordEvent.error}"
                        Log.e("CameraManager", errorMsg)
                        onError(errorMsg)
                    }
                }
            }
        }
    }

    fun pauseRecording() {
        currentRecording?.pause()
        isPaused = true
    }

    fun resumeRecording() {
        currentRecording?.resume()
        isPaused = false
    }

    fun stopRecording() {
        currentRecording?.stop()
        currentRecording = null
        isRecording = false
        isPaused = false
    }
}
