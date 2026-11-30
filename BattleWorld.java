import greenfoot.*;
import java.util.*;

/**
 * BattleWorld - the TURN-BASED CARD BATTLE (based on the Glyphbound card prototype).
 *
 * How a turn works:
 *   1. You get 3 energy and draw 5 cards from your deck.
 *   2. Click a card. Single-target attacks then need a click on an enemy;
 *      other cards play immediately.
 *   3. Click "End Turn". Every enemy does the move shown above its head.
 *
 * What is special in Legenda Demak:
 *   - RADEN's attack cards MARK the enemy they hit (yellow crosshair).
 *   - DYAH's attack cards on a MARKED enemy are a KOMBO: damage x2, and extra glyph charge.
 *   - Every card you play charges the GLYPH meter (a KOMBO charges it a little extra).
 *     When it is full, press the Glif button to solve a calm, timed puzzle (card pairs /
 *     cube sequence / stacking blocks). Success unleashes the glyph power of this area.
 *     The meter is meant to fill about once every 3-4 turns - tune it with the constants below.
 *   - FINAL BATTLE (Portuguese Fort): the same rules, but the glyph power uses ALL THREE glyphs.
 *   - Bosses have a SHIELD: plain hits only chip it. KOMBO hits and glyph powers break it.
 *   - Win = every enemy dead -> heal fully, pick 1 of 3 new cards for your deck.
 *   - Lose = party HP reaches 0.
 */
public class BattleWorld extends World {

    private static final int HAND_SIZE = 5;
    private static final int MAX_HAND = 7;
    private static final int ENERGY_PER_TURN = 3;

    // ---- GLYPH TUNING KNOBS: change these numbers to make the glyph faster / slower ----
    private static final int GLYPH_MAX = 8;           // charge needed to fill the meter (was 6 = too fast)
    private static final int CHARGE_PER_CARD = 1;     // every card you play
    private static final int CHARGE_PER_COMBO = 1;    // EXTRA charge for a KOMBO (was +2)
    private static final int HAND_Y = 505;
    private static final int RAISED_Y = 466;

    // The game is always in exactly one of these states. Using an enum makes the code
    // easy to read: "if (state == State.PLAYER_TURN)".
    private enum State { PLAYER_TURN, ENEMY_TURN, PUZZLE, REWARD, LOST }

    private int stageId;                  // used to retry this battle after a defeat
    private Element area;
    private int nextStage;
    private boolean finalBattle;          // the Portuguese Fort fight: no reward cards, all 3 glyph powers
    private int glyphUses = 0;            // how many glyph puzzles were started (final battle rotates them)
    private int pulse = 0;                // animation counter for the "glyph ready" button

    private BattleHero raden, dyah;
    private Button endTurnButton, glyphButton;
    private GreenfootImage base;          // the finished background, copied again every time the HUD is redrawn

    private ArrayList<BattleEnemy> enemies = new ArrayList<BattleEnemy>();
    private ArrayList<CardActor> hand = new ArrayList<CardActor>();
    private ArrayList<CardActor> rewardCards = new ArrayList<CardActor>();
    private ArrayList<Card> drawPile;
    private ArrayList<Card> discardPile = new ArrayList<Card>();
    private CardActor selected = null;
    private GlyphPuzzle puzzle = null;
    private List<TouchControl> numberPad = new ArrayList<TouchControl>();   // touch buttons 1..n shown during a puzzle

    private State state;
    private int energy, block, turn, timer, enemyIndex;
    private int glyphCharge = 0;
    private int comboCount = 0;
    private int mouseX = -1, mouseY = -1;
    private boolean dirty = true;
    private String banner = "";

    public void restartBattle() {
        Greenfoot.setWorld(new BattleWorld(stageId, area, nextStage, finalBattle));
    }

    /** Quick test: right-click BattleWorld in Greenfoot > new BattleWorld(). */
    public BattleWorld() {
        this(GameState.STAGE_TIRTA_BATTLE, Element.AIR, GameState.STAGE_STORY_1);
    }

