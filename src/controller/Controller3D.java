package controller;

import model.Solid;
import model.solids.Axes;
import model.solids.Cube;
import model.solids.CubicCurve;
import model.solids.Cylinder;
import model.solids.Gizmo;
import model.solids.Pyramid;
import model.solids.Torus;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import renderer.WireRenderer;
import transforms.Camera;
import transforms.Mat4;
import transforms.Vec3D;
import view.Panel;

import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {

    private static final int COLOR_SELECTED = 0xffff00;
    private static final double PICK_DISTANCE = 14.0;
    private static final int CLICK_DRAG_THRESHOLD = 5;

    private enum TransformMode {
        TRANSLATE, ROTATE, SCALE
    }

    private final Panel panel;
    private final LineRasterizer lineRasterizer;
    private final WireRenderer renderer;
    private final Camera camera = new Camera();

    private final List<Solid> solids = new ArrayList<>();
    private final Axes axes = new Axes(2.5);
    private final Gizmo gizmo = new Gizmo(1.2);
    private CubicCurve cubicCurve;

    private int activeIndex = 0;
    private TransformMode transformMode = TransformMode.TRANSLATE;
    private boolean localSpace = true;
    private boolean perspective = true;
    private boolean animating = false;

    private int lastMouseX;
    private int lastMouseY;
    private int pressMouseX;
    private int pressMouseY;
    private boolean looking;
    private boolean mouseMovedWhilePressed;

    private final Timer animationTimer;

    public Controller3D(Panel panel) {
        this.panel = panel;
        this.lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        this.renderer = new WireRenderer(lineRasterizer, panel.getRaster().getWidth(), panel.getRaster().getHeight());

        initScene();
        initListeners();

        animationTimer = new Timer(16, e -> {
            Solid active = getActiveSolid();
            if (active != null && active.isTransformable()) {
                active.rotateY(0.03, localSpace);
                redraw();
            }
        });

        redraw();
        printHelp();
        printStatus();
    }

    private void initScene() {
        solids.add(new Pyramid());
        solids.add(new Cylinder(24));
        solids.add(new Torus(24, 12));
        solids.add(new Cube());
        cubicCurve = new CubicCurve(CubicCurve.Type.BEZIER, 32);
        solids.add(cubicCurve);
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    looking = true;
                    mouseMovedWhilePressed = false;
                    pressMouseX = e.getX();
                    pressMouseY = e.getY();
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                looking = false;
                int dx = e.getX() - pressMouseX;
                int dy = e.getY() - pressMouseY;
                if (!mouseMovedWhilePressed && dx * dx + dy * dy <= CLICK_DRAG_THRESHOLD * CLICK_DRAG_THRESHOLD) {
                    trySelectAt(e.getX(), e.getY());
                }
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!looking) {
                    return;
                }
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                if (Math.abs(e.getX() - pressMouseX) > CLICK_DRAG_THRESHOLD
                        || Math.abs(e.getY() - pressMouseY) > CLICK_DRAG_THRESHOLD) {
                    mouseMovedWhilePressed = true;
                }
                if (!mouseMovedWhilePressed) {
                    return;
                }
                camera.addAzimuth(dx);
                camera.addZenith(dy);
                redraw();
            }
        });

        panel.addMouseWheelListener(new MouseAdapter() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                Solid active = getActiveSolid();
                if (active == null || !active.isTransformable()) {
                    return;
                }
                applyWheel(active, e.getWheelRotation());
                redraw();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e);
            }
        });
    }

    private void trySelectAt(int x, int y) {
        Mat4 view = camera.getViewMatrix();
        Mat4 projection = getProjection();
        int picked = renderer.pickSolid(solids, view, projection, x, y, PICK_DISTANCE);
        if (picked >= 0) {
            selectSolid(picked);
            redraw();
        }
    }

    private void handleKey(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> camera.forward();
            case KeyEvent.VK_S -> camera.backward();
            case KeyEvent.VK_A -> camera.left();
            case KeyEvent.VK_D -> camera.right();
            case KeyEvent.VK_Q -> camera.turnLeft();
            case KeyEvent.VK_E -> camera.turnRight();
            case KeyEvent.VK_SHIFT -> camera.up();
            case KeyEvent.VK_CONTROL -> camera.down();

            case KeyEvent.VK_P -> {
                perspective = !perspective;
                System.out.println("Projekce: " + (perspective ? "perspektivní" : "pravoúhlá"));
            }

            case KeyEvent.VK_T -> {
                transformMode = TransformMode.TRANSLATE;
                System.out.println("Režim transformace: TRANSLATE");
            }
            case KeyEvent.VK_R -> {
                transformMode = TransformMode.ROTATE;
                System.out.println("Režim transformace: ROTATE");
            }
            case KeyEvent.VK_G -> {
                transformMode = TransformMode.SCALE;
                System.out.println("Režim transformace: SCALE");
            }
            case KeyEvent.VK_L -> {
                localSpace = !localSpace;
                System.out.println("Prostor transformace: " + (localSpace ? "LOKÁLNÍ" : "GLOBÁLNÍ"));
            }

            case KeyEvent.VK_1, KeyEvent.VK_NUMPAD1 -> selectSolid(0);
            case KeyEvent.VK_2, KeyEvent.VK_NUMPAD2 -> selectSolid(1);
            case KeyEvent.VK_3, KeyEvent.VK_NUMPAD3 -> selectSolid(2);
            case KeyEvent.VK_4, KeyEvent.VK_NUMPAD4 -> selectSolid(3);
            case KeyEvent.VK_5, KeyEvent.VK_NUMPAD5 -> selectSolid(4);

            case KeyEvent.VK_LEFT -> transformActive(-1, 0, 0);
            case KeyEvent.VK_RIGHT -> transformActive(1, 0, 0);
            case KeyEvent.VK_UP -> transformActive(0, 1, 0);
            case KeyEvent.VK_DOWN -> transformActive(0, -1, 0);
            case KeyEvent.VK_PAGE_UP -> transformActive(0, 0, -1);
            case KeyEvent.VK_PAGE_DOWN -> transformActive(0, 0, 1);

            case KeyEvent.VK_C -> {
                if (getActiveSolid() instanceof CubicCurve curve) {
                    curve.cycleType();
                    System.out.println("Kubika: " + curve.getType());
                } else if (cubicCurve != null) {
                    cubicCurve.cycleType();
                    selectSolid(solids.indexOf(cubicCurve));
                    System.out.println("Kubika: " + cubicCurve.getType());
                }
            }
            case KeyEvent.VK_PLUS, KeyEvent.VK_EQUALS -> {
                if (getActiveSolid() instanceof CubicCurve curve) {
                    curve.changePrecision(4);
                    System.out.println("Přesnost kubiky: " + curve.getPrecision());
                }
            }
            case KeyEvent.VK_MINUS -> {
                if (getActiveSolid() instanceof CubicCurve curve) {
                    curve.changePrecision(-4);
                    System.out.println("Přesnost kubiky: " + curve.getPrecision());
                }
            }

            case KeyEvent.VK_SPACE -> toggleAnimation();
            case KeyEvent.VK_H -> printHelp();
            case KeyEvent.VK_I -> printStatus();
            default -> {
                return;
            }
        }
        redraw();
    }

    private void applyWheel(Solid active, int wheelRotation) {
        double step = -wheelRotation;
        switch (transformMode) {
            case TRANSLATE -> active.translate(0, 0, step * 0.2, localSpace);
            case ROTATE -> active.rotateY(step * 0.1, localSpace);
            case SCALE -> active.scale(step > 0 ? 1.08 : 0.92);
        }
    }

    private void transformActive(int sx, int sy, int sz) {
        Solid active = getActiveSolid();
        if (active == null || !active.isTransformable()) {
            return;
        }

        switch (transformMode) {
            case TRANSLATE -> active.translate(sx * 0.2, sy * 0.2, sz * 0.2, localSpace);
            case ROTATE -> {
                if (sx != 0) {
                    active.rotateY(sx * 0.1, localSpace);
                }
                if (sy != 0) {
                    active.rotateX(-sy * 0.1, localSpace);
                }
                if (sz != 0) {
                    active.rotateZ(sz * 0.1, localSpace);
                }
            }
            case SCALE -> {
                if (sx + sy + sz > 0) {
                    active.scale(1.08);
                } else if (sx + sy + sz < 0) {
                    active.scale(0.92);
                }
            }
        }
    }

    private void selectSolid(int index) {
        if (index < 0 || index >= solids.size()) {
            return;
        }
        activeIndex = index;
        System.out.println("Aktivní těleso: " + describe(getActiveSolid()));
    }

    private void toggleAnimation() {
        animating = !animating;
        if (animating) {
            animationTimer.start();
            System.out.println("Animace: zapnuta");
        } else {
            animationTimer.stop();
            System.out.println("Animace: vypnuta");
        }
    }

    private Solid getActiveSolid() {
        if (solids.isEmpty()) {
            return null;
        }
        return solids.get(activeIndex);
    }

    private Mat4 getProjection() {
        double aspect = panel.getRaster().getWidth() / (double) panel.getRaster().getHeight();
        if (perspective) {
            return Mat4.perspective(Math.toRadians(60), aspect, 0.1, 100);
        }
        double size = 6;
        return Mat4.ortho(-size * aspect, size * aspect, -size, size, 0.1, 100);
    }

    private void updateGizmo() {
        Solid active = getActiveSolid();
        if (active == null) {
            return;
        }
        Vec3D center = active.getTranslation();
        Mat4 model = Mat4.translate(center.x, center.y, center.z);
        if (localSpace) {
            model = model.mul(active.getOrientation());
        }
        gizmo.setForcedModel(model);
    }

    private void redraw() {
        panel.getRaster().clear();
        Mat4 view = camera.getViewMatrix();
        Mat4 projection = getProjection();

        renderer.render(axes, view, projection);
        for (int i = 0; i < solids.size(); i++) {
            Solid solid = solids.get(i);
            int color = (i == activeIndex) ? COLOR_SELECTED : solid.getColor();
            renderer.render(solid, view, projection, color);
        }

        if (getActiveSolid() != null) {
            updateGizmo();
            renderer.render(gizmo, view, projection);
        }

        panel.repaint();
    }

    private String describe(Solid solid) {
        if (solid instanceof CubicCurve curve) {
            return curve.getDisplayName();
        }
        return solid.getName();
    }

    private void printHelp() {
        System.out.println("""

                === Ovládání (Úloha 3) ===
                Kamera:      WSAD pohyb, QE natočení, SHIFT nahoru, CTRL dolů, LMB rozhlížení
                Výběr:       LMB klik (žlutá), 1 Pyramida | 2 Válec | 3 Torus | 4 Krychle | 5 Kubika
                Projekce:    P = perspektivní / pravoúhlá
                Režim:       T translace | R rotace | G scale
                Prostor:     L = lokální / globální transformace
                Transform.:  šipky, PgUp/PgDn, kolečko myši
                Kubiky:      C = Bézier/Ferguson/Coons, +/- přesnost
                Bonus:       MEZERNÍK animace aktivního tělesa
                Info:        H nápověda, I stav
                """);
    }

    private void printStatus() {
        System.out.println("Aktivní: " + describe(getActiveSolid())
                + " | režim=" + transformMode
                + " | prostor=" + (localSpace ? "lokální" : "globální")
                + " | projekce=" + (perspective ? "perspektivní" : "pravoúhlá")
                + " | animace=" + (animating ? "on" : "off"));
    }
}
