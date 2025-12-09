package legends.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import legends.hero.Hero;
import legends.market.Market;
import legends.monster.Monster;

/**
 * Holds the current game world state including map layout and occupants.
 */
public class World {

    private static final int DEFAULT_SIZE = 10;
    private static final double INACCESSIBLE_CHANCE = 0.2;
    private static final double MARKET_CHANCE = 0.3;
    private static final double MIN_WALKABLE_RATIO = 0.7;

    private GameMap map;
    private Market sharedMarket;
    private List<Hero> heroes;
    private List<Monster> monsters;
    private int partyRow;
    private int partyColumn;
    private int startRow;
    private int startColumn;

    public World(GameMap map, Market sharedMarket) {
        this.map = map != null ? map : new GameMap(DEFAULT_SIZE, DEFAULT_SIZE);
        this.sharedMarket = sharedMarket;
        this.heroes = new java.util.ArrayList<>();
        this.monsters = new java.util.ArrayList<>();
        generateValidMap();
    }

    // Prepare the world with initial hero positions and state.
    public void initialize(List<Hero> heroes) {
        if (heroes != null) {
            this.heroes.clear();
            this.heroes.addAll(heroes);
        }
        placePartyAtStart();
    }

    // Move the hero party relative to their current tile.
    public void moveHeroes(int deltaRow, int deltaColumn) {
        int targetRow = partyRow + deltaRow;
        int targetColumn = partyColumn + deltaColumn;
        if (!map.isWithinBounds(targetRow, targetColumn)) {
            System.out.println("Cannot move outside the world bounds.");
            return;
        }
        Tile targetTile = map.getTile(targetRow, targetColumn);
        if (targetTile == null || !targetTile.isAccessible()) {
            System.out.println("That tile is inaccessible.");
            return;
        }
        Tile currentTile = map.getTile(partyRow, partyColumn);
        if (currentTile != null) {
            currentTile.setOccupied(false);
        }
        targetTile.setOccupied(true);
        partyRow = targetRow;
        partyColumn = targetColumn;
    }

    // Spawn monsters into the world or current lane.
    public void spawnMonsters(List<Monster> newMonsters) {
        if (newMonsters != null) {
            this.monsters.addAll(newMonsters);
        }
    }

    public Tile getHeroTile() {
        return map.getTile(partyRow, partyColumn);
    }

    public boolean isMarketTile(Tile tile) {
        return tile != null && tile.getType() == TileType.MARKET;
    }

    // Render the current map with borders and tile symbols.
    public void printMap() {
        for (int r = 0; r < map.getRows(); r++) {
            printRowBorder();
            printRowContent(r);
        }
        printRowBorder();
    }

    public int getPartyRow() {
        return partyRow;
    }

    public int getPartyColumn() {
        return partyColumn;
    }

    public GameMap getMap() {
        return map;
    }

    public Market getSharedMarket() {
        return sharedMarket;
    }

    public List<Hero> getHeroes() {
        return heroes;
    }

    public List<Monster> getMonsters() {
        return monsters;
    }

    public boolean isStartingTile(int row, int column) {
        return row == startRow && column == startColumn;
    }

    // Build a random map that meets reachability thresholds.
    private void generateValidMap() {
        int requiredReachable = (int) Math.ceil(map.getRows() * map.getColumns() * MIN_WALKABLE_RATIO);
        boolean valid = false;
        while (!valid) {
            generateMapLayout();
            chooseStartingPosition();
            boolean[][] visited = new boolean[map.getRows()][map.getColumns()];
            int reachable = countReachableWalkable(visited);
            if (reachable >= requiredReachable) {
                ensureConnectivity(visited);
                valid = true;
            }
        }
    }