    public BattleWorld(int stageId, Element area, int nextStage) {
        this(stageId, area, nextStage, false);
    }

    /** The full constructor. 'finalBattle' = true is used by the boss at the Portuguese Fort. */
    public BattleWorld(int stageId, Element area, int nextStage, boolean finalBattle) {
        super(800, 600, 1);                // this screen is taller than the others (cards need room)
        addObject(new SettingsButton(), 32, 32);
        this.stageId = stageId;
        this.area = area;
        this.nextStage = nextStage;
        this.finalBattle = finalBattle;
        GameState.ensureDeck();

        setPaintOrder(ScreenTint.class, FloatingText.class, GlyphPuzzle.class, TouchControl.class,
                CardPlayParticle.class, CardActor.class, Button.class,
                GlyphBlast.class, BattleEnemy.class, BattleHero.class);

        buildBackground();

        raden = new BattleHero(true);
        addObject(raden, 110, 245);
        dyah = new BattleHero(false);
        addObject(dyah, 225, 262);

        spawnEnemies(groupFor(area));

        drawPile = new ArrayList<Card>(GameState.deck);
        Collections.shuffle(drawPile);

        // The buttons sit BELOW the enemy health bars, inside the card panel (y > 375), so they never cover a boss.
        glyphButton = new Button("Glif 0/" + GLYPH_MAX, 110, 32);
        glyphButton.setAccent(glyphColor());
        glyphButton.setEnabled(false);
        addObject(glyphButton, 735, 398);
        endTurnButton = new Button("End Turn", 110, 36);
        addObject(endTurnButton, 735, 440);

        startPlayerTurn();
        redrawHud();
    }

    // ------------------------------------------------------------------ setup
    private void buildBackground() {
        // One background for every fight: the ruined temple arena (images/battle_bg.png, 800x600).
        // The picture already has its own dark card panel from y=375 down and needs no overlay.
        base = new GreenfootImage("battle_bg.png");
    }

    /** Which enemies appear in each area (minions first, the boss is always last = rightmost). */
    private EnemyType[] groupFor(Element e) {
        if (finalBattle) return new EnemyType[]{EnemyType.PRAJURIT, EnemyType.PENEMBAK, EnemyType.KAPTEN};
        switch (e) {
            case AIR:   return new EnemyType[]{EnemyType.POCONG, EnemyType.KUNTILANAK, EnemyType.BUTO_IJO};
            case SURYA: return new EnemyType[]{EnemyType.POCONG, EnemyType.KUNTILANAK, EnemyType.GENDERUWO};
            default:    return new EnemyType[]{EnemyType.WAYANG, EnemyType.WAYANG, EnemyType.RANGDA};
        }
    }

    private void spawnEnemies(EnemyType[] group) {
        int count = Math.max(1, Math.min(group.length, 3));
        int[][] layouts = {{600}, {440, 650}, {385, 505, 670}};
        int[] xs = layouts[count - 1];
        for (int i = 0; i < count; i++) {
            BattleEnemy e = new BattleEnemy(group[i], Greenfoot.getRandomNumber(group[i].pattern.length()));
            enemies.add(e);
            addObject(e, xs[i], group[i].boss ? 255 : 250);
        }
    }

    // ------------------------------------------------------------- main loop
    public void act() {
        Sfx.music(Sfx.MUSIC_BATTLE);
        pulseGlyphButton();
        MouseInfo mi = Greenfoot.getMouseInfo();
        if (mi != null) {
            mouseX = mi.getX();
            mouseY = mi.getY();
        }
        if (Greenfoot.mouseClicked(null) && mi != null) {
            handleClick(mi.getX(), mi.getY());
        }

        updateHover();

        if (state == State.ENEMY_TURN) {
            runEnemyTurn();
        }
        if (dirty) {
            redrawHud();
            dirty = false;
        }
    }

