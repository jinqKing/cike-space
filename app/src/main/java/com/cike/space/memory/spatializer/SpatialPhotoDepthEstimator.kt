package com.cike.space.memory.spatializer

import android.content.Context
import android.os.SharedMemory
import android.util.Log
import com.pico.spatial.ml.readback.readbackContentSuspend
import com.pico.spatial.ml.securemr.Pipeline
import com.pico.spatial.ml.securemr.SpatialMLInstance
import com.pico.spatial.ml.securemr.SpatialMLSession
import com.pico.spatial.ml.securemr.Tensor.DataType
import com.pico.spatial.ml.securemr.Tensor.MultiDimensionalInitInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.tensorflow.lite.Interpreter
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/** Uses PICO SpatialML on hardware and bundled LiteRT CPU on simulator/unsupported hosts. */
internal object SpatialPhotoDepthEstimator {
    private const val TAG = "SpatialPhoto"
    private val lock = Mutex()
    private var instance: SpatialMLInstance? = null
    private var session: SpatialMLSession? = null
    private var modelMemory: SharedMemory? = null

    suspend fun estimate(
        context: Context,
        modelFile: File,
        bitmap: android.graphics.Bitmap,
        onProgress: suspend (String) -> Unit,
    ): FloatArray = lock.withLock {
        val input = withContext(Dispatchers.Default) { SpatialPhotoPreprocessor.toNchw(bitmap) }
        try {
            estimateWithSpatialMl(context, modelFile, input, onProgress)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Log.w(TAG, "PICO SpatialML unavailable; falling back to bundled LiteRT CPU", failure)
            onProgress("当前环境不支持 PICO SpatialML，正在使用内置 LiteRT CPU 推理…")
            runLiteRtCpu(modelFile, input)
        } catch (failure: LinkageError) {
            Log.w(TAG, "PICO SpatialML native runtime unavailable; falling back to LiteRT CPU", failure)
            onProgress("当前环境不支持 PICO SpatialML，正在使用内置 LiteRT CPU 推理…")
            runLiteRtCpu(modelFile, input)
        }
    }

