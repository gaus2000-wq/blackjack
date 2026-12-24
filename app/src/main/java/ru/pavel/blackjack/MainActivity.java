package ru.pavel.blackjack;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static class Card {
        final CardView.Suit suit;
        final int rank; // 2..14

        Card(CardView.Suit suit, int rank) {
            this.suit = suit;
            this.rank = rank;
        }

        int getValue() {
            if (rank >= 11 && rank <= 13) return 10;
            if (rank == 14) return 11;
            return rank;
        }
    }

    private final List<Card> shoe = new ArrayList<>();
    private final List<Card> dealerHand = new ArrayList<>();
    private final List<Card> playerHand = new ArrayList<>();

    private int balance = 1000;
    private int roundStartBalance = 1000;
    private int currentBet = 50;
    private boolean roundActive = false;
    private boolean dealerHoleHidden = false;
    private boolean insurancePending = false;

    private long totalHands = 0;
    private long totalWon = 0;
    private long totalLost = 0;

    private TextView tvBalance;
    private TextView tvStats;
    private TextView tvBet;
    private TextView tvDealerScore;
    private TextView tvPlayerScore;
    private TextView tvStatus;
    private LinearLayout dealerCardsRow;
    private LinearLayout playerCardsRow;

    private LinearLayout bettingPanel;
    private LinearLayout actionPanel;
    private LinearLayout insurancePanel;
    private Button btnTakeInsurance;
    private Button btnDouble;
    private Button btnRefill;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("blackjack_prefs", MODE_PRIVATE);
        balance = prefs.getInt("balance", 1000);
        if (balance <= 0) balance = 1000;

        totalHands = prefs.getLong("stat_hands", 0L);
        totalWon = prefs.getLong("stat_won", 0L);
        totalLost = prefs.getLong("stat_lost", 0L);

        initShoe();
        buildUI();
        updateUI();
    }

    private void initShoe() {
        shoe.clear();
        for (int d = 0; d < 4; d++) {
            for (CardView.Suit s : CardView.Suit.values()) {
                for (int r = 2; r <= 14; r++) {
                    shoe.add(new Card(s, r));
                }
            }
        }
        Collections.shuffle(shoe);
    }

    private Card drawCard() {
        if (shoe.size() < 52) {
            initShoe();
        }
        return shoe.remove(shoe.size() - 1);
    }
	private int calculateScore(List<Card> hand) {
        int sum = 0;
        int aces = 0;
        for (Card c : hand) {
            sum += c.getValue();
            if (c.rank == 14) aces++;
        }
        while (sum > 21 && aces > 0) {
            sum -= 10;
            aces--;
        }
        return sum;
    }

    private boolean isNaturalBlackjack(List<Card> hand) {
        return hand.size() == 2 && calculateScore(hand) == 21;
    }

    private void buildUI() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B3B20"));
        int pad = dp(14);
        root.setPadding(pad, dp(24), pad, dp(10));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("БЛЭКДЖЕК");
        tvTitle.setTextColor(Color.parseColor("#D4AF37"));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tvTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        topBar.addView(tvTitle, titleLp);

        tvBalance = new TextView(this);
        tvBalance.setTextColor(Color.WHITE);
        tvBalance.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        tvBalance.setTypeface(null, Typeface.BOLD);
        topBar.addView(tvBalance);

        root.addView(topBar);

        tvStats = new TextView(this);
        tvStats.setTextColor(Color.parseColor("#A5D6A7"));
        tvStats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvStats.setGravity(Gravity.END);
        tvStats.setPadding(0, dp(2), 0, dp(4));
        root.addView(tvStats);

        tvDealerScore = createSectionLabel("Дилер");
        root.addView(tvDealerScore);

        dealerCardsRow = createCardRow();
        root.addView(dealerCardsRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(136)));

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#FFF8E1"));
        tvStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(dp(8), dp(10), dp(8), dp(10));
        GradientDrawable statusBg = new GradientDrawable();
        statusBg.setColor(Color.parseColor("#145A32"));
        statusBg.setCornerRadius(dp(10));
        statusBg.setStroke(dp(1), Color.parseColor("#D4AF37"));
        tvStatus.setBackground(statusBg);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statusLp.setMargins(0, dp(8), 0, dp(8));
        root.addView(tvStatus, statusLp);
		tvPlayerScore = createSectionLabel("Игрок");
        root.addView(tvPlayerScore);

        playerCardsRow = createCardRow();
        root.addView(playerCardsRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(136)));

        View spacer = new View(this);
        root.addView(spacer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        tvBet = new TextView(this);
        tvBet.setTextColor(Color.parseColor("#FFD54F"));
        tvBet.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tvBet.setTypeface(null, Typeface.BOLD);
        tvBet.setGravity(Gravity.CENTER);
        tvBet.setPadding(0, dp(4), 0, dp(8));
        root.addView(tvBet);

        bettingPanel = new LinearLayout(this);
        bettingPanel.setOrientation(LinearLayout.VERTICAL);

        LinearLayout chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setGravity(Gravity.CENTER);
        chipsRow.addView(createChipButton("+10", "#1E88E5", () -> addBet(10)));
        chipsRow.addView(createChipButton("+50", "#D32F2F", () -> addBet(50)));
        chipsRow.addView(createChipButton("+100", "#2E7D32", () -> addBet(100)));
        chipsRow.addView(createChipButton("Сброс", "#546E7A", this::resetBet));
        bettingPanel.addView(chipsRow);

        Button btnDeal = createActionButton("СДАТЬ КАРТЫ", "#D4AF37", Color.BLACK, this::startRound);
        LinearLayout.LayoutParams dealLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        dealLp.setMargins(0, dp(8), 0, 0);
        bettingPanel.addView(btnDeal, dealLp);

        btnRefill = createActionButton("ПОПОЛНИТЬ БАНК (+1000)", "#2E7D32", Color.WHITE, () -> {
            balance += 1000;
            currentBet = 50;
            saveBalance();
            tvStatus.setText("Банк пополнен. Делай ставку!");
            updateUI();
        });
        LinearLayout.LayoutParams refillLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46));
        refillLp.setMargins(0, dp(6), 0, 0);
        bettingPanel.addView(btnRefill, refillLp);

        root.addView(bettingPanel);

        insurancePanel = new LinearLayout(this);
        insurancePanel.setOrientation(LinearLayout.HORIZONTAL);
        insurancePanel.setGravity(Gravity.CENTER);

        btnTakeInsurance = createActionButton("СТРАХОВКА", "#0277BD", Color.WHITE, () -> resolveInsurance(true));
        Button btnSkipInsurance = createActionButton("БЕЗ СТРАХОВКИ", "#546E7A", Color.WHITE, () -> resolveInsurance(false));

        LinearLayout.LayoutParams insLp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        insLp.setMargins(dp(4), 0, dp(4), 0);
        insurancePanel.addView(btnTakeInsurance, insLp);
        insurancePanel.addView(btnSkipInsurance, insLp);

        root.addView(insurancePanel);

        actionPanel = new LinearLayout(this);
        actionPanel.setOrientation(LinearLayout.HORIZONTAL);
        actionPanel.setGravity(Gravity.CENTER);

        Button btnHit = createActionButton("ЕЩЁ", "#2E7D32", Color.WHITE, this::playerHit);
        Button btnStand = createActionButton("ХВАТИТ", "#C62828", Color.WHITE, this::playerStand);
        btnDouble = createActionButton("УДВОИТЬ", "#EF6C00", Color.WHITE, this::playerDouble);

        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        actLp.setMargins(dp(4), 0, dp(4), 0);
        actionPanel.addView(btnHit, actLp);
        actionPanel.addView(btnStand, actLp);
        actionPanel.addView(btnDouble, actLp);

        root.addView(actionPanel);

        TextView tvFooter = new TextView(this);
        tvFooter.setText("Разработчик: просто Паша");
        tvFooter.setTextColor(Color.parseColor("#81C784"));
        tvFooter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvFooter.setGravity(Gravity.CENTER);
        tvFooter.setPadding(0, dp(10), 0, dp(2));
        root.addView(tvFooter);

        setContentView(root);
        tvStatus.setText("Выбери ставку и нажми «Сдать карты»");
    }
	   private void addBet(int amount) {
        if (roundActive) return;
        if (currentBet + amount <= balance) {
            currentBet += amount;
        } else {
            currentBet = balance;
        }
        updateUI();
    }

    private void resetBet() {
        if (roundActive) return;
        currentBet = Math.min(10, balance);
        updateUI();
    }

    private void startRound() {
        if (roundActive) return;
        if (balance <= 0) {
            tvStatus.setText("Банк пуст — нажми «Пополнить банк»");
            updateUI();
            return;
        }
        if (currentBet <= 0) currentBet = Math.min(10, balance);
        if (currentBet > balance) currentBet = balance;

        roundStartBalance = balance;
        balance -= currentBet;
        saveBalance();

        dealerHand.clear();
        playerHand.clear();

        playerHand.add(drawCard());
        dealerHand.add(drawCard());
        playerHand.add(drawCard());
        dealerHand.add(drawCard());

        roundActive = true;
        dealerHoleHidden = true;
        insurancePending = false;

        boolean playerBJ = isNaturalBlackjack(playerHand);
        boolean dealerBJ = isNaturalBlackjack(dealerHand);

        int insCost = currentBet / 2;
        if (dealerHand.get(0).rank == 14 && !playerBJ && insCost > 0 && balance >= insCost) {
            insurancePending = true;
            btnTakeInsurance.setText("СТРАХОВКА (" + insCost + ")");
            tvStatus.setText("У дилера Туз! Застраховать от Блэкджека?");
            updateUI();
            return;
        }

        if (playerBJ || dealerBJ) {
            finishImmediateBlackjacks(playerBJ, dealerBJ);
        } else {
            tvStatus.setText("Твой ход: добирай или останавливайся");
        }
        updateUI();
    }

    private void resolveInsurance(boolean take) {
        if (!insurancePending) return;
        insurancePending = false;

        int insCost = currentBet / 2;
        if (take && balance >= insCost) {
            balance -= insCost;
            saveBalance();
        } else {
            take = false;
        }

        boolean dealerBJ = isNaturalBlackjack(dealerHand);
        if (dealerBJ) {
            dealerHoleHidden = false;
            roundActive = false;
            if (take) {
                balance += insCost * 3;
                tvStatus.setText("У дилера Блэкджек! Страховка спасла банк");
            } else {
                tvStatus.setText("У дилера Блэкджек. Ставка ушла");
            }
            recordRoundStats();
        } else {
            if (take) {
                tvStatus.setText("Блэкджека нет (страховка сгорела). Твой ход!");
            } else {
                tvStatus.setText("Блэкджека у дилера нет. Твой ход!");
            }
        }
        updateUI();
    }

    private void finishImmediateBlackjacks(boolean playerBJ, boolean dealerBJ) {
        dealerHoleHidden = false;
        roundActive = false;
        if (playerBJ && dealerBJ) {
            balance += currentBet;
            tvStatus.setText("Оба с Блэкджеком! Ничья (возврат ставки)");
        } else if (playerBJ) {
            int win = (int) (currentBet * 2.5);
            balance += win;
            tvStatus.setText("БЛЭКДЖЕК! Выплата 3:2 (+" + (win - currentBet) + ")");
        } else {
            tvStatus.setText("У дилера Блэкджек. Ставка ушла");
        }
        recordRoundStats();
    }
	    private void playerHit() {
        if (!roundActive || insurancePending) return;
        playerHand.add(drawCard());
        int score = calculateScore(playerHand);
        if (score > 21) {
            dealerHoleHidden = false;
            roundActive = false;
            tvStatus.setText("Перебор (" + score + "). Партия за дилером");
            recordRoundStats();
        } else if (score == 21) {
            playerStand();
            return;
        }
        updateUI();
    }

    private void playerDouble() {
        if (!roundActive || insurancePending || playerHand.size() != 2 || balance < currentBet) return;
        balance -= currentBet;
        currentBet *= 2;
        saveBalance();

        playerHand.add(drawCard());
        int score = calculateScore(playerHand);
        if (score > 21) {
            dealerHoleHidden = false;
            roundActive = false;
            tvStatus.setText("Удвоение и перебор (" + score + ")");
            currentBet /= 2;
            if (currentBet > balance && balance > 0) {
                currentBet = balance;
            }
            recordRoundStats();
            updateUI();
        } else {
            playerStand(true);
        }
    }

    private void playerStand() {
        playerStand(false);
    }

    private void playerStand(boolean doubled) {
        if (!roundActive || insurancePending) return;
        dealerHoleHidden = false;
        roundActive = false;

        while (calculateScore(dealerHand) < 17) {
            dealerHand.add(drawCard());
        }

        int pScore = calculateScore(playerHand);
        int dScore = calculateScore(dealerHand);

        if (dScore > 21) {
            balance += currentBet * 2;
            tvStatus.setText("У дилера перебор (" + dScore + ")! Твоя победа +" + currentBet);
        } else if (pScore > dScore) {
            balance += currentBet * 2;
            tvStatus.setText("Победа! " + pScore + " против " + dScore + " (+" + currentBet + ")");
        } else if (pScore < dScore) {
            tvStatus.setText("Дилер старше: " + dScore + " против " + pScore);
        } else {
            balance += currentBet;
            tvStatus.setText("Ровно (" + pScore + " : " + dScore + "). Ничья, ставка возвращена");
        }

        if (doubled) {
            currentBet /= 2;
        }
        if (currentBet > balance && balance > 0) {
            currentBet = balance;
        }
        recordRoundStats();
        updateUI();
    }

    private void recordRoundStats() {
        totalHands++;
        int net = balance - roundStartBalance;
        if (net > 0) {
            totalWon += net;
        } else if (net < 0) {
            totalLost += Math.abs(net);
        }
        prefs.edit()
                .putInt("balance", balance)
                .putLong("stat_hands", totalHands)
                .putLong("stat_won", totalWon)
                .putLong("stat_lost", totalLost)
                .apply();
    }

    private void saveBalance() {
        prefs.edit().putInt("balance", balance).apply();
    }

    private void updateUI() {
        tvBalance.setText("Банк: " + balance);
        tvStats.setText("Раздач: " + totalHands + "  |  Выигрыш: " + totalWon + "  |  Проигрыш: " + totalLost);
        tvBet.setText("Ставка: " + currentBet);

        renderHand(dealerCardsRow, dealerHand, true);
        renderHand(playerCardsRow, playerHand, false);

        if (dealerHand.isEmpty()) {
            tvDealerScore.setText("Дилер");
        } else if (dealerHoleHidden) {
            tvDealerScore.setText("Дилер: " + dealerHand.get(0).getValue() + " + ?");
        } else {
            tvDealerScore.setText("Дилер: " + calculateScore(dealerHand));
        }

        if (playerHand.isEmpty()) {
            tvPlayerScore.setText("Игрок");
        } else {
            tvPlayerScore.setText("Игрок: " + calculateScore(playerHand));
        }

        bettingPanel.setVisibility(roundActive ? View.GONE : View.VISIBLE);
        insurancePanel.setVisibility((roundActive && insurancePending) ? View.VISIBLE : View.GONE);
        actionPanel.setVisibility((roundActive && !insurancePending) ? View.VISIBLE : View.GONE);

        if (roundActive && !insurancePending) {
            boolean canDouble = (playerHand.size() == 2) && (balance >= currentBet);
            btnDouble.setEnabled(canDouble);
            btnDouble.setAlpha(canDouble ? 1.0f : 0.4f);
        }

        btnRefill.setVisibility((!roundActive && balance < 50) ? View.VISIBLE : View.GONE);
    }

    private void renderHand(LinearLayout row, List<Card> hand, boolean isDealer) {
        row.removeAllViews();
        int count = hand.size();
        int overlap = 0;
        if (count == 4) overlap = -dp(22);
        else if (count == 5) overlap = -dp(36);
        else if (count >= 6) overlap = -dp(46);

        for (int i = 0; i < count; i++) {
            Card c = hand.get(i);
            boolean faceUp = !(isDealer && i == 1 && dealerHoleHidden);
            CardView view = new CardView(this, c.suit, c.rank, faceUp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(84), dp(124));
            int leftMargin = (i == 0) ? dp(2) : (overlap < 0 ? overlap : dp(6));
            lp.setMargins(leftMargin, dp(4), dp(2), dp(4));
            view.setLayoutParams(lp);
            row.addView(view);
        }
    }

    private TextView createSectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#C8E6C9"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(dp(4), dp(6), dp(4), dp(4));
        return tv;
    }

    private LinearLayout createCardRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(false);
        return row;
    }

    private Button createChipButton(String text, String hexColor, Runnable action) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(null, Typeface.BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(2), Color.WHITE);
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        lp.setMargins(dp(4), 0, dp(4), 0);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private Button createActionButton(String text, String hexColor, int textColor, Runnable action) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(null, Typeface.BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(10));
        btn.setBackground(bg);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
