package game.entity;

import game.map.GameWorld;
import game.map.MapStructure;
import game.map.Position;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for MovingEnemy.
 *
 * @author Connor Nguyen
 */
class MovingEnemyTest {

    private static final int ROWS = 5;
    private static final int COLS = 5;

    private GameWorld openWorld;

    @BeforeEach
    void setUp() {
        openWorld = worldWithBlocks(Set.of());
    }

    @ParameterizedTest
    @CsvSource({
        "ENEMY_1, 0, true",
        "ENEMY_1, 9, true",
        "ENEMY_1, 8, false",
        "ENEMY_2, 0, true",
        "ENEMY_2, 4, true",
        "ENEMY_2, 3, false",
        "ENEMY_3, 8, true",
        "ENEMY_3, 2, false"
    })
    void shouldMove_followsTypeCadence(EnemyType type, long tick,
            boolean expected) {
        MovingEnemy enemy = new MovingEnemy(new Position(0, 0), type);

        assertEquals(expected, enemy.shouldMove(tick));
    }

    @Test
    void hasCaught_sameCell_true() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_1);

        assertTrue(enemy.hasCaught(new Position(2, 2)));
    }

    @Test
    void hasCaught_differentCell_false() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_1);

        assertFalse(enemy.hasCaught(new Position(2, 3)));
    }

    @Test
    void hasCaught_afterDelete_false() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_1);

        enemy.delete();

        assertFalse(enemy.hasCaught(new Position(2, 2)));
    }

    @Test
    void greedy_movesVerticallyTowardTarget() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_2);

        Position next = enemy.nextStep(new Position(0, 2), openWorld);

        assertEquals(new Position(1, 2), next);
    }

    @Test
    void greedy_movesHorizontallyTowardTarget() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_1);

        Position next = enemy.nextStep(new Position(2, 4), openWorld);

        assertEquals(new Position(2, 3), next);
    }

    @Test
    void greedy_prefersRowAxisWhenBothDiffer() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_2);

        Position next = enemy.nextStep(new Position(0, 4), openWorld);

        assertEquals(new Position(1, 2), next);
    }

    @Test
    void blockedVertical_fallsBackToHorizontal() {
        GameWorld world = worldWithBlocks(Set.of(new Position(1, 2)));
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_2);

        Position next = enemy.nextStep(new Position(0, 3), world);

        assertEquals(new Position(2, 3), next);
    }

    @Test
    void blockedBoth_staysPut() {
        GameWorld world = worldWithBlocks(Set.of(
                new Position(1, 2),
                new Position(2, 3)));
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_1);

        Position next = enemy.nextStep(new Position(0, 3), world);

        assertEquals(new Position(2, 2), next);
    }

    @Test
    void nextStep_targetCellIsAllowed() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_2);
        Position playerCell = new Position(2, 1);

        Position next = enemy.nextStep(playerCell, openWorld);

        assertEquals(playerCell, next);
    }

    @Test
    void moveTowards_updatesPosition() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_2);

        enemy.moveTowards(new Position(2, 0), openWorld);

        assertEquals(new Position(2, 1), enemy.getPosition());
    }

    @Test
    void randomEnemy_staysInValidNeighbour() {
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_3);

        for (int i = 0; i < 20; i++) {
            Position next = enemy.nextStep(new Position(0, 0), openWorld);
            int distance = Math.abs(next.row() - 2) + Math.abs(next.col() - 2);

            assertEquals(1, distance);
            assertFalse(openWorld.isBlocked(next));
        }
    }

    @Test
    void randomEnemy_surrounded_staysPut() {
        GameWorld world = worldWithBlocks(Set.of(
                new Position(1, 2),
                new Position(2, 1),
                new Position(2, 3),
                new Position(3, 2)));
        MovingEnemy enemy = new MovingEnemy(new Position(2, 2), EnemyType.ENEMY_3);

        Position next = enemy.nextStep(new Position(0, 0), world);

        assertEquals(new Position(2, 2), next);
    }

    private GameWorld worldWithBlocks(Set<Position> blocked) {
        MapStructure[][] grid = new MapStructure[ROWS][COLS];

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Position position = new Position(row, col);
                grid[row][col] = new TestStructure(position,
                        blocked.contains(position));
            }
        }

        return new GameWorld(grid, new Position(0, 0),
                new Position(ROWS - 1, COLS - 1),
                List.of(), List.of(), List.of());
    }

    private static class TestStructure extends MapStructure {

        private final boolean blocking;

        TestStructure(Position position, boolean blocking) {
            super(position);
            this.blocking = blocking;
        }

        @Override
        public boolean isBlocking() {
            return blocking;
        }
    }
}
