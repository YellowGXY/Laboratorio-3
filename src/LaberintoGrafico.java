import javax.swing.*;
import java.awt.*;

public class LaberintoGrafico extends JPanel {

    int[][] laberinto = {

            {0, 1, 0, 0, 0, 0},
            {0, 1, 0, 1, 1, 0},
            {0, 0, 0, 0, 1, 0},
            {1, 1, 1, 0, 1, 0},
            {0, 0, 0, 0, 0, 0},
            {0, 1, 1, 1, 1, 2}

    };

    int TAM = 80;

    private BacktrackingSolver solver = null;
    private boolean showAdvanced = false;

    public LaberintoGrafico() {
        setPreferredSize(new Dimension(520, 540));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int fila = 0; fila < laberinto.length; fila++) {
            for (int col = 0; col < laberinto[0].length; col++) {
                switch (laberinto[fila][col]) {
                    case 0:
                        g.setColor(Color.WHITE);
                        break;
                    case 1:
                        g.setColor(Color.BLACK);
                        break;
                    case 2:
                        g.setColor(Color.BLUE);
                        break;
                    case 9:
                        g.setColor(Color.GREEN);
                        break;
                    case 5:
                        g.setColor(Color.RED);
                        break;
                    default:
                        g.setColor(Color.WHITE);
                }

                g.fillRect(col * TAM, fila * TAM, TAM, TAM);

                g.setColor(Color.GRAY);
                g.drawRect(col * TAM, fila * TAM, TAM, TAM);
            }
        }