    private void generateMapLayout() {
        Random random = new Random();
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getColumns(); c++) {
                double roll = random.nextDouble();
                TileType type;
                if (roll < INACCESSIBLE_CHANCE) {
                    type = TileType.INACCESSIBLE;
                } else if (roll < INACCESSIBLE_CHANCE + MARKET_CHANCE) {
                    type = TileType.MARKET;
                } else {
                    type = TileType.COMMON;
                }
                Tile tile = new Tile(r, c, type);
                if (type == TileType.MARKET) {
                    tile.setMarket(sharedMarket);
                }
                map.setTile(r, c, tile);
            }
        }
    }

    private void chooseStartingPosition() {
        // default to (0,0) if accessible, otherwise find first accessible tile
        if (map.getTile(0, 0) != null && map.getTile(0, 0).isAccessible()) {
            partyRow = 0;
            partyColumn = 0;
            startRow = 0;
            startColumn = 0;
            forceCommonStartTile();
            return;
        }
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getColumns(); c++) {
                Tile tile = map.getTile(r, c);
                if (tile != null && tile.isAccessible()) {
                    partyRow = r;
                    partyColumn = c;
                    startRow = r;
                    startColumn = c;
                    forceCommonStartTile();
                    return;
                }
            }
        }
        partyRow = 0;
        partyColumn = 0;
        startRow = 0;
        startColumn = 0;
        forceCommonStartTile();
    }

    private void placePartyAtStart() {
        Tile startingTile = map.getTile(partyRow, partyColumn);
        if (startingTile != null) {
            startingTile.setOccupied(true);
        }
    }

    private void forceCommonStartTile() {
        Tile tile = map.getTile(startRow, startColumn);
        Tile commonTile = new Tile(startRow, startColumn, TileType.COMMON);
        commonTile.setOccupied(true);
        map.setTile(startRow, startColumn, commonTile);
    }

    // Count reachable walkable tiles from party position using BFS.
    private int countReachableWalkable(boolean[][] visited) {
        if (!map.isWithinBounds(partyRow, partyColumn)) {
            return 0;
        }
        Tile start = map.getTile(partyRow, partyColumn);
        if (start == null || !start.isAccessible()) {
            return 0;
        }
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{partyRow, partyColumn});
        visited[partyRow][partyColumn] = true;
        int reachable = 0;
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        while (!queue.isEmpty()) {
            int[] pos = queue.poll();
            reachable++;
            for (int[] dir : dirs) {
                int nr = pos[0] + dir[0];
                int nc = pos[1] + dir[1];
                if (!map.isWithinBounds(nr, nc) || visited[nr][nc]) {
                    continue;
                }
                Tile next = map.getTile(nr, nc);
                if (next != null && next.isAccessible()) {
                    visited[nr][nc] = true;
                    queue.add(new int[]{nr, nc});
                }
            }
        }
        return reachable;
    }

    // Ensure all walkable tiles are reachable from the party start; isolate unreachable tiles as INACCESSIBLE.
    private void ensureConnectivity(boolean[][] visited) {
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getColumns(); c++) {
                Tile tile = map.getTile(r, c);
                if (tile == null) {
                    continue;
                }
                if ((tile.getType() == TileType.COMMON || tile.getType() == TileType.MARKET) && !visited[r][c]) {
                    tile.setOccupied(false);
                    tile.setMarket(null);
                    map.setTile(r, c, new Tile(r, c, TileType.INACCESSIBLE));
                }
            }
        }
    }

    private void printRowBorder() {
        StringBuilder border = new StringBuilder();
        for (int c = 0; c < map.getColumns(); c++) {
            border.append("+---");
        }
        border.append("+");
        System.out.println(border.toString());
    }

    private void printRowContent(int row) {
        StringBuilder content = new StringBuilder();
        for (int c = 0; c < map.getColumns(); c++) {
            content.append("| ").append(getSymbol(row, c)).append(" ");
        }
        content.append("|");
        System.out.println(content.toString());
    }

    private String getSymbol(int row, int column) {
        final String RED = "\u001B[31m";
        final String YELLOW = "\u001B[33m";
        final String BLUE = "\u001B[34m";
        final String RESET = "\u001B[0m";
        if (row == partyRow && column == partyColumn) {
            return YELLOW + "G" + RESET;
        }
        Tile tile = map.getTile(row, column);
        if (tile == null) {
            return " ";
        }
        switch (tile.getType()) {
            case INACCESSIBLE:
                return RED + "*" + RESET;
            case MARKET:
                return BLUE + "M" + RESET;
            case COMMON:
            default:
                return " ";
        }
    }
}