    private suspend fun estimateWithSpatialMl(
        context: Context,
        modelFile: File,
        input: FloatArray,
        onProgress: suspend (String) -> Unit,
    ): FloatArray {
        onProgress("正在连接 PICO SpatialML…")
        val activeSession = ensureSession(context)
        val activeModel = ensureModelMemory(modelFile)
        onProgress("正在使用 PICO NPU 估计景深…")
        return try {
            runInference(activeSession, activeModel, input, Pipeline.ModelInferenceType.LITE_RT_NPU)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (npuFailure: Exception) {
            Log.w(TAG, "LiteRT NPU inference failed; retrying with PICO SpatialML CPU", npuFailure)
            onProgress("NPU 不可用，正在切换 PICO CPU 推理…")
            try {
                runInference(activeSession, activeModel, input, Pipeline.ModelInferenceType.LITE_RT_CPU)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cpuFailure: Exception) {
                cpuFailure.addSuppressed(npuFailure)
                throw cpuFailure
            }
        }
    }

    private suspend fun ensureSession(context: Context): SpatialMLSession {
        session?.let { return it }
        val createdInstance = SpatialMLInstance.create(context.applicationContext)
        withTimeout(12_000L) {
            while (!createdInstance.ready) delay(100L)
        }
        val createdSession = checkNotNull(
            createdInstance.createSession(
                SpatialMLSession.InitInfo(
                    imageWidth = SpatialPhotoPreprocessor.WIDTH,
                    imageHeight = SpatialPhotoPreprocessor.HEIGHT,
                    containerWidth = 0,
                    containerHeight = 0,
                    containerDepth = 0,
                ),
            ),
        ) { "SpatialML disconnected before session creation" }
        instance = createdInstance
        session = createdSession
        return createdSession
    }

    private fun ensureModelMemory(file: File): SharedMemory {
        modelMemory?.let { return it }
        require(file.isFile && file.length() > 0L) { "景深模型文件不存在" }
        val memory = SharedMemory.create("cike-depth-anything-v2-small", file.length().toInt())
        try {
            val buffer = memory.mapReadWrite()
            try {
                FileInputStream(file).channel.use { channel ->
                    while (channel.read(buffer) > 0) Unit
                }
                buffer.rewind()
            } finally {
                SharedMemory.unmap(buffer)
            }
            modelMemory = memory
            return memory
        } catch (failure: Exception) {
            memory.close()
            throw failure
        }
    }

    private suspend fun runInference(
        session: SpatialMLSession,
        model: SharedMemory,
        inputValues: FloatArray,
        backend: Pipeline.ModelInferenceType,
    ): FloatArray = withContext(Dispatchers.IO) {
        val pipeline = session.newPipeline()
        val inputTensor = pipeline.newLocalTensor(
            MultiDimensionalInitInfo(
                DataType.FLOAT32,
                intArrayOf(1, 3, SpatialPhotoPreprocessor.HEIGHT, SpatialPhotoPreprocessor.WIDTH),
            ),
        )
        val outputTensor = session.newGlobalTensor(
            MultiDimensionalInitInfo(
                DataType.FLOAT32,
                intArrayOf(1, SpatialPhotoPreprocessor.HEIGHT, SpatialPhotoPreprocessor.WIDTH),
            ),
        )
        SharedMemory.create("cike-depth-input", inputValues.size * Float.SIZE_BYTES).use { inputMemory ->
            val buffer = inputMemory.mapReadWrite()
            try {
                buffer.order(ByteOrder.nativeOrder())
                buffer.asFloatBuffer().put(inputValues)
                buffer.rewind()
            } finally {
                SharedMemory.unmap(buffer)
            }
            inputTensor.tensorResource = inputMemory
            pipeline.runModelInference(
                modelName = "depth_anything_v2_small",
                modelType = backend,
                modelBinary = model,
                inputs = arrayOf(Pipeline.ModelNodeEncoding("args_0", inputTensor)),
                outputs = arrayOf(Pipeline.ModelNodeEncoding("output_0", outputTensor)),
            )
        }
        // SpatialML 6.3.x publishes the output tensor through submit/readback.
        pipeline.submit(emptyMap(), null, null)
        outputTensor.readbackContentSuspend().use { content ->
            val bytes = content.buffer.duplicate().order(ByteOrder.nativeOrder())
            bytes.rewind()
            val count = SpatialPhotoPreprocessor.WIDTH * SpatialPhotoPreprocessor.HEIGHT
            require(bytes.remaining() == count * Float.SIZE_BYTES) { "Unexpected depth tensor byte count" }
            FloatArray(count) { bytes.float }
        }
    }

    private suspend fun runLiteRtCpu(modelFile: File, inputValues: FloatArray): FloatArray =
        withContext(Dispatchers.Default) {
            require(modelFile.isFile) { "内置景深模型文件不存在" }
            val model = FileInputStream(modelFile).channel.use { channel ->
                channel.map(FileChannel.MapMode.READ_ONLY, 0L, channel.size())
            }
            val interpreter = Interpreter(model, Interpreter.Options().setNumThreads(4))
            try {
                val expectedInput = intArrayOf(1, 3, SpatialPhotoPreprocessor.HEIGHT, SpatialPhotoPreprocessor.WIDTH)
                val expectedOutput = intArrayOf(1, SpatialPhotoPreprocessor.HEIGHT, SpatialPhotoPreprocessor.WIDTH)
                require(interpreter.getInputTensor(0).shape().contentEquals(expectedInput)) {
                    "景深模型输入尺寸与预处理器不一致"
                }
                require(interpreter.getOutputTensor(0).shape().contentEquals(expectedOutput)) {
                    "景深模型输出尺寸与立体合成器不一致"
                }
                val input = ByteBuffer.allocateDirect(inputValues.size * Float.SIZE_BYTES)
                    .order(ByteOrder.nativeOrder())
                input.asFloatBuffer().put(inputValues)
                input.rewind()
                val outputCount = SpatialPhotoPreprocessor.WIDTH * SpatialPhotoPreprocessor.HEIGHT
                val output = ByteBuffer.allocateDirect(outputCount * Float.SIZE_BYTES)
                    .order(ByteOrder.nativeOrder())
                interpreter.run(input, output)
                output.rewind()
                FloatArray(outputCount) { output.float }
            } finally {
                interpreter.close()
            }
        }
}