        // Visualización avanzada: mostrar métricas en pantalla y resaltar celda actual
        if (showAdvanced && solver != null) {
            // highlight current cell
            int cr = solver.getCurrentRow();
            int cc = solver.getCurrentCol();
            if (cr >= 0 && cc >= 0 && cr < laberinto.length && cc < laberinto[0].length) {
                Color old = g.getColor();
                g.setColor(new Color(255, 200, 0, 160));
                g.fillRect(cc * TAM, cr * TAM, TAM, TAM);
                g.setColor(Color.ORANGE);
                g.drawRect(cc * TAM, cr * TAM, TAM, TAM);
                g.setColor(old);
            }

            // draw metrics panel
            int panelW = 220;
            int panelH = 150;
            int px = Math.max(10, getWidth() - panelW - 10);
            int py = 10;
            Color bg = new Color(255, 255, 255, 220);
            g.setColor(bg);
            g.fillRect(px, py, panelW, panelH);
            g.setColor(Color.BLACK);
            g.drawRect(px, py, panelW, panelH);

            int y = py + 18;
            int x = px + 8;
            g.drawString("Llamadas: " + solver.getCalls(), x, y); y += 14;
            g.drawString("Retrocesos: " + solver.getBacktracks(), x, y); y += 14;
            g.drawString("Profundidad actual: " + solver.getCurrentDepth(), x, y); y += 14;
            g.drawString("Profundidad máxima: " + solver.getMaxDepth(), x, y); y += 14;
            g.drawString("Tiempo (ms): " + solver.getElapsedMillis(), x, y); y += 14;
            g.drawString("Pos: (" + solver.getCurrentRow() + "," + solver.getCurrentCol() + ")", x, y); y += 14;
            g.drawString("Nodos explorados: " + solver.getVisitedNodes(), x, y); y += 14;
        }
    }

    public void dormir() {
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void setSolver(BacktrackingSolver solver) { this.solver = solver; }

    public BacktrackingSolver getSolver() { return this.solver; }

    public void setAdvancedVisualization(boolean v) { 
        javax.swing.SwingUtilities.invokeLater(() -> {
            this.showAdvanced = v;
            this.revalidate();
            this.repaint();
            java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
            if (w != null) w.pack();
        });
    }

    public void setCellSize(int tam) { 
        this.TAM = tam; 
        javax.swing.SwingUtilities.invokeLater(() -> {
            setPreferredSize(new Dimension(TAM * laberinto[0].length, TAM * laberinto.length));
            revalidate();
            repaint();
            java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
            if (w != null) w.pack();
        });
    }

    // Generadores mínimos de laberintos (respetando la estructura original)
    public static int[][] generateEmpty(int size) {
        int[][] m = new int[size][size];
        for (int i = 0; i < size; i++) for (int j = 0; j < size; j++) m[i][j] = 0;
        m[size-1][size-1] = 2; // salida
        return m;
    }

    public static int[][] generateRandom(int size, double wallProb) {
        int[][] m = new int[size][size];
        java.util.Random r = new java.util.Random();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                m[i][j] = (r.nextDouble() < wallProb) ? 1 : 0;
            }
        }
        m[0][0] = 0;
        m[size-1][size-1] = 2;
        return m;
    }

    public static int[][] generateImpossible(int size) {
        // Generate a mostly-random maze, then make the exit inaccessible by surrounding it with walls.
        int[][] m = generateRandom(size, 0.35);
        // ensure start and exit markers
        m[0][0] = 0; // start
        m[size-1][size-1] = 2; // exit

        // Surround the exit with walls so it cannot be reached
        int er = size - 1;
        int ec = size - 1;
        int[][] neigh = {{er-1,ec},{er,ec-1}};
        for (int[] p : neigh) {
            int r = p[0], c = p[1];
            if (r >= 0 && r < size && c >= 0 && c < size) m[r][c] = 1;
        }

        // Also try to block diagonal approaches in small mazes
        if (size > 2) {
            if (er-1 >= 0 && ec-1 >= 0) m[er-1][ec-1] = 1;
        }

        return m;
    }

    public static void main(String[] args) {
        JFrame ventana = new JFrame("Backtracking - Laberinto");

        LaberintoGrafico panel = new LaberintoGrafico();

        ventana.add(panel);
        ventana.pack();
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setVisible(true);

        java.util.Scanner sc = new java.util.Scanner(System.in);

        BacktrackingSolver.Direction[] defaultOrder = new BacktrackingSolver.Direction[]{BacktrackingSolver.Direction.UP, BacktrackingSolver.Direction.RIGHT, BacktrackingSolver.Direction.DOWN, BacktrackingSolver.Direction.LEFT};

        boolean running = true;
        boolean optimization = false;

        while (running) {
            System.out.println("\n--- Menú de retos - Laboratorio Backtracking ---");
            System.out.println("1) Reto 1: Elegir tamaño del laberinto (5,10,20) e imprimir métricas");
            System.out.println("2) Reto 2: Elegir orden de exploración (1: U/R/D/L, 2: Derecha primero, 3: Abajo primero)");
            System.out.println("3) Reto 3: Generar laberinto imposible (sin solución)");
            System.out.println("4) Reto 4: Activar Visualización avanzada (mostrar contadores en pantalla)");
            System.out.println("5) Reto 5: Ejecutar con Optimización simple (priorizar movimientos hacia la salida)");
            System.out.println("6) Salir");
            System.out.print("Elige una opción: ");

            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": {
                    System.out.print("Tamaño (5/10/20): ");
                    String s = sc.nextLine().trim();
                    int size = 5;
                    if (s.equals("10")) size = 10; else if (s.equals("20")) size = 20;
                    int[][] m = generateRandom(size, 0.25);
                    panel.laberinto = m;
                    panel.setCellSize(Math.max(10, 480 / size));
                    BacktrackingSolver solver = new BacktrackingSolver(panel.laberinto, panel);
                    panel.setSolver(solver);
                    BacktrackingSolver.Direction[] orderToUse = defaultOrder;
                    if (optimization) orderToUse = computeHeuristicOrder(0,0,size-1,size-1);
                    solver.setOrder(orderToUse);

                    Thread t = new Thread(() -> {
                        BacktrackingSolver sol = panel.getSolver();
                        boolean found = sol.resolver(0,0);
                        System.out.println("Encontrado: " + found);
                        System.out.println("Llamadas: " + sol.getCalls());
                        System.out.println("Retrocesos: " + sol.getBacktracks());
                        System.out.println("Tiempo (ms): " + sol.getElapsedMillis());
                    });
                    t.start();
                    try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    break;
                }
                case "2": {
                    System.out.println("1: U/R/D/L (por defecto)\n2: Derecha primero\n3: Abajo primero");
                    System.out.print("Elige: ");
                    String s = sc.nextLine().trim();
                    if (s.equals("2")) {
                        defaultOrder = new BacktrackingSolver.Direction[]{BacktrackingSolver.Direction.RIGHT, BacktrackingSolver.Direction.DOWN, BacktrackingSolver.Direction.LEFT, BacktrackingSolver.Direction.UP};
                    } else if (s.equals("3")) {
                        defaultOrder = new BacktrackingSolver.Direction[]{BacktrackingSolver.Direction.DOWN, BacktrackingSolver.Direction.RIGHT, BacktrackingSolver.Direction.LEFT, BacktrackingSolver.Direction.UP};
                    } else {
                        defaultOrder = new BacktrackingSolver.Direction[]{BacktrackingSolver.Direction.UP, BacktrackingSolver.Direction.RIGHT, BacktrackingSolver.Direction.DOWN, BacktrackingSolver.Direction.LEFT};
                    }
                    System.out.println("Orden actualizado.");
                    break;
                }
                case "3": {
                    System.out.print("Tamaño del laberinto imposible (ej: 10): ");
                    String s = sc.nextLine().trim();
                    int size = 10;
                    try { size = Integer.parseInt(s); } catch (Exception ignored) {}
                    int[][] m = generateImpossible(size);
                    panel.laberinto = m;
                    panel.setCellSize(Math.max(10, 480 / size));
                    BacktrackingSolver solver = new BacktrackingSolver(panel.laberinto, panel);
                    panel.setSolver(solver);
                    solver.setOrder(defaultOrder);

                    Thread t = new Thread(() -> {
                        BacktrackingSolver sol = panel.getSolver();
                        boolean found = sol.resolver(0,0);
                        System.out.println("Encontrado: " + found);
                        System.out.println("Llamadas: " + sol.getCalls());
                        System.out.println("Retrocesos: " + sol.getBacktracks());
                        System.out.println("Tiempo (ms): " + sol.getElapsedMillis());
                    });
                    t.start();
                    try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    break;
                }
                case "4": {
                    System.out.print("Activar visualización avanzada? (s/n): ");
                    String s = sc.nextLine().trim().toLowerCase();
                    if (s.startsWith("s")) panel.setAdvancedVisualization(true); else panel.setAdvancedVisualization(false);
                    System.out.println("Visualización avanzada: " + panel.showAdvanced);
                    break;
                }
                case "5": {
                    optimization = !optimization;
                    System.out.println("Optimización simple: " + optimization);
                    break;
                }
                case "6": {
                    running = false; break;
                }
                default: System.out.println("Opción no válida");
            }
        }

        sc.close();
        System.out.println("Saliendo.");
    }

    // Calcula un orden heurístico sencillo en función de la posición objetivo
    private static BacktrackingSolver.Direction[] computeHeuristicOrder(int sx, int sy, int gx, int gy) {
        int dx = gx - sx;
        int dy = gy - sy;
        java.util.List<BacktrackingSolver.Direction> list = new java.util.ArrayList<>();
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (dx < 0) list.add(BacktrackingSolver.Direction.UP); else list.add(BacktrackingSolver.Direction.DOWN);
            if (dy > 0) list.add(BacktrackingSolver.Direction.RIGHT); else list.add(BacktrackingSolver.Direction.LEFT);
        } else {
            if (dy > 0) list.add(BacktrackingSolver.Direction.RIGHT); else list.add(BacktrackingSolver.Direction.LEFT);
            if (dx < 0) list.add(BacktrackingSolver.Direction.UP); else list.add(BacktrackingSolver.Direction.DOWN);
        }
        // rellenar con los restantes
        for (BacktrackingSolver.Direction d : BacktrackingSolver.Direction.values()) if (!list.contains(d)) list.add(d);
        return list.toArray(new BacktrackingSolver.Direction[0]);
    }
}
