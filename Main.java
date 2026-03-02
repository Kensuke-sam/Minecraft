import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Cursor;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.JFrame;

public class Main extends Canvas
    implements Runnable, KeyListener, MouseListener, MouseMotionListener, MouseWheelListener {
  private static final int RENDER_W = 960;
  private static final int RENDER_H = 540;
  private static final double FOV = Math.toRadians(70);
  private static final double HALF_W = 0.3;
  private static final double PLAYER_H = 1.8;
  private static final int WORLD_H = 64;
  private static final int SEA_LEVEL = 22;
  private static final double DEFAULT_VIEW_DIST = 48.0;
  private static final double MIN_VIEW_DIST = 16.0;
  private static final double MAX_VIEW_DIST = 96.0;
  private static final int TARGET_FPS = 30;
  private static final int FPS_LOWER_BOUND = TARGET_FPS - 3;
  private static final int FPS_UPPER_BOUND = TARGET_FPS + 10;
  private static final int DEFAULT_RENDER_SCALE = 2;
  private static final int MIN_RENDER_SCALE = 1;
  private static final int MAX_RENDER_SCALE = 3;
  private static final double MIN_VIEW_DIST_SCALE = 0.5;
  private static final double MAX_VIEW_DIST_SCALE = 1.0;
  private static final double VIEW_DIST_SCALE_STEP = 0.1;

  // Block IDs
  private static final int BLOCK_AIR = 0;
  private static final int BLOCK_GRASS = 1;
  private static final int BLOCK_DIRT = 2;
  private static final int BLOCK_STONE = 3;
  private static final int BLOCK_WOOD = 4;
  private static final int BLOCK_SAND = 5;
  private static final int BLOCK_ORE = 6;
  private static final int BLOCK_BEDROCK = 7;
  private static final int BLOCK_LEAVES = 8;
  private static final int BLOCK_CLOUD = 9;
  private static final int BLOCK_WATER = 10;
  private static final int BLOCK_COBBLESTONE = 11;
  private static final int BLOCK_PLANKS = 12;
  private static final int BLOCK_GLASS = 13;
  private static final int BLOCK_BRICKS = 14;
  private static final int BLOCK_SNOW = 15;
  private static final int BLOCK_ICE = 16;
  private static final int BLOCK_GRAVEL = 17;
  private static final int BLOCK_COAL_ORE = 18;
  private static final int BLOCK_IRON_ORE = 19;
  private static final int BLOCK_GOLD_ORE = 20;
  private static final int BLOCK_DIAMOND_ORE = 21;
  private static final int BLOCK_OBSIDIAN = 22;
  private static final int BLOCK_FLOWER_RED = 23;
  private static final int BLOCK_FLOWER_YELLOW = 24;
  private static final int BLOCK_MUSHROOM = 25;
  private static final int BLOCK_TALL_GRASS = 26;
  private static final int BLOCK_PUMPKIN = 27;
  private static final int BLOCK_BOOKSHELF = 28;
  private static final int BLOCK_CRAFTING_TABLE = 29;
  private static final int BLOCK_CACTUS = 30;
  private static final int BLOCK_DEAD_BUSH = 31;
  private static final int BLOCK_APPLE = 32;
  private static final int BLOCK_MELON = 33;
  private static final int BLOCK_STEAK = 34;
  private static final int BLOCK_CARROT = 35;
  private static final int BLOCK_CAKE = 36;

  // Biome IDs
  private static final int BIOME_PLAINS = 0;
  private static final int BIOME_FOREST = 1;
  private static final int BIOME_DESERT = 2;
  private static final int BIOME_SNOWY = 3;
  private static final int BIOME_MOUNTAINS = 4;

  // Difficulty
  private static final int DIFF_PEACEFUL = 0;
  private static final int DIFF_EASY = 1;
  private static final int DIFF_NORMAL = 2;
  private static final int DIFF_HARD = 3;
  private static final String[] DIFF_NAMES = { "Peaceful", "Easy", "Normal", "Hard" };

  private static final int[] BLOCK_COLORS = {
      0x000000, // Air
      0x4caf50, // Grass
      0x8d6e63, // Dirt
      0x9e9e9e, // Stone
      0xa97142, // Wood
      0xd4c27a, // Sand
      0x6e9ecb, // Ore (legacy)
      0x2f2f2f, // Bedrock
      0x387038, // Leaves
      0xffffff, // Cloud
      0x2b5db8, // Water
      0x7a7a7a, // Cobblestone
      0xbc9862, // Planks
      0xc8e8ff, // Glass
      0xa03030, // Bricks
      0xf0f0f0, // Snow
      0xa5d4ef, // Ice
      0x888077, // Gravel
      0x4a4a4a, // Coal Ore
      0xd8af93, // Iron Ore
      0xfcee4b, // Gold Ore
      0x5decf5, // Diamond Ore
      0x1b0b30, // Obsidian
      0xff2020, // Flower Red
      0xffee00, // Flower Yellow
      0xbf8060, // Mushroom
      0x60a840, // Tall Grass
      0xe09020, // Pumpkin
      0x8b6e4e, // Bookshelf
      0x9c6e38, // Crafting Table
      0x0b8a2e, // Cactus
      0x8b7355, // Dead Bush
      0xcc2222, // Apple
      0x3ea33e, // Melon
      0x8b4513, // Steak
      0xe87c28, // Carrot
      0xf5e6c8, // Cake
  };

  private static final String[] BLOCK_NAMES = {
      "Air", "Grass", "Dirt", "Stone", "Wood", "Sand", "Ore", "Bedrock",
      "Leaves", "Cloud", "Water", "Cobblestone", "Planks", "Glass", "Bricks",
      "Snow", "Ice", "Gravel", "Coal Ore", "Iron Ore", "Gold Ore",
      "Diamond Ore", "Obsidian", "Flower", "Flower", "Mushroom",
      "Tall Grass", "Pumpkin", "Bookshelf", "Crafting Table",
      "Cactus", "Dead Bush",
      "Apple", "Melon", "Steak", "Carrot", "Cake",
  };

  private static final String[] BIOME_NAMES = {
      "Plains", "Forest", "Desert", "Snowy Tundra", "Mountains",
  };

  private static final boolean[] BLOCK_RAY = {
      false, true, true, true, true, true, true, true, true, true, true,
      true, true, true, true, true, true, true, true, true, true,
      true, true, true, true, true, true, true, true, true,
      true, true,
      true, true, true, true, true, // Apple, Melon, Steak, Carrot, Cake
  };

  private static final boolean[] BLOCK_COLLIDE = {
      false, true, true, true, true, true, true, true, true, false, false,
      true, true, true, true, true, true, true, true, true, true,
      true, true, false, false, false, false, true, true, true,
      true, false,
      false, true, false, false, true, // Apple, Melon, Steak, Carrot, Cake
  };

  private static final boolean[] BLOCK_REPLACEABLE = {
      true, false, false, false, false, false, false, false, false, true, true,
      false, false, false, false, false, false, false, false, false, false,
      false, false, true, true, true, true, false, false, false,
      false, true,
      true, false, true, true, false, // Apple, Melon, Steak, Carrot, Cake
  };

  // Hotbar: 9 slots
  private final int[] hotbar = { 1, 3, 4, 5, 12, 14, 13, 11, 32 };
  private int selected = 0;

  // Inventory
  private boolean inventoryOpen = false;
  private int inventoryHover = -1;
  private int inventoryMouseX, inventoryMouseY;
  // All blocks available in inventory (creative mode)
  private static final int[] INVENTORY_BLOCKS = {
      1, 2, 3, 4, 5, 11, 12, 13, 14, 15,
      16, 17, 22, 8, 10, 7, 18, 19, 20, 21,
      23, 24, 25, 26, 27, 28, 29, 30, 31,
      32, 33, 34, 35, 36, // Food items
  };

  private final boolean[] keys = new boolean[1024];
  private boolean mouseLeft;
  private boolean mouseRight;

  private BufferedImage buffer;
  private int[] pixels;

  private boolean running;
  private long lastTime;

  private int seed;
  private Map<Long, Byte> mods = new ConcurrentHashMap<>();
  private final Map<Long, Integer> biomeCache = new HashMap<>();
  private final Map<Long, Integer> heightCache = new HashMap<>();
  private final Map<Long, Integer> baseBlockCache = new HashMap<>();

  // Player physics
  private double px, py, pz;
  private double vx, vy, vz;
  private double yaw, pitch;
  private boolean onGround;
  private boolean flyMode;

  // Difficulty & Survival
  private int difficulty = DIFF_NORMAL;
  private int hp = 20;
  private int hunger = 20;
  private double hungerTimer = 0;
  private double regenTimer = 0;
  private double airBubbles = 10.0;
  private double drownTimer = 0;
  private double lastGroundY = 0;
  private boolean dead = false;
  private double spawnX, spawnZ;
  private boolean sprinting = false;
  private double currentFov = FOV;
  private Robot robot;
  private boolean mouseCaptured = false;
  private double damageFlashTime = 0;

  // UI
  private boolean showDebug = false;
  private int currentFps = 0;
  private int frameCount = 0;
  private double fpsTimer = 0;
  private double actionCooldown;
  private int renderScale = DEFAULT_RENDER_SCALE;
  private boolean autoQuality = true;
  private double viewDistScale = MAX_VIEW_DIST_SCALE;
  private double autosaveTimer = 8.0;
  private double viewDist = DEFAULT_VIEW_DIST;
  private boolean showHelp = true;
  private String toastText = "";
  private double toastTime = 0;

  private static final int PACK_SHIFT = 21;
  private static final int PACK_OFFSET = 1 << 20;
  private static final int PACK_MIN = -PACK_OFFSET;
  private static final int PACK_MAX = (1 << PACK_SHIFT) - 1 - PACK_OFFSET;

  private double time = 0.5; // start at noon
  private boolean autoCycle = true;

  private final Path savePath = Paths.get("minicraft3d.save");

  // Texture system: [blockId][face][pixel] face: 0=top, 1=bottom, 2=side
  private static final int TEX_SIZE = 16;
  private int[][][] blockTextures;

  // Mob system
  private static final int MOB_COW = 0;
  private static final int MOB_PIG = 1;
  private static final int MOB_CHICKEN = 2;
  private static final int MOB_SHEEP = 3;
  private static final String[] MOB_NAMES = { "Cow", "Pig", "Chicken", "Sheep" };
  private static final int[] MOB_MAX_HP = { 10, 8, 4, 8 };
  private static final int[] MOB_DROP = { BLOCK_STEAK, BLOCK_STEAK, BLOCK_APPLE, BLOCK_CAKE };
  private static final double[] MOB_W = { 0.9, 0.8, 0.5, 0.8 };
  private static final double[] MOB_H = { 1.2, 0.9, 0.7, 1.1 };
  private static final int MAX_MOBS = 24;
  private int[][] mobSprites; // [type][16*16]
  private double[] depthBuffer;
  private final List<Mob> mobs = new ArrayList<>();
  private double mobSpawnTimer = 0;

  public static void main(String[] args) {
    new Main().start();
  }

  private void start() {
    JFrame frame = new JFrame("1日で作ったマインクラフト (MiniCraft 3D)");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.add(this);
    frame.setSize(960, 540);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    addKeyListener(this);
    addMouseListener(this);
    addMouseMotionListener(this);
    addMouseWheelListener(this);
    try {
      robot = new Robot();
    } catch (java.awt.AWTException ignored) {
    }

    frame.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        requestFocus();
      }
    });

    requestFocus();
    init();

    running = true;
    Thread t = new Thread(this, "game-loop");
    t.start();
  }

  private void init() {
    buffer = new BufferedImage(RENDER_W, RENDER_H, BufferedImage.TYPE_INT_RGB);
    pixels = ((DataBufferInt) buffer.getRaster().getDataBuffer()).getData();
    depthBuffer = new double[RENDER_W * RENDER_H];
    initTextures();
    initMobSprites();

    if (!loadWorld()) {
      newWorld();
    }
  }

  // ========== Texture Generation ==========

  private int texHash(int x, int y, int extra) {
    int h = x * 374761 + y * 668265 + extra * 127412;
    h = (h ^ (h >> 13)) * 1274126;
    h ^= (h >> 16);
    return h & 0x7fffffff;
  }

  private int varyColor(int base, int variation, int x, int y, int extra) {
    int h = texHash(x, y, extra);
    int d = (h % (variation * 2 + 1)) - variation;
    int r = clamp(((base >> 16) & 0xff) + d);
    int g = clamp(((base >> 8) & 0xff) + d);
    int b = clamp((base & 0xff) + d);
    return (r << 16) | (g << 8) | b;
  }

  private int dimColor(int c, double f) {
    return (clamp((int) (((c >> 16) & 0xff) * f)) << 16)
        | (clamp((int) (((c >> 8) & 0xff) * f)) << 8)
        | clamp((int) ((c & 0xff) * f));
  }

  private void fillNoise(int[] tex, int base, int variation, int seed) {
    for (int i = 0; i < 256; i++)
      tex[i] = varyColor(base, variation, i & 15, i >> 4, seed);
  }

  private void initTextures() {
    int n = BLOCK_COLORS.length;
    blockTextures = new int[n][3][];
    // Default: noisy version of block color for all faces
    for (int b = 0; b < n; b++) {
      for (int f = 0; f < 3; f++) {
        blockTextures[b][f] = new int[256];
        fillNoise(blockTextures[b][f], BLOCK_COLORS[b], 8, b * 100 + f * 33);
      }
    }

    // ---- Grass ----
    // Top: green variation
    fillNoise(blockTextures[BLOCK_GRASS][0], 0x5D9B37, 15, 200);
    // Bottom: dirt
    fillNoise(blockTextures[BLOCK_GRASS][1], 0x866043, 12, 300);
    // Side: dirt with green overhang
    int[] gs = blockTextures[BLOCK_GRASS][2];
    fillNoise(gs, 0x866043, 12, 301);
    for (int px = 0; px < 16; px++) {
      int hang = 2 + texHash(px, 0, 302) % 2;
      for (int py = 0; py < hang; py++)
        gs[py * 16 + px] = varyColor(0x5D9B37, 12, px, py, 303);
    }

    // ---- Dirt ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_DIRT][f];
      fillNoise(t, 0x866043, 12, 400 + f);
      for (int i = 0; i < 256; i++) {
        int h = texHash(i & 15, i >> 4, 410 + f);
        if (h % 17 == 0)
          t[i] = varyColor(0x9B7B5B, 6, i & 15, i >> 4, 411);
        if (h % 23 == 0)
          t[i] = varyColor(0x6B4D35, 6, i & 15, i >> 4, 412);
      }
    }

    // ---- Stone ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_STONE][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 500 + f);
        int gray = 0x80 + (h % 20) - 10;
        int h2 = texHash(px / 3, py / 3, 501 + f);
        if (h2 % 5 == 0)
          gray -= 12;
        if (h2 % 7 == 0)
          gray += 8;
        gray = clamp(gray);
        t[i] = (gray << 16) | (gray << 8) | gray;
      }
    }

    // ---- Wood (Log) ----
    // Side: bark
    {
      int[] t = blockTextures[BLOCK_WOOD][2];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 600);
        int phase = (px * 3 + h % 2) % 6;
        int base;
        if (phase < 1)
          base = 0x3E2A15;
        else if (phase < 4)
          base = 0x6B5134;
        else
          base = 0x7D6043;
        int d = (h % 8) - 4;
        t[i] = (clamp(((base >> 16) & 0xff) + d) << 16)
            | (clamp(((base >> 8) & 0xff) + d) << 8) | clamp((base & 0xff) + d);
      }
    }
    // Top/Bottom: rings
    for (int f = 0; f < 2; f++) {
      int[] t = blockTextures[BLOCK_WOOD][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        double cx = px - 7.5, cy = py - 7.5;
        double dist = Math.sqrt(cx * cx + cy * cy);
        int ring = (int) (dist * 1.5) % 3;
        int base;
        if (dist > 6.5)
          base = 0x6B5134;
        else if (ring == 0)
          base = 0xBC9862;
        else
          base = 0x9A7D51;
        int h = texHash(px, py, 610 + f);
        int d = (h % 6) - 3;
        t[i] = (clamp(((base >> 16) & 0xff) + d) << 16)
            | (clamp(((base >> 8) & 0xff) + d) << 8) | clamp((base & 0xff) + d);
      }
    }

    // ---- Sand ----
    for (int f = 0; f < 3; f++)
      fillNoise(blockTextures[BLOCK_SAND][f], 0xDBCFA3, 10, 700 + f);

    // ---- Leaves ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_LEAVES][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 800 + f);
        int shade = (h % 30) - 15;
        int r = clamp(0x2A + shade / 3);
        int g = clamp(0x7B + shade);
        int b = clamp(0x17 + shade / 4);
        if (h % 9 == 0) {
          r -= 15;
          g -= 20;
          b -= 10;
        }
        t[i] = (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
      }
    }

    // ---- Cobblestone ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_COBBLESTONE][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 900 + f);
        int cx = (px / 4) * 4 + 2, cy = (py / 4) * 4 + 2;
        cx += texHash(cx, cy, 901) % 2;
        cy += texHash(cx, cy, 902) % 2;
        double d = Math.abs(px - cx) + Math.abs(py - cy);
        int gray = 0x7A + (texHash(cx, cy, 903) % 20);
        if (d > 2.5)
          gray -= 18;
        gray += (h % 8) - 4;
        gray = clamp(gray);
        t[i] = (gray << 16) | (gray << 8) | gray;
      }
    }

    // ---- Planks ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_PLANKS][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int plank = py / 4;
        int localY = py % 4;
        int h = texHash(px, py, 1000 + f + plank);
        int pShade = (texHash(0, plank, 1001 + f) % 16) - 8;
        int grain = (h % 10) - 5;
        int r = clamp(0xBC + pShade + grain);
        int g = clamp(0x98 + pShade + grain);
        int b = clamp(0x62 + pShade + grain);
        if (localY == 0) {
          r -= 25;
          g -= 20;
          b -= 15;
        }
        t[i] = (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
      }
    }

    // ---- Glass ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_GLASS][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        boolean frame = px == 0 || px == 15 || py == 0 || py == 15;
        boolean inner = px == 1 || px == 14 || py == 1 || py == 14;
        if (frame)
          t[i] = 0x8CACC4;
        else if (inner)
          t[i] = 0xA4C4D8;
        else
          t[i] = 0xC8E8FF;
      }
    }

    // ---- Bricks ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_BRICKS][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int row = py / 4;
        int localY = py % 4;
        int offset = (row % 2 == 0) ? 0 : 8;
        int brickX = (px + offset) % 16;
        int localX = brickX % 8;
        int h = texHash(px, py, 1100 + f + row);
        if (localY == 0 || localX == 0) {
          t[i] = varyColor(0xBCB1A1, 5, px, py, 1101 + f);
        } else {
          int d = (h % 16) - 8;
          t[i] = (clamp(0x96 + d) << 16) | (clamp(0x40 + d / 2) << 8) | clamp(0x33 + d / 3);
        }
      }
    }

    // ---- Snow ----
    for (int f = 0; f < 3; f++)
      fillNoise(blockTextures[BLOCK_SNOW][f], 0xF0F0F5, 4, 1200 + f);

    // ---- Ice ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_ICE][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 1300 + f);
        int r = clamp(0xA0 + (h % 10) - 5);
        int g = clamp(0xD0 + (h % 10) - 5);
        int b = clamp(0xEF + (h % 6) - 3);
        if ((px + py * 3) % 13 == 0 || (px * 5 + py) % 17 == 0) {
          r = Math.min(255, r + 25);
          g = Math.min(255, g + 15);
          b = Math.min(255, b + 8);
        }
        t[i] = (r << 16) | (g << 8) | b;
      }
    }

    // ---- Gravel ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_GRAVEL][f];
      int[] bases = { 0x908880, 0x7A7570, 0x9A9088, 0x6A6560, 0x888077 };
      for (int i = 0; i < 256; i++) {
        int h = texHash(i & 15, i >> 4, 1400 + f);
        t[i] = varyColor(bases[h % 5], 6, i & 15, i >> 4, 1401 + f);
      }
    }

    // ---- Bedrock ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_BEDROCK][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 1500 + f);
        int gray = 0x2F + (h % 25) - 12;
        int h2 = texHash(px ^ 5, py ^ 7, 1501 + f);
        if (h2 % 5 < 2)
          gray -= 8;
        t[i] = (clamp(gray) << 16) | (clamp(gray) << 8) | clamp(gray);
      }
    }

    // ---- Obsidian ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_OBSIDIAN][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 1600 + f);
        int r = clamp(0x1B + (h % 6) - 3);
        int g = clamp(0x0B + (h % 4) - 2);
        int b = clamp(0x30 + (h % 8) - 4);
        if (h % 13 == 0) {
          r += 12;
          b += 18;
        }
        t[i] = (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
      }
    }

    // ---- Ore textures (spots on stone) ----
    genOreTex(BLOCK_COAL_ORE, 0x2A2A2A, 1700);
    genOreTex(BLOCK_IRON_ORE, 0xD8AF93, 1800);
    genOreTex(BLOCK_GOLD_ORE, 0xFCEE4B, 1900);
    genOreTex(BLOCK_DIAMOND_ORE, 0x5DECF5, 2000);

    // ---- Bookshelf ----
    // Top/Bottom: planks
    System.arraycopy(blockTextures[BLOCK_PLANKS][0], 0, blockTextures[BLOCK_BOOKSHELF][0], 0, 256);
    System.arraycopy(blockTextures[BLOCK_PLANKS][1], 0, blockTextures[BLOCK_BOOKSHELF][1], 0, 256);
    // Side: books
    {
      int[] t = blockTextures[BLOCK_BOOKSHELF][2];
      int[] bookColors = { 0x8B2020, 0x20608B, 0x2B7030, 0x808020, 0x6B3090, 0x904020 };
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        if (py < 2 || py >= 14) {
          t[i] = varyColor(0xBC9862, 8, px, py, 2100);
        } else {
          int bookCol = px / 3;
          if (px % 3 == 0)
            t[i] = 0x3A3020;
          else {
            int bc = bookColors[texHash(bookCol, py / 6, 2101) % bookColors.length];
            t[i] = varyColor(bc, 8, px, py, 2102);
          }
        }
      }
    }

    // ---- Crafting Table ----
    // Top: grid
    {
      int[] t = blockTextures[BLOCK_CRAFTING_TABLE][0];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        boolean gridLine = px % 4 == 0 || py % 4 == 0;
        if (gridLine)
          t[i] = varyColor(0x604525, 4, px, py, 2200);
        else
          t[i] = varyColor(0xBC9862, 8, px, py, 2201);
      }
    }
    // Side: darker wood with saw pattern
    {
      int[] t = blockTextures[BLOCK_CRAFTING_TABLE][2];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 2210);
        boolean toolMark = (py > 4 && py < 12 && px > 4 && px < 12
            && ((px + py) % 3 == 0));
        if (toolMark)
          t[i] = varyColor(0x6A5030, 6, px, py, 2211);
        else
          t[i] = varyColor(0x9C6E38, 8, px, py, 2212);
      }
    }

    // ---- Pumpkin ----
    // Side: ribs
    {
      int[] t = blockTextures[BLOCK_PUMPKIN][2];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        boolean rib = px % 4 == 0;
        if (rib)
          t[i] = varyColor(0xC07010, 6, px, py, 2300);
        else
          t[i] = varyColor(0xE09020, 8, px, py, 2301);
      }
    }
    // Top: green stem area
    {
      int[] t = blockTextures[BLOCK_PUMPKIN][0];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        double d = Math.hypot(px - 7.5, py - 7.5);
        if (d < 2.5)
          t[i] = varyColor(0x4A7A20, 6, px, py, 2310);
        else
          t[i] = varyColor(0xD08020, 8, px, py, 2311);
      }
    }

    // ---- Cactus ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_CACTUS][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 2400 + f);
        int stripe = px % 4;
        int r, g, b;
        if (stripe == 0) {
          r = 0x15;
          g = 0x6A;
          b = 0x20;
        } else {
          r = 0x0B;
          g = 0x8A;
          b = 0x2E;
        }
        int d = (h % 8) - 4;
        if (h % 19 == 0) {
          r += 30;
          g += 25;
        }
        t[i] = (clamp(r + d) << 16) | (clamp(g + d) << 8) | clamp(b + d);
      }
    }

    // ---- Water ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_WATER][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 2500 + f);
        int d = (h % 16) - 8;
        t[i] = (clamp(0x25 + d / 2) << 16) | (clamp(0x55 + d) << 8) | clamp(0xB8 + d);
      }
    }

    // ---- Cloud ----
    for (int f = 0; f < 3; f++)
      fillNoise(blockTextures[BLOCK_CLOUD][f], 0xFDFDFF, 3, 2600 + f);

    // ---- Apple (Minecraft-style pixel art) ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_APPLE][f];
      // Background: transparent-ish brown (like item on dirt)
      fillNoise(t, 0x6B5040, 8, 2700 + f);
      // Apple body (ellipse)
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        double dx2 = (px - 7.5) / 5.5, dy2 = (py - 8.5) / 6.0;
        double d = dx2 * dx2 + dy2 * dy2;
        if (d < 1.0) {
          // Main red
          int baseR = 0xBE, baseG = 0x20, baseB = 0x18;
          // Highlight on upper-left
          if (dx2 < -0.2 && dy2 < -0.1) {
            baseR = 0xE8;
            baseG = 0x40;
            baseB = 0x30;
          }
          // Shadow on lower-right
          if (dx2 > 0.3 && dy2 > 0.2) {
            baseR = 0x8A;
            baseG = 0x14;
            baseB = 0x10;
          }
          // Bottom indent
          if (dy2 > 0.7 && Math.abs(dx2) < 0.25) {
            baseR -= 30;
            baseG -= 8;
            baseB -= 6;
          }
          int h = texHash(px, py, 2705 + f);
          t[i] = (clamp(baseR + (h % 8) - 4) << 16) | (clamp(baseG + (h % 6) - 3) << 8)
              | clamp(baseB + (h % 6) - 3);
        }
        // Stem
        if (px >= 7 && px <= 8 && py >= 1 && py <= 3)
          t[i] = 0x5A3820;
        // Leaf
        if ((px == 9 && py == 2) || (px == 10 && py == 1) || (px == 9 && py == 1))
          t[i] = varyColor(0x3B8C20, 6, px, py, 2706 + f);
      }
    }

    // ---- Melon (Minecraft-style striped block) ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_MELON][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 2800 + f);
        // Alternating dark/light green vertical stripes
        int stripePhase = px % 4;
        int r, g, b;
        if (stripePhase < 2) {
          r = 0x5A;
          g = 0x90;
          b = 0x22;
        } else {
          r = 0x72;
          g = 0xAA;
          b = 0x30;
        }
        // Add horizontal banding for realism
        if (py % 8 < 1) {
          r -= 12;
          g -= 10;
          b -= 5;
        }
        int d2 = (h % 10) - 5;
        t[i] = (clamp(r + d2) << 16) | (clamp(g + d2) << 8) | clamp(b + d2);
      }
    }
    // Melon top: concentric-ish green with lighter center
    {
      int[] t = blockTextures[BLOCK_MELON][0];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        double dc = Math.hypot(px - 7.5, py - 7.5);
        int h = texHash(px, py, 2810);
        if (dc < 3)
          t[i] = varyColor(0x8AB840, 6, px, py, 2811);
        else if (dc < 5)
          t[i] = varyColor(0x6A9E2E, 6, px, py, 2812);
        else
          t[i] = varyColor(0x5A8A22, 8, px, py, 2813);
      }
    }

    // ---- Steak (realistic cooked meat shape) ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_STEAK][f];
      fillNoise(t, 0x5A4030, 6, 2900 + f);
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        // Irregular meat shape using two overlapping ellipses
        double d1 = Math.hypot((px - 6.0) / 5.0, (py - 7.5) / 5.5);
        double d2 = Math.hypot((px - 10.0) / 4.5, (py - 8.5) / 5.0);
        double d = Math.min(d1, d2);
        if (d < 1.0) {
          int h = texHash(px, py, 2905 + f);
          // Outer crust (dark brown)
          if (d > 0.75) {
            t[i] = varyColor(0x6B3518, 6, px, py, 2906 + f);
          }
          // Cooked surface (medium brown with reddish)
          else if (d > 0.4) {
            int rr = 0x9A + (h % 12) - 6;
            int gg = 0x50 + (h % 8) - 4;
            int bb = 0x28 + (h % 6) - 3;
            t[i] = (clamp(rr) << 16) | (clamp(gg) << 8) | clamp(bb);
          }
          // Inner pink (medium-rare)
          else {
            int rr = 0xC0 + (h % 10) - 5;
            int gg = 0x60 + (h % 8) - 4;
            int bb = 0x50 + (h % 6) - 3;
            t[i] = (clamp(rr) << 16) | (clamp(gg) << 8) | clamp(bb);
          }
          // Grill marks (diagonal dark lines)
          if ((px + py) % 5 == 0 && d < 0.7)
            t[i] = varyColor(0x4A2510, 4, px, py, 2907 + f);
          // Fat marbling (small white-ish spots)
          if (h % 13 == 0 && d < 0.65)
            t[i] = varyColor(0xD0A880, 8, px, py, 2908 + f);
        }
        // Bone on right side
        if (px >= 12 && px <= 14 && py >= 6 && py <= 11) {
          t[i] = varyColor(0xE8DDD0, 5, px, py, 2909 + f);
        }
      }
    }

    // ---- Carrot (tapered shape with green top) ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_CARROT][f];
      fillNoise(t, 0x5A7030, 8, 3000 + f); // green-brown bg
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 3005 + f);
        // Carrot body: tapers from top to bottom
        if (py >= 4 && py <= 14) {
          double bodyWidth = 3.5 - (py - 4) * 0.28;
          double centerX = 7.5 + (py - 4) * 0.15; // slight curve
          if (Math.abs(px - centerX) < bodyWidth) {
            // Main orange
            int rr = 0xE8, gg = 0x7E, bb = 0x1E;
            // Darker edges
            double edgeDist = Math.abs(px - centerX) / bodyWidth;
            if (edgeDist > 0.6) {
              rr -= 25;
              gg -= 15;
              bb -= 8;
            }
            // Tip is darker
            if (py >= 12) {
              rr -= 15;
              gg -= 10;
              bb -= 5;
            }
            // Horizontal line details
            if (py % 3 == 0) {
              rr -= 10;
              gg -= 8;
            }
            t[i] = (clamp(rr + (h % 8) - 4) << 16) | (clamp(gg + (h % 6) - 3) << 8)
                | clamp(bb + (h % 4) - 2);
          }
        }
        // Green leaves on top
        if (py <= 5) {
          boolean isLeaf = false;
          // Center stalk
          if (px >= 7 && px <= 8 && py >= 2)
            isLeaf = true;
          // Left leaf
          if (px >= 4 && px <= 7 && py <= 3 && py >= 0)
            isLeaf = true;
          // Right leaf
          if (px >= 8 && px <= 11 && py <= 3 && py >= 0)
            isLeaf = true;
          // Middle leaf up
          if (px >= 6 && px <= 9 && py <= 1)
            isLeaf = true;
          if (isLeaf)
            t[i] = varyColor(0x3B8C20, 10, px, py, 3006 + f);
        }
      }
    }

    // ---- Cake (layered block with frosting) ----
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[BLOCK_CAKE][f];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 3100 + f);
        // Cake is shorter than a full block (leave top empty)
        if (py < 2) {
          // Empty above cake
          t[i] = varyColor(0xE0D0B8, 6, px, py, 3101 + f);
        } else if (py < 4) {
          // White frosting top layer
          t[i] = varyColor(0xF5F0E8, 3, px, py, 3102 + f);
        } else if (py == 4) {
          // Red strawberry/cherry drizzle
          if ((px + h) % 4 < 2)
            t[i] = varyColor(0xCC3030, 6, px, py, 3103 + f);
          else
            t[i] = varyColor(0xF0E8D8, 3, px, py, 3104 + f);
        } else if (py < 10) {
          // Sponge layer (yellowish)
          int rr = 0xE0 + (h % 8) - 4;
          int gg = 0xC8 + (h % 8) - 4;
          int bb = 0x88 + (h % 6) - 3;
          // Air bubbles in sponge
          if (h % 7 == 0) {
            rr += 10;
            gg += 8;
            bb += 5;
          }
          t[i] = (clamp(rr) << 16) | (clamp(gg) << 8) | clamp(bb);
        } else if (py == 10) {
          // Cream/frosting middle layer
          t[i] = varyColor(0xF5F0E0, 3, px, py, 3105 + f);
        } else {
          // Bottom sponge layer
          t[i] = varyColor(0xD8BE88, 6, px, py, 3106 + f);
        }
        // Plate at very bottom
        if (py >= 14)
          t[i] = varyColor(0xC8C0B8, 4, px, py, 3107 + f);
        // Edge border for sides
        if (f == 2 && (px == 0 || px == 15))
          t[i] = varyColor(0xD0C0A8, 4, px, py, 3108 + f);
      }
    }
    // Cake top: white frosting with strawberry decoration
    {
      int[] t = blockTextures[BLOCK_CAKE][0];
      for (int i = 0; i < 256; i++) {
        int px = i & 15, py = i >> 4;
        int h = texHash(px, py, 3110);
        // White frosting base
        t[i] = varyColor(0xF5F0E8, 3, px, py, 3111);
        // Strawberry in center
        double d = Math.hypot(px - 7.5, py - 7.5);
        if (d < 2.5)
          t[i] = varyColor(0xCC2828, 6, px, py, 3112);
        if (d < 1.2)
          t[i] = varyColor(0xE03030, 4, px, py, 3113);
        // Frosting swirl dots
        if ((px == 3 && py == 3) || (px == 12 && py == 3) ||
            (px == 3 && py == 12) || (px == 12 && py == 12))
          t[i] = varyColor(0xF8E8D0, 3, px, py, 3114);
      }
    }
  }

  private void genOreTex(int blockId, int oreColor, int seed) {
    for (int f = 0; f < 3; f++) {
      int[] t = blockTextures[blockId][f];
      // Start with stone
      System.arraycopy(blockTextures[BLOCK_STONE][f], 0, t, 0, 256);
      // Add ore spot clusters
      for (int c = 0; c < 6; c++) {
        int cx = texHash(c, seed + f, 10) % 12 + 2;
        int cy = texHash(c, seed + f, 11) % 12 + 2;
        if (texHash(c, seed + f, 12) % 3 == 0)
          continue;
        for (int dy = -1; dy <= 1; dy++) {
          for (int dx = -1; dx <= 1; dx++) {
            if (Math.abs(dx) + Math.abs(dy) > 1 && texHash(cx + dx, cy + dy, seed + 13) % 2 == 0)
              continue;
            int px = cx + dx, py = cy + dy;
            if (px >= 0 && px < 16 && py >= 0 && py < 16)
              t[py * 16 + px] = varyColor(oreColor, 8, px, py, seed + f + 14);
          }
        }
      }
    }
  }

  // ========== Hand / Block Rendering ==========

  private void drawHandBlock() {
    int bid = hotbar[selected];
    int topCol = blockTextures[bid][0][8 * 16 + 8];
    int sideCol = blockTextures[bid][2][8 * 16 + 8];

    int cx = RENDER_W - 38;
    int cy = RENDER_H - 52;
    int hw = 13, hh = 7, depth = 18;

    // Top face (diamond)
    for (int dy = -hh; dy <= hh; dy++) {
      int w2 = hw * (hh - Math.abs(dy)) / hh;
      for (int dx = -w2; dx <= w2; dx++) {
        int px = cx + dx, py = cy + dy - hh / 2;
        if (px >= 0 && px < RENDER_W && py >= 0 && py < RENDER_H)
          pixels[py * RENDER_W + px] = topCol;
      }
    }
    // Left face
    int leftCol = dimColor(sideCol, 0.65);
    for (int dy = 0; dy <= depth; dy++) {
      int startX = cx - hw;
      int endX = cx - (hw * (depth - dy)) / depth;
      int py2 = cy + hh / 2 + dy;
      if (py2 < 0 || py2 >= RENDER_H)
        continue;
      for (int px = Math.max(0, startX); px <= Math.min(RENDER_W - 1, endX); px++)
        pixels[py2 * RENDER_W + px] = leftCol;
    }
    // Right face
    int rightCol = dimColor(sideCol, 0.80);
    for (int dy = 0; dy <= depth; dy++) {
      int startX = cx + (hw * (depth - dy)) / depth;
      int endX = cx + hw;
      int py2 = cy + hh / 2 + dy;
      if (py2 < 0 || py2 >= RENDER_H)
        continue;
      for (int px = Math.max(0, startX); px <= Math.min(RENDER_W - 1, endX); px++)
        pixels[py2 * RENDER_W + px] = rightCol;
    }
    // Arm below block
    int armLight = 0xC49A6C;
    int armDark = 0xA07850;
    int armTop = cy + hh / 2 + depth + 1;
    for (int dy = armTop; dy < RENDER_H; dy++) {
      for (int dx = -hw / 2 - 1; dx <= hw / 2 + 3; dx++) {
        int px = cx + dx, py = dy;
        if (px >= 0 && px < RENDER_W && py >= 0 && py < RENDER_H)
          pixels[py * RENDER_W + px] = (dx < 2) ? armDark : armLight;
      }
    }
  }

  // ========== Mob System ==========

  private void spriteFill(int[] s, int x, int y, int w, int h, int c) {
    for (int dy = 0; dy < h; dy++)
      for (int dx = 0; dx < w; dx++)
        if (x + dx < 16 && y + dy < 16 && x + dx >= 0 && y + dy >= 0)
          s[(y + dy) * 16 + x + dx] = c;
  }

  private void initMobSprites() {
    mobSprites = new int[4][256];

    // Cow: brown body, white spots, horns, udder
    int[] cow = mobSprites[MOB_COW];
    spriteFill(cow, 6, 1, 1, 1, 0xC0A880); // left horn
    spriteFill(cow, 9, 1, 1, 1, 0xC0A880); // right horn
    spriteFill(cow, 5, 2, 6, 4, 0x6B4830); // head
    cow[3 * 16 + 6] = 0x101010;
    cow[3 * 16 + 9] = 0x101010; // eyes
    cow[4 * 16 + 7] = 0x4A3828;
    cow[4 * 16 + 8] = 0x4A3828; // nostrils
    spriteFill(cow, 3, 6, 10, 5, 0x4A3528); // body
    spriteFill(cow, 5, 7, 3, 2, 0xE8E0D0); // white spot 1
    spriteFill(cow, 9, 8, 2, 2, 0xE8E0D0); // white spot 2
    spriteFill(cow, 4, 7, 1, 2, 0xDDD5C5); // white spot 3
    cow[10 * 16 + 7] = 0xF0C0B0;
    cow[10 * 16 + 8] = 0xF0C0B0; // udder
    spriteFill(cow, 4, 11, 2, 3, 0x3A2518); // left legs
    spriteFill(cow, 10, 11, 2, 3, 0x3A2518); // right legs
    cow[14 * 16 + 4] = 0x252015;
    cow[14 * 16 + 5] = 0x252015; // hooves
    cow[14 * 16 + 10] = 0x252015;
    cow[14 * 16 + 11] = 0x252015;

    // Pig: pink body, flat snout, curly tail
    int[] pig = mobSprites[MOB_PIG];
    spriteFill(pig, 5, 3, 6, 4, 0xE8A090); // head
    pig[4 * 16 + 6] = 0x201010;
    pig[4 * 16 + 9] = 0x201010; // eyes
    spriteFill(pig, 6, 6, 4, 2, 0xD09080); // snout
    pig[6 * 16 + 7] = 0x402020;
    pig[6 * 16 + 8] = 0x402020; // nostrils
    spriteFill(pig, 3, 7, 10, 4, 0xE09888); // body
    spriteFill(pig, 4, 8, 8, 2, 0xD89080); // body shade
    cow[3 * 16 + 5] = 0xD88878; // ear left
    spriteFill(pig, 4, 11, 2, 3, 0xC88070); // legs
    spriteFill(pig, 10, 11, 2, 3, 0xC88070);
    pig[14 * 16 + 4] = 0xA06858;
    pig[14 * 16 + 5] = 0xA06858;
    pig[14 * 16 + 10] = 0xA06858;
    pig[14 * 16 + 11] = 0xA06858;
    pig[7 * 16 + 13] = 0xE0A090;
    pig[8 * 16 + 14] = 0xE0A090; // curly tail

    // Chicken: white body, red comb, yellow beak, orange legs
    int[] chk = mobSprites[MOB_CHICKEN];
    chk[2 * 16 + 7] = 0xCC2020;
    chk[2 * 16 + 8] = 0xCC2020; // comb
    chk[1 * 16 + 7] = 0xCC2020; // comb top
    spriteFill(chk, 6, 3, 4, 3, 0xE8E0D0); // head
    chk[4 * 16 + 7] = 0x151510;
    chk[4 * 16 + 9] = 0x151510; // eyes
    chk[4 * 16 + 10] = 0xE8C040;
    chk[5 * 16 + 10] = 0xE8C040; // beak
    chk[6 * 16 + 5] = 0xCC2020; // wattle
    spriteFill(chk, 5, 6, 6, 4, 0xE8E0D0); // body
    spriteFill(chk, 6, 7, 4, 2, 0xD8D0C0); // body shade
    spriteFill(chk, 3, 7, 2, 3, 0xD0C8B8); // tail
    chk[7 * 16 + 3] = 0xC8C0B0;
    spriteFill(chk, 6, 10, 1, 3, 0xD09030); // left leg
    spriteFill(chk, 9, 10, 1, 3, 0xD09030); // right leg
    chk[13 * 16 + 5] = 0xD09030;
    chk[13 * 16 + 6] = 0xD09030; // left foot
    chk[13 * 16 + 9] = 0xD09030;
    chk[13 * 16 + 10] = 0xD09030; // right foot

    // Sheep: fluffy white body, dark face, thick legs
    int[] shp = mobSprites[MOB_SHEEP];
    spriteFill(shp, 5, 2, 5, 4, 0x5A5050); // dark face
    shp[3 * 16 + 6] = 0x151510;
    shp[3 * 16 + 9] = 0x151510; // eyes
    shp[4 * 16 + 7] = 0x403838;
    shp[4 * 16 + 8] = 0x403838; // nose
    shp[2 * 16 + 4] = 0x5A5050;
    shp[2 * 16 + 10] = 0x5A5050; // ears
    spriteFill(shp, 3, 5, 10, 6, 0xF0E8E0); // wool body
    spriteFill(shp, 4, 6, 8, 4, 0xE8E0D8); // wool shade
    // Wool texture bumps
    shp[6 * 16 + 5] = 0xF5F0EA;
    shp[7 * 16 + 8] = 0xF5F0EA;
    shp[8 * 16 + 6] = 0xF5F0EA;
    shp[7 * 16 + 10] = 0xF5F0EA;
    spriteFill(shp, 4, 11, 2, 3, 0x504848); // legs
    spriteFill(shp, 10, 11, 2, 3, 0x504848);
    shp[14 * 16 + 4] = 0x383030;
    shp[14 * 16 + 5] = 0x383030;
    shp[14 * 16 + 10] = 0x383030;
    shp[14 * 16 + 11] = 0x383030;
  }

  private void updateMobs(double dt) {
    // Spawning
    mobSpawnTimer += dt;
    if (mobSpawnTimer > 4.0 && mobs.size() < MAX_MOBS) {
      mobSpawnTimer = 0;
      trySpawnMob();
    }

    // Remove dead mobs after flash
    mobs.removeIf(m -> !m.alive && m.hitFlash <= 0);

    for (Mob m : mobs) {
      m.hitFlash = Math.max(0, m.hitFlash - dt);
      if (!m.alive)
        continue;

      // Idle phase
      if (m.idleTimer > 0) {
        m.idleTimer -= dt;
        continue;
      }
      // Walking phase
      m.moveTimer -= dt;
      if (m.moveTimer <= 0) {
        // Switch to idle then pick new direction
        m.idleTimer = 1.0 + Math.random() * 2.0;
        m.dirAngle = Math.random() * Math.PI * 2;
        m.moveTimer = 2.0 + Math.random() * 3.0;
        continue;
      }

      double speed = (m.type == MOB_CHICKEN) ? 2.0 : 1.2;
      double nx = m.x + Math.cos(m.dirAngle) * speed * dt;
      double nz = m.z + Math.sin(m.dirAngle) * speed * dt;

      // Check terrain at new position
      int gx = (int) Math.floor(nx), gz = (int) Math.floor(nz);
      int groundH = columnHeight(gx, gz);
      int biome = getBiome(gx, gz);

      // Don't walk into water, off cliffs, or into desert for non-desert mobs
      if (groundH <= SEA_LEVEL || Math.abs(groundH - (m.y - 1)) > 2 || biome == BIOME_DESERT) {
        m.dirAngle += Math.PI * 0.5 + Math.random(); // turn away
        return;
      }

      m.x = nx;
      m.z = nz;
      m.y = groundH + 1.001;

      // Don't wander too far from player
      double distToPlayer = Math.hypot(m.x - px, m.z - pz);
      if (distToPlayer > viewDist + 10) {
        m.alive = false;
      }
    }
  }

  private void trySpawnMob() {
    // Pick random position near player
    double angle = Math.random() * Math.PI * 2;
    double dist = 15 + Math.random() * 25;
    int sx = (int) (px + Math.cos(angle) * dist);
    int sz = (int) (pz + Math.sin(angle) * dist);
    int sh = columnHeight(sx, sz);
    int biome = getBiome(sx, sz);

    // Only spawn on land above sea level, not in desert
    if (sh <= SEA_LEVEL || biome == BIOME_DESERT)
      return;

    // Check surface is grass or snow
    int surface = getBlock(sx, sh, sz);
    if (surface != BLOCK_GRASS && surface != BLOCK_SNOW)
      return;

    Mob m = new Mob();
    m.x = sx + 0.5;
    m.z = sz + 0.5;
    m.y = sh + 1.001;

    // Pick type based on biome
    if (biome == BIOME_SNOWY) {
      m.type = Math.random() < 0.6 ? MOB_SHEEP : MOB_COW;
    } else if (biome == BIOME_FOREST) {
      double r = Math.random();
      m.type = r < 0.3 ? MOB_COW : r < 0.6 ? MOB_PIG : r < 0.85 ? MOB_CHICKEN : MOB_SHEEP;
    } else { // plains, mountains
      double r = Math.random();
      m.type = r < 0.35 ? MOB_COW : r < 0.65 ? MOB_SHEEP : r < 0.85 ? MOB_PIG : MOB_CHICKEN;
    }

    m.hp = MOB_MAX_HP[m.type];
    m.dirAngle = Math.random() * Math.PI * 2;
    m.moveTimer = 2 + Math.random() * 3;
    m.idleTimer = 0;
    m.hitFlash = 0;
    mobs.add(m);
  }

  private void attackMob() {
    double cosY = Math.cos(yaw), sinY = Math.sin(yaw);
    double cosP = Math.cos(pitch), sinP = Math.sin(pitch);
    double rdx = cosP * cosY, rdy = sinP, rdz = cosP * sinY;
    double ox = px, oy = py + 1.55, oz = pz;

    Mob closest = null;
    double closestDist = 5.0;

    for (Mob m : mobs) {
      if (!m.alive)
        continue;
      double mw = MOB_W[m.type] * 0.5;
      double mh = MOB_H[m.type];
      double t = rayAABB(ox, oy, oz, rdx, rdy, rdz,
          m.x - mw, m.y, m.z - mw, m.x + mw, m.y + mh, m.z + mw);
      if (t > 0 && t < closestDist) {
        closestDist = t;
        closest = m;
      }
    }

    if (closest != null) {
      closest.hp -= 3;
      closest.hitFlash = 0.3;
      if (closest.hp <= 0) {
        closest.alive = false;
        closest.hitFlash = 0.5;
        // Drop food
        int dropId = MOB_DROP[closest.type];
        int dx = (int) Math.floor(closest.x);
        int dz = (int) Math.floor(closest.z);
        int dy = (int) closest.y;
        if (dy >= 0 && dy < WORLD_H)
          setBlock(dx, dy, dz, dropId);
        showToast("Killed " + MOB_NAMES[closest.type] + "! Dropped " + BLOCK_NAMES[dropId]);
      } else {
        showToast("Hit " + MOB_NAMES[closest.type] + " (" + closest.hp + " HP)");
        // Mob runs away
        closest.dirAngle = Math.atan2(closest.z - pz, closest.x - px);
        closest.moveTimer = 3.0;
        closest.idleTimer = 0;
      }
    }
  }

  private double rayAABB(double ox, double oy, double oz, double dx, double dy, double dz,
      double x0, double y0, double z0, double x1, double y1, double z1) {
    double tmin = Double.NEGATIVE_INFINITY, tmax = Double.POSITIVE_INFINITY;
    if (dx != 0) {
      double t1 = (x0 - ox) / dx, t2 = (x1 - ox) / dx;
      tmin = Math.max(tmin, Math.min(t1, t2));
      tmax = Math.min(tmax, Math.max(t1, t2));
    } else if (ox < x0 || ox > x1)
      return -1;
    if (dy != 0) {
      double t1 = (y0 - oy) / dy, t2 = (y1 - oy) / dy;
      tmin = Math.max(tmin, Math.min(t1, t2));
      tmax = Math.min(tmax, Math.max(t1, t2));
    } else if (oy < y0 || oy > y1)
      return -1;
    if (dz != 0) {
      double t1 = (z0 - oz) / dz, t2 = (z1 - oz) / dz;
      tmin = Math.max(tmin, Math.min(t1, t2));
      tmax = Math.min(tmax, Math.max(t1, t2));
    } else if (oz < z0 || oz > z1)
      return -1;
    if (tmax < tmin || tmax < 0)
      return -1;
    return tmin > 0 ? tmin : tmax;
  }

  private void renderMobs(double eyeX, double eyeY, double eyeZ,
      double fx, double fy, double fz, double rx, double rz,
      double ux, double uy, double uz, double aspect, double fovScale,
      double brightness, double effectiveViewDist) {

    for (Mob m : mobs) {
      double dx2 = m.x - eyeX;
      double dy2 = (m.y + MOB_H[m.type] * 0.5) - eyeY;
      double dz2 = m.z - eyeZ;

      double fwd = dx2 * fx + dy2 * fy + dz2 * fz;
      if (fwd < 0.4 || fwd > effectiveViewDist)
        continue;

      double rgt = dx2 * rx + dz2 * rz;
      double uup = dx2 * ux + dy2 * uy + dz2 * uz;

      double screenCX = (rgt / fwd / (aspect * fovScale) + 1.0) * RENDER_W * 0.5;
      double screenCY = (1.0 - uup / fwd / fovScale) * RENDER_H * 0.5;

      double mobW = MOB_W[m.type];
      double mobH = MOB_H[m.type];
      double pixW = mobW / fwd * RENDER_W / (2.0 * aspect * fovScale);
      double pixH = mobH / fwd * RENDER_H / (2.0 * fovScale);

      int startX = (int) (screenCX - pixW / 2);
      int endX = (int) (screenCX + pixW / 2);
      int startY = (int) (screenCY - pixH / 2);
      int endY = (int) (screenCY + pixH / 2);

      if (endX < 0 || startX >= RENDER_W || endY < 0 || startY >= RENDER_H)
        continue;

      for (int sy = Math.max(0, startY); sy < Math.min(RENDER_H, endY); sy++) {
        for (int sx = Math.max(0, startX); sx < Math.min(RENDER_W, endX); sx++) {
          if (fwd >= depthBuffer[sy * RENDER_W + sx])
            continue;

          int texX = (int) ((sx - startX) * 16.0 / Math.max(1, endX - startX));
          int texY = (int) ((sy - startY) * 16.0 / Math.max(1, endY - startY));
          texX = Math.min(15, Math.max(0, texX));
          texY = Math.min(15, Math.max(0, texY));

          int spriteColor = mobSprites[m.type][texY * 16 + texX];
          if (spriteColor == 0)
            continue;

          // Apply fog
          double fog = Math.min(1.0, fwd / effectiveViewDist);
          int cr = (spriteColor >> 16) & 0xff;
          int cg = (spriteColor >> 8) & 0xff;
          int cb = spriteColor & 0xff;
          cr = (int) (cr * brightness);
          cg = (int) (cg * brightness);
          cb = (int) (cb * brightness);
          int skyR = (int) (150 * brightness), skyG = (int) (200 * brightness), skyB = (int) (235 * brightness);
          if (brightness < 0.35) {
            skyR = 10;
            skyG = 15;
            skyB = 30;
          }
          cr = (int) (cr * (1 - fog) + skyR * fog);
          cg = (int) (cg * (1 - fog) + skyG * fog);
          cb = (int) (cb * (1 - fog) + skyB * fog);

          // Hit flash (red overlay)
          if (m.hitFlash > 0) {
            double flash = m.hitFlash / 0.3;
            cr = Math.min(255, (int) (cr + 180 * flash));
            if (!m.alive) {
              cg = (int) (cg * 0.3);
              cb = (int) (cb * 0.3);
            }
          }

          pixels[sy * RENDER_W + sx] = (clamp(cr) << 16) | (clamp(cg) << 8) | clamp(cb);
        }
      }
    }
  }

  // ========== World Generation ==========

  private void newWorld() {
    seed = (int) (Math.random() * Integer.MAX_VALUE);
    mods = new ConcurrentHashMap<>();
    biomeCache.clear();
    heightCache.clear();
    baseBlockCache.clear();
    hp = 20;
    hunger = 20;
    airBubbles = 10.0;
    dead = false;

    // Trees and vegetation are generated procedurally in computeBaseBlock

    spawnAt(0, 0);
    saveWorld(true);
    showToast("New world");
  }

  private long packXZ(int x, int z) {
    return ((long) (x + PACK_OFFSET) << PACK_SHIFT) | (long) (z + PACK_OFFSET);
  }

  private int getBiome(int x, int z) {
    if (isWithinPackRange(x, 0, z)) {
      long key = packXZ(x, z);
      Integer cached = biomeCache.get(key);
      if (cached != null)
        return cached;
    }

    double temp = fbm2(x * 0.008 + 1000, z * 0.008 + 1000);
    double moisture = fbm2(x * 0.008 + 5000, z * 0.008 + 5000);

    int biome;
    if (temp > 0.3)
      biome = BIOME_DESERT;
    else if (temp < -0.3)
      biome = BIOME_SNOWY;
    else if (moisture > 0.2)
      biome = BIOME_FOREST;
    else {
      double height = fbm2(x * 0.04, z * 0.04);
      biome = height > 0.4 ? BIOME_MOUNTAINS : BIOME_PLAINS;
    }
    if (isWithinPackRange(x, 0, z)) {
      long key = packXZ(x, z);
      if (biomeCache.size() > 100000)
        biomeCache.clear();
      biomeCache.put(key, biome);
    }
    return biome;
  }

  // ========== Procedural Tree & Vegetation ==========

  private int treeHash(int x, int z, int extra) {
    int h = x * 374761393 + z * 668265263 + seed * 31 + extra;
    h = (h ^ (h >> 13)) * 1274126177;
    h ^= (h >> 16);
    return h & 0x7fffffff;
  }

  private int treeHeight(int x, int z, boolean spruce) {
    int h = treeHash(x, z, 12345);
    return spruce ? 6 + (h % 3) : 4 + (h % 3);
  }

  private boolean isTerrainFlat(int x, int z, int h) {
    // Check ±2 blocks around trunk with strict tolerance
    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        if (dx == 0 && dz == 0)
          continue;
        int nh = columnHeight(x + dx, z + dz);
        if (Math.abs(nh - h) > 1)
          return false;
      }
    }
    return true;
  }

  private int treeBlockAtPos(int x, int y, int z, int tx, int baseY, int tz, int height, boolean spruce) {
    // Trunk
    if (x == tx && z == tz && y >= baseY && y < baseY + height) {
      return BLOCK_WOOD;
    }

    if (spruce) {
      // Conical leaves
      if (y >= baseY + 2 && y <= baseY + height) {
        int distFromTop = baseY + height - y;
        int range = Math.min(distFromTop / 2 + 1, 3);
        if (range < 1)
          range = 1;
        int adx = Math.abs(x - tx);
        int adz = Math.abs(z - tz);
        if (adx <= range && adz <= range && adx + adz <= range + 1) {
          return BLOCK_LEAVES;
        }
      }
      // Spruce top
      if (x == tx && z == tz && y == baseY + height) {
        return BLOCK_LEAVES;
      }
    } else {
      // Standard tree leaves
      if (y >= baseY + height - 2 && y <= baseY + height + 1) {
        int range = (y > baseY + height - 1) ? 1 : 2;
        int adx = Math.abs(x - tx);
        int adz = Math.abs(z - tz);
        if (adx <= range && adz <= range) {
          if (adx == range && adz == range) {
            if (y > baseY + height - 1)
              return BLOCK_AIR;
            // Deterministic 50% corner removal
            int ch = ((x * 73856093) ^ (y * 19349663) ^ (z * 83492791)) & 0x7fffffff;
            if ((ch & 1) == 0)
              return BLOCK_AIR;
          }
          return BLOCK_LEAVES;
        }
      }
    }
    return BLOCK_AIR;
  }

  private int getTreeBlockAt(int x, int y, int z) {
    if (y < SEA_LEVEL + 2)
      return BLOCK_AIR;

    for (int tx = x - 3; tx <= x + 3; tx++) {
      for (int tz = z - 3; tz <= z + 3; tz++) {
        int biome = getBiome(tx, tz);
        if (biome == BIOME_DESERT)
          continue;

        int th = columnHeight(tx, tz);
        if (th <= SEA_LEVEL)
          continue;
        int baseY = th + 1;
        // Quick Y bounds: max tree reaches baseY + 10
        if (y < baseY || y > baseY + 10)
          continue;

        double treeChance;
        switch (biome) {
          case BIOME_FOREST:
            treeChance = 0.06;
            break;
          case BIOME_PLAINS:
            treeChance = 0.01;
            break;
          case BIOME_SNOWY:
            treeChance = 0.025;
            break;
          case BIOME_MOUNTAINS:
            treeChance = 0.0;
            break;
          default:
            continue;
        }

        double val = (double) treeHash(tx, tz, 0) / (double) 0x7fffffff;
        if (val >= treeChance)
          continue;

        if (!isTerrainFlat(tx, tz, th))
          continue;

        boolean spruce = (biome == BIOME_SNOWY);
        int height = treeHeight(tx, tz, spruce);

        int block = treeBlockAtPos(x, y, z, tx, baseY, tz, height, spruce);
        if (block != BLOCK_AIR)
          return block;
      }
    }
    return BLOCK_AIR;
  }

  private int getVegetationAt(int x, int z, int biome) {
    int h = treeHash(x, z, 7777);
    double val = (double) h / (double) 0x7fffffff;

    switch (biome) {
      case BIOME_PLAINS:
        if (val < 0.003)
          return BLOCK_CARROT;
        if (val < 0.008)
          return BLOCK_FLOWER_RED;
        if (val < 0.013)
          return BLOCK_FLOWER_YELLOW;
        if (val < 0.04)
          return BLOCK_TALL_GRASS;
        if (val < 0.042)
          return BLOCK_PUMPKIN;
        break;
      case BIOME_FOREST:
        if (val < 0.005)
          return BLOCK_APPLE;
        if (val < 0.015)
          return BLOCK_MUSHROOM;
        if (val < 0.018)
          return BLOCK_MELON;
        if (val < 0.04)
          return BLOCK_TALL_GRASS;
        break;
      case BIOME_DESERT:
        if (val < 0.005)
          return BLOCK_DEAD_BUSH;
        break;
    }
    return BLOCK_AIR;
  }

  private int getCactusAt(int x, int y, int z, int h) {
    int hash = treeHash(x, z, 5555);
    double val = (double) hash / (double) 0x7fffffff;
    if (val >= 0.01)
      return BLOCK_AIR;
    int cactusHeight = 1 + (hash >> 8) % 3;
    if (y > h && y <= h + cactusHeight)
      return BLOCK_CACTUS;
    return BLOCK_AIR;
  }

  private void spawnAt(int x, int z) {
    int h = columnHeight(x, z);
    px = x + 0.5;
    pz = z + 0.5;
    py = Math.max(h + 1.001, SEA_LEVEL + 1.001);
    // Move up if spawning inside a tree or cactus
    while (py < WORLD_H - 2 && (isCollidable(getBlock(x, (int) py, z))
        || isCollidable(getBlock(x, (int) (py + 1), z)))) {
      py += 1.0;
    }
    vx = vy = vz = 0;
    yaw = 0;
    pitch = 0;
    lastGroundY = py;
    spawnX = px;
    spawnZ = pz;
  }

  private void showToast(String text) {
    toastText = text;
    toastTime = 2.0;
  }

  // ========== Game Loop ==========

  @Override
  public void run() {
    createBufferStrategy(2);
    BufferStrategy strategy = getBufferStrategy();
    lastTime = System.nanoTime();

    while (running) {
      long now = System.nanoTime();
      double dt = (now - lastTime) / 1_000_000_000.0;
      if (dt > 0.05)
        dt = 0.05;
      lastTime = now;

      // FPS counter
      frameCount++;
      fpsTimer += dt;
      if (fpsTimer >= 1.0) {
        currentFps = frameCount;
        frameCount = 0;
        fpsTimer -= 1.0;
        if (autoQuality) {
          if (currentFps < FPS_LOWER_BOUND) {
            if (renderScale < MAX_RENDER_SCALE) {
              renderScale++;
            } else if (viewDistScale > MIN_VIEW_DIST_SCALE) {
              viewDistScale = Math.max(MIN_VIEW_DIST_SCALE, viewDistScale - VIEW_DIST_SCALE_STEP);
            }
          } else if (currentFps > FPS_UPPER_BOUND) {
            if (viewDistScale < MAX_VIEW_DIST_SCALE) {
              viewDistScale = Math.min(MAX_VIEW_DIST_SCALE, viewDistScale + VIEW_DIST_SCALE_STEP);
            } else if (renderScale > MIN_RENDER_SCALE) {
              renderScale--;
            }
          }
        }
      }

      update(dt);
      render(strategy);
      Toolkit.getDefaultToolkit().sync();

      if (autoCycle) {
        time += dt * 0.01;
        if (time > 1.0)
          time -= 1.0;
      }

      try {
        Thread.sleep(2);
      } catch (InterruptedException ignored) {
        Thread.currentThread().interrupt();
      }
    }
  }

  // ========== Update ==========

  private void update(double dt) {
    if (dead) {
      if (keys[KeyEvent.VK_R])
        respawn();
      if (toastTime > 0)
        toastTime -= dt;
      return;
    }
    if (inventoryOpen) {
      if (toastTime > 0)
        toastTime -= dt;
      return;
    }

    // Camera
    double lookSpeed = 1.6;
    if (keys[KeyEvent.VK_LEFT])
      yaw -= lookSpeed * dt;
    if (keys[KeyEvent.VK_RIGHT])
      yaw += lookSpeed * dt;
    if (keys[KeyEvent.VK_UP])
      pitch += lookSpeed * dt;
    if (keys[KeyEvent.VK_DOWN])
      pitch -= lookSpeed * dt;

    double pitchLimit = Math.toRadians(85);
    if (pitch > pitchLimit)
      pitch = pitchLimit;
    if (pitch < -pitchLimit)
      pitch = -pitchLimit;

    boolean forward = keys[KeyEvent.VK_W];
    boolean back = keys[KeyEvent.VK_S];
    boolean left = keys[KeyEvent.VK_A];
    boolean right = keys[KeyEvent.VK_D];
    boolean moving = forward || back || left || right;

    double dirX = 0, dirZ = 0;
    if (forward) {
      dirX += Math.cos(yaw);
      dirZ += Math.sin(yaw);
    }
    if (back) {
      dirX -= Math.cos(yaw);
      dirZ -= Math.sin(yaw);
    }
    if (left) {
      dirX += Math.cos(yaw - Math.PI / 2);
      dirZ += Math.sin(yaw - Math.PI / 2);
    }
    if (right) {
      dirX += Math.cos(yaw + Math.PI / 2);
      dirZ += Math.sin(yaw + Math.PI / 2);
    }
    double len = Math.hypot(dirX, dirZ);
    if (len > 0) {
      dirX /= len;
      dirZ /= len;
    }

    boolean underwater = isUnderwater();

    // Sprint
    sprinting = keys[KeyEvent.VK_SHIFT] && moving && hunger >= 6 && !underwater && !flyMode;

    // FOV interpolation
    double targetFov = sprinting ? Math.toRadians(80) : FOV;
    currentFov += (targetFov - currentFov) * Math.min(1.0, dt * 8.0);

    if (flyMode) {
      double baseSpeed = 8.0;
      double speed = keys[KeyEvent.VK_SHIFT] ? baseSpeed * 1.6 : baseSpeed;
      vx = dirX * speed;
      vz = dirZ * speed;
      double up = (keys[KeyEvent.VK_SPACE] ? 1 : 0) - (keys[KeyEvent.VK_CONTROL] ? 1 : 0);
      vy = up * speed;

      double nextX = px + vx * dt;
      double nextY = py + vy * dt;
      double nextZ = pz + vz * dt;
      if (!collides(nextX, py, pz))
        px = nextX;
      if (!collides(px, nextY, pz))
        py = nextY;
      if (!collides(px, py, nextZ))
        pz = nextZ;
      onGround = false;
    } else {
      double speed = onGround ? 5.0 : 4.2;
      if (sprinting)
        speed *= 1.6;
      if (underwater)
        speed *= 0.5;

      vx = dirX * speed;
      vz = dirZ * speed;

      if (underwater) {
        if (keys[KeyEvent.VK_SPACE])
          vy = 2.5;
        vy -= 5.0 * dt;
      } else {
        if (keys[KeyEvent.VK_SPACE] && onGround) {
          vy = 7.5;
          onGround = false;
        }
        vy -= 18.0 * dt;
      }

      double nextX = px + vx * dt;
      double nextZ = pz + vz * dt;
      double nextY = py + vy * dt;

      if (!collides(nextX, py, pz))
        px = nextX;
      else
        vx = 0;
      if (!collides(px, py, nextZ))
        pz = nextZ;
      else
        vz = 0;

      if (!collides(px, nextY, pz)) {
        py = nextY;
        onGround = false;
      } else {
        if (vy < 0) {
          boolean wasAirborne = !onGround;
          py = Math.floor(nextY) + 1.0001;
          onGround = true;
          // Fall damage
          if (wasAirborne && !flyMode) {
            double fallDist = lastGroundY - py;
            if (fallDist > 3.0) {
              takeDamage((int) (fallDist - 3.0));
            }
          }
          lastGroundY = py;
        } else {
          py = Math.floor(nextY + PLAYER_H) - PLAYER_H - 0.0001;
        }
        vy = 0;
      }

      if (onGround)
        lastGroundY = py;
    }

    // Drowning
    if (underwater) {
      airBubbles -= dt;
      if (airBubbles <= 0) {
        airBubbles = 0;
        drownTimer += dt;
        if (drownTimer >= 1.5) {
          drownTimer = 0;
          takeDamage(2);
        }
      }
    } else {
      airBubbles = Math.min(10.0, airBubbles + dt * 3);
      drownTimer = 0;
    }

    // Hunger (difficulty-dependent)
    if (difficulty == DIFF_PEACEFUL) {
      hunger = 20;
      if (hp < 20) {
        regenTimer += dt;
        if (regenTimer >= 1.0) {
          regenTimer = 0;
          hp = Math.min(20, hp + 1);
        }
      }
    } else {
      double hungerMul = difficulty == DIFF_EASY ? 0.6 : (difficulty == DIFF_HARD ? 1.8 : 1.0);
      double hungerRate = (sprinting ? 3.0 : 10.0) / hungerMul;
      hungerTimer += dt;
      if (hungerTimer >= hungerRate && hunger > 0) {
        hungerTimer -= hungerRate;
        hunger = Math.max(0, hunger - 1);
      }
      if (hunger <= 0) {
        if (difficulty == DIFF_HARD) {
          // Hard: starvation can kill
          hungerTimer += dt;
          if (hungerTimer >= 2.0) {
            hungerTimer = 0;
            takeDamage(1);
          }
        } else if (difficulty == DIFF_NORMAL) {
          // Normal: starvation stops at 1 HP
          if (hp > 1) {
            hungerTimer += dt;
            if (hungerTimer >= 3.0) {
              hungerTimer = 0;
              takeDamage(1);
            }
          }
        }
        // Easy: no starvation damage
      }

      // Natural regen
      int regenThreshold = difficulty == DIFF_HARD ? 20 : 18;
      if (hunger >= regenThreshold && hp < 20) {
        regenTimer += dt;
        double regenRate = difficulty == DIFF_EASY ? 3.0 : 4.0;
        if (regenTimer >= regenRate) {
          regenTimer = 0;
          hp = Math.min(20, hp + 1);
        }
      } else {
        regenTimer = 0;
      }
    }

    // Eat
    if (keys[KeyEvent.VK_E] && hunger < 20) {
      Hit hit = castRayFromPlayer(3.0);
      if (hit != null) {
        int food = foodValue(hit.id);
        if (food > 0) {
          hunger = Math.min(20, hunger + food);
          setBlock(hit.x, hit.y, hit.z, BLOCK_AIR);
          showToast("Ate " + BLOCK_NAMES[hit.id] + " (+" + food + " hunger)");
          keys[KeyEvent.VK_E] = false;
        }
      }
    }

    // Block actions
    actionCooldown = Math.max(0, actionCooldown - dt);
    if (actionCooldown == 0) {
      if (mouseLeft) {
        breakBlock();
        actionCooldown = 0.2;
      } else if (mouseRight) {
        placeBlock();
        actionCooldown = 0.2;
      }
    }

    // Autosave
    autosaveTimer -= dt;
    if (autosaveTimer <= 0) {
      autosaveTimer = 8.0;
      saveWorld(true);
    }

    if (toastTime > 0)
      toastTime -= dt;
    damageFlashTime = Math.max(0, damageFlashTime - dt);
  }

  private int foodValue(int id) {
    switch (id) {
      case BLOCK_MUSHROOM:
        return 2;
      case BLOCK_PUMPKIN:
        return 5;
      case BLOCK_APPLE:
        return 4;
      case BLOCK_MELON:
        return 2;
      case BLOCK_STEAK:
        return 8;
      case BLOCK_CARROT:
        return 3;
      case BLOCK_CAKE:
        return 7;
      default:
        return 0;
    }
  }

  private void takeDamage(int amount) {
    if (dead || flyMode || difficulty == DIFF_PEACEFUL)
      return;
    if (difficulty == DIFF_EASY)
      amount = Math.max(1, amount / 2);
    if (difficulty == DIFF_HARD)
      amount = (int) Math.ceil(amount * 1.5);
    hp -= amount;
    damageFlashTime = 0.3;
    if (hp <= 0) {
      hp = 0;
      die();
    }
  }

  private void die() {
    dead = true;
    showToast("You died!");
  }

  private void respawn() {
    dead = false;
    hp = 20;
    hunger = 20;
    airBubbles = 10.0;
    drownTimer = 0;
    hungerTimer = 0;
    regenTimer = 0;
    spawnAt((int) spawnX, (int) spawnZ);
  }

  private boolean isUnderwater() {
    return getBlock((int) Math.floor(px), (int) Math.floor(py + 1.55), (int) Math.floor(pz)) == BLOCK_WATER;
  }

  // ========== Rendering ==========

  private void render(BufferStrategy strategy) {
    double aspect = (double) RENDER_W / RENDER_H;
    double fovScale = Math.tan(currentFov * 0.5);

    double cosYaw = Math.cos(yaw);
    double sinYaw = Math.sin(yaw);
    double cosPitch = Math.cos(pitch);
    double sinPitch = Math.sin(pitch);

    double fx = cosPitch * cosYaw;
    double fy = sinPitch;
    double fz = cosPitch * sinYaw;

    double rx = -sinYaw;
    double rz = cosYaw;

    double ux = -sinPitch * cosYaw;
    double uy = cosPitch;
    double uz = -sinPitch * sinYaw;

    double eyeX = px;
    double eyeY = py + 1.55;
    double eyeZ = pz;

    boolean underwater = isUnderwater();
    double renderViewDist = viewDist * viewDistScale;
    double effectiveViewDist = underwater ? Math.min(renderViewDist, 16.0) : renderViewDist;

    // Sun/Moon direction
    double sunAngle = time * Math.PI * 2;
    double sunDirY = -Math.cos(sunAngle);
    double sunDirZ = Math.sin(sunAngle);
    double sunH = sunDirY;
    double brightness = Math.max(0.2, sunH * 0.4 + 0.6);

    // Cast ray from player to find targeted block (for outline highlight)
    Hit targetHit = dead ? null : castRayFromPlayer(6.0);

    int step = Math.max(1, renderScale);
    for (int y = 0; y < RENDER_H; y += step) {
      double sampleY = y + step * 0.5;
      if (sampleY > RENDER_H - 0.5)
        sampleY = RENDER_H - 0.5;
      double sy = (1.0 - 2.0 * sampleY / RENDER_H) * fovScale;
      int screenY = (int) sampleY;
      for (int x = 0; x < RENDER_W; x += step) {
        double sampleX = x + step * 0.5;
        if (sampleX > RENDER_W - 0.5)
          sampleX = RENDER_W - 0.5;
        double sx = (2.0 * sampleX / RENDER_W - 1.0) * aspect * fovScale;

        double dx = fx + rx * sx + ux * sy;
        double dy = fy + uy * sy;
        double dz = fz + rz * sx + uz * sy;

        double invLen = 1.0 / Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx *= invLen;
        dy *= invLen;
        dz *= invLen;

        Hit hit = castRay(eyeX, eyeY, eyeZ, dx, dy, dz, effectiveViewDist);
        int color;

        if (hit == null) {
          color = skyColor(screenY, dx, dy, dz, brightness, sunDirY, sunDirZ);
        } else if (hit.id == BLOCK_GLASS || hit.id == BLOCK_WATER) {
          int surfaceColor = shade(hit.id, hit.nx, hit.ny, hit.nz, hit.dist, brightness,
              effectiveViewDist, hit.u, hit.v);
          if (step > 1) {
            color = surfaceColor;
          } else {
            double contX = eyeX + dx * (hit.dist + 0.01);
            double contY = eyeY + dy * (hit.dist + 0.01);
            double contZ = eyeZ + dz * (hit.dist + 0.01);
            double remaining = effectiveViewDist - hit.dist;
            Hit behind = remaining > 0.1 ? castRay(contX, contY, contZ, dx, dy, dz, remaining) : null;
            int behindColor;
            if (behind == null) {
              behindColor = skyColor(screenY, dx, dy, dz, brightness, sunDirY, sunDirZ);
            } else {
              behindColor = shade(behind.id, behind.nx, behind.ny, behind.nz, behind.dist + hit.dist,
                  brightness, effectiveViewDist, behind.u, behind.v);
            }
            int sr = ((surfaceColor >> 16) & 0xff), sg = ((surfaceColor >> 8) & 0xff), sb = (surfaceColor & 0xff);
            int br2 = ((behindColor >> 16) & 0xff), bg = ((behindColor >> 8) & 0xff), bb = (behindColor & 0xff);

            if (hit.id == BLOCK_WATER) {
              color = (((sr * 5 + br2 * 5) / 10) << 16) | (((sg * 5 + bg * 5) / 10) << 8)
                  | ((sb * 6 + bb * 4) / 10);
            } else {
              color = (((sr * 3 + br2 * 7) / 10) << 16) | (((sg * 3 + bg * 7) / 10) << 8)
                  | ((sb * 3 + bb * 7) / 10);
            }
          }
        } else {
          color = shade(hit.id, hit.nx, hit.ny, hit.nz, hit.dist, brightness,
              effectiveViewDist, hit.u, hit.v);

          // Block outline highlight
          if (targetHit != null && hit.x == targetHit.x && hit.y == targetHit.y && hit.z == targetHit.z) {
            if (hit.u < 0.025 || hit.u > 0.975 || hit.v < 0.025 || hit.v > 0.975) {
              int cr = Math.min(255, ((color >> 16) & 0xff) + 80);
              int cg = Math.min(255, ((color >> 8) & 0xff) + 80);
              int cb = Math.min(255, (color & 0xff) + 80);
              color = (cr << 16) | (cg << 8) | cb;
            }
          }
        }
        int xEnd = Math.min(RENDER_W, x + step);
        int yEnd = Math.min(RENDER_H, y + step);
        for (int fillY = y; fillY < yEnd; fillY++) {
          int row = fillY * RENDER_W;
          for (int fillX = x; fillX < xEnd; fillX++) {
            pixels[row + fillX] = color;
          }
        }
      }
    }

    // Underwater overlay
    if (underwater) {
      for (int i = 0; i < pixels.length; i++) {
        int c = pixels[i];
        int r = (int) (((c >> 16) & 0xff) * 0.4);
        int g = (int) (((c >> 8) & 0xff) * 0.6);
        int b = Math.min(255, (int) ((c & 0xff) * 0.8 + 40));
        pixels[i] = (r << 16) | (g << 8) | b;
      }
    }

    // Damage flash overlay
    if (damageFlashTime > 0) {
      double alpha = damageFlashTime / 0.3;
      for (int i = 0; i < pixels.length; i++) {
        int c = pixels[i];
        int r = Math.min(255, (int) (((c >> 16) & 0xff) * (1 - alpha * 0.5) + 255 * alpha * 0.5));
        int g = (int) (((c >> 8) & 0xff) * (1 - alpha * 0.3));
        int b = (int) ((c & 0xff) * (1 - alpha * 0.3));
        pixels[i] = (r << 16) | (g << 8) | b;
      }
    }

    // Draw held block and arm in pixel buffer
    if (!dead) {
      drawHandBlock();
    }

    Graphics2D g = (Graphics2D) strategy.getDrawGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    int w = getWidth();
    int h = getHeight();
    g.drawImage(buffer, 0, 0, w, h, null);

    drawUI(g, w, h);

    g.dispose();
    strategy.show();
  }

  private int skyColor(int screenY, double rdx, double dy, double dz, double brightness, double sunDirY,
      double sunDirZ) {
    double t = (double) screenY / (double) RENDER_H;
    int dr = (int) (100 + 80 * (1 - t));
    int dg = (int) (160 + 60 * (1 - t));
    int db = (int) (220 + 20 * (1 - t));

    int r = (int) (dr * brightness);
    int g = (int) (dg * brightness);
    int b = (int) (db * brightness);

    if (brightness < 0.35) {
      int nr = 10, ng = 15, nb = 30;
      double nightMix = (0.35 - brightness) / 0.35;
      r = (int) lerp(r, nr, nightMix);
      g = (int) lerp(g, ng, nightMix);
      b = (int) lerp(b, nb, nightMix);
    }

    // Sun
    double dotSun = dy * sunDirY + dz * sunDirZ;
    if (dotSun > 0.995 && sunDirY > 0) {
      double intensity = (dotSun - 0.995) / 0.005;
      r = (int) lerp(r, 255, intensity);
      g = (int) lerp(g, 250, intensity);
      b = (int) lerp(b, 200, intensity);
    }

    // Moon (opposite side)
    double dotMoon = dy * (-sunDirY) + dz * (-sunDirZ);
    if (dotMoon > 0.996 && (-sunDirY) > 0) {
      double intensity = (dotMoon - 0.996) / 0.004;
      r = (int) lerp(r, 230, intensity);
      g = (int) lerp(g, 230, intensity);
      b = (int) lerp(b, 245, intensity);
    }

    // Stars at night
    if (brightness < 0.35 && dy > 0) {
      int sx = (int) (rdx * 300);
      int sy = (int) (dy * 300);
      int sz = (int) (dz * 300);
      int starHash = sx * 374761393 + sy * 668265263 + sz * 1274126177;
      starHash = (starHash ^ (starHash >> 13)) * 1274126177;
      starHash ^= (starHash >> 16);
      if ((starHash & 0x3ff) == 0) {
        double nightFactor = Math.min(1.0, (0.35 - brightness) / 0.2);
        double starBright = 0.5 + 0.5 * ((starHash >> 12) & 0xff) / 255.0;
        int starVal = (int) (255 * starBright * nightFactor);
        r = Math.min(255, r + starVal);
        g = Math.min(255, g + starVal);
        b = Math.min(255, b + (int) (starVal * 0.9));
      }
    }

    // Sunset / sunrise glow near horizon
    if (sunDirY > -0.15 && sunDirY < 0.3) {
      double sunsetIntensity = 1.0 - Math.abs(sunDirY - 0.075) / 0.225;
      sunsetIntensity = Math.max(0, Math.min(1, sunsetIntensity));
      double horizonProximity = 1.0 - Math.abs(t - 0.55) / 0.3;
      horizonProximity = Math.max(0, Math.min(1, horizonProximity));
      double blend = sunsetIntensity * horizonProximity;
      r = (int) lerp(r, 255, blend * 0.5);
      g = (int) lerp(g, 140, blend * 0.35);
      b = (int) lerp(b, 50, blend * 0.25);
    }

    r = Math.max(0, Math.min(255, r));
    g = Math.max(0, Math.min(255, g));
    b = Math.max(0, Math.min(255, b));

    return (r << 16) | (g << 8) | b;
  }

  // ========== UI ==========

  private void drawUI(Graphics2D g, int w, int h) {
    // Death screen
    if (dead) {
      g.setColor(new Color(180, 0, 0, 120));
      g.fillRect(0, 0, w, h);

      g.setFont(new Font("SansSerif", Font.BOLD, 48));
      String msg = "You died!";
      FontMetrics fm = g.getFontMetrics();
      int mw = fm.stringWidth(msg);
      g.setColor(new Color(0, 0, 0, 200));
      g.drawString(msg, w / 2 - mw / 2 + 2, h / 2 - 18);
      g.setColor(Color.WHITE);
      g.drawString(msg, w / 2 - mw / 2, h / 2 - 20);

      g.setFont(new Font("SansSerif", Font.PLAIN, 18));
      String sub = "Press R to respawn";
      fm = g.getFontMetrics();
      int sw = fm.stringWidth(sub);
      g.setColor(new Color(255, 255, 255, 200));
      g.drawString(sub, w / 2 - sw / 2, h / 2 + 20);

      if (toastTime > 0 && !toastText.isEmpty()) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect(w / 2 - 50, 90, 100, 22, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString(toastText, w / 2 - 34, 105);
      }
      return;
    }

    // Help panel
    g.setFont(new Font("SansSerif", Font.PLAIN, 12));
    g.setColor(new Color(0, 0, 0, 140));
    g.fillRoundRect(12, 12, 500, showHelp ? 146 : 26, 10, 10);
    g.setColor(Color.WHITE);
    g.drawString("1日で作ったマインクラフト", 22, 30);

    if (showHelp) {
      g.setColor(new Color(255, 255, 255, 210));
      g.drawString("Move: WASD  |  Look: Mouse / Arrows  |  Jump: Space  |  Sprint: Shift", 22, 48);
      g.drawString("Break: LMB  |  Place: RMB  |  Select: 1-9 / Wheel  |  Eat: E", 22, 64);
      g.drawString("Fly: F  |  Save: P  |  New: N  |  Help: H  |  Debug: F3  |  Esc: Release mouse", 22, 80);
      g.drawString("Time: T  |  Time +/-: , .  |  View: [ ]  |  Respawn: R", 22, 96);
      g.drawString("Difficulty: G (" + DIFF_NAMES[difficulty] + ")  |  Eat: E  |  Inventory: Tab", 22, 112);
      g.drawString("Food: Apple, Melon, Steak, Carrot, Cake, Mushroom, Pumpkin", 22, 128);
    }

    int cx = w / 2;
    int cy = h / 2;

    // Crosshair (Minecraft-style white cross)
    g.setColor(new Color(220, 220, 220, 220));
    int cs = 10;
    g.fillRect(cx - cs, cy - 1, cs * 2 + 1, 3);
    g.fillRect(cx - 1, cy - cs, 3, cs * 2 + 1);
    g.setColor(new Color(0, 0, 0, 80));
    g.drawRect(cx - cs - 1, cy - 2, cs * 2 + 2, 4);
    g.drawRect(cx - 2, cy - cs - 1, 4, cs * 2 + 2);

    // Hotbar (Minecraft-style)
    int slotSize = 40;
    int gap = 2;
    int totalWidth = hotbar.length * slotSize + (hotbar.length - 1) * gap;
    int hbX = (w - totalWidth) / 2;
    int hbY = h - slotSize - 8;

    // Background
    g.setColor(new Color(0, 0, 0, 160));
    g.fillRect(hbX - 4, hbY - 4, totalWidth + 8, slotSize + 8);
    g.setColor(new Color(60, 60, 60, 180));
    g.drawRect(hbX - 4, hbY - 4, totalWidth + 8, slotSize + 8);

    for (int i = 0; i < hotbar.length; i++) {
      int sx = hbX + i * (slotSize + gap);
      if (i == selected) {
        g.setColor(new Color(255, 255, 255, 200));
        g.drawRect(sx - 2, hbY - 2, slotSize + 3, slotSize + 3);
        g.drawRect(sx - 1, hbY - 1, slotSize + 1, slotSize + 1);
      }
      g.setColor(new Color(30, 30, 30, 200));
      g.fillRect(sx, hbY, slotSize, slotSize);
      g.setColor(new Color(80, 80, 80, 150));
      g.drawRect(sx, hbY, slotSize, slotSize);

      // Isometric block preview
      drawBlockIcon(g, sx + slotSize / 2, hbY + slotSize / 2 - 1, 10, hotbar[i]);

      g.setFont(new Font("SansSerif", Font.PLAIN, 9));
      g.setColor(new Color(200, 200, 200, 160));
      g.drawString(String.valueOf(i + 1), sx + 2, hbY + slotSize - 2);
    }

    // Block name above hotbar
    String name = BLOCK_NAMES[hotbar[selected]];
    g.setFont(new Font("SansSerif", Font.PLAIN, 12));
    FontMetrics fm = g.getFontMetrics();
    int nameW = fm.stringWidth(name);
    g.setColor(new Color(0, 0, 0, 160));
    g.fillRoundRect(cx - nameW / 2 - 6, hbY - 24, nameW + 12, 20, 8, 8);
    g.setColor(Color.WHITE);
    g.drawString(name, cx - nameW / 2, hbY - 10);

    // Hearts
    int hudY = showHelp ? 168 : 44;
    int hudX = 22;
    g.setFont(new Font("SansSerif", Font.BOLD, 16));
    for (int i = 0; i < 10; i++) {
      if (hp > i * 2 + 1)
        g.setColor(new Color(220, 30, 30));
      else if (hp > i * 2)
        g.setColor(new Color(220, 30, 30, 128));
      else
        g.setColor(new Color(80, 80, 80, 120));
      g.drawString("\u2665", hudX + i * 16, hudY);
    }

    // Hunger
    int hungerX = hudX + 180;
    for (int i = 0; i < 10; i++) {
      if (hunger > i * 2 + 1)
        g.setColor(new Color(180, 120, 30));
      else if (hunger > i * 2)
        g.setColor(new Color(180, 120, 30, 128));
      else
        g.setColor(new Color(80, 80, 80, 120));
      g.fillRect(hungerX + i * 16, hudY - 12, 12, 12);
    }
    g.setFont(new Font("SansSerif", Font.PLAIN, 9));
    g.setColor(new Color(255, 255, 255, 160));
    g.drawString("Hunger", hungerX, hudY + 10);

    // Air bubbles
    if (isUnderwater()) {
      int bubbleY = hudY + 18;
      for (int i = 0; i < 10; i++) {
        if (airBubbles > i)
          g.setColor(new Color(100, 180, 255));
        else
          g.setColor(new Color(80, 80, 80, 80));
        g.fillOval(hudX + i * 16, bubbleY, 12, 12);
      }
    }

    // Debug (F3)
    if (showDebug) {
      g.setFont(new Font("Monospaced", Font.PLAIN, 11));
      g.setColor(new Color(0, 0, 0, 160));
      g.fillRoundRect(w - 220, 12, 208, 118, 8, 8);
      g.setColor(Color.WHITE);
      g.drawString(String.format("XYZ: %.1f / %.1f / %.1f", px, py, pz), w - 212, 28);
      g.drawString(String.format("Yaw: %.1f  Pitch: %.1f", Math.toDegrees(yaw), Math.toDegrees(pitch)), w - 212, 44);
      int bi = getBiome((int) Math.floor(px), (int) Math.floor(pz));
      g.drawString("Biome: " + (bi >= 0 && bi < BIOME_NAMES.length ? BIOME_NAMES[bi] : "Unknown"), w - 212, 60);
      double debugView = viewDist * viewDistScale;
      g.drawString(String.format("FPS: %d  Scale: %dx  View: %.0f", currentFps, renderScale, debugView),
          w - 212, 76);
      g.drawString("Difficulty: " + DIFF_NAMES[difficulty], w - 212, 92);
      g.drawString("HP: " + hp + "  Hunger: " + hunger, w - 212, 108);
      g.drawString("Air: " + String.format("%.1f", airBubbles) + "  OnGround: " + onGround, w - 212, 124);
    }

    // Toast
    if (toastTime > 0 && !toastText.isEmpty()) {
      g.setFont(new Font("SansSerif", Font.PLAIN, 12));
      fm = g.getFontMetrics();
      int tw = fm.stringWidth(toastText);
      g.setColor(new Color(0, 0, 0, 170));
      g.fillRoundRect(cx - tw / 2 - 8, 90, tw + 16, 22, 8, 8);
      g.setColor(Color.WHITE);
      g.drawString(toastText, cx - tw / 2, 105);
    }

    // 1-Day Challenge Badge
    g.setFont(new Font("SansSerif", Font.BOLD, 12));
    String badge = "1-DAY CHALLENGE";
    fm = g.getFontMetrics();
    int bw = fm.stringWidth(badge);
    g.setColor(new Color(255, 193, 7, 180)); // Amber
    g.fillRoundRect(w - bw - 30, h - 35, bw + 20, 24, 8, 8);
    g.setColor(Color.BLACK);
    g.drawString(badge, w - bw - 20, h - 18);

    // Inventory screen
    if (inventoryOpen) {
      drawInventory(g, w, h);
    }
  }

  // Item descriptions for tooltip
  private String getBlockDesc(int id) {
    switch (id) {
      case BLOCK_GRASS:
        return "Surface block. Break for dirt.";
      case BLOCK_DIRT:
        return "Basic building material.";
      case BLOCK_STONE:
        return "Strong building material.";
      case BLOCK_WOOD:
        return "Obtained from tree trunks.";
      case BLOCK_SAND:
        return "Found near water, deserts.";
      case BLOCK_COBBLESTONE:
        return "Rough stone block.";
      case BLOCK_PLANKS:
        return "Processed wood planks.";
      case BLOCK_GLASS:
        return "Transparent block. Fragile.";
      case BLOCK_BRICKS:
        return "Decorative building block.";
      case BLOCK_SNOW:
        return "Found in snowy biomes.";
      case BLOCK_ICE:
        return "Frozen water. Slippery.";
      case BLOCK_GRAVEL:
        return "Loose rocky material.";
      case BLOCK_OBSIDIAN:
        return "Extremely hard dark block.";
      case BLOCK_LEAVES:
        return "Tree foliage. May drop apples!";
      case BLOCK_WATER:
        return "Liquid block. Swim carefully.";
      case BLOCK_BEDROCK:
        return "Indestructible foundation.";
      case BLOCK_COAL_ORE:
        return "Coal ore. Found everywhere.";
      case BLOCK_IRON_ORE:
        return "Iron ore. Mid-depth.";
      case BLOCK_GOLD_ORE:
        return "Gold ore. Deep underground.";
      case BLOCK_DIAMOND_ORE:
        return "Diamond ore. Very deep!";
      case BLOCK_FLOWER_RED:
        return "Red flower. Decorative.";
      case BLOCK_FLOWER_YELLOW:
        return "Yellow flower. Decorative.";
      case BLOCK_MUSHROOM:
        return "Edible. May drop steak!";
      case BLOCK_TALL_GRASS:
        return "Wild grass. May drop carrots!";
      case BLOCK_PUMPKIN:
        return "Edible. May drop cake!";
      case BLOCK_BOOKSHELF:
        return "Decorative. Full of books.";
      case BLOCK_CRAFTING_TABLE:
        return "Workbench block.";
      case BLOCK_CACTUS:
        return "Desert plant. Prickly.";
      case BLOCK_DEAD_BUSH:
        return "Dried plant. Desert biome.";
      case BLOCK_APPLE:
        return "Dropped from leaves. Eat with E.";
      case BLOCK_MELON:
        return "Found in forests. Eat with E.";
      case BLOCK_STEAK:
        return "Cooked meat. Very filling!";
      case BLOCK_CARROT:
        return "Dropped from grass. Eat with E.";
      case BLOCK_CAKE:
        return "Dropped from pumpkins. Tasty!";
      default:
        return "";
    }
  }

  private String getBlockCategory(int id) {
    if (id == BLOCK_APPLE || id == BLOCK_MELON || id == BLOCK_STEAK
        || id == BLOCK_CARROT || id == BLOCK_CAKE || id == BLOCK_MUSHROOM
        || id == BLOCK_PUMPKIN)
      return "Food";
    if (id == BLOCK_COAL_ORE || id == BLOCK_IRON_ORE || id == BLOCK_GOLD_ORE
        || id == BLOCK_DIAMOND_ORE)
      return "Ore";
    if (id == BLOCK_FLOWER_RED || id == BLOCK_FLOWER_YELLOW || id == BLOCK_TALL_GRASS
        || id == BLOCK_DEAD_BUSH || id == BLOCK_CACTUS || id == BLOCK_LEAVES)
      return "Nature";
    return "Block";
  }

  private void drawInventory(Graphics2D g, int w, int h) {
    // Darken background
    g.setColor(new Color(0, 0, 0, 170));
    g.fillRect(0, 0, w, h);

    int cols = 9;
    int rows = (INVENTORY_BLOCKS.length + cols - 1) / cols;
    int slotW = 48;
    int gridW = cols * slotW;
    int gridH = rows * slotW;
    int panelW = gridW + 300; // Extra space for details (Widened from 200)
    int ox = (w - panelW) / 2;
    int oy = (h - gridH - 80) / 2;

    // Main panel background
    g.setColor(new Color(30, 30, 30, 240));
    g.fillRoundRect(ox - 12, oy - 40, panelW + 24, gridH + 130, 12, 12);
    g.setColor(new Color(80, 80, 80, 200));
    g.drawRoundRect(ox - 12, oy - 40, panelW + 24, gridH + 130, 12, 12);
    // Inner border
    g.setColor(new Color(60, 60, 60, 150));
    g.drawRoundRect(ox - 10, oy - 38, panelW + 20, gridH + 126, 10, 10);

    // Title
    g.setFont(new Font("SansSerif", Font.BOLD, 22));
    FontMetrics fm = g.getFontMetrics();
    String title = "Inventory";
    int titleW = fm.stringWidth(title);
    g.setColor(new Color(255, 255, 255, 240));
    g.drawString(title, ox + (gridW - titleW) / 2, oy - 14);

    // Grid section
    inventoryHover = -1;
    for (int i = 0; i < INVENTORY_BLOCKS.length; i++) {
      int col = i % cols;
      int row = i / cols;
      int sx = ox + col * slotW;
      int sy = oy + row * slotW;

      boolean hover = inventoryMouseX >= sx && inventoryMouseX < sx + slotW
          && inventoryMouseY >= sy && inventoryMouseY < sy + slotW;
      if (hover)
        inventoryHover = i;

      // Category-based coloring
      int bid = INVENTORY_BLOCKS[i];
      String cat = getBlockCategory(bid);
      Color slotBg;
      if (hover) {
        slotBg = new Color(120, 120, 120, 230);
      } else if ("Food".equals(cat)) {
        slotBg = new Color(60, 45, 30, 200);
      } else if ("Ore".equals(cat)) {
        slotBg = new Color(45, 45, 55, 200);
      } else if ("Nature".equals(cat)) {
        slotBg = new Color(35, 50, 35, 200);
      } else {
        slotBg = new Color(45, 45, 45, 200);
      }
      g.setColor(slotBg);
      g.fillRect(sx + 1, sy + 1, slotW - 2, slotW - 2);

      // Slot border
      g.setColor(hover ? new Color(220, 220, 220, 200) : new Color(70, 70, 70, 160));
      g.drawRect(sx + 1, sy + 1, slotW - 2, slotW - 2);

      // Block icon
      drawBlockIcon(g, sx + slotW / 2, sy + slotW / 2 - 2, 12, bid);

      // Food indicator dot
      if (foodValue(bid) > 0) {
        g.setColor(new Color(255, 180, 30));
        g.fillOval(sx + slotW - 10, sy + 3, 6, 6);
      }
    }

    // ---- Detail panel on the right ----
    int detailX = ox + gridW + 24;
    int detailY = oy;
    int detailW = 260; // Widened

    g.setColor(new Color(20, 20, 25, 200));
    g.fillRoundRect(detailX - 4, detailY - 4, detailW + 8, gridH + 8, 8, 8);
    g.setColor(new Color(70, 70, 80, 180));
    g.drawRoundRect(detailX - 4, detailY - 4, detailW + 8, gridH + 8, 8, 8);

    if (inventoryHover >= 0 && inventoryHover < INVENTORY_BLOCKS.length) {
      int bid = INVENTORY_BLOCKS[inventoryHover];
      String bname = (bid < BLOCK_NAMES.length) ? BLOCK_NAMES[bid] : "?";
      String cat = getBlockCategory(bid);
      int food = foodValue(bid);
      String desc = getBlockDesc(bid);
      boolean solid = (bid < BLOCK_COLLIDE.length) && BLOCK_COLLIDE[bid];

      // Large block preview (Increased size)
      drawBlockIcon(g, detailX + detailW / 2, detailY + 60, 48, bid);

      // Name
      g.setFont(new Font("SansSerif", Font.BOLD, 20));
      g.setColor(Color.WHITE);
      fm = g.getFontMetrics();
      int nameW = fm.stringWidth(bname);
      g.drawString(bname, detailX + (detailW - nameW) / 2, detailY + 130);

      // Category badge
      g.setFont(new Font("SansSerif", Font.PLAIN, 12));
      Color catColor;
      if ("Food".equals(cat))
        catColor = new Color(255, 180, 50);
      else if ("Ore".equals(cat))
        catColor = new Color(120, 160, 255);
      else if ("Nature".equals(cat))
        catColor = new Color(100, 200, 80);
      else
        catColor = new Color(180, 180, 180);

      String catText = "[" + cat + "]";
      int catW = g.getFontMetrics().stringWidth(catText);
      g.setColor(catColor);
      g.drawString(catText, detailX + (detailW - catW) / 2, detailY + 150);

      // Separator
      g.setColor(new Color(80, 80, 80));
      g.drawLine(detailX + 20, detailY + 160, detailX + detailW - 20, detailY + 160);

      // Properties
      int propY = detailY + 180;
      int leftX = detailX + 20;

      g.setFont(new Font("SansSerif", Font.PLAIN, 13));

      if (food > 0) {
        g.setColor(new Color(255, 200, 80));
        g.drawString("Hunger Restoration:", leftX, propY);
        // Draw hunger bar
        for (int j = 0; j < 10; j++) {
          if (j < food)
            g.setColor(new Color(210, 140, 30));
          else
            g.setColor(new Color(60, 60, 60));
          g.fillRect(leftX + j * 16, propY + 6, 12, 12);
        }
        propY += 35;
      }

      g.setColor(new Color(180, 180, 180));
      g.drawString(solid ? "Solid Block: Yes" : "Solid Block: No", leftX, propY);
      propY += 25;

      // Description (word wrap)
      g.setColor(new Color(170, 170, 180));
      g.setFont(new Font("SansSerif", Font.ITALIC, 13));
      fm = g.getFontMetrics();
      if (desc.length() > 0) {
        // Simple word wrap
        String[] words = desc.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
          if (fm.stringWidth(line + word) > detailW - 40) {
            g.drawString(line.toString().trim(), leftX, propY);
            propY += 18;
            line = new StringBuilder();
          }
          line.append(word).append(" ");
        }
        if (line.length() > 0) {
          g.drawString(line.toString().trim(), leftX, propY);
          propY += 18;
        }
      }

      // "Click to select" hint (at bottom)
      g.setColor(new Color(120, 120, 140));
      g.setFont(new Font("SansSerif", Font.PLAIN, 11));
      String hint = "Click to set to slot " + (selected + 1);
      int hintW = g.getFontMetrics().stringWidth(hint);
      g.drawString(hint, detailX + (detailW - hintW) / 2, detailY + gridH - 10);

    } else {
      // No hover - show hint
      g.setFont(new Font("SansSerif", Font.ITALIC, 14));
      g.setColor(new Color(140, 140, 150));
      String hint1 = "Hover over an item";
      String hint2 = "to see details";
      fm = g.getFontMetrics();
      g.drawString(hint1, detailX + (detailW - fm.stringWidth(hint1)) / 2, detailY + gridH / 2 - 10);
      g.drawString(hint2, detailX + (detailW - fm.stringWidth(hint2)) / 2, detailY + gridH / 2 + 10);
    }

    // ---- Current hotbar display at bottom ----
    int hbY = oy + gridH + 16;
    g.setFont(new Font("SansSerif", Font.BOLD, 12));
    g.setColor(new Color(200, 200, 200, 200));
    g.drawString("Hotbar Selection", ox, hbY + 10);

    int hbSlot = 36;
    for (int i = 0; i < hotbar.length; i++) {
      int sx = ox + 80 + i * (hbSlot + 4);
      // Background
      if (i == selected) {
        g.setColor(new Color(255, 255, 255, 120));
        g.fillRect(sx - 2, hbY - 2, hbSlot + 4, hbSlot + 4);
      }
      g.setColor(new Color(30, 30, 30, 200));
      g.fillRect(sx, hbY, hbSlot, hbSlot);
      g.setColor(new Color(80, 80, 80, 160));
      g.drawRect(sx, hbY, hbSlot, hbSlot);
      // Icon
      drawBlockIcon(g, sx + hbSlot / 2, hbY + hbSlot / 2 - 1, 8, hotbar[i]);
      // Number
      g.setFont(new Font("SansSerif", Font.PLAIN, 9));
      g.setColor(new Color(180, 180, 180, 160));
      g.drawString(String.valueOf(i + 1), sx + 2, hbY + hbSlot - 2);
    }

    // Controls hint
    g.setFont(new Font("SansSerif", Font.PLAIN, 11));
    g.setColor(new Color(150, 150, 160, 180));
    g.drawString("Tab/I: Close  |  1-9: Select slot  |  Click: Assign item to hotbar", ox, hbY + hbSlot + 20);
  }

  // ========== Block Operations ==========

  private void breakBlock() {
    Hit hit = castRayFromPlayer(6.0);
    if (hit == null)
      return;
    if (hit.id == BLOCK_AIR || hit.id == BLOCK_BEDROCK)
      return;
    if (!isWithinPackRange(hit.x, hit.y, hit.z)) {
      showToast("Out of bounds");
      return;
    }
    int brokenId = hit.id;
    int drop = getBlockDrop(brokenId);
    if (drop != BLOCK_AIR) {
      // Place dropped item where the block was
      setBlock(hit.x, hit.y, hit.z, drop);
      showToast("Dropped: " + BLOCK_NAMES[drop] + "!");
    } else {
      setBlock(hit.x, hit.y, hit.z, BLOCK_AIR);
    }
  }

  private int getBlockDrop(int id) {
    int roll = (int) (Math.random() * 100);
    switch (id) {
      case BLOCK_LEAVES:
        if (roll < 8)
          return BLOCK_APPLE;
        break;
      case BLOCK_TALL_GRASS:
        if (roll < 6)
          return BLOCK_CARROT;
        break;
      case BLOCK_GRASS:
        if (roll < 2)
          return BLOCK_CARROT;
        break;
      case BLOCK_PUMPKIN:
        if (roll < 30)
          return BLOCK_CAKE;
        break;
      case BLOCK_MUSHROOM:
        if (roll < 15)
          return BLOCK_STEAK;
        break;
      case BLOCK_MELON:
        // Melon always drops itself (food)
        return BLOCK_MELON;
      case BLOCK_APPLE:
        return BLOCK_APPLE;
      case BLOCK_STEAK:
        return BLOCK_STEAK;
      case BLOCK_CARROT:
        return BLOCK_CARROT;
      case BLOCK_CAKE:
        return BLOCK_CAKE;
    }
    return BLOCK_AIR;
  }

  private void placeBlock() {
    Hit hit = castRayFromPlayer(6.0);
    if (hit == null)
      return;
    int nx = hit.x + hit.nx;
    int ny = hit.y + hit.ny;
    int nz = hit.z + hit.nz;
    if (!isWithinPackRange(nx, ny, nz)) {
      showToast("Out of bounds");
      return;
    }
    if (!isReplaceable(getBlock(nx, ny, nz)))
      return;
    if (intersectsPlayer(nx, ny, nz))
      return;
    setBlock(nx, ny, nz, hotbar[selected]);
  }

  private Hit castRayFromPlayer(double maxDist) {
    double cosYaw = Math.cos(yaw);
    double sinYaw = Math.sin(yaw);
    double cosPitch = Math.cos(pitch);
    double sinPitch = Math.sin(pitch);

    double dx = cosPitch * cosYaw;
    double dy = sinPitch;
    double dz = cosPitch * sinYaw;

    return castRay(px, py + 1.55, pz, dx, dy, dz, maxDist);
  }

  private int shade(int id, int nx, int ny, int nz, double dist, double brightness,
      double effectiveViewDist, double u, double v) {
    if (id < 0 || id >= BLOCK_COLORS.length)
      return 0xFF00FF;

    // Determine face: 0=top, 1=bottom, 2=side
    int face = (ny == 1) ? 0 : (ny == -1) ? 1 : 2;

    // Sample texture
    int texX = Math.min(TEX_SIZE - 1, (int) (u * TEX_SIZE));
    int texY = Math.min(TEX_SIZE - 1, (int) (v * TEX_SIZE));
    int base = blockTextures[id][face][texY * TEX_SIZE + texX];

    double light = 0.75;
    if (ny == 1)
      light = 1.0;
    else if (ny == -1)
      light = 0.5;
    else if (nx != 0)
      light = 0.8;
    else if (nz != 0)
      light = 0.7;

    double fog = Math.min(1.0, dist / effectiveViewDist);
    int r = (base >> 16) & 0xff;
    int g = (base >> 8) & 0xff;
    int b = base & 0xff;

    r = (int) (r * light * brightness);
    g = (int) (g * light * brightness);
    b = (int) (b * light * brightness);

    int skyR = (int) (150 * brightness);
    int skyG = (int) (200 * brightness);
    int skyB = (int) (235 * brightness);
    if (brightness < 0.35) {
      skyR = 10;
      skyG = 15;
      skyB = 30;
    }

    r = (int) (r * (1 - fog) + skyR * fog);
    g = (int) (g * (1 - fog) + skyG * fog);
    b = (int) (b * (1 - fog) + skyB * fog);

    return (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
  }

  private int clamp(int v) {
    return v < 0 ? 0 : (v > 255 ? 255 : v);
  }

  private boolean intersectsPlayer(int bx, int by, int bz) {
    return bx + 1 > px - HALF_W && bx < px + HALF_W && by + 1 > py && by < py + PLAYER_H && bz + 1 > pz - HALF_W
        && bz < pz + HALF_W;
  }

  private boolean collides(double x, double y, double z) {
    double minX = x - HALF_W, maxX = x + HALF_W - 0.0001;
    double minY = y, maxY = y + PLAYER_H - 0.0001;
    double minZ = z - HALF_W, maxZ = z + HALF_W - 0.0001;

    int x0 = (int) Math.floor(minX), x1 = (int) Math.floor(maxX);
    int y0 = (int) Math.floor(minY), y1 = (int) Math.floor(maxY);
    int z0 = (int) Math.floor(minZ), z1 = (int) Math.floor(maxZ);

    for (int yy = y0; yy <= y1; yy++)
      for (int zz = z0; zz <= z1; zz++)
        for (int xx = x0; xx <= x1; xx++)
          if (isCollidable(getBlock(xx, yy, zz)))
            return true;
    return false;
  }

  private boolean isCollidable(int id) {
    return id >= 0 && id < BLOCK_COLLIDE.length && BLOCK_COLLIDE[id];
  }

  private boolean isRaySolid(int id) {
    return id >= 0 && id < BLOCK_RAY.length && BLOCK_RAY[id];
  }

  private boolean isReplaceable(int id) {
    return id >= 0 && id < BLOCK_REPLACEABLE.length && BLOCK_REPLACEABLE[id];
  }

  // ========== World Data ==========

  private int getBlock(int x, int y, int z) {
    if (y < 0)
      return BLOCK_BEDROCK;
    if (y >= WORLD_H)
      return BLOCK_AIR;
    if (isWithinPackRange(x, y, z)) {
      Long k = pack(x, y, z);
      Byte mod = mods.get(k);
      if (mod != null)
        return mod & 0xff;
    }
    return baseBlock(x, y, z);
  }

  private void setBlock(int x, int y, int z, int id) {
    if (y < 0 || y >= WORLD_H)
      return;
    if (!isWithinPackRange(x, y, z))
      return;
    long k = pack(x, y, z);
    int base = baseBlock(x, y, z);
    if (id == base)
      mods.remove(k);
    else
      mods.put(k, (byte) id);
  }

  private int baseBlock(int x, int y, int z) {
    if (!isWithinPackRange(x, y, z))
      return computeBaseBlock(x, y, z);
    long key = pack(x, y, z);
    Integer cached = baseBlockCache.get(key);
    if (cached != null)
      return cached;
    int result = computeBaseBlock(x, y, z);
    if (baseBlockCache.size() > 500000)
      baseBlockCache.clear();
    baseBlockCache.put(key, result);
    return result;
  }

  private int computeBaseBlock(int x, int y, int z) {
    int h = columnHeight(x, z);
    int biome = getBiome(x, z);

    if (y < 0)
      return BLOCK_BEDROCK;
    if (y == WORLD_H - 2) {
      double cloud = fbm2(x * 0.03, z * 0.03);
      if (cloud > 0.55)
        return BLOCK_CLOUD;
    }
    if (y > h) {
      if (y <= SEA_LEVEL) {
        if (biome == BIOME_SNOWY && y == SEA_LEVEL)
          return BLOCK_ICE;
        return BLOCK_WATER;
      }
      // Procedural trees
      int treeBlock = getTreeBlockAt(x, y, z);
      if (treeBlock != BLOCK_AIR)
        return treeBlock;
      // Procedural cactus in desert
      if (biome == BIOME_DESERT) {
        int cactus = getCactusAt(x, y, z, h);
        if (cactus != BLOCK_AIR)
          return cactus;
      }
      // Procedural vegetation (single-block, on surface)
      if (y == h + 1) {
        int veg = getVegetationAt(x, z, biome);
        if (veg != BLOCK_AIR)
          return veg;
      }
      return BLOCK_AIR;
    }

    boolean belowSea = h < SEA_LEVEL;

    // Surface
    if (y == h) {
      if (belowSea)
        return BLOCK_SAND;
      switch (biome) {
        case BIOME_DESERT:
          return BLOCK_SAND;
        case BIOME_SNOWY:
          return BLOCK_SNOW;
        default:
          return BLOCK_GRASS;
      }
    }

    // Sub-surface
    if (y >= h - 2) {
      if (belowSea || biome == BIOME_DESERT)
        return BLOCK_SAND;
      return BLOCK_DIRT;
    }

    // Mountains: stone closer to surface
    if (biome == BIOME_MOUNTAINS && y >= h - 5)
      return BLOCK_STONE;

    if (y <= 1)
      return BLOCK_BEDROCK;

    // Caves
    double cave = fbm3(x * 0.12, y * 0.12, z * 0.12);
    if (cave > 0.62)
      return BLOCK_AIR;

    // Ores (depth-stratified)
    double oreNoise = fbm3(x * 0.25, y * 0.25, z * 0.25);
    if (oreNoise > 0.7) {
      if (y < 15)
        return BLOCK_DIAMOND_ORE;
      if (y < 25)
        return BLOCK_GOLD_ORE;
      if (y < 35)
        return BLOCK_IRON_ORE;
      return BLOCK_COAL_ORE;
    }

    // Gravel pockets
    double gravel = fbm3(x * 0.18 + 300, y * 0.18 + 300, z * 0.18 + 300);
    if (gravel > 0.75)
      return BLOCK_GRAVEL;

    return BLOCK_STONE;
  }

  private int columnHeight(int x, int z) {
    if (isWithinPackRange(x, 0, z)) {
      long key = packXZ(x, z);
      Integer cached = heightCache.get(key);
      if (cached != null)
        return cached;
    }

    int biome = getBiome(x, z);
    double h = fbm2(x * 0.04, z * 0.04) * 8 + fbm2(x * 0.09, z * 0.09) * 4;
    int base;

    switch (biome) {
      case BIOME_MOUNTAINS:
        base = 30;
        h *= 2.0;
        break;
      case BIOME_DESERT:
        base = 22;
        h *= 0.6;
        break;
      case BIOME_SNOWY:
        base = 25;
        break;
      case BIOME_FOREST:
        base = 24;
        break;
      default:
        base = 24;
        break;
    }

    int raw = (int) Math.round(base + h);
    if (raw < 4)
      raw = 4;
    if (raw > WORLD_H - 4)
      raw = WORLD_H - 4;
    if (isWithinPackRange(x, 0, z)) {
      long key = packXZ(x, z);
      if (heightCache.size() > 100000)
        heightCache.clear();
      heightCache.put(key, raw);
    }
    return raw;
  }

  // ========== Noise ==========

  private double fbm2(double x, double z) {
    double sum = 0, amp = 1.0, freq = 1.0;
    for (int i = 0; i < 4; i++) {
      sum += noise2(x * freq, z * freq) * amp;
      freq *= 2.0;
      amp *= 0.5;
    }
    return sum;
  }

  private double fbm3(double x, double y, double z) {
    double sum = 0, amp = 1.0, freq = 1.0;
    for (int i = 0; i < 3; i++) {
      sum += noise3(x * freq, y * freq, z * freq) * amp;
      freq *= 2.0;
      amp *= 0.5;
    }
    return sum;
  }

  private double noise2(double x, double z) {
    int x0 = (int) Math.floor(x), z0 = (int) Math.floor(z);
    double tx = fade(x - x0), tz = fade(z - z0);
    double v00 = hash2(x0, z0), v10 = hash2(x0 + 1, z0);
    double v01 = hash2(x0, z0 + 1), v11 = hash2(x0 + 1, z0 + 1);
    return lerp(lerp(v00, v10, tx), lerp(v01, v11, tx), tz);
  }

  private double noise3(double x, double y, double z) {
    int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y), z0 = (int) Math.floor(z);
    double tx = fade(x - x0), ty = fade(y - y0), tz = fade(z - z0);
    double v000 = hash3(x0, y0, z0), v100 = hash3(x0 + 1, y0, z0);
    double v010 = hash3(x0, y0 + 1, z0), v110 = hash3(x0 + 1, y0 + 1, z0);
    double v001 = hash3(x0, y0, z0 + 1), v101 = hash3(x0 + 1, y0, z0 + 1);
    double v011 = hash3(x0, y0 + 1, z0 + 1), v111 = hash3(x0 + 1, y0 + 1, z0 + 1);
    double vy0 = lerp(lerp(v000, v100, tx), lerp(v010, v110, tx), ty);
    double vy1 = lerp(lerp(v001, v101, tx), lerp(v011, v111, tx), ty);
    return lerp(vy0, vy1, tz);
  }

  private double lerp(double a, double b, double t) {
    return a + (b - a) * t;
  }

  private double fade(double t) {
    return t * t * (3.0 - 2.0 * t);
  }

  private double hash2(int x, int z) {
    int h = x * 374761393 + z * 668265263 + seed * 31;
    h = (h ^ (h >> 13)) * 1274126177;
    h ^= (h >> 16);
    return 1.0 - ((h & 0x7fffffff) / 1073741824.0);
  }

  private double hash3(int x, int y, int z) {
    int h = x * 374761393 + y * 668265263 + z * 2147483647 + seed * 31;
    h = (h ^ (h >> 13)) * 1274126177;
    h ^= (h >> 16);
    return 1.0 - ((h & 0x7fffffff) / 1073741824.0);
  }

  private long pack(int x, int y, int z) {
    return ((long) (x + PACK_OFFSET) << (PACK_SHIFT * 2)) | ((long) (y + PACK_OFFSET) << PACK_SHIFT)
        | (long) (z + PACK_OFFSET);
  }

  private boolean isWithinPackRange(int x, int y, int z) {
    return x >= PACK_MIN && x <= PACK_MAX && y >= PACK_MIN && y <= PACK_MAX && z >= PACK_MIN && z <= PACK_MAX;
  }

  // ========== Raycasting ==========

  private Hit castRay(double ox, double oy, double oz, double dx, double dy, double dz, double maxDist) {
    int x = (int) Math.floor(ox), y = (int) Math.floor(oy), z = (int) Math.floor(oz);
    int stepX = dx > 0 ? 1 : -1, stepY = dy > 0 ? 1 : -1, stepZ = dz > 0 ? 1 : -1;

    double tMaxX = dx == 0 ? Double.POSITIVE_INFINITY : intBound(ox, dx);
    double tMaxY = dy == 0 ? Double.POSITIVE_INFINITY : intBound(oy, dy);
    double tMaxZ = dz == 0 ? Double.POSITIVE_INFINITY : intBound(oz, dz);

    double tDeltaX = dx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dx);
    double tDeltaY = dy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dy);
    double tDeltaZ = dz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dz);

    double dist = 0;
    int lastAxis = -1;

    int maxSteps = Math.max(64, (int) (maxDist * 3) + 10);
    for (int i = 0; i < maxSteps; i++) {
      int id = getBlock(x, y, z);
      if (isRaySolid(id)) {
        Hit hit = new Hit();
        hit.x = x;
        hit.y = y;
        hit.z = z;
        hit.id = id;
        if (lastAxis == 0)
          hit.nx = -stepX;
        if (lastAxis == 1)
          hit.ny = -stepY;
        if (lastAxis == 2)
          hit.nz = -stepZ;
        hit.dist = dist;
        // Compute UV for texture mapping
        double hpx = ox + dx * dist;
        double hpy = oy + dy * dist;
        double hpz = oz + dz * dist;
        double fracX = hpx - Math.floor(hpx);
        double fracY = hpy - Math.floor(hpy);
        double fracZ = hpz - Math.floor(hpz);
        if (hit.ny != 0) {
          hit.u = fracX;
          hit.v = fracZ;
        } else if (hit.nx != 0) {
          hit.u = fracZ;
          hit.v = 1.0 - fracY;
        } else {
          hit.u = fracX;
          hit.v = 1.0 - fracY;
        }
        hit.u = Math.max(0, Math.min(0.9999, hit.u));
        hit.v = Math.max(0, Math.min(0.9999, hit.v));
        return hit;
      }

      if (tMaxX < tMaxY) {
        if (tMaxX < tMaxZ) {
          x += stepX;
          dist = tMaxX;
          tMaxX += tDeltaX;
          lastAxis = 0;
        } else {
          z += stepZ;
          dist = tMaxZ;
          tMaxZ += tDeltaZ;
          lastAxis = 2;
        }
      } else {
        if (tMaxY < tMaxZ) {
          y += stepY;
          dist = tMaxY;
          tMaxY += tDeltaY;
          lastAxis = 1;
        } else {
          z += stepZ;
          dist = tMaxZ;
          tMaxZ += tDeltaZ;
          lastAxis = 2;
        }
      }

      if (dist > maxDist)
        return null;
    }
    return null;
  }

  private double intBound(double s, double ds) {
    return ds > 0 ? (Math.floor(s + 1) - s) / ds : (s - Math.floor(s)) / -ds;
  }

  // ========== Save / Load ==========

  private void saveWorld(boolean silent) {
    try (BufferedWriter w = Files.newBufferedWriter(savePath)) {
      w.write("seed=" + seed + "\n");
      w.write("player=" + px + " " + py + " " + pz + " " + yaw + " " + pitch + "\n");
      w.write("fly=" + (flyMode ? 1 : 0) + "\n");
      w.write("hp=" + hp + "\n");
      w.write("hunger=" + hunger + "\n");
      w.write("air=" + airBubbles + "\n");
      w.write("spawn=" + spawnX + " " + spawnZ + "\n");
      w.write("time=" + time + "\n");
      w.write("viewDist=" + viewDist + "\n");
      w.write("difficulty=" + difficulty + "\n");
      Map<Long, Byte> snapshot = new HashMap<>(mods);
      w.write("mods=" + snapshot.size() + "\n");
      for (Map.Entry<Long, Byte> e : snapshot.entrySet()) {
        long k = e.getKey();
        int id = e.getValue() & 0xff;
        int x = (int) ((k >> (PACK_SHIFT * 2)) & ((1 << PACK_SHIFT) - 1)) - PACK_OFFSET;
        int y = (int) ((k >> PACK_SHIFT) & ((1 << PACK_SHIFT) - 1)) - PACK_OFFSET;
        int z = (int) (k & ((1 << PACK_SHIFT) - 1)) - PACK_OFFSET;
        w.write(x + " " + y + " " + z + " " + id + "\n");
      }
      if (!silent)
        showToast("Saved");
    } catch (IOException e) {
      System.err.println("Save failed: " + e.getMessage());
      showToast("Save failed");
    }
  }

  private boolean loadWorld() {
    if (!Files.exists(savePath))
      return false;
    try (BufferedReader r = Files.newBufferedReader(savePath)) {
      String line;
      Map<Long, Byte> loaded = new HashMap<>();
      int loadedSeed = 0;
      double lpx = 0, lpy = 0, lpz = 0, lyaw = 0, lpitch = 0;
      boolean lfly = false;
      int lhp = 20, lhunger = 20, ldiff = DIFF_NORMAL;
      double lair = 10.0, lspawnX = 0, lspawnZ = 0, ltime = 0, lviewDist = DEFAULT_VIEW_DIST;

      while ((line = r.readLine()) != null) {
        if (line.startsWith("seed=")) {
          loadedSeed = Integer.parseInt(line.substring(5).trim());
        } else if (line.startsWith("player=")) {
          String[] parts = line.substring(7).trim().split(" ");
          if (parts.length >= 5) {
            lpx = Double.parseDouble(parts[0]);
            lpy = Double.parseDouble(parts[1]);
            lpz = Double.parseDouble(parts[2]);
            lyaw = Double.parseDouble(parts[3]);
            lpitch = Double.parseDouble(parts[4]);
          }
        } else if (line.startsWith("fly=")) {
          lfly = "1".equals(line.substring(4).trim());
        } else if (line.startsWith("hp=")) {
          lhp = Integer.parseInt(line.substring(3).trim());
        } else if (line.startsWith("hunger=")) {
          lhunger = Integer.parseInt(line.substring(7).trim());
        } else if (line.startsWith("air=")) {
          lair = Double.parseDouble(line.substring(4).trim());
        } else if (line.startsWith("spawn=")) {
          String[] parts = line.substring(6).trim().split(" ");
          if (parts.length >= 2) {
            lspawnX = Double.parseDouble(parts[0]);
            lspawnZ = Double.parseDouble(parts[1]);
          }
        } else if (line.startsWith("time=")) {
          ltime = Double.parseDouble(line.substring(5).trim());
        } else if (line.startsWith("viewDist=")) {
          lviewDist = Double.parseDouble(line.substring(9).trim());
        } else if (line.startsWith("difficulty=")) {
          ldiff = Integer.parseInt(line.substring(11).trim());
        } else if (line.startsWith("mods=")) {
          // count unused
        } else if (!line.isEmpty()) {
          String[] parts = line.split(" ");
          if (parts.length == 4) {
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[2]);
            int id = Integer.parseInt(parts[3]);
            if (y >= 0 && y < WORLD_H && isWithinPackRange(x, y, z))
              loaded.put(pack(x, y, z), (byte) id);
          }
        }
      }

      seed = loadedSeed;
      mods = new ConcurrentHashMap<>(loaded);
      biomeCache.clear();
      heightCache.clear();
      px = lpx;
      py = lpy;
      pz = lpz;
      yaw = lyaw;
      pitch = lpitch;
      flyMode = lfly;
      hp = lhp > 0 ? lhp : 20;
      hunger = lhunger > 0 ? lhunger : 20;
      airBubbles = lair > 0 ? lair : 10.0;
      spawnX = lspawnX;
      spawnZ = lspawnZ;
      time = ltime;
      viewDist = lviewDist > 0 ? lviewDist : DEFAULT_VIEW_DIST;
      difficulty = (ldiff >= 0 && ldiff <= 3) ? ldiff : DIFF_NORMAL;
      lastGroundY = py;
      dead = false;
      return true;
    } catch (IOException | NumberFormatException ignored) {
      return false;
    }
  }

  // ========== Input ==========

  @Override
  public void keyPressed(KeyEvent e) {
    int k = e.getKeyCode();
    if (k >= 0 && k < keys.length)
      keys[k] = true;

    // Inventory toggle (works always)
    if (k == KeyEvent.VK_TAB || (k == KeyEvent.VK_I)) {
      inventoryOpen = !inventoryOpen;
      if (inventoryOpen) {
        mouseCaptured = false;
        setCursor(Cursor.getDefaultCursor());
      }
      return;
    }

    if (dead) {
      if (k == KeyEvent.VK_R)
        respawn();
      return;
    }

    if (inventoryOpen) {
      if (k == KeyEvent.VK_ESCAPE) {
        inventoryOpen = false;
      }
      // Allow hotbar slot selection while in inventory
      if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_9) {
        selected = Math.min(hotbar.length - 1, k - KeyEvent.VK_1);
      }
      return;
    }

    if (k == KeyEvent.VK_ESCAPE) {
      mouseCaptured = false;
      setCursor(Cursor.getDefaultCursor());
      return;
    }

    if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_9) {
      selected = Math.min(hotbar.length - 1, k - KeyEvent.VK_1);
    }

    if (k == KeyEvent.VK_F) {
      flyMode = !flyMode;
      showToast(flyMode ? "Fly" : "Walk");
    }
    if (k == KeyEvent.VK_H)
      showHelp = !showHelp;
    if (k == KeyEvent.VK_P)
      saveWorld(false);
    if (k == KeyEvent.VK_N)
      newWorld();
    if (k == KeyEvent.VK_T) {
      autoCycle = !autoCycle;
      showToast(autoCycle ? "Time: Auto" : "Time: Manual");
    }
    if (k == KeyEvent.VK_COMMA)
      adjustTime(-0.05);
    if (k == KeyEvent.VK_PERIOD)
      adjustTime(0.05);
    if (k == KeyEvent.VK_OPEN_BRACKET) {
      viewDist = Math.max(MIN_VIEW_DIST, viewDist - 8.0);
      showToast("View: " + (int) viewDist);
    }
    if (k == KeyEvent.VK_CLOSE_BRACKET) {
      viewDist = Math.min(MAX_VIEW_DIST, viewDist + 8.0);
      showToast("View: " + (int) viewDist);
    }
    if (k == KeyEvent.VK_F3)
      showDebug = !showDebug;
    if (k == KeyEvent.VK_F2) {
      saveScreenshot();
    }
    if (k == KeyEvent.VK_G) {
      difficulty = (difficulty + 1) % 4;
      showToast("Difficulty: " + DIFF_NAMES[difficulty]);
      if (difficulty == DIFF_PEACEFUL) {
        hp = 20;
        hunger = 20;
        airBubbles = 10.0;
      }
    }
  }

  @Override
  public void keyReleased(KeyEvent e) {
    int k = e.getKeyCode();
    if (k >= 0 && k < keys.length)
      keys[k] = false;
  }

  @Override
  public void keyTyped(KeyEvent e) {
  }

  @Override
  public void mousePressed(MouseEvent e) {
    if (inventoryOpen) {
      if (e.getButton() == MouseEvent.BUTTON1 && inventoryHover >= 0
          && inventoryHover < INVENTORY_BLOCKS.length) {
        hotbar[selected] = INVENTORY_BLOCKS[inventoryHover];
        showToast("Selected: " + BLOCK_NAMES[hotbar[selected]]);
      }
      return;
    }
    if (!mouseCaptured) {
      mouseCaptured = true;
      setCursor(Toolkit.getDefaultToolkit().createCustomCursor(
          new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB),
          new java.awt.Point(0, 0), "hidden"));
      if (robot != null) {
        try {
          int cx = getLocationOnScreen().x + getWidth() / 2;
          int cy = getLocationOnScreen().y + getHeight() / 2;
          robot.mouseMove(cx, cy);
        } catch (Exception ignored) {
        }
      }
      return;
    }
    if (dead)
      return;
    if (e.getButton() == MouseEvent.BUTTON1) {
      mouseLeft = true;
      breakBlock();
    } else if (e.getButton() == MouseEvent.BUTTON3) {
      mouseRight = true;
      placeBlock();
    }
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    if (e.getButton() == MouseEvent.BUTTON1)
      mouseLeft = false;
    if (e.getButton() == MouseEvent.BUTTON3)
      mouseRight = false;
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent e) {
    if (inventoryOpen)
      return;
    int dir = e.getWheelRotation();
    if (dir > 0)
      selected = (selected + 1) % hotbar.length;
    else if (dir < 0)
      selected = (selected - 1 + hotbar.length) % hotbar.length;
  }

  private void handleMouseLook(MouseEvent e) {
    if (!mouseCaptured || robot == null)
      return;
    try {
      int cx = getLocationOnScreen().x + getWidth() / 2;
      int cy = getLocationOnScreen().y + getHeight() / 2;
      int dx = e.getXOnScreen() - cx;
      int dy = e.getYOnScreen() - cy;
      if (dx == 0 && dy == 0)
        return;
      double sensitivity = 0.003;
      yaw += dx * sensitivity;
      pitch -= dy * sensitivity;
      double pitchLimit = Math.toRadians(85);
      if (pitch > pitchLimit)
        pitch = pitchLimit;
      if (pitch < -pitchLimit)
        pitch = -pitchLimit;
      robot.mouseMove(cx, cy);
    } catch (Exception ignored) {
    }
  }

  @Override
  public void mouseMoved(MouseEvent e) {
    if (inventoryOpen) {
      inventoryMouseX = e.getX();
      inventoryMouseY = e.getY();
      return;
    }
    handleMouseLook(e);
  }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (inventoryOpen) {
      inventoryMouseX = e.getX();
      inventoryMouseY = e.getY();
      return;
    }
    handleMouseLook(e);
  }

  @Override
  public void mouseClicked(MouseEvent e) {
  }

  @Override
  public void mouseEntered(MouseEvent e) {
  }

  @Override
  public void mouseExited(MouseEvent e) {
  }

  // ========== Data Classes ==========

  private static class Hit {
    int x, y, z, nx, ny, nz, id;
    double dist, u, v;
  }

  private static class Mob {
    double x, y, z;
    double dirAngle;
    int type, hp;
    double moveTimer, idleTimer;
    boolean alive = true;
    double hitFlash;
  }

  private void drawBlockIcon(Graphics2D g, int cx, int cy, int s, int blockId) {
    int tc = blockTextures[blockId][0][8 * 16 + 8]; // top center pixel
    int sc = blockTextures[blockId][2][8 * 16 + 8]; // side center pixel
    int hh = s / 2;
    // Top face
    int[] txs = { cx, cx - s, cx, cx + s };
    int[] tys = { cy - hh, cy, cy + hh, cy };
    g.setColor(new Color((tc >> 16) & 0xff, (tc >> 8) & 0xff, tc & 0xff));
    g.fillPolygon(txs, tys, 4);
    // Left face (darker)
    int[] lxs = { cx - s, cx, cx, cx - s };
    int[] lys = { cy, cy + hh, cy + hh + s, cy + s };
    int lr = (int) (((sc >> 16) & 0xff) * 0.6);
    int lg = (int) (((sc >> 8) & 0xff) * 0.6);
    int lb = (int) ((sc & 0xff) * 0.6);
    g.setColor(new Color(lr, lg, lb));
    g.fillPolygon(lxs, lys, 4);
    // Right face (medium)
    int[] rxs = { cx + s, cx, cx, cx + s };
    int[] rys = { cy, cy + hh, cy + hh + s, cy + s };
    int rr = (int) (((sc >> 16) & 0xff) * 0.8);
    int rg = (int) (((sc >> 8) & 0xff) * 0.8);
    int rb = (int) ((sc & 0xff) * 0.8);
    g.setColor(new Color(rr, rg, rb));
    g.fillPolygon(rxs, rys, 4);
    // Outline
    g.setColor(new Color(0, 0, 0, 60));
    g.drawPolygon(txs, tys, 4);
    g.drawPolygon(lxs, lys, 4);
    g.drawPolygon(rxs, rys, 4);
  }

  private void saveScreenshot() {
    try {
      String fileName = "screenshot_" + System.currentTimeMillis() + ".png";
      javax.imageio.ImageIO.write(buffer, "png", new java.io.File(fileName));
      showToast("Screenshot saved to " + fileName);
    } catch (java.io.IOException e) {
      showToast("Failed to save screenshot");
      e.printStackTrace();
    }
  }

  private void adjustTime(double delta) {
    time += delta;
    while (time < 0)
      time += 1.0;
    while (time >= 1.0)
      time -= 1.0;
    showToast("Time: " + (int) Math.round(time * 100) + "%");
  }
}
