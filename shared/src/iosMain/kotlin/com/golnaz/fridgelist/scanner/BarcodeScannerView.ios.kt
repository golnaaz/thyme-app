package com.golnaz.fridgelist.scanner

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.alloc
import kotlinx.cinterop.ptr
import kotlinx.cinterop.ObjCObjectVar
import platform.AVFoundation.*
import platform.Foundation.NSError
import platform.UIKit.UIView
import platform.darwin.dispatch_get_main_queue
import platform.objc.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun BarcodeScannerView(
    onBarcodeDetected: (String) -> Unit,
    modifier: Modifier,
) {
    val latestCallback = rememberUpdatedState(onBarcodeDetected)
    var detected by remember { mutableStateOf(false) }

    val captureSession = remember { AVCaptureSession() }
    val delegate = remember {
        object : NSObject(), AVCaptureMetadataOutputObjectsDelegateProtocol {
            override fun captureOutput(
                output: AVCaptureOutput,
                didOutputMetadataObjects: List<*>,
                fromConnection: AVCaptureConnection,
            ) {
                if (detected) return
                val barcode = didOutputMetadataObjects
                    .filterIsInstance<AVMetadataMachineReadableCodeObject>()
                    .firstOrNull()
                    ?.stringValue ?: return
                detected = true
                latestCallback.value(barcode)
            }
        }
    }

    LaunchedEffect(Unit) {
        val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return@LaunchedEffect
        val input: AVCaptureDeviceInput? = memScoped {
            val errorPtr = alloc<ObjCObjectVar<NSError?>>()
            AVCaptureDeviceInput.deviceInputWithDevice(device, errorPtr.ptr) as? AVCaptureDeviceInput
        }
        if (input != null && captureSession.canAddInput(input)) captureSession.addInput(input)

        val output = AVCaptureMetadataOutput()
        if (captureSession.canAddOutput(output)) {
            captureSession.addOutput(output)
            output.setMetadataObjectsDelegate(delegate, dispatch_get_main_queue())
            output.metadataObjectTypes = listOf(
                AVMetadataObjectTypeEAN8Code,
                AVMetadataObjectTypeEAN13Code,
                AVMetadataObjectTypeCode128Code,
                AVMetadataObjectTypeQRCode,
            )
        }
        captureSession.startRunning()
    }

    UIKitView(
        factory = {
            val view = UIView()
            val previewLayer = AVCaptureVideoPreviewLayer(session = captureSession)
            previewLayer.videoGravity = AVLayerVideoGravityResizeAspectFill
            view.layer.addSublayer(previewLayer)
            view
        },
        update = { view ->
            (view.layer.sublayers as? List<*>)
                ?.filterIsInstance<AVCaptureVideoPreviewLayer>()
                ?.forEach { it.setFrame(view.bounds) }
        },
        modifier = modifier,
    )

    DisposableEffect(Unit) {
        onDispose { captureSession.stopRunning() }
    }
}