package at.knifemod;

import java.util.*;

/** Reine Animationsdaten: 200 Combos je Messertyp, weich interpoliert. */
public final class Anims {
    // Kanäle: Position, Drehung, Griff A, Griff B
    public static final int X = 0, Y = 1, Z = 2, HX = 3, HY = 4, RX = 5, RY = 6, RZ = 7, HRX = 8, HRZ = 9,
            A = 10, B = 11, N = 12;
    public static final int COUNT = 200;
    private static final String[] NAMES = {"x", "y", "z", "hx", "hy", "rx", "ry", "rz", "hrx", "hrz", "a", "b"};

    public static final class Anim {
        private final float[] t;
        private final float[][] v, m;

        private Anim(List<float[]> keys, List<Float> times) {
            int n = keys.size();
            t = new float[n];
            v = keys.toArray(new float[0][]);
            m = new float[n][N];
            for (int i = 0; i < n; i++) t[i] = times.get(i);
            // Monotone kubische Interpolation: kein Ruckeln, kein Überschwingen
            for (int i = 1; i < n - 1; i++) {
                float h0 = t[i] - t[i - 1], h1 = t[i + 1] - t[i];
                for (int c = 0; c < N; c++) {
                    float d0 = (v[i][c] - v[i - 1][c]) / h0, d1 = (v[i + 1][c] - v[i][c]) / h1;
                    if (d0 * d1 > 0) {
                        float w0 = 2 * h1 + h0, w1 = h1 + 2 * h0;
                        m[i][c] = (w0 + w1) / (w0 / d0 + w1 / d1);
                    }
                }
            }
        }

        public float length() { return t[t.length - 1]; }

        public void sample(float time, float[] out) {
            int i = 0;
            while (i < t.length - 2 && time > t[i + 1]) i++;
            float h = t[i + 1] - t[i];
            float s = Math.max(0, Math.min(1, (time - t[i]) / h)), s2 = s * s, s3 = s2 * s;
            for (int c = 0; c < N; c++) {
                out[c] = (2 * s3 - 3 * s2 + 1) * v[i][c] + (s3 - 2 * s2 + s) * h * m[i][c]
                        + (-2 * s3 + 3 * s2) * v[i + 1][c] + (s3 - s2) * h * m[i + 1][c];
            }
        }
    }

    // Format: "Sekunden kanal=wert ..." ; Winkel sind relativ, x/y/z absolut; '/' trennt Keyframes
    private static final Map<String, String> MOVES = new HashMap<>();
    private static void def(String name, String keys) { MOVES.put(name, keys); }

