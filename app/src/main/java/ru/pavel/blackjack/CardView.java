package ru.pavel.blackjack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public class CardView extends View {

    public enum Suit { SPADES, HEARTS, DIAMONDS, CLUBS }

    private final Suit suit;
    private final int rank; // 2..10, 11=J, 12=Q, 13=K, 14=A
    private boolean faceUp;

    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint symbolPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint backPatternPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    public CardView(Context context, Suit suit, int rank, boolean faceUp) {
        super(context);
        this.suit = suit;
        this.rank = rank;
        this.faceUp = faceUp;

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(3f);
        borderPaint.setColor(Color.parseColor("#2B2B2B"));

        backPatternPaint.setStyle(Paint.Style.STROKE);
        backPatternPaint.setStrokeWidth(2.5f);
        backPatternPaint.setColor(Color.parseColor("#D4AF37"));
    }

    public void setFaceUp(boolean faceUp) {
        this.faceUp = faceUp;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float r = w * 0.10f;

        rect.set(2f, 2f, w - 2f, h - 2f);

        if (!faceUp) {
            // Рубашка карты
            cardPaint.setStyle(Paint.Style.FILL);
            cardPaint.setColor(Color.parseColor("#7B1818"));
            canvas.drawRoundRect(rect, r, r, cardPaint);
            canvas.drawRoundRect(rect, r, r, borderPaint);

            RectF inner = new RectF(w * 0.12f, h * 0.08f, w * 0.88f, h * 0.92f);
            canvas.drawRoundRect(inner, r * 0.5f, r * 0.5f, backPatternPaint);
            canvas.drawLine(inner.left, inner.top, inner.right, inner.bottom, backPatternPaint);
            canvas.drawLine(inner.right, inner.top, inner.left, inner.bottom, backPatternPaint);
            return;
        }

        // Лицевая сторона
        cardPaint.setStyle(Paint.Style.FILL);
        cardPaint.setColor(Color.parseColor("#FAF8F2"));
        canvas.drawRoundRect(rect, r, r, cardPaint);
        canvas.drawRoundRect(rect, r, r, borderPaint);

        int color = (suit == Suit.HEARTS || suit == Suit.DIAMONDS)
                ? Color.parseColor("#C62828")
                : Color.parseColor("#181818");
        symbolPaint.setColor(color);
        symbolPaint.setStyle(Paint.Style.FILL);

        // Номинал в левом верхнем углу
        String label = getRankLabel();
        symbolPaint.setTextSize(w * 0.25f);
        symbolPaint.setFakeBoldText(true);
        canvas.drawText(label, w * 0.12f, h * 0.22f, symbolPaint);

        // Маленькая масть под номиналом
        drawSuit(canvas, w * 0.21f, h * 0.33f, w * 0.09f);

        // Крупная масть в центре
        drawSuit(canvas, w * 0.54f, h * 0.62f, w * 0.24f);
    }

    private String getRankLabel() {
        switch (rank) {
            case 11: return "В";
            case 12: return "Д";
            case 13: return "К";
            case 14: return "Т";
            default: return String.valueOf(rank);
        }
    }

    private void drawSuit(Canvas canvas, float cx, float cy, float size) {
        path.reset();
        switch (suit) {
            case DIAMONDS:
                path.moveTo(cx, cy - size);
                path.lineTo(cx + size * 0.72f, cy);
                path.lineTo(cx, cy + size);
                path.lineTo(cx - size * 0.72f, cy);
                path.close();
                canvas.drawPath(path, symbolPaint);
                break;

            case HEARTS:
                path.moveTo(cx, cy + size * 0.9f);
                path.cubicTo(cx - size * 1.4f, cy, cx - size * 0.7f, cy - size * 1.0f, cx, cy - size * 0.35f);
                path.cubicTo(cx + size * 0.7f, cy - size * 1.0f, cx + size * 1.4f, cy, cx, cy + size * 0.9f);
                path.close();
                canvas.drawPath(path, symbolPaint);
                break;

            case SPADES:
                path.moveTo(cx, cy - size * 0.95f);
                path.cubicTo(cx + size * 1.35f, cy, cx + size * 0.65f, cy + size * 0.85f, cx, cy + size * 0.35f);
                path.cubicTo(cx - size * 0.65f, cy + size * 0.85f, cx - size * 1.35f, cy, cx, cy - size * 0.95f);
                path.close();
                canvas.drawPath(path, symbolPaint);
                // Ножка пики
                path.reset();
                path.moveTo(cx, cy + size * 0.25f);
                path.lineTo(cx + size * 0.28f, cy + size * 0.95f);
                path.lineTo(cx - size * 0.28f, cy + size * 0.95f);
                path.close();
                canvas.drawPath(path, symbolPaint);
                break;

            case CLUBS:
                float r = size * 0.42f;
                canvas.drawCircle(cx, cy - size * 0.38f, r, symbolPaint);
                canvas.drawCircle(cx - size * 0.40f, cy + size * 0.15f, r, symbolPaint);
                canvas.drawCircle(cx + size * 0.40f, cy + size * 0.15f, r, symbolPaint);
                path.moveTo(cx, cy + size * 0.15f);
                path.lineTo(cx + size * 0.26f, cy + size * 0.95f);
                path.lineTo(cx - size * 0.26f, cy + size * 0.95f);
                path.close();
                canvas.drawPath(path, symbolPaint);
                break;
        }
    }
}