    /** While the glyph is ready, the button gently pulses so you don't forget it. */
    private void pulseGlyphButton() {
        if (glyphButton == null || glyphButton.getWorld() == null) return;
        if (glyphCharge >= GLYPH_MAX && state == State.PLAYER_TURN) {
            pulse++;
            Color c = glyphColor();
            boolean bright = (pulse / 10) % 2 == 0;
            glyphButton.setAccent(bright ? new Color(255, 225, 80) : c.brighter());
        }
    }

    /** The colour of the glyph UI: the area's colour, or gold for the final battle. */
    private Color glyphColor() {
        return finalBattle ? new Color(255, 215, 90) : area.getColor();
    }

    private void handleClick(int mx, int my) {
        if (state == State.REWARD) {
            if (finalBattle) {                                  // no cards to pick: go on to the ending
                Greenfoot.setWorld(GameState.buildStage(nextStage));
            } else {
                pickReward(mx, my);
            }
            return;
        }
        if (state == State.LOST) {
            GameState.hp = GameState.maxHp;                     // revive for the retry
            Greenfoot.setWorld(new GameOverWorld(stageId));
            return;
        }
        if (state != State.PLAYER_TURN) return;                 // ignore clicks during enemy turn / puzzle

        if (endTurnButton.hit(mx, my)) {
            endPlayerTurn();
            return;
        }
        if (glyphButton.hit(mx, my) && glyphCharge >= GLYPH_MAX) {
            startPuzzle();
            return;
        }

        CardActor clicked = cardAt(mx, my);
        if (clicked != null) {
            Card c = clicked.getCard();
            if (clicked == selected) {
                deselect();
            } else if (c.cost > energy) {
                spawnText("Energi kurang", clicked.getX(), HAND_Y - 90, new Color(255, 200, 80));
            } else if (c.needsTarget()) {
                select(clicked);
            } else {
                playCard(clicked, null);
            }
            return;
        }

        if (selected != null) {
            BattleEnemy target = enemyAt(mx, my);
            if (target != null) {
                playCard(selected, target);
            } else {
                deselect();
            }
        }
    }

    private void updateHover() {
        if (state == State.REWARD) {                            // highlight the reward card under the mouse
            for (CardActor ca : rewardCards) {
                ca.setSelected(ca.hit(mouseX, mouseY));
            }
            return;
        }
        // Hover pop-up for hand cards
        if (state == State.PLAYER_TURN) {
            CardActor hovered = cardAt(mouseX, mouseY);
            for (CardActor ca : hand) {
                ca.setHovered(ca == hovered);
            }
        }
        BattleEnemy hoveredEnemy = null;
        if (state == State.PLAYER_TURN && selected != null) {
            hoveredEnemy = enemyAt(mouseX, mouseY);
        }
        for (BattleEnemy e : enemies) {
            e.setHighlight(e == hoveredEnemy);
        }
    }

    // ------------------------------------------------------------ hit testing
    private CardActor cardAt(int mx, int my) {
        CardActor best = null;
        for (CardActor ca : hand) {
            if (ca.hit(mx, my) && (best == null || Math.abs(mx - ca.getX()) < Math.abs(mx - best.getX()))) {
                best = ca;
            }
        }
        return best;
    }

    private BattleEnemy enemyAt(int mx, int my) {
        for (BattleEnemy e : enemies) {
            if (!e.isDead() && e.hit(mx, my)) return e;
        }
        return null;
    }

    // ------------------------------------------------------------------ turns
    private void startPlayerTurn() {
        state = State.PLAYER_TURN;
        turn++;
        energy = ENERGY_PER_TURN;
        block = 0;                                              // block does not carry over
        banner = "Giliranmu";
        endTurnButton.setEnabled(true);
        for (int i = 0; i < HAND_SIZE; i++) drawCard();
        Sfx.play(Sfx.pick(Sfx.DRAW1, Sfx.DRAW2, Sfx.DRAW3));    // one "cards dealt" sound per turn
        layoutHand();
        refreshCards();
        updateGlyphButton();
        dirty = true;
    }