    static {
        // Allgemein
        def("present", ".35 x=-.18 y=.08 ry=60 / .45 x=-.2 y=.09 ry=10 / .35 ry=-70");
        def("flip", ".4 x=-.14 y=.06 ry=180 / .35 x=-.14 y=.07 ry=8 / .4 ry=172");
        def("raise", ".3 y=.14 rx=-35 / .4 y=.15 rz=25 / .3 rx=35 rz=-25");
        def("near", ".35 x=-.25 z=.15 ry=35 rz=30 / .5 x=-.26 z=.16 ry=-70 / .35 ry=35 rz=-30");
        def("tilt", ".3 rz=55 x=-.08 / .4 rz=-110 x=.03 / .3 rz=55");
        def("dip", ".25 y=-.1 rz=-30 / .25 y=.08 rz=50 / .25 rz=-20");
        def("toss", ".2 y=-.08 / .25 y=.34 rz=-360 / .25 y=.36 rz=-360 / .25 y=-.06 / .15");
        def("aerial", ".18 y=-.06 / .3 y=.3 rx=360 / .3 y=.26 rx=360 / .2 y=-.04 / .15");
        def("roll", ".28 y=.07 ry=180 / .28 y=.02 ry=180");
        def("spin", ".22 y=.04 rz=-360 / .22 y=.04 rz=-360");
        def("catch", ".14 y=-.07 rz=12 / .18 y=.02 rz=-12");
        def("snap", ".12 rz=-35 x=.05 / .22 rz=35");
        def("twist", ".2 rx=40 ry=-50 / .3 rx=-80 ry=100 / .2 rx=40 ry=-50");
        def("rest", ".3");
        // Butterfly
        def("close", ".16 a=90 rz=15 / .16 a=90 b=-90 / .16 b=-90 rz=-15");
        def("open", ".16 b=-90 rz=-20 / .16 b=-90 a=90 / .16 a=90 rz=20");
        def("safe", ".18 a=180 rz=-20 / .18 a=180 rz=20");
        def("bite", ".18 b=-180 rz=20 / .18 b=-180 rz=-20");
        def("fan", ".14 a=180 rz=40 y=.03 / .14 b=-180 rz=-60 / .14 a=180 rz=60 / .14 b=-180 rz=-40");
        def("twin", ".22 a=180 b=-180 y=.08 / .22 a=180 b=-180");
        def("ladder", ".13 a=180 rz=-90 y=.02 / .13 b=-180 rz=-90 y=.05 / .13 a=180 rz=-90 y=.08 / .13 b=-180 rz=-90 y=.04");
        def("chaplin", ".2 a=180 rz=-180 x=-.06 / .2 a=180 b=-180 rz=-180 / .2 b=-180 rz=360");
        def("helix", ".18 a=180 ry=120 y=.05 / .18 b=-180 ry=120 y=.09 / .18 a=180 b=-180 ry=120 y=.04");
        def("air", ".18 a=180 y=-.05 / .25 y=.3 b=-180 rz=-360 / .25 y=.32 a=180 rz=-360 / .22 b=-180 y=-.05");
        def("wave", ".2 a=120 rz=30 / .2 a=-120 b=-120 rz=-60 / .2 b=120 rz=30");
        // Karambit: Drehungen um den Fingerring
        def("twirl", ".18 rz=-360 / .18 rz=-360 / .18 rz=-360");
        def("back", ".22 rz=360 y=.05 / .22 rz=360");
        def("orbit", ".25 x=-.15 ry=180 rz=-360 / .25 y=.08 ry=180 rz=-360");
        def("claw", ".2 rz=140 rx=-30 y=.08 / .3 rz=15 / .2 rz=-155 rx=30");
        def("figure8", ".2 x=-.12 y=.07 rz=-360 ry=40 / .2 x=0 rz=-180 / .2 x=.08 y=.05 rz=360 ry=-40 / .2 rz=180");
        // Hand bewegt sich mit
        def("flick", ".12 hy=-.04 hrz=-8 / .18 hy=.04 hrz=14 rz=-360 / .2 hrz=-6");
        def("show", ".35 hx=-.16 hy=.07 hrz=35 ry=55 / .5 hx=-.17 hy=.08 hrz=38 ry=-20 / .3 hrz=-73 ry=-35");
        def("admire", ".4 hx=-.22 hy=.1 hrx=20 hrz=60 / .4 hx=-.22 hy=.1 ry=180 / .4 hx=-.22 hy=.1 ry=180 / .3 hrx=-20 hrz=-60");
        def("pump", ".14 hy=-.07 / .14 hy=.05 / .14 hy=-.05 / .14 hy=.02");
        def("jab", ".16 z=.08 rx=20 / .12 z=-.22 rx=-65 / .25 rx=45");
        def("cross", ".2 hx=-.2 hrz=55 rz=30 / .2 hx=.04 hrz=-95 rz=-60 / .2 hrz=40 rz=30");
        def("bigtoss", ".16 hy=-.09 / .22 hy=.05 y=.34 rz=-360 rx=360 / .24 y=.42 rz=-360 / .22 y=.3 rz=-360 / .2 hy=-.07 y=0 rz=-360 / .2");
        def("juggle", ".12 hy=-.05 / .18 y=.2 rz=-360 / .16 hy=-.05 / .18 y=.24 rz=-360 / .16 hy=-.05 / .18 y=.28 rz=-360 / .18 hy=-.06 / .12");
        def("propeller", ".2 y=.1 rz=-360 / .2 y=.13 rz=-360 / .2 y=.13 rz=-360 / .2 y=.1 rz=-360 / .2");
        def("sweep", ".22 hx=-.3 hy=.05 ry=90 rz=-180 / .22 hx=-.34 hy=.06 ry=90 rz=-180 / .3 ry=-180");
    }

    public static final String[] TYPES = {"Butterfly", "Karambit", "Messer", "Dolch", "Kunai"};

