package rushhour;

final class TestBoards {

    private TestBoards() {
    }

    static Vehicle car(char id, String pos, int length, Orientation orientation, Role role) {
        return new Vehicle(id, Position.parse(pos), length, orientation, role);
    }

    static Vehicle neutralH(char id, String pos, int length) {
        return car(id, pos, length, Orientation.HORIZONTAL, Role.NEUTRAL);
    }

    static Vehicle neutralV(char id, String pos, int length) {
        return car(id, pos, length, Orientation.VERTICAL, Role.NEUTRAL);
    }

    static Vehicle heroA(String pos) {
        return car('A', pos, 2, Orientation.HORIZONTAL, Role.HERO_A);
    }

    static Vehicle heroB(String pos) {
        return car('B', pos, 2, Orientation.HORIZONTAL, Role.HERO_B);
    }
}