    private void endPlayerTurn() {
        deselect();
        discardHand();
        state = State.ENEMY_TURN;
        banner = "Giliran musuh";
        endTurnButton.setEnabled(false);
        glyphButton.setEnabled(false);
        enemyIndex = 0;
        timer = 25;
        dirty = true;
    }

    private void runEnemyTurn() {
        timer--;
        if (timer > 0) return;

        while (enemyIndex < enemies.size() && enemies.get(enemyIndex).isDead()) {
            enemyIndex++;
        }
        if (enemyIndex >= enemies.size()) {
            startPlayerTurn();
            return;
        }
        enemies.get(enemyIndex).takeTurn(this);
        enemyIndex++;
        timer = 35;
    }

    // ------------------------------------------------------------------ cards
    private void drawCard() {
        if (hand.size() >= MAX_HAND) return;
        if (drawPile.isEmpty()) {                               // reshuffle the discard pile into the draw pile
            drawPile.addAll(discardPile);
            discardPile.clear();
            Collections.shuffle(drawPile);
        }
        if (drawPile.isEmpty()) return;

        Card c = drawPile.remove(drawPile.size() - 1);
        CardActor ca = new CardActor(c);
        hand.add(ca);
        addObject(ca, 400, HAND_Y);
    }

    private void discardHand() {
        for (CardActor ca : hand) {
            discardPile.add(ca.getCard());
            removeObject(ca);
        }
        hand.clear();
        selected = null;
    }

    private void layoutHand() {
        int n = hand.size();
        if (n == 0) return;
        int spacing = Math.min(112, 700 / n);
        int startX = 400 - (n - 1) * spacing / 2;
        for (int i = 0; i < n; i++) {
            CardActor ca = hand.get(i);
            ca.setLocation(startX + i * spacing, ca == selected ? RAISED_Y : HAND_Y);
        }
    }

    private void refreshCards() {
        for (CardActor ca : hand) {
            ca.setPlayable(ca.getCard().cost <= energy);
        }
    }

    private void select(CardActor ca) {
        if (selected != null) selected.setSelected(false);
        selected = ca;
        ca.setSelected(true);
        banner = "Pilih target";
        layoutHand();
        dirty = true;
    }

    private void deselect() {
        if (selected != null) selected.setSelected(false);
        selected = null;
        if (state == State.PLAYER_TURN) banner = "Giliranmu";
        layoutHand();
        dirty = true;
    }

    /** The heart of the game: what happens when a card is played. */
    private void playCard(CardActor ca, BattleEnemy target) {
        Card c = ca.getCard();
        energy -= c.cost;

        Sfx.play(Sfx.CARD);
        // The hero who owns the card plays an animation.
        if (c.block > 0) raden.guard(70);
        else if (c.owner == Card.Owner.RADEN) raden.attack();
        else dyah.attack();

        if (c.damage > 0) {
            if (c.allEnemies) {
                for (BattleEnemy e : new ArrayList<BattleEnemy>(enemies)) {   // loop over a COPY of the list
                    if (!e.isDead()) strike(c, e);
                }
            } else {
                strike(c, target);
            }
        }
        if (c.block > 0) {
            block += c.block;
            Sfx.play(Sfx.BLOCK);
            spawnText("+" + c.block + " Block", 170, 150, new Color(130, 205, 255), 24);
        }
        if (c.heal > 0) {
            int healed = Math.min(c.heal, GameState.maxHp - GameState.hp);
            GameState.hp += healed;
            Sfx.play(Sfx.HEAL);
            spawnText("+" + healed + " HP", 170, 150, new Color(110, 255, 140), 24);
        }

        hand.remove(ca);
        ca.playFlash();
        removeObject(ca);
        discardPile.add(c);
        selected = null;
        banner = "Giliranmu";

        addGlyphCharge(CHARGE_PER_CARD);                        // every card charges the glyph meter
        for (int i = 0; i < c.draw; i++) drawCard();

        layoutHand();
        refreshCards();
        updateGlyphButton();
        dirty = true;

        if (allEnemiesDead()) {
            win();
        }
    }

