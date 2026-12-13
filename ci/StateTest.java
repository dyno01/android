import dev.valky.preview.StudioState;
public class StateTest {
 public static void main(String[] a){StudioState s=new StudioState();s.addWidget(2);s.addWidget(3);s.addWidget(4);if(s.widgets.size()!=4)throw new AssertionError("limit");s.moveWidget(3,0);if(s.widgets.get(0)!=3)throw new AssertionError("reorder");s.removeWidget(3);s.addWidget(5);if(s.widgets.size()!=4||!s.widgets.contains(5))throw new AssertionError("add/remove");s.move(-100,900);if(s.x[0]!=75||s.y[0]!=420)throw new AssertionError("move clamp");s.resize(9);if(s.size[0]!=1.35f)throw new AssertionError("resize clamp");s.mode=1;s.resetClock();if(s.y[1]!=148||s.y[0]!=420)throw new AssertionError("independent geometry");System.out.println("6 native state checks passed");}
}
