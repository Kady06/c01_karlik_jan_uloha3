import controller.Controller3D;
import view.Window;

public class Main {

    public static void main(String[] args) {
        Window window = new Window(1000, 700);
        new Controller3D(window.getPanel());
    }
}