    /** One card hits one enemy: handles MARK and KOMBO. */
    private void strike(Card c, BattleEnemy e) {
        boolean combo = (c.owner == Card.Owner.DYAH) && e.isMarked();      // Dyah hitting a marked enemy
        int damage = combo ? c.damage * Card.COMBO_MULTIPLIER : c.damage;
        int x = e.getX();
        int y = e.getY();

        if (combo) {
            e.setMarked(false);                                 // the mark is used up
            comboCount++;
            addGlyphCharge(CHARGE_PER_COMBO);
            Sfx.play(Sfx.COMBO);
            spawnText("KOMBO!", x, y - (e.isBoss() ? 120 : 90), new Color(255, 230, 60), 30);
        }
        dealDamage(e, damage, combo);

        if (c.mark && !e.isDead()) {                            // Raden's cards mark what they hit
            e.setMarked(true);
        }
    }

    /** Damage + the floating number. 'strong' = combo / glyph (full damage to boss shields). */
    private void dealDamage(BattleEnemy e, int damage, boolean strong) {
        Sfx.play(Sfx.HIT);
        int dealt = e.takeDamage(damage, strong);
        int shieldHit = e.getLastShieldDamage();
        int y = e.getY() - (e.isBoss() ? 105 : 60);
        if (dealt > 0) {
            spawnText("-" + dealt, e.getX(), y, strong ? new Color(255, 215, 70) : new Color(255, 95, 95), 26);
        } else if (shieldHit > 0) {
            spawnText("-" + shieldHit + " Perisai", e.getX(), y, new Color(120, 190, 255), 22);
        } else {
            spawnText("Blocked", e.getX(), y, new Color(190, 190, 190));
        }
    }

    private void addGlyphCharge(int amount) {
        boolean wasReady = glyphCharge >= GLYPH_MAX;
        glyphCharge = Math.min(GLYPH_MAX, glyphCharge + amount);
        if (!wasReady && glyphCharge >= GLYPH_MAX) {
            Sfx.play(Sfx.GLYPH_READY);                          // ding! the glyph is ready
        }
    }

    private void updateGlyphButton() {
        if (glyphCharge >= GLYPH_MAX && state == State.PLAYER_TURN) {
            glyphButton.setLabel("GLIF SIAP!");
            glyphButton.setEnabled(true);
        } else {
            glyphButton.setLabel("Glif " + glyphCharge + "/" + GLYPH_MAX);
            glyphButton.setEnabled(false);
        }
    }

    // ---------------------------------------------------------- glyph puzzle
    private void startPuzzle() {
        deselect();
        state = State.PUZZLE;
        Sfx.play(Sfx.CLICK);
        // In the final battle the puzzles take turns (card pairs -> cubes -> blocks -> ...).
        Element kind = finalBattle ? Element.values()[glyphUses % 3] : area;
        glyphUses++;
        switch (kind) {
            case AIR:   puzzle = new CardMatchPuzzle();       break;
            case SURYA: puzzle = new CubeSequencePuzzle();    break;
            default:    puzzle = new StackBlocksPuzzle();     break;
        }
        addObject(puzzle, 400, 100);
        numberPad = TouchHud.addNumberPad(this, puzzle.touchKeys());   // touch: number buttons under the puzzle panel
        banner = "";
        glyphButton.setEnabled(false);
        dirty = true;
    }

    /** Called by the puzzle itself when it is solved (true) or time runs out / fails (false). */
    public void puzzleFinished(boolean success) {
        removeObject(puzzle);
        puzzle = null;
        for (TouchControl b : numberPad) removeObject(b);
        numberPad.clear();
        state = State.PLAYER_TURN;
        banner = "Giliranmu";
        if (success) {
            glyphCharge = 0;
            unleashGlyph();
        } else {
            glyphCharge = glyphCharge / 2;                      // failing costs half the charge
            spawnText("Gagal!", 400, 160, new Color(255, 100, 100), 28);
        }
        updateGlyphButton();
        dirty = true;
        if (success && allEnemiesDead()) {
            win();
        }
    }

