package be.maarten.unendables;

/** Supplies the current server-side output rate, independent of the remaining tick budget. */
interface EnergyOutputProvider {
    int currentOutput();
}
