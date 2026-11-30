/**
 * LeverListener - worlds that care about lever state implement this.
 */
public interface LeverListener {
    void onLeverToggled(Lever lever);
}