    /** The reward for solving the puzzle: a power that depends on the area's element. */
    private void unleashGlyph() {
        Sfx.play(Sfx.GLYPH_POWER);
        Sfx.play(Sfx.COMBO);
        Color gc = glyphColor();
        addObject(new GlyphBlast(gc), 400, 260);
        // Strong elemental screen tint: 15 frames to fade
        addObject(new ScreenTint(gc, 170, 11), 400, 260);
        ArrayList<BattleEnemy> alive = new ArrayList<BattleEnemy>();
        for (BattleEnemy e : enemies) {
            if (!e.isDead()) alive.add(e);
        }
        if (finalBattle) {                                      // all three glyphs at once!
            Sfx.play(Sfx.HEAL);
            Element[] all = Element.values();
            for (int i = 0; i < Math.min(3, all.length); i++) {
                addObject(new GlyphBlast(all[i].getColor()), 260 + i * 140, 240);
            }
            int healed = Math.min(10, GameState.maxHp - GameState.hp);
            GameState.hp += healed;
            block += 8;
            spawnText("Tiga Glif bersatu! +" + healed + " HP, +8 Block", 400, 190, glyphColor(), 26);
            for (BattleEnemy e : alive) {
                dealDamage(e, 12, true);
                if (!e.isDead()) e.stun();
            }
            return;
        }
        switch (area) {
            case AIR: {                                         // water heals and protects
                int healed = Math.min(12, GameState.maxHp - GameState.hp);
                GameState.hp += healed;
                block += 10;
                spawnText("Air menyembuhkan! +" + healed + " HP, +10 Block", 400, 190, area.getColor(), 26);
                for (BattleEnemy e : alive) dealDamage(e, 8, false);
                break;
            }
            case SURYA:                                         // sunlight burns everything and breaks shields
                spawnText("Cahaya Surya!", 400, 190, area.getColor(), 28);
                for (BattleEnemy e : alive) dealDamage(e, 14, true);
                break;
            default:                                            // shadows freeze the enemies
                spawnText("Bayangan membekukan musuh!", 400, 190, area.getColor(), 26);
                for (BattleEnemy e : alive) {
                    dealDamage(e, 8, true);
                    if (!e.isDead()) e.stun();
                }
                break;
        }
    }

    // ---------------------------------------------------------- damage & end
    /** Called by enemies when they attack the party. Block absorbs damage first. */
    public void damagePlayer(int damage) {
        int absorbed = Math.min(block, damage);
        block -= absorbed;
        int dealt = damage - absorbed;
        GameState.hp = Math.max(0, GameState.hp - dealt);

        if (dealt > 0) {
            Sfx.play(Sfx.pick(Sfx.HURT, Sfx.HURT_2));
            raden.hurt();
            dyah.hurt();
            spawnText("-" + dealt, 170, 150, new Color(255, 90, 90));
        } else {
            spawnText("Blocked", 170, 150, new Color(190, 190, 190));
        }
        dirty = true;

        if (GameState.hp <= 0) {
            lose();
        }
    }

    private boolean allEnemiesDead() {
        for (BattleEnemy e : enemies) {
            if (!e.isDead()) return false;
        }
        return true;
    }

    private void win() {
        state = State.REWARD;
        Sfx.play(Sfx.WIN);
        discardHand();
        removeObject(endTurnButton);
        removeObject(glyphButton);
        GameState.hp = GameState.maxHp;                         // the party rests
        if (finalBattle) {                                      // nothing more to collect: the story ends
            banner = "";
            dirty = true;
            return;
        }
        GameState.addGlyph(area);                               // the glyph is yours!
        Sfx.play(Sfx.GLYPH_READY);
        addObject(new GlyphBlast(area.getColor()), 400, 260);

        ArrayList<Card> choices = Card.rewardChoices();
        int[] xs = {250, 400, 550};
        for (int i = 0; i < choices.size(); i++) {
            CardActor ca = new CardActor(choices.get(i));
            rewardCards.add(ca);
            addObject(ca, xs[i], 420);
        }
        banner = "";
        dirty = true;
    }

