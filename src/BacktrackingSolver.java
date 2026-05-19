public class BacktrackingSolver {
    private int[][] laberinto;
    private LaberintoGrafico panel;

    private long startTime;
    private long endTime;

    private int calls = 0;
    private int backtracks = 0;
    private volatile int currentDepth = 0;
    private volatile int maxDepth = 0;
    private volatile int currentRow = -1;
    private volatile int currentCol = -1;
    private volatile int visitedNodes = 0;

    public enum Direction {UP, RIGHT, DOWN, LEFT}

    private Direction[] order = {Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT};

    public BacktrackingSolver(int[][] laberinto, LaberintoGrafico panel) {
        this.laberinto = laberinto;
        this.panel = panel;
    }

    public void setOrder(Direction[] order) {
        if (order != null && order.length == 4) this.order = order;
    }

    public boolean resolver(int fila, int col) {
        if (calls == 0) startTime = System.nanoTime();
        calls++;

        panel.repaint();
        panel.dormir();

        currentDepth++;
        if (currentDepth > maxDepth) maxDepth = currentDepth;
        try {

        // Fuera del tablero
        if (fila < 0 || col < 0 || fila >= laberinto.length || col >= laberinto[0].length) {
            return false;
        }

        // Pared o visitado
        if (laberinto[fila][col] == 1 || laberinto[fila][col] == 9 || laberinto[fila][col] == 5) {
            return false;
        }

        // Salida encontrada
        if (laberinto[fila][col] == 2) {
            endTime = System.nanoTime();
            return true;
        }

        // Marcar camino actual
        laberinto[fila][col] = 9;
        currentRow = fila;
        currentCol = col;
        visitedNodes++;

        panel.repaint();
        panel.dormir();

        // Explorar según el orden configurado
        for (Direction d : order) {
            boolean res = false;
            switch (d) {
                case UP:
                    res = resolver(fila - 1, col);
                    break;
                case RIGHT:
                    res = resolver(fila, col + 1);
                    break;
                case DOWN:
                    res = resolver(fila + 1, col);
                    break;
                case LEFT:
                    res = resolver(fila, col - 1);
                    break;
            }
            if (res) return true;
        }

        // BACKTRACKING VISUAL
        laberinto[fila][col] = 5;
        backtracks++;

        panel.repaint();
        panel.dormir();

        return false;
        } finally {
            currentDepth--;
        }
    }

    public int getCalls() { return calls; }

    public int getBacktracks() { return backtracks; }

    public long getElapsedMillis() {
        long end = (endTime == 0) ? System.nanoTime() : endTime;
        return (end - startTime) / 1_000_000;
    }

    public int getCurrentDepth() { return currentDepth; }

    public int getMaxDepth() { return maxDepth; }

    public int getCurrentRow() { return currentRow; }

    public int getCurrentCol() { return currentCol; }

    public int getVisitedNodes() { return visitedNodes; }
}
