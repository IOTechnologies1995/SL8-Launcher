package com.example.wallpaper

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.min

/**
 * Interactive-free, battery-friendly SL8 Live Wallpaper designed to be applied to the
 * Android system Lock Screen (and Home Screen) via Android's native Wallpaper Chooser.
 */
class Sl8LockscreenWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = Sl8WallpaperEngine()

    private inner class Sl8WallpaperEngine : Engine() {

        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var width = 0
        private var height = 0
        private var startTimeMs = System.currentTimeMillis()

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        private val cyanArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.BUTT
            color = 0xFF00F0FF.toInt()
        }
        private val silverArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.BUTT
            color = 0xFFD8E0EA.toInt()
        }
        private val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val scanPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val arcBounds = RectF()
        private val diamondPath = Path()

        private val drawRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    handler.postDelayed(this, 33L) // ~30 fps when visible on lockscreen
                }
            }
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            this.width = width
            this.height = height
            if (width > 0 && height > 0) {
                bgPaint.shader = LinearGradient(
                    0f,
                    0f,
                    0f,
                    height.toFloat(),
                    intArrayOf(0xFF020407.toInt(), 0xFF080E16.toInt(), 0xFF030508.toInt()),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
                val cx = width / 2f
                val cy = height * 0.54f
                val radius = min(width, height) * 0.55f
                glowPaint.shader = RadialGradient(
                    cx,
                    cy,
                    radius,
                    intArrayOf(0x2800F0FF, 0x0A0099A8, 0x00000000),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            drawFrame()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                startTimeMs = System.currentTimeMillis()
                handler.post(drawRunnable)
            }
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawRunnable)
            super.onDestroy()
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            if (width <= 0 || height <= 0) return

            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    renderSl8Scene(canvas)
                }
            } catch (_: Throwable) {
                // Ignore transient surface states
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Throwable) {
                    }
                }
            }
        }

        private fun renderSl8Scene(canvas: Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000f)

            // 1. Deep Obsidian Metallic Backdrop + Radial Cyan Core Glow
            canvas.drawRect(0f, 0f, w, h, bgPaint)
            canvas.drawRect(0f, 0f, w, h, glowPaint)

            // 2. Subtle Cybernetic Matrix Grid
            val step = min(w, h) / 9f
            gridPaint.color = 0x1600F0FF
            var x = step
            while (x < w) {
                canvas.drawLine(x, 0f, x, h, gridPaint)
                x += step
            }
            var y = step
            while (y < h) {
                canvas.drawLine(0f, y, w, y, gridPaint)
                y += step
            }

            // 3. Slow Vertical Cyan Scanner Telemetry Sweep
            val scanProgress = (elapsedSec * 0.14f) % 1f
            val scanY = scanProgress * h
            scanPaint.shader = LinearGradient(
                0f,
                scanY - 40f,
                0f,
                scanY + 40f,
                intArrayOf(0x0000F0FF, 0x2600F0FF, 0x0000F0FF),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, scanY - 40f, w, scanY + 40f, scanPaint)

            // 4. Orbital Reticle & Diamond Iris Core
            val cx = w / 2f
            val cy = h * 0.56f
            val minDim = min(w, h)
            val outerR = minDim * 0.25f
            val innerR = minDim * 0.17f
            val orbitDeg = (elapsedSec * 28f) % 360f

            cyanArcPaint.strokeWidth = minDim * 0.0055f
            silverArcPaint.strokeWidth = minDim * 0.004f

            arcBounds.set(cx - outerR, cy - outerR, cx + outerR, cy + outerR)
            silverArcPaint.alpha = 140
            canvas.drawArc(arcBounds, orbitDeg, 78f, false, silverArcPaint)
            canvas.drawArc(arcBounds, orbitDeg + 180f, 78f, false, silverArcPaint)

            cyanArcPaint.alpha = 225
            canvas.drawArc(arcBounds, orbitDeg + 95f, 52f, false, cyanArcPaint)
            canvas.drawArc(arcBounds, orbitDeg + 275f, 52f, false, cyanArcPaint)

            arcBounds.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR)
            cyanArcPaint.alpha = 190
            canvas.drawArc(arcBounds, -orbitDeg * 1.35f, 115f, false, cyanArcPaint)
            silverArcPaint.alpha = 110
            canvas.drawArc(arcBounds, -orbitDeg * 1.35f + 180f, 115f, false, silverArcPaint)

            // Center diamond core
            val coreR = minDim * 0.065f
            diamondPath.reset()
            diamondPath.moveTo(cx, cy - coreR)
            diamondPath.lineTo(cx + coreR, cy)
            diamondPath.lineTo(cx, cy + coreR)
            diamondPath.lineTo(cx - coreR, cy)
            diamondPath.close()

            diamondPaint.style = Paint.Style.FILL
            diamondPaint.color = 0x2200F0FF
            canvas.drawPath(diamondPath, diamondPaint)

            diamondPaint.style = Paint.Style.STROKE
            diamondPaint.strokeWidth = minDim * 0.004f
            diamondPaint.color = 0xCC00F0FF.toInt()
            canvas.drawPath(diamondPath, diamondPaint)
        }
    }
}