    private void pickReward(int mx, int my) {
        for (CardActor ca : rewardCards) {
            if (ca.hit(mx, my)) {
                GameState.deck.add(ca.getCard());               // the deck grows for the next battle
                Greenfoot.setWorld(GameState.buildStage(nextStage));
                return;
            }
        }
    }

    private void lose() {
        state = State.LOST;
        Sfx.play(Sfx.LOSE);
        Sfx.stopMusic();
        discardHand();
        removeObject(endTurnButton);
        removeObject(glyphButton);
        banner = "";
        dirty = true;
    }

    // -------------------------------------------------------------- drawing
    public void spawnText(String s, int x, int y, Color c) {
        spawnText(s, x, y, c, 22);
    }

    public void spawnText(String s, int x, int y, Color c, int size) {
        addObject(new FloatingText(s, size, c), x, y);
    }

    /** Repaint everything that is NOT an actor: bars, numbers, banners. Called only when 'dirty'. */
    private void redrawHud() {
        GreenfootImage bg = getBackground();
        bg.drawImage(base, 0, 0);

        // party health + block, under the two heroes
        Gfx.bar(bg, 90, 322, 160, 12, GameState.hp, GameState.maxHp, new Color(60, 200, 80));
        Gfx.text(bg, "HP " + GameState.hp + "/" + GameState.maxHp, 14, Color.WHITE, 170, 337);
        if (block > 0) {
            Gfx.text(bg, "Block " + block, 14, new Color(120, 190, 255), 170, 355 - 2);
        }

        // energy orb + piles
        bg.setColor(new Color(240, 150, 30));
        bg.fillOval(22, 367, 56, 56);
        bg.setColor(Color.BLACK);
        bg.drawOval(22, 367, 56, 56);
        Gfx.text(bg, energy + "/" + ENERGY_PER_TURN, 20, Color.BLACK, 50, 385);
        Gfx.text(bg, "Tarik " + drawPile.size() + "     Buang " + discardPile.size(), 14, new Color(200, 200, 210), 400, 580);

        // glyph charge bar (top left) + combo counter
        String glyphName = finalBattle ? "Tiga Glif" : area.getDisplayName();
        Gfx.text(bg, glyphName, 14, glyphColor(), 110, 8);
        Gfx.bar(bg, 50, 26, 120, 10, glyphCharge, GLYPH_MAX, glyphColor());
        Gfx.text(bg, "Kombo: " + comboCount, 14, new Color(255, 230, 100), 110, 42);

        Gfx.text(bg, banner, 26, Color.WHITE, 400, 15);
        if (state == State.PLAYER_TURN) {
            Gfx.text(bg, "Raden menandai, Dyah menembak = KOMBO x2", 13, new Color(255, 230, 120, 200), 400, 44);
        }

        if (state == State.REWARD && finalBattle) {
            Gfx.text(bg, "SEGEL PECAH!", 46, new Color(255, 220, 60), 400, 90);
            Gfx.text(bg, "Sang Kapten tumbang. Benteng Portugis bebas!", 20, Color.WHITE, 400, 150);
            Gfx.text(bg, "Klik untuk melanjutkan", 20, new Color(200, 200, 210), 400, 190);
        } else if (state == State.REWARD) {
            Gfx.text(bg, "KEMENANGAN!", 46, new Color(255, 220, 60), 400, 90);
            Gfx.text(bg, area.getDisplayName() + " menjadi milikmu! HP pulih sepenuhnya.", 20, Color.WHITE, 400, 150);
            Gfx.text(bg, "Pilih satu kartu untuk dek-mu", 22, new Color(200, 200, 210), 400, 190);
        } else if (state == State.LOST) {
            Gfx.text(bg, "KALAH", 46, new Color(255, 90, 90), 400, 140);
            Gfx.text(bg, "Klik untuk mencoba lagi", 18, new Color(200, 200, 210), 400, 205);
        }
    }
}
