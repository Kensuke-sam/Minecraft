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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.JFrame;

public class Main extends Canvas
    implements Runnable, KeyListener, MouseListener, MouseMotionListener, MouseWheelListener {
  private static final int RENDER_W = 320;
  private static final int RENDER_H = 180;
  private static final double FOV = Math.toRadians(70);
  private static final double HALF_W = 0.3;
  private static final double PLAYER_H = 1.8;
  private static final int WORLD_H = 64;
  private static final int SEA_LEVEL = 22;
  private static final double DEFAULT_VIEW_DIST = 48.0;
  private static final double MIN_VIEW_DIST = 16.0;
  private static final double MAX_VIEW_DIST = 96.0;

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
  };

  private static final String[] BLOCK_NAMES = {
      "Air", "Grass", "Dirt", "Stone", "Wood", "Sand", "Ore", "Bedrock",
      "Leaves", "Cloud", "Water", "Cobblestone", "Planks", "Glass", "Bricks",
      "Snow", "Ice", "Gravel", "Coal Ore", "Iron Ore", "Gold Ore",
      "Diamond Ore", "Obsidian", "Flower", "Flower", "Mushroom",
      "Tall Grass", "Pumpkin", "Bookshelf", "Crafting Table",
      "Cactus", "Dead Bush",
  };

  private static final String[] BIOME_NAMES = {
      "Plains", "Forest", "Desert", "Snowy Tundra", "Mountains",
  };

  private static final boolean[] BLOCK_RAY = {
      false, true, true, true, true, true, true, true, true, true, true,
      true, true, true, true, true, true, true, true, true, true,
      true, true, true, true, true, true, true, true, true,
      true, true,
  };

  private static final boolean[] BLOCK_COLLIDE = {
      false, true, true, true, true, true, true, true, true, false, false,
      true, true, true, true, true, true, true, true, true, true,
      true, true, false, false, false, false, true, true, true,
      true, false,
  };

  private static final boolean[] BLOCK_REPLACEABLE = {
      true, false, false, false, false, false, false, false, false, true, true,
      false, false, false, false, false, false, false, false, false, false,
      false, false, true, true, true, true, false, false, false,
      false, true,
  };

  // Hotbar: 9 slots
  private final int[] hotbar = { 1, 3, 4, 5, 12, 14, 13, 11, 10 };
  private int selected = 0;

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
    try { robot = new Robot(); } catch (java.awt.AWTException ignored) {}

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

    if (!loadWorld()) {
      newWorld();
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
    for (int dx = -1; dx <= 1; dx++) {
      for (int dz = -1; dz <= 1; dz++) {
        if (dx == 0 && dz == 0) continue;
        int nh = columnHeight(x + dx, z + dz);
        if (Math.abs(nh - h) > 2) return false;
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
        if (range < 1) range = 1;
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
            if (y > baseY + height - 1) return BLOCK_AIR;
            // Deterministic 50% corner removal
            int ch = ((x * 73856093) ^ (y * 19349663) ^ (z * 83492791)) & 0x7fffffff;
            if ((ch & 1) == 0) return BLOCK_AIR;
          }
          return BLOCK_LEAVES;
        }
      }
    }
    return BLOCK_AIR;
  }

  private int getTreeBlockAt(int x, int y, int z) {
    if (y < SEA_LEVEL + 2) return BLOCK_AIR;

    for (int tx = x - 3; tx <= x + 3; tx++) {
      for (int tz = z - 3; tz <= z + 3; tz++) {
        int biome = getBiome(tx, tz);
        if (biome == BIOME_DESERT) continue;

        int th = columnHeight(tx, tz);
        if (th <= SEA_LEVEL) continue;
        int baseY = th + 1;
        // Quick Y bounds: max tree reaches baseY + 10
        if (y < baseY || y > baseY + 10) continue;

        double treeChance;
        switch (biome) {
          case BIOME_FOREST: treeChance = 0.06; break;
          case BIOME_PLAINS: treeChance = 0.01; break;
          case BIOME_SNOWY: treeChance = 0.025; break;
          case BIOME_MOUNTAINS: treeChance = 0.005; break;
          default: continue;
        }

        double val = (double) treeHash(tx, tz, 0) / (double) 0x7fffffff;
        if (val >= treeChance) continue;

        if (!isTerrainFlat(tx, tz, th)) continue;

        boolean spruce = (biome == BIOME_SNOWY);
        int height = treeHeight(tx, tz, spruce);

        int block = treeBlockAtPos(x, y, z, tx, baseY, tz, height, spruce);
        if (block != BLOCK_AIR) return block;
      }
    }
    return BLOCK_AIR;
  }

  private int getVegetationAt(int x, int z, int biome) {
    int h = treeHash(x, z, 7777);
    double val = (double) h / (double) 0x7fffffff;

    switch (biome) {
      case BIOME_PLAINS:
        if (val < 0.005) return BLOCK_FLOWER_RED;
        if (val < 0.01) return BLOCK_FLOWER_YELLOW;
        if (val < 0.04) return BLOCK_TALL_GRASS;
        if (val < 0.042) return BLOCK_PUMPKIN;
        break;
      case BIOME_FOREST:
        if (val < 0.01) return BLOCK_MUSHROOM;
        if (val < 0.03) return BLOCK_TALL_GRASS;
        break;
      case BIOME_DESERT:
        if (val < 0.005) return BLOCK_DEAD_BUSH;
        break;
    }
    return BLOCK_AIR;
  }

  private int getCactusAt(int x, int y, int z, int h) {
    int hash = treeHash(x, z, 5555);
    double val = (double) hash / (double) 0x7fffffff;
    if (val >= 0.01) return BLOCK_AIR;
    int cactusHeight = 1 + (hash >> 8) % 3;
    if (y > h && y <= h + cactusHeight) return BLOCK_CACTUS;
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
          showToast("Ate " + BLOCK_NAMES[hit.id]);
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
    double effectiveViewDist = underwater ? Math.min(viewDist, 16.0) : viewDist;

    // Sun/Moon direction
    double sunAngle = time * Math.PI * 2;
    double sunDirY = -Math.cos(sunAngle);
    double sunDirZ = Math.sin(sunAngle);
    double sunH = sunDirY;
    double brightness = Math.max(0.2, sunH * 0.4 + 0.6);

    for (int y = 0; y < RENDER_H; y++) {
      double sy = (1.0 - 2.0 * (y + 0.5) / RENDER_H) * fovScale;
      for (int x = 0; x < RENDER_W; x++) {
        double sx = (2.0 * (x + 0.5) / RENDER_W - 1.0) * aspect * fovScale;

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
          color = skyColor(y, dx, dy, dz, brightness, sunDirY, sunDirZ);
        } else if (hit.id == BLOCK_GLASS || hit.id == BLOCK_WATER) {
          int surfaceColor = shade(hit.id, hit.nx, hit.ny, hit.nz, hit.dist, brightness, effectiveViewDist);
          double contX = eyeX + dx * (hit.dist + 0.01);
          double contY = eyeY + dy * (hit.dist + 0.01);
          double contZ = eyeZ + dz * (hit.dist + 0.01);
          double remaining = effectiveViewDist - hit.dist;
          Hit behind = remaining > 0.1 ? castRay(contX, contY, contZ, dx, dy, dz, remaining) : null;
          int behindColor;
          if (behind == null) {
            behindColor = skyColor(y, dx, dy, dz, brightness, sunDirY, sunDirZ);
          } else {
            behindColor = shade(behind.id, behind.nx, behind.ny, behind.nz, behind.dist + hit.dist, brightness,
                effectiveViewDist);
          }
          int sr = ((surfaceColor >> 16) & 0xff), sg = ((surfaceColor >> 8) & 0xff), sb = (surfaceColor & 0xff);
          int br2 = ((behindColor >> 16) & 0xff), bg = ((behindColor >> 8) & 0xff), bb = (behindColor & 0xff);

          if (hit.id == BLOCK_WATER) {
            // Darken and blue-tint water
            color = (((sr * 5 + br2 * 5) / 10) << 16) | (((sg * 5 + bg * 5) / 10) << 8) | ((sb * 6 + bb * 4) / 10);
          } else {
            // Glass 30/70 mix
            color = (((sr * 3 + br2 * 7) / 10) << 16) | (((sg * 3 + bg * 7) / 10) << 8) | ((sb * 3 + bb * 7) / 10);
          }
        } else {
          color = shade(hit.id, hit.nx, hit.ny, hit.nz, hit.dist, brightness, effectiveViewDist);
        }
        pixels[y * RENDER_W + x] = color;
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

    Graphics2D g = (Graphics2D) strategy.getDrawGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    int w = getWidth();
    int h = getHeight();
    g.drawImage(buffer, 0, 0, w, h, null);

    drawUI(g, w, h);

    g.dispose();
    strategy.show();
  }

  private int skyColor(int screenY, double rdx, double dy, double dz, double brightness, double sunDirY, double sunDirZ) {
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
      g.drawString("Difficulty: G (" + DIFF_NAMES[difficulty] + ")  |  Eat: E (Mushroom, Pumpkin)", 22, 112);
      g.drawString("Blocks: Grass, Stone, Wood, Sand, Planks, Bricks, Glass, Cobble, Water", 22, 128);
    }

    int cx = w / 2;
    int cy = h / 2;

    // Crosshair
    g.setColor(new Color(255, 255, 255, 180));
    g.drawLine(cx - 8, cy, cx - 3, cy);
    g.drawLine(cx + 3, cy, cx + 8, cy);
    g.drawLine(cx, cy - 8, cx, cy - 3);
    g.drawLine(cx, cy + 3, cx, cy + 8);

    // Hotbar
    int slotSize = 36;
    int gap = 2;
    int totalWidth = hotbar.length * slotSize + (hotbar.length - 1) * gap;
    int hbX = (w - totalWidth) / 2;
    int hbY = h - slotSize - 10;

    g.setColor(new Color(0, 0, 0, 140));
    g.fillRoundRect(hbX - 4, hbY - 4, totalWidth + 8, slotSize + 8, 8, 8);

    for (int i = 0; i < hotbar.length; i++) {
      int sx = hbX + i * (slotSize + gap);
      if (i == selected) {
        g.setColor(new Color(255, 255, 255, 180));
        g.fillRect(sx - 2, hbY - 2, slotSize + 4, slotSize + 4);
      }
      g.setColor(new Color(40, 40, 40, 200));
      g.fillRect(sx, hbY, slotSize, slotSize);

      int bc = BLOCK_COLORS[hotbar[i]];
      g.setColor(new Color((bc >> 16) & 0xff, (bc >> 8) & 0xff, bc & 0xff));
      g.fillRect(sx + 4, hbY + 4, slotSize - 8, slotSize - 8);

      g.setFont(new Font("SansSerif", Font.PLAIN, 10));
      g.setColor(new Color(255, 255, 255, 180));
      g.drawString(String.valueOf(i + 1), sx + 2, hbY + slotSize - 3);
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
      g.drawString("FPS: " + currentFps + "  Seed: " + seed, w - 212, 76);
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
    setBlock(hit.x, hit.y, hit.z, BLOCK_AIR);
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

  private int shade(int id, int nx, int ny, int nz, double dist, double brightness, double effectiveViewDist) {
    if (id < 0 || id >= BLOCK_COLORS.length)
      return 0xFF00FF;

    int base = BLOCK_COLORS[id];
    if (id == BLOCK_GRASS && ny == 1)
      base = 0x6ed26d;
    if (id == BLOCK_GRASS && ny == -1)
      base = 0x8d6e63;
    if (id == BLOCK_WOOD && (ny == 1 || ny == -1))
      base = 0x8a6232; // Log cross-section (rings)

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
      if (treeBlock != BLOCK_AIR) return treeBlock;
      // Procedural cactus in desert
      if (biome == BIOME_DESERT) {
        int cactus = getCactusAt(x, y, z, h);
        if (cactus != BLOCK_AIR) return cactus;
      }
      // Procedural vegetation (single-block, on surface)
      if (y == h + 1) {
        int veg = getVegetationAt(x, z, biome);
        if (veg != BLOCK_AIR) return veg;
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

    for (int i = 0; i < 500; i++) {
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

    if (dead) {
      if (k == KeyEvent.VK_R)
        respawn();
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
        } catch (Exception ignored) {}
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
    int dir = e.getWheelRotation();
    if (dir > 0)
      selected = (selected + 1) % hotbar.length;
    else if (dir < 0)
      selected = (selected - 1 + hotbar.length) % hotbar.length;
  }

  private void handleMouseLook(MouseEvent e) {
    if (!mouseCaptured || robot == null) return;
    try {
      int cx = getLocationOnScreen().x + getWidth() / 2;
      int cy = getLocationOnScreen().y + getHeight() / 2;
      int dx = e.getXOnScreen() - cx;
      int dy = e.getYOnScreen() - cy;
      if (dx == 0 && dy == 0) return;
      double sensitivity = 0.003;
      yaw += dx * sensitivity;
      pitch -= dy * sensitivity;
      double pitchLimit = Math.toRadians(85);
      if (pitch > pitchLimit) pitch = pitchLimit;
      if (pitch < -pitchLimit) pitch = -pitchLimit;
      robot.mouseMove(cx, cy);
    } catch (Exception ignored) {}
  }

  @Override
  public void mouseMoved(MouseEvent e) {
    handleMouseLook(e);
  }

  @Override
  public void mouseDragged(MouseEvent e) {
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
    double dist;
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