    private static final String[][] OPENERS = {
            {"close open", "safe", "bite", "twin", "snap safe", "flick", "cross", "pump bite"},
            {"spin", "back", "snap", "dip", "claw", "flick", "cross", "pump"},
            {"dip", "tilt", "snap", "raise", "twist", "pump", "flick", "jab"},
            {"dip", "snap", "jab", "cross", "raise", "flick", "tilt", "pump"},
            {"spin", "flick", "jab", "back", "snap", "pump", "cross", "dip"}};
    private static final String[][] MAINS = {
            {"fan", "ladder", "chaplin", "helix", "air", "close roll open", "wave fan", "twin spin twin",
                    "bite aerial safe", "ladder air", "fan fan", "safe bite safe", "twin propeller twin",
                    "chaplin air", "helix ladder", "wave wave", "bite fan safe", "close toss open",
                    "ladder chaplin fan", "safe bigtoss bite", "fan helix twin", "cross fan cross",
                    "twin juggle twin", "air fan air", "close sweep open"},
            {"twirl", "orbit", "figure8", "toss", "claw twirl", "back twirl", "aerial", "roll spin", "figure8 orbit",
                    "twirl toss back", "propeller", "juggle", "bigtoss", "sweep twirl", "twirl twirl", "back claw back",
                    "orbit twirl", "figure8 figure8", "flick flick flick", "cross twirl", "twirl bigtoss",
                    "propeller back", "claw aerial", "sweep orbit", "jab twirl jab"},
            {"toss", "aerial", "roll", "spin", "flip", "toss spin", "twist roll", "aerial catch spin", "roll toss",
                    "spin flip", "propeller", "juggle", "bigtoss", "sweep", "cross spin", "jab spin jab",
                    "flick flick", "admire", "flip aerial", "spin bigtoss", "juggle flip", "twist propeller",
                    "cross toss", "sweep spin", "orbit flip"},
            {"toss", "spin", "roll", "flip", "jab jab", "cross", "figure8", "twirl", "aerial", "propeller", "juggle",
                    "bigtoss", "sweep", "admire", "cross jab cross", "twirl toss", "figure8 twirl", "roll aerial",
                    "spin jab spin", "flick roll flick", "orbit", "toss cross", "jab bigtoss", "propeller flip",
                    "sweep figure8"},
            {"twirl", "back twirl", "propeller", "toss", "juggle", "bigtoss", "flick flick", "figure8", "orbit",
                    "sweep", "jab jab", "twirl twirl", "aerial", "roll twirl", "propeller toss", "cross twirl",
                    "figure8 propeller", "flick bigtoss", "juggle twirl", "orbit back", "twirl jab twirl",
                    "aerial spin", "sweep twirl", "back flick back", "propeller juggle"}};
    private static final String[] FINISHERS = {"present", "catch", "flip", "near", "show", "raise", "admire",
            "catch present", "pump"};

    public static final Anim[][] ALL = new Anim[TYPES.length][COUNT];

    static {
        for (int type = 0; type < TYPES.length; type++) {
            for (int i = 0; i < COUNT; i++) {
                int main = i % 25, open = i / 25;
                String seq = OPENERS[type][open] + " " + MAINS[type][main] + " "
                        + FINISHERS[(main + open * 2) % FINISHERS.length] + " rest";
                ALL[type][i] = build(seq, 0.95f + (i % 3) * 0.05f);
            }
        }
    }

    private static Anim build(String seq, float speed) {
        List<float[]> keys = new ArrayList<>();
        List<Float> times = new ArrayList<>();
        float[] cur = new float[N];
        float time = 0;
        keys.add(cur.clone());
        times.add(0f);
        for (String move : seq.split(" ")) {
            for (String key : MOVES.get(move).split("/")) {
                String[] p = key.trim().split(" ");
                time += Float.parseFloat(p[0]) / speed;
                cur[X] = cur[Y] = cur[Z] = cur[HX] = cur[HY] = 0;
                for (int i = 1; i < p.length; i++) {
                    String[] kv = p[i].split("=");
                    int c = Arrays.asList(NAMES).indexOf(kv[0]);
                    float val = Float.parseFloat(kv[1]);
                    cur[c] = c < RX ? val : cur[c] + val;
                }
                keys.add(cur.clone());
                times.add(time);
            }
        }
        // Am Ende immer sauber zurück in die Ruheposition (Vielfaches von 360°)
        boolean off = false;
        for (int c = RX; c < N; c++) {
            float home = Math.round(cur[c] / 360f) * 360f;
            off |= home != cur[c];
            cur[c] = home;
        }
        if (off) {
            keys.add(cur.clone());
            times.add(time + 0.3f);
        }
        return new Anim(keys, times);
    }
}
