public class Demo02 {
    enum State { READY, IN_USE }

    static final class Device {
        private State state = State.READY;

        void checkOut() {
            if (state != State.READY) {
                throw new IllegalStateException("busy");
            }
            state = State.IN_USE;
        }
    }

    public static void main(String[] args) {
        Device a = new Device();
        Device b = a;
        b.checkOut();
        try {
            a.checkOut();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
