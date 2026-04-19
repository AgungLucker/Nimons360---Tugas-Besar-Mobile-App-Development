package com.example.myapplication.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

object MarkerIconFactory {

    fun createMemberMarkerDrawable(
        context: Context,
        initials: String,
        colorInt: Int,
        isLive: Boolean = false
    ): Drawable {
        return createDrawable(
            context = context,
            initials = initials,
            colorInt = colorInt,
            withArrow = false ,
            isLive = isLive
        )
    }

    fun createCurrentUserMarkerDrawable(
        context: Context,
        initials: String,
        colorInt: Int
    ): Drawable {
        return createDrawable(
            context = context,
            initials = initials,
            colorInt = colorInt,
            withArrow = true,
            isLive = false
        )
    }

    private fun createDrawable(
        context: Context,
        initials: String,
        colorInt: Int,
        withArrow: Boolean,
        isLive: Boolean
    ): Drawable {
        val density = context.resources.displayMetrics.density
        val sizePx = (if (withArrow) 72 else if (isLive) 68 else 60) * density
        val bitmap = Bitmap.createBitmap(sizePx.toInt(), sizePx.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val centerX = bitmap.width / 2f
        val centerY = bitmap.height / 2f
        val radius = if (withArrow) 24f * density else 22f * density

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorInt
            style = Paint.Style.FILL
        }

        val strokeColor = if (isLive) Color.RED else Color.WHITE
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * density
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 18f * density
        }

        if (withArrow) {
            val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }

            val arrowPath = Path().apply {
                moveTo(centerX, centerY - radius - 10f * density)
                lineTo(centerX - 8f * density, centerY - radius - 2f * density)
                lineTo(centerX + 8f * density, centerY - radius - 2f * density)
                close()
            }
            canvas.drawPath(arrowPath, arrowPaint)
        }

        canvas.drawCircle(centerX, centerY, radius, bgPaint)
        canvas.drawCircle(centerX, centerY, radius, strokePaint)

        val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(initials, centerX, textY, textPaint)

        if (isLive) {
            val dotRadius = 6f * density

            val dotX = centerX + (radius * 0.75f)
            val dotY = centerY - (radius * 0.75f)

            val dotOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }

            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.RED
                style = Paint.Style.FILL
            }

            canvas.drawCircle(dotX, dotY, dotRadius + (1.5f * density), dotOutlinePaint)
            canvas.drawCircle(dotX, dotY, dotRadius, dotPaint)
        }

        return BitmapDrawable(context.resources, bitmap)
    }

    fun createFavoriteMarkerDrawable(context: Context): Drawable {
        return createDrawable(
            context = context,
            initials = "F",
            colorInt = Color.parseColor("#FBC02D"), // kuning agar beda dari marker member
            withArrow = false,
            isLive = false
        )
    }
}