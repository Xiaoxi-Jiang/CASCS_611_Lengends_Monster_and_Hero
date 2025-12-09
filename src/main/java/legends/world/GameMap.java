package legends.world;

import java.util.List;
import legends.hero.Hero;
import legends.monster.Monster;

/**
 * Grid of tiles that represents the playable map for heroes and monsters.
 */
public class GameMap {

    private Tile[][] grid;
    private int rows;
    private int columns;

    public GameMap(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        this.grid = new Tile[rows][columns];
    }

    // Retrieve a tile at the given coordinates.
    public Tile getTile(int row, int column) {
        if (!isWithinBounds(row, column)) {
            return null;
        }
        return grid[row][column];
    }

    // Assign a tile at the given coordinates.
    public void setTile(int row, int column, Tile tile) {
        if (isWithinBounds(row, column)) {
            grid[row][column] = tile;
        }
    }

    public boolean isWithinBounds(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    // Place heroes collectively on a starting tile.
    public void placeHeroes(List<Hero> heroes, int row, int column) {
        Tile tile = getTile(row, column);
        if (tile != null && tile.isAccessible()) {
            tile.setOccupied(true);
        }
    }

    // Place monsters collectively on a tile.
    public void placeMonsters(List<Monster> monsters, int row, int column) {
        Tile tile = getTile(row, column);
        if (tile != null && tile.isAccessible()) {
            tile.setOccupied(true);
        }
    }

    public Tile[][] getGrid() {
        return grid;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }
}
