import android.content.Context;
import android.os.Build;
import com.autonavi.amapauto.offline.model.StorageInfo;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class CheckMap5 {
    static int passes;

    static void ok(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        ++passes;
        System.out.println("PASS " + label);
    }

    static void deleteTree(Path root) throws Exception {
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempDirectory("map5-host-");
        try {
            File base = temp.resolve("files").toFile();
            Context.external = base;
            uo manager = new uo();

            ok(!Map5Route.eligible("other"), "other device ineligible");
            ok(Map5Route.candidate(new Context()) == null, "other device no candidate");
            ok("default40004".equals(Map5Route.path(manager, 40004)), "other device baseline");
            ok(!new File(base, "map5-volume").exists(), "other device created no directory");

            Build.DEVICE = "dcy11";
            ok(Map5Route.candidate(null) == null, "null context rejected");
            ok("default40004".equals(Map5Route.path(manager, 40004)), "missing base falls back");
            ok(!new File(base, "map5-volume").exists(), "missing base created no directory");
            Files.createDirectories(base.toPath());

            String first = Map5Route.candidate(new Context());
            File expected = new File(base.getCanonicalFile(), "map5-volume");
            ok(first != null && first.equals(expected.getCanonicalPath()), "dedicated child root");
            ok(expected.isDirectory() && expected.canRead() && expected.canWrite(), "owned root usable");
            ok(!first.equals(base.getCanonicalPath()), "root differs from default");
            ok(first.equals(Map5Route.candidate(new Context())), "stable candidate");
            ok(first.equals(Map5Route.path(manager, 40004)), "40004 overridden");
            ok("default40005".equals(Map5Route.path(manager, 40005)), "40005 delegated");
            ok("default40003".equals(Map5Route.path(manager, 40003)), "other key delegated");
            ok(Map5Route.summary().contains("inner=") && Map5Route.summary().contains("test=ready"),
                    "summary counts and state");

            File regular = temp.resolve("not-a-dir").toFile();
            Files.writeString(regular.toPath(), "x");
            Context.external = regular;
            ok(Map5Route.candidate(new Context()) == null, "file base rejected");
            ok("default40004".equals(Map5Route.path(manager, 40004)), "invalid base falls back");
            Context.external = null;
            ok(Map5Route.candidate(new Context()) == null, "null base rejected");
            Context.external = base;

            ok(Map5Route.disks(1) == null && nu.type == 1, "null list preserved");
            StorageInfo item = new StorageInfo();
            item.path = first;
            item.isExternalCard = 0;
            item.totalSize = -1;
            nu.result = new StorageInfo[]{null, item};
            ok(Map5Route.disks(0) == nu.result && nu.type == 0, "list identity 0");
            ok(Map5Route.disks(1) == nu.result && nu.type == 1, "list identity 1");
            ok(Map5Route.disks(2) == nu.result && nu.type == 2, "list identity 2");
            ok(Map5Route.disks(3) == nu.result && nu.type == 3, "list identity 3");
            ok(nu.result[1] == item && item.totalSize == -1 && item.isExternalCard == 0,
                    "entries unmodified");
            System.out.println("TOTAL " + passes);
        } finally {
            deleteTree(temp);
        }
    }
}
