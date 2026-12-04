package example.application;

import example.beamsearch.application.PackingConvergenceRecorder;

import java.io.IOException;
import java.nio.file.Path;

/**
 * 基准求解启动入口。
 *
 * <p>按案例依次执行 NFP 拼接、矩形化和优先级排样。</p>
 */
public final class BaselinePackingApplication {

    private static final int RUN_COUNT = 1;
    private static final Path INPUT_PATH = Path.of("data", "inputData", "inputData3");
    private static final Path OUTPUT_DIRECTORY = Path.of("data", "outputData", "test1_300");
    /**
     * 收敛统计开关：只有设为 true 才采样和输出 CSV，不影响纯矩形入口。
     */
    private static final boolean ENABLE_CONVERGENCE_STATISTICS = false;
    /**
     * 常规采样步长，单位为毫秒；历史最优刷新、减板及起止点不受步长限制。
     */
    private static final long CONVERGENCE_SAMPLE_INTERVAL_MS = 1_000L;
    /**
     * 统计输出根目录，每个案例在其同名子目录内输出优先件和普通件两个 CSV。
     */
    private static final Path CONVERGENCE_OUTPUT_DIRECTORY = OUTPUT_DIRECTORY.resolve("convergence");

    private BaselinePackingApplication() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 0 && args.length != 3) {
            throw new IllegalArgumentException("用法: BaselinePackingApplication [<案例JSON或目录> <NFP输出目录> <排样输出目录>]");
        }
        PackingConvergenceRecorder.Config statistics = new PackingConvergenceRecorder.Config(
                ENABLE_CONVERGENCE_STATISTICS, CONVERGENCE_SAMPLE_INTERVAL_MS, CONVERGENCE_OUTPUT_DIRECTORY);
        if (args.length == 3) {
            run(Path.of(args[0]), Path.of(args[1]), Path.of(args[2]), statistics);
            return;
        }
        for (int runIndex = 1; runIndex <= RUN_COUNT; runIndex++) {
            System.out.printf("完整混排 %d/%d%n", runIndex, RUN_COUNT);
            Path output = OUTPUT_DIRECTORY.resolve("test" + runIndex + "_300s");
            run(INPUT_PATH, output.resolve("NFP"), output.resolve("Packing"), statistics);
        }
    }

    /**
     * 启动前显示实际输出路径，方便确认结果位置，避免与旧结果目录混淆。
     */
    private static void run(Path input, Path nfpOutput, Path packingOutput,
                            PackingConvergenceRecorder.Config statistics) throws IOException {
        System.out.println("输入路径: " + input.toAbsolutePath().normalize());
        System.out.println("NFP 输出路径: " + nfpOutput.toAbsolutePath().normalize());
        System.out.println("混排输出路径: " + packingOutput.toAbsolutePath().normalize());
        if (statistics.enabled()) {
            System.out.println("收敛统计输出路径: " + statistics.outputRoot().toAbsolutePath().normalize());
        }
        PackingPipeline.run(input, nfpOutput, packingOutput, statistics);
    }

}
