package controller;

import model.Solid;
import model.solids.Axes;
import model.solids.Cube;
import model.solids.CubicCurve;
import model.solids.Cylinder;
import model.solids.Gizmo;
import model.solids.Helicoid;
import model.solids.Pyramid;
import model.solids.Torus;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import renderer.WireRenderer;
import transforms.Camera;
import transforms.Mat4;
import transforms.Vec3D;
import view.ControlPanel;
import view.Panel;
import view.Window;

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
    private final ControlPanel ui;
    private final LineRasterizer lineRasterizer;
    private final WireRenderer renderer;
    private final Camera camera = new Camera();

    private final List<Solid> solids = new ArrayList<>();
    private final Axes axes = new Axes(2.5);
    private final Gizmo gizmo = new Gizmo(1.2);
    private CubicCurve cubicCurve;
    private Torus torus;
    private Pyramid pyramid;
    private Helicoid helicoid;
    private Vec3D pyramidBasePos;

    private int activeIndex = 0;
    private TransformMode transformMode = TransformMode.TRANSLATE;
    private boolean localSpace = true;
    private boolean perspective = true;
    private boolean animating = false;
    private double animTime;

    private int lastMouseX;
    private int lastMouseY;
    private int pressMouseX;
    private int pressMouseY;
    private boolean looking;
    private boolean mouseMovedWhilePressed;

    private final Timer animationTimer;

    public Controller3D(Window window) {
        this.panel = window.getPanel();
        this.ui = window.getControlPanel();
        this.lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        this.renderer = new WireRenderer(lineRasterizer, panel.getRaster().getWidth(), panel.getRaster().getHeight());

        initScene();
        initListeners();
        initUi();

        animationTimer = new Timer(16, e -> {
            animTime += 0.04;
            if (torus != null) {
                torus.rotateY(0.03, true);
            }
            if (pyramid != null) {
                pyramid.rotateY(-0.02, true);
                pyramid.setTranslation(
                        pyramidBasePos.x,
                        pyramidBasePos.y + Math.sin(animTime) * 0.45,
                        pyramidBasePos.z
                );
            }
            if (helicoid != null) {
                helicoid.animate(animTime);
            }
            updateUi();
            redraw();
        });

        updateUi();
        redraw();
        printHelp();
    }

    private void initScene() {
        pyramid = new Pyramid();
        pyramidBasePos = pyramid.getTranslation();
        solids.add(pyramid);
        solids.add(new Cylinder(24));
        torus = new Torus(24, 12);
        solids.add(torus);
        solids.add(new Cube());
        cubicCurve = new CubicCurve(CubicCurve.Type.BEZIER, 32);
        solids.add(cubicCurve);
        helicoid = new Helicoid(10, 24);
        solids.add(helicoid);
    }

    private void initUi() {
        ui.onPrecisionChanged(value -> {
            cubicCurve.setPrecision(value);
            updateUi();
            redraw();
            focusCanvas();
        });
        ui.onSurfaceChanged(value -> {
            helicoid.setResolution(Math.max(4, value / 2), value);
            updateUi();
            redraw();
            focusCanvas();
        });
        ui.onCubicTypeChanged(type -> {
            cubicCurve.setType(type);
            selectSolid(solids.indexOf(cubicCurve));
            updateUi();
            redraw();
            focusCanvas();
        });
        ui.onAnimationToggled(on -> {
            setAnimating(on);
            focusCanvas();
        });
        ui.onProjectionToggled(on -> {
            perspective = on;
            updateUi();
            redraw();
            focusCanvas();
        });
        ui.onLocalToggled(on -> {
            localSpace = on;
            updateUi();
            redraw();
            focusCanvas();
        });
        ui.addFocusReturn(this::focusCanvas);
        ui.syncPrecision(cubicCurve.getPrecision());
        ui.syncSurface(helicoid.getSlicesV());
        ui.syncCubicType(cubicCurve.getType());
    }

    private void initListeners() {
        KeyAdapter keys = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e);
            }
        };
        panel.addKeyListener(keys);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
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
    }

    private void focusCanvas() {
        panel.requestFocusInWindow();
    }

    private void trySelectAt(int x, int y) {
        Mat4 view = camera.getViewMatrix();
        Mat4 projection = getProjection();
        int picked = renderer.pickSolid(solids, view, projection, x, y, PICK_DISTANCE);
        if (picked >= 0) {
            selectSolid(picked);
            updateUi();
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

            case KeyEvent.VK_P -> perspective = !perspective;

            case KeyEvent.VK_T -> transformMode = TransformMode.TRANSLATE;
            case KeyEvent.VK_R -> transformMode = TransformMode.ROTATE;
            case KeyEvent.VK_G -> transformMode = TransformMode.SCALE;
            case KeyEvent.VK_L -> localSpace = !localSpace;

            case KeyEvent.VK_1, KeyEvent.VK_NUMPAD1 -> selectSolid(0);
            case KeyEvent.VK_2, KeyEvent.VK_NUMPAD2 -> selectSolid(1);
            case KeyEvent.VK_3, KeyEvent.VK_NUMPAD3 -> selectSolid(2);
            case KeyEvent.VK_4, KeyEvent.VK_NUMPAD4 -> selectSolid(3);
            case KeyEvent.VK_5, KeyEvent.VK_NUMPAD5 -> selectSolid(4);
            case KeyEvent.VK_6, KeyEvent.VK_NUMPAD6 -> selectSolid(5);

            case KeyEvent.VK_LEFT -> transformActive(-1, 0, 0);
            case KeyEvent.VK_RIGHT -> transformActive(1, 0, 0);
            case KeyEvent.VK_UP -> transformActive(0, 1, 0);
            case KeyEvent.VK_DOWN -> transformActive(0, -1, 0);
            case KeyEvent.VK_PAGE_UP -> transformActive(0, 0, -1);
            case KeyEvent.VK_PAGE_DOWN -> transformActive(0, 0, 1);

            case KeyEvent.VK_C -> {
                cubicCurve.cycleType();
                selectSolid(solids.indexOf(cubicCurve));
            }
            case KeyEvent.VK_PLUS, KeyEvent.VK_EQUALS -> {
                cubicCurve.changePrecision(4);
            }
            case KeyEvent.VK_MINUS -> {
                cubicCurve.changePrecision(-4);
            }

            case KeyEvent.VK_SPACE -> setAnimating(!animating);
            case KeyEvent.VK_H -> printHelp();
            default -> {
                return;
            }
        }
        updateUi();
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
    }

    private void setAnimating(boolean on) {
        animating = on;
        if (animating) {
            animationTimer.start();
        } else {
            animationTimer.stop();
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

    private void updateUi() {
        Solid active = getActiveSolid();
        String status = "Aktivní: " + describe(active)
                + "\nTransformace: " + transformMode
                + "\nProstor: " + (localSpace ? "lokální" : "globální")
                + "\nProjekce: " + (perspective ? "perspektivní" : "pravoúhlá")
                + "\nAnimace: " + (animating ? "zapnuta" : "vypnuta")
                + "\nKubika: " + cubicCurve.getType() + " n=" + cubicCurve.getPrecision()
                + "\nHelikoid: u=" + helicoid.getSlicesU() + " v=" + helicoid.getSlicesV();
        ui.setStatus(status);
        ui.syncPrecision(cubicCurve.getPrecision());
        ui.syncSurface(helicoid.getSlicesV());
        ui.syncCubicType(cubicCurve.getType());
        ui.syncAnimation(animating);
        ui.syncProjection(perspective);
        ui.syncLocal(localSpace);
    }

    private String describe(Solid solid) {
        if (solid instanceof CubicCurve curve) {
            return curve.getDisplayName();
        }
        return solid == null ? "-" : solid.getName();
    }

    private void printHelp() {
        System.out.println("""

                === Ovládání (Úloha 3) ===
                WSAD pohyb, QE natočení, SHIFT/CTRL výška, LMB rozhlížení/výběr
                1-6 tělesa, P projekce, T/R/G transformace, L lokální/globální
                C kubika, +/- přesnost, SPACE animace
                UI panel vpravo: stav, slider přesnosti, helikoid, přepínače
                """);
    }
}
