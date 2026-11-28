package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextPaint;

import androidx.core.content.res.ResourcesCompat;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;

/**
 * 诗词分享卡片生成器
 * 用 Canvas 绘制精美诗词卡片，输出为 Bitmap
 */
public class PoemCardGenerator {

    // 卡片尺寸常量
    private static final int CARD_WIDTH = 1080;
    private static final int CARD_PADDING = 60;
    private static final int CARD_RADIUS = 32;
    private static final int BORDER_WIDTH = 2;

    // 文字区域宽度
    private static final float TEXT_WIDTH = CARD_WIDTH - CARD_PADDING * 2;

    // 颜色
    private static final int BG_COLOR_TOP = Color.parseColor("#FFF8F0");
    private static final int BG_COLOR_BOTTOM = Color.parseColor("#F5EDE0");
    private static final int BORDER_COLOR = Color.parseColor("#D4C5A0");
    private static final int TEXT_COLOR = Color.parseColor("#3A3226");
    private static final int META_COLOR = Color.parseColor("#6B5D4F");
    private static final int WATERMARK_COLOR = Color.parseColor("#B5A898");

    /**
     * 生成诗词卡片 Bitmap
     */
    public static Bitmap generateCard(Context context, Poem poem) {
        // 加载霞鹭文楷字体
        Typeface typeface = null;
        try {
            typeface = ResourcesCompat.getFont(context, R.font.xialuwenkai);
        } catch (Exception e) {
            // 降级为默认字体
        }

        // 创建画笔
        TextPaint contentPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        contentPaint.setColor(TEXT_COLOR);
        contentPaint.setTextSize(48f); // 22sp ~ 48px at 1080px width
        contentPaint.setTypeface(typeface);
        if (typeface == null) {
            contentPaint.setFakeBoldText(true);
        }

        TextPaint metaPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        metaPaint.setColor(META_COLOR);
        metaPaint.setTextSize(36f);
        metaPaint.setFakeBoldText(true);

        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(TEXT_COLOR);
        titlePaint.setTextSize(40f);
        titlePaint.setTypeface(typeface);
        if (typeface == null) {
            titlePaint.setFakeBoldText(true);
        }

        TextPaint watermarkPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        watermarkPaint.setColor(WATERMARK_COLOR);
        watermarkPaint.setTextSize(28f);

        // ---- 计算布局 ----

        // 解析诗词内容（按行拆分，处理超长行自动换行）
        String content = poem.getContent() != null
                ? poem.getContent().replace("\r", "")
                : "";
        String[] rawLines = content.split("\n");
        java.util.List<String> layoutLines = new java.util.ArrayList<>();
        for (String line : rawLines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            // 测量是否需要折行
            float lineWidth = contentPaint.measureText(trimmed);
            if (lineWidth <= TEXT_WIDTH) {
                layoutLines.add(trimmed);
            } else {
                // 折行处理
                int start = 0;
                while (start < trimmed.length()) {
                    int count = contentPaint.breakText(
                            trimmed, start, trimmed.length(), true, TEXT_WIDTH, null);
                    if (count == 0) count = 1;
                    layoutLines.add(trimmed.substring(start, start + count));
                    start += count;
                }
            }
        }

        // 计算总高度
        float lineHeight = 72f; // 行高
        float contentHeight = layoutLines.size() * lineHeight;

        // 作者行
        String metaLine = poem.getDynasty() + " · " + poem.getAuthor();

        // 标题
        String titleLine = "《" + poem.getTitle() + "》";

        // 水印
        String watermark = "—— 来自「诗词App」";

        // 各区域间距
        float topMargin = 80f;
        float metaGap = 40f;     // 诗词 -> 作者间距
        float titleGap = 24f;    // 作者 -> 标题间距
        float watermarkGap = 48f; // 标题 -> 水印间距
        float bottomMargin = 60f;

        float totalHeight = topMargin
                + contentHeight
                + metaGap + metaPaint.getTextSize() + metaPaint.descent()
                + titleGap + titlePaint.getTextSize() + titlePaint.descent()
                + watermarkGap + watermarkPaint.getTextSize() + watermarkPaint.descent()
                + bottomMargin;

        int cardHeight = (int) Math.ceil(totalHeight);

        // ---- 绘制 ----
        Bitmap bitmap = Bitmap.createBitmap(CARD_WIDTH, cardHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // 背景渐变
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        LinearGradient gradient = new LinearGradient(
                0, 0, 0, cardHeight,
                BG_COLOR_TOP, BG_COLOR_BOTTOM,
                Shader.TileMode.CLAMP);
        bgPaint.setShader(gradient);

        // 圆角路径
        RectF rect = new RectF(0, 0, CARD_WIDTH, cardHeight);
        Path clipPath = new Path();
        clipPath.addRoundRect(rect, CARD_RADIUS, CARD_RADIUS, Path.Direction.CW);
        canvas.clipPath(clipPath);

        // 绘制背景
        canvas.drawPaint(bgPaint);

        // 绘制边框
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(BORDER_COLOR);
        borderPaint.setStrokeWidth(BORDER_WIDTH);
        RectF borderRect = new RectF(
                BORDER_WIDTH / 2f, BORDER_WIDTH / 2f,
                CARD_WIDTH - BORDER_WIDTH / 2f, cardHeight - BORDER_WIDTH / 2f);
        canvas.drawRoundRect(borderRect, CARD_RADIUS, CARD_RADIUS, borderPaint);

        // 绘制诗词内容（居中）
        float y = topMargin;
        for (String line : layoutLines) {
            float lineW = contentPaint.measureText(line);
            float x = (CARD_WIDTH - lineW) / 2f;
            canvas.drawText(line, x, y - contentPaint.ascent(), contentPaint);
            y += lineHeight;
        }

        // 绘制作者/朝代
        y += metaGap;
        float metaW = metaPaint.measureText(metaLine);
        float metaX = (CARD_WIDTH - metaW) / 2f;
        canvas.drawText(metaLine, metaX, y - metaPaint.ascent(), metaPaint);
        y += metaPaint.getTextSize() + metaPaint.descent();

        // 绘制标题
        y += titleGap;
        float titleW = titlePaint.measureText(titleLine);
        // 标题过长时缩放到一行
        if (titleW > TEXT_WIDTH) {
            titlePaint.setTextSize(32f);
            titleW = titlePaint.measureText(titleLine);
        }
        float titleX = (CARD_WIDTH - titleW) / 2f;
        canvas.drawText(titleLine, titleX, y - titlePaint.ascent(), titlePaint);
        y += titlePaint.getTextSize() + titlePaint.descent();

        // 绘制水印
        y += watermarkGap;
        float wmW = watermarkPaint.measureText(watermark);
        float wmX = (CARD_WIDTH - wmW) / 2f;
        canvas.drawText(watermark, wmX, y - watermarkPaint.ascent(), watermarkPaint);

        return bitmap;
    }
}
