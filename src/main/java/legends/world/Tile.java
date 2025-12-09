package legends.world;

import legends.market.Market;

/**
 * Single cell on the game map, optionally hosting a market or occupants.
 */
public class Tile {

    private int row;
    private int column;
    private TileType type;
    private Market market;
    private boolean occupied;

    public Tile(TileType type) {
        this(-1, -1, type);
    }

    public Tile(int row, int column, TileType type) {
        this.row = row;
        this.column = column;
        this.type = type;
    }

    // Determine whether the tile can be entered by heroes or monsters.
    public boolean isAccessible() {
        return type != TileType.INACCESSIBLE;
    }

    public boolean isOccupied() {
        return occupied;
    }

    // Mark the tile as currently occupied by an entity.
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public TileType getType() {
        return type;
    }

    public Market getMarket() {
        return market;
    }

    // Attach a market to this tile when applicable.
    public void setMarket(Market market) {
        this.market = market;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
