package example.application;

import example.beamsearch.application.PackingConvergenceRecorder;
import example.beamsearch.application.PackingRuntimeConfig;

import java.io.IOException;
import java.nio.file.Path;

/** 混排实验入口二：复用 NFP，只执行矩形化和排样；独立于 CLASSData 纯矩形入口。 */
public final class MixedPackingOnlyApplication {
    private static final Path OUTPUT_DIRECTORY = Path.of("data", "outputData", "mixedPacking");

    /** null 沿用 PackingRuntimeConfig；可在 IDE 改成 60L、120L 等秒数。 */
    private static final Long PACKING_SECONDS = null;
    private static final int RUN_COUNT = 10;
    private static final boolean ENABLE_CONVERGENCE_STATISTICS = false;
    private static final long SAMPLE_INTERVAL_MS = 1_000L;

    private MixedPackingOnlyApplication() { }

    public static void main(String[] args) throws IOException {
        if (args.length != 0 && args.length != 3 && args.length != 4) {
            throw new IllegalArgumentException("用法: MixedPackingOnlyApplication [<案例JSON或目录> <NFP文件或目录> <排样输出目录> [排样秒数]]");
        }
        if (args.length > 0) {
            Path output = Path.of(args[2]);
            Long seconds = args.length == 4 ? Long.valueOf(args[3]) : PACKING_SECONDS;
            run(Path.of(args[0]), Path.of(args[1]), output, seconds, statistics(output));
            return;
        }
        for (int runIndex = 1; runIndex <= RUN_COUNT; runIndex++) {
            System.out.printf("复用 NFP 排样 %d/%d%n", runIndex, RUN_COUNT);
            Path output = OUTPUT_DIRECTORY.resolve("test" + runIndex);
            run(NfpOnlyApplication.INPUT_PATH, NfpOnlyApplication.OUTPUT_DIRECTORY,
                    output, PACKING_SECONDS, statistics(output));
        }
    }

    private static PackingConvergenceRecorder.Config statistics(Path output) {
        return new PackingConvergenceRecorder.Config(ENABLE_CONVERGENCE_STATISTICS,
                SAMPLE_INTERVAL_MS, output.resolve("convergence"));
    }

    /** 覆盖只包围此次混排调用，异常退出也恢复，避免影响随后运行的纯矩形或正式入口。 */
    public static void run(Path input, Path nfp, Path output, Long seconds,
                           PackingConvergenceRecorder.Config statistics) throws IOException {
        if (seconds != null && (seconds <= 0 || seconds > Long.MAX_VALUE / 1_000L)) {
            throw new IllegalArgumentException("排样秒数必须为正整数，且不能溢出毫秒范围。");
        }
        String key = PackingRuntimeConfig.PACKING_BUDGET_PROPERTY;
        String previous = System.getProperty(key);
        try {
            if (seconds != null) System.setProperty(key, Long.toString(seconds * 1_000L));
            System.out.println("复用 NFP: " + nfp.toAbsolutePath().normalize());
            System.out.println("排样输出: " + output.toAbsolutePath().normalize());
            System.out.println("排样预算(秒): " + PackingRuntimeConfig.totalSolveTimeMs() / 1000.0);
            PackingPipeline.runPacking(input, nfp, output, statistics);
        } finally {
            if (previous == null) System.clearProperty(key);
            else System.setProperty(key, previous);
        }
    }
}
